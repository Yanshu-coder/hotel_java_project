package uk.ac.newcastle.enterprisemiddleware.travelagent;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Request accepted by this Hotel service's TravelAgent endpoint.
 */
public class TravelAgentBookingRequest {
    @NotNull
    public Long customerId;

    @NotNull
    public Long hotelId;

    @NotNull
    public Long taxiId;

    @NotNull
    public Long flightId;

    @NotNull
    public LocalDate bookingDate;
}
