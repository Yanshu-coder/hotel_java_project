package uk.ac.newcastle.enterprisemiddleware.hotel;

import org.eclipse.microprofile.openapi.annotations.Operation;
import javax.inject.Inject;
import javax.transaction.UserTransaction;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

/** Part 2: explicit/manual JTA transaction demarcation is intentional. */
@Path("/guest-bookings") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
public class GuestBookingRestService {
    @Inject UserTransaction userTransaction;
    @Inject CustomerService customerService;
    @Inject BookingService bookingService;

    @POST @Operation(summary="Atomically create a customer and hotel booking using a manually managed JTA transaction")
    public Response create(@Valid GuestBooking request){
        if(request==null || request.getCustomer()==null || request.getBooking()==null)
            throw new BadRequestException("Request must contain both customer and booking");
        boolean started=false;
        try {
            userTransaction.begin(); started=true;
            Customer customer=request.getCustomer();
            Booking booking=request.getBooking();
            // The client supplies hotel.id and date; the new customer is attached server-side.
            Customer createdCustomer=customerService.create(customer);
            booking.setCustomer(createdCustomer);
            Booking createdBooking=bookingService.create(booking);
            userTransaction.commit(); started=false;
            return Response.status(Response.Status.CREATED).entity(createdBooking).build();
        } catch(Exception e){
            if(started){try{userTransaction.rollback();}catch(Exception rollbackError){e.addSuppressed(rollbackError);}}
            throw new WebApplicationException("GuestBooking transaction rolled back: "+rootMessage(e),Response.Status.BAD_REQUEST);
        }
    }
    private String rootMessage(Throwable t){while(t.getCause()!=null)t=t.getCause();return t.getMessage()==null?t.getClass().getSimpleName():t.getMessage();}
}
