
package uk.ac.newcastle.enterprisemiddleware.hotel;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

import java.util.List;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HotelResource {

    @Inject
    HotelRepository repository;

    @Inject
    CustomerService customerService;

    @Inject
    BookingService bookingService;

    // ---------------- CUSTOMER ENDPOINTS ----------------

    @GET
    @Path("customers")
    @Operation(summary = "List all customers")
    @APIResponse(responseCode = "200", description = "Customers returned")
    public List<Customer> customers() {
        return repository.customers();
    }

    @POST
    @Path("customers")
    @Operation(summary = "Create a customer")
    @APIResponse(responseCode = "201", description = "Customer created")
    @APIResponse(responseCode = "400", description = "Customer validation failed")
    @APIResponse(responseCode = "409", description = "Email already exists")
    public Response createCustomer(@Valid Customer customer) {

        if (customer == null) {
            throw new BadRequestException("Customer body is required");
        }

        try {
            Customer created = customerService.create(customer);

            return Response.status(Response.Status.CREATED)
                    .entity(created)
                    .build();

        } catch (IllegalArgumentException e) {
            throw new WebApplicationException(
                    e.getMessage(),
                    Response.Status.CONFLICT);
        }
    }

    // ---------------- HOTEL ENDPOINTS ----------------

    @GET
    @Path("hotels")
    @Operation(summary = "List all hotels")
    @APIResponse(responseCode = "200", description = "Hotels returned")
    public List<Hotel> hotels() {
        return repository.hotels();
    }

    @POST
    @Path("hotels")
    @Operation(summary = "Create a hotel")
    @APIResponse(responseCode = "201", description = "Hotel created")
    @APIResponse(responseCode = "400", description = "Hotel validation failed")
    @APIResponse(responseCode = "409", description = "Hotel phone number already exists")
    public Response createHotel(@Valid Hotel hotel) {

        if (hotel == null) {
            throw new BadRequestException("Hotel body is required");
        }

        if (repository.hotelPhoneExists(hotel.getPhoneNumber())) {
            throw new WebApplicationException(
                    "Hotel phone number already exists",
                    Response.Status.CONFLICT);
        }

        Hotel created = repository.save(hotel);

        return Response.status(Response.Status.CREATED)
                .entity(created)
                .build();
    }

    // ---------------- BOOKING ENDPOINTS ----------------

    @GET
    @Path("bookings")
    @Operation(summary = "List all hotel bookings")
    @APIResponse(responseCode = "200", description = "Bookings returned")
    public List<Booking> bookings() {
        return repository.bookings();
    }

    @POST
    @Path("bookings")
    @Operation(summary = "Create a hotel booking")
    @APIResponse(responseCode = "201", description = "Booking created")
    @APIResponse(responseCode = "400", description = "Invalid booking data")
    @APIResponse(responseCode = "404", description = "Customer or hotel not found")
    @APIResponse(responseCode = "409", description = "Hotel already booked for this date")
    public Response createBooking(@Valid Booking booking) {

        if (booking == null) {
            throw new BadRequestException("Booking body is required");
        }

        try {
            Booking created = bookingService.create(booking);

            return Response.status(Response.Status.CREATED)
                    .entity(created)
                    .build();

        } catch (IllegalArgumentException e) {

            String message = e.getMessage();

            if (message != null && message.contains("does not exist")) {
                throw new WebApplicationException(
                        message,
                        Response.Status.NOT_FOUND);
            }

            if (message != null && message.contains("already booked")) {
                throw new WebApplicationException(
                        message,
                        Response.Status.CONFLICT);
            }

            throw new BadRequestException(message);
        }
    }

    @GET
    @Path("customers/{customerId}/bookings")
    @Operation(summary = "List bookings made by a customer")
    @APIResponse(responseCode = "200", description = "Bookings returned")
    @APIResponse(responseCode = "404", description = "Customer not found")
    public Response bookingsForCustomer(
            @PathParam("customerId") Long customerId) {

        if (repository.customer(customerId) == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(
                repository.bookingsForCustomer(customerId)).build();
    }

    // ---------------- DELETE ENDPOINTS ----------------

    @DELETE
    @Path("bookings/{id}")
    @Operation(summary = "Cancel a booking")
    @APIResponse(responseCode = "204", description = "Booking cancelled")
    @APIResponse(responseCode = "404", description = "Booking not found")
    public Response cancelBooking(@PathParam("id") Long id) {

        boolean deleted = repository.deleteBooking(id);

        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.noContent().build();
    }

    @DELETE
    @Path("customers/{id}")
    @Operation(summary = "Delete customer and cascade-delete its bookings")
    @APIResponse(responseCode = "204", description = "Customer deleted")
    @APIResponse(responseCode = "404", description = "Customer not found")
    public Response deleteCustomer(@PathParam("id") Long id) {

        boolean deleted = repository.deleteCustomer(id);

        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.noContent().build();
    }

    @DELETE
    @Path("hotels/{id}")
    @Operation(summary = "Delete hotel and cascade-delete its bookings")
    @APIResponse(responseCode = "204", description = "Hotel deleted")
    @APIResponse(responseCode = "404", description = "Hotel not found")
    public Response deleteHotel(@PathParam("id") Long id) {

        boolean deleted = repository.deleteHotel(id);

        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.noContent().build();
    }
}
