package uk.ac.newcastle.enterprisemiddleware.travelagent;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/bookings")
@RegisterRestClient(configKey = "flight-api")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface FlightBookingClient {
    @POST
    RemoteBookingResponse create(FlightBookingRequest request);

    @DELETE
    @Path("/{id}")
    void cancel(@PathParam("id") Long id);
}
