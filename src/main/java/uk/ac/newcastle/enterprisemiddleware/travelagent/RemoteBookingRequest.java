package uk.ac.newcastle.enterprisemiddleware.travelagent;

import java.time.LocalDate;

/** Exact Taxi API Booking contract: nested customer and taxi objects, plus bookingDate. */
public class RemoteBookingRequest {
    public CustomerReference customer;
    public TaxiReference taxi;
    public LocalDate bookingDate;

    public static class CustomerReference {
        public Long id;
        public String name;
        public String email;
        public String phone;
    }

    public static class TaxiReference {
        public Long id;
        public String registration;
        public Integer seats;
        public String driverName;
    }

    public RemoteBookingRequest() {}

    public static RemoteBookingRequest taxi(RemoteTaxiCustomer customer,
            RemoteTaxiVehicle taxi, LocalDate date) {
        RemoteBookingRequest request = new RemoteBookingRequest();
        request.customer = new CustomerReference();
        request.customer.id = customer.id;
        request.customer.name = customer.name;
        request.customer.email = customer.email;
        request.customer.phone = customer.phone;

        request.taxi = new TaxiReference();
        request.taxi.id = taxi.id;
        request.taxi.registration = taxi.registration;
        request.taxi.seats = taxi.seats;
        request.taxi.driverName = taxi.driverName;
        request.bookingDate = date;
        return request;
    }
}
