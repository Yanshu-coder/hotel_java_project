package uk.ac.newcastle.enterprisemiddleware.travelagent;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/")
@RegisterRestClient(configKey = "taxi-api")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TaxiBookingClient {
    @GET @Path("/customers/{id}")
    RemoteTaxiCustomer getCustomer(@PathParam("id") Long id);

    @GET @Path("/taxis/{id}")
    RemoteTaxiVehicle getTaxi(@PathParam("id") Long id);

    @POST @Path("/bookings")
    RemoteBookingResponse create(RemoteBookingRequest request);

    @DELETE @Path("/bookings/{id}")
    void cancel(@PathParam("id") Long id);
}
