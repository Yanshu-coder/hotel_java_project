package uk.ac.newcastle.enterprisemiddleware.travelagent;

/**
 * Request body for the Flight service POST /bookings endpoint.
 * The Flight API expects customerId and flightId, not nested objects.
 */
public class FlightBookingRequest {
    public Long customerId;
    public Long flightId;

    public FlightBookingRequest() {
    }

    public FlightBookingRequest(Long customerId, Long flightId) {
        this.customerId = customerId;
        this.flightId = flightId;
    }
}
