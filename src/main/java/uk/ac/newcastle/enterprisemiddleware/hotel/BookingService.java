package uk.ac.newcastle.enterprisemiddleware.hotel;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import java.time.LocalDate;
@ApplicationScoped
public class BookingService {
    @Inject HotelRepository repository;
    @Transactional public Booking create(Booking booking){
        if(booking==null || booking.getCustomer()==null || booking.getCustomer().getId()==null || booking.getHotel()==null || booking.getHotel().getId()==null || booking.getDate()==null)
            throw new IllegalArgumentException("Booking requires customer.id, hotel.id and date");
        if(!booking.getDate().isAfter(LocalDate.now())) throw new IllegalArgumentException("Booking date must be in the future");
        Customer customer=repository.customer(booking.getCustomer().getId());
        Hotel hotel=repository.hotel(booking.getHotel().getId());
        if(customer==null || hotel==null) throw new IllegalArgumentException("Customer or hotel does not exist");
        if(repository.bookingExists(hotel.getId(),booking.getDate())) throw new IllegalArgumentException("Hotel is already booked for that date");
        booking.setCustomer(customer); booking.setHotel(hotel);
        return repository.save(booking);
    }
}
