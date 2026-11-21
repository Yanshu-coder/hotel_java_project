package uk.ac.newcastle.enterprisemiddleware.travelagent;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import uk.ac.newcastle.enterprisemiddleware.hotel.Booking;
import uk.ac.newcastle.enterprisemiddleware.hotel.Hotel;
import uk.ac.newcastle.enterprisemiddleware.hotel.HotelRepository;

import javax.inject.Inject;
import javax.transaction.UserTransaction;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Coordinates the local Hotel booking and remote Taxi and Flight bookings.
 * Remote operations are compensated if a later operation fails.
 */
@Path("/travelagent/bookings")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TravelAgentResource {

    @Inject
    @RestClient
    TaxiBookingClient taxiClient;

    @Inject
    @RestClient
    FlightBookingClient flightClient;

    @Inject
    HotelRepository hotelRepository;

    @Inject
    TravelAgentRepository travelAgentRepository;

    @Inject
    UserTransaction transaction;

    @ConfigProperty(name = "travelagent.taxi.customer-id")
    Long taxiCustomerId;

    @ConfigProperty(name = "travelagent.flight.customer-id")
    Long flightCustomerId;

    @POST
    @Operation(summary = "Create a Hotel, Taxi and Flight booking with compensating cancellation")
    public Response create(TravelAgentBookingRequest request) {
        if (request == null || request.customerId == null || request.hotelId == null
                || request.taxiId == null || request.flightId == null || request.bookingDate == null) {
            throw new BadRequestException(
                    "customerId, hotelId, taxiId, flightId and bookingDate are required");
        }

        if (!request.bookingDate.isAfter(LocalDate.now())) {
            throw new BadRequestException("bookingDate must be a future date");
        }

        if (taxiCustomerId == null || flightCustomerId == null) {
            throw new InternalServerErrorException(
                    "Configure the TravelAgent customer IDs for Taxi and Flight services");
        }

        if (hotelRepository.customer(request.customerId) == null) {
            throw new NotFoundException("Hotel-service customer was not found");
        }

        Hotel hotel = hotelRepository.hotel(request.hotelId);
        if (hotel == null) {
            throw new NotFoundException("Hotel was not found");
        }

        if (hotelRepository.bookingExists(request.hotelId, request.bookingDate)) {
            throw new WebApplicationException(
                    "This hotel is already booked for the requested date",
                    Response.Status.CONFLICT);
        }

        Long taxiBookingId = null;
        Long flightBookingId = null;
        boolean localTransactionStarted = false;

        try {
            // Step 1: create the Taxi booking using the Taxi API's actual JSON contract.
            RemoteTaxiCustomer remoteTaxiCustomer = taxiClient.getCustomer(taxiCustomerId);
            RemoteTaxiVehicle remoteTaxi = taxiClient.getTaxi(request.taxiId);
            if (remoteTaxiCustomer == null || remoteTaxiCustomer.id == null) {
                throw new IllegalStateException("Configured Taxi customer was not found");
            }
            if (remoteTaxi == null || remoteTaxi.id == null) {
                throw new IllegalStateException("Requested Taxi was not found");
            }
            RemoteBookingResponse taxiResponse = taxiClient.create(
                    RemoteBookingRequest.taxi(remoteTaxiCustomer, remoteTaxi, request.bookingDate));
            if (taxiResponse == null || taxiResponse.getId() == null) {
                throw new IllegalStateException("Taxi service did not return a booking ID");
            }
            taxiBookingId = taxiResponse.getId();

            // Step 2: create the Flight booking using customerId and flightId.
            RemoteBookingResponse flightResponse = flightClient.create(
                    new FlightBookingRequest(flightCustomerId, request.flightId));
            if (flightResponse == null || flightResponse.getId() == null) {
                throw new IllegalStateException("Flight service did not return a booking ID");
            }
            flightBookingId = flightResponse.getId();

            // Step 3: create the local Hotel booking and aggregate in one JTA transaction.
            transaction.begin();
            localTransactionStarted = true;

            // Re-check inside the transaction to reduce the chance of a duplicate booking.
            if (hotelRepository.bookingExists(request.hotelId, request.bookingDate)) {
                throw new WebApplicationException(
                        "This hotel is already booked for the requested date",
                        Response.Status.CONFLICT);
            }

            Booking hotelBooking = new Booking();
            hotelBooking.setCustomer(hotelRepository.customer(request.customerId));
            hotelBooking.setHotel(hotelRepository.hotel(request.hotelId));
            hotelBooking.setDate(request.bookingDate);
            hotelRepository.save(hotelBooking);

            TravelAgentBooking aggregate = new TravelAgentBooking();
            aggregate.setHotelBooking(hotelBooking);
            aggregate.setTaxiBookingId(taxiBookingId);
            aggregate.setFlightBookingId(flightBookingId);
            aggregate.setCancellationPending(false);
            travelAgentRepository.save(aggregate);

            transaction.commit();
            localTransactionStarted = false;

            return Response.status(Response.Status.CREATED).entity(aggregate).build();

        } catch (Exception failure) {
            if (localTransactionStarted) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
            }

            StringBuilder compensationErrors = new StringBuilder();

            if (flightBookingId != null) {
                try {
                    flightClient.cancel(flightBookingId);
                } catch (Exception cancelFailure) {
                    compensationErrors.append(" Flight cancellation failed: ")
                            .append(cancelFailure.getMessage());
                }
            }

            if (taxiBookingId != null) {
                try {
                    taxiClient.cancel(taxiBookingId);
                } catch (Exception cancelFailure) {
                    compensationErrors.append(" Taxi cancellation failed: ")
                            .append(cancelFailure.getMessage());
                }
            }

            String message = "Travel booking failed. Compensation was attempted. "
                    + failure.getMessage() + compensationErrors;

            throw new WebApplicationException(message, Response.Status.BAD_GATEWAY);
        }
    }

    @GET
    @Operation(summary = "List all aggregate TravelAgent bookings")
    public List<TravelAgentBooking> list() {
        return travelAgentRepository.list();
    }

    @GET
    @Path("/customer/{customerId}")
    @Operation(summary = "List TravelAgent bookings for a Hotel-service customer")
    public List<TravelAgentBooking> listForCustomer(@PathParam("customerId") Long customerId) {
        return travelAgentRepository.listForCustomer(customerId);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Cancel all components of an aggregate booking")
    public Response cancel(@PathParam("id") Long id) {
        TravelAgentBooking aggregate = travelAgentRepository.find(id);
        if (aggregate == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        boolean cancellationFailed = false;
        StringBuilder errors = new StringBuilder();

        // A remote 404 means that leg is already absent, so it is safe to continue.
        try {
            flightClient.cancel(aggregate.getFlightBookingId());
        } catch (WebApplicationException e) {
            if (e.getResponse() == null || e.getResponse().getStatus() != 404) {
                cancellationFailed = true;
                errors.append("Flight cancellation failed. ");
            }
        } catch (Exception e) {
            cancellationFailed = true;
            errors.append("Flight cancellation failed. ");
        }

        try {
            taxiClient.cancel(aggregate.getTaxiBookingId());
        } catch (WebApplicationException e) {
            if (e.getResponse() == null || e.getResponse().getStatus() != 404) {
                cancellationFailed = true;
                errors.append("Taxi cancellation failed. ");
            }
        } catch (Exception e) {
            cancellationFailed = true;
            errors.append("Taxi cancellation failed. ");
        }

        if (cancellationFailed) {
            aggregate.setCancellationPending(true);
            travelAgentRepository.update(aggregate);
            throw new WebApplicationException(
                    errors + "The aggregate booking has been retained. Retry DELETE /travelagent/bookings/" + id,
                    Response.Status.BAD_GATEWAY);
        }

        // Deleting the aggregate cascades to the associated local Hotel booking.
        travelAgentRepository.deleteById(id);
        return Response.noContent().build();
    }
}
