
package uk.ac.newcastle.enterprisemiddleware.hotel;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class GuestBooking {

    @NotNull(message = "Customer information is required")
    @Valid
    private Customer customer;

    @NotNull(message = "Booking information is required")
    private Booking booking;

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }
}
