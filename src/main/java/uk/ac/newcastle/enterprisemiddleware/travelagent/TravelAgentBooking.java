package uk.ac.newcastle.enterprisemiddleware.travelagent;

import uk.ac.newcastle.enterprisemiddleware.hotel.Booking;

import javax.persistence.*;

@Entity
@Table(name = "travel_agent_bookings")
public class TravelAgentBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, cascade = CascadeType.REMOVE)
    @JoinColumn(name = "hotel_booking_id", nullable = false, unique = true)
    private Booking hotelBooking;

    @Column(name = "taxi_booking_id", nullable = false)
    private Long taxiBookingId;

    @Column(name = "flight_booking_id", nullable = false)
    private Long flightBookingId;

    /**
     * True means at least one remote cancellation failed.
     * Keep this aggregate row so DELETE can be retried.
     */
    @Column(name = "cancellation_pending", nullable = false)
    private boolean cancellationPending = false;

    public Long getId() {
        return id;
    }

    public Booking getHotelBooking() {
        return hotelBooking;
    }

    public void setHotelBooking(Booking hotelBooking) {
        this.hotelBooking = hotelBooking;
    }

    public Long getTaxiBookingId() {
        return taxiBookingId;
    }

    public void setTaxiBookingId(Long taxiBookingId) {
        this.taxiBookingId = taxiBookingId;
    }

    public Long getFlightBookingId() {
        return flightBookingId;
    }

    public void setFlightBookingId(Long flightBookingId) {
        this.flightBookingId = flightBookingId;
    }

    public boolean isCancellationPending() {
        return cancellationPending;
    }

    public void setCancellationPending(boolean cancellationPending) {
        this.cancellationPending = cancellationPending;
    }
}
