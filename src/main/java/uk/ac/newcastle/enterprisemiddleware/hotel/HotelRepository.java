
package uk.ac.newcastle.enterprisemiddleware.hotel;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class HotelRepository {

    @PersistenceContext
    EntityManager em;

    // ---------------- CUSTOMER OPERATIONS ----------------

    public List<Customer> customers() {
        return em.createQuery(
                "SELECT c FROM Customer c ORDER BY c.name",
                Customer.class).getResultList();
    }

    public Customer customer(Long id) {
        return em.find(Customer.class, id);
    }

    @Transactional
    public Customer save(Customer customer) {
        em.persist(customer);
        em.flush();
        return customer;
    }

    public boolean emailExists(String email) {
        return !em.createQuery(
                "SELECT c.id FROM Customer c WHERE LOWER(c.email) = LOWER(:email)",
                Long.class)
                .setParameter("email", email)
                .getResultList()
                .isEmpty();
    }

    // ---------------- HOTEL OPERATIONS ----------------

    public List<Hotel> hotels() {
        return em.createQuery(
                "SELECT h FROM Hotel h ORDER BY h.name",
                Hotel.class).getResultList();
    }

    public Hotel hotel(Long id) {
        return em.find(Hotel.class, id);
    }

    @Transactional
    public Hotel save(Hotel hotel) {
        em.persist(hotel);
        em.flush();
        return hotel;
    }

    public boolean hotelPhoneExists(String phone) {
        return !em.createQuery(
                "SELECT h.id FROM Hotel h WHERE h.phoneNumber = :phone",
                Long.class)
                .setParameter("phone", phone)
                .getResultList()
                .isEmpty();
    }

    // ---------------- BOOKING OPERATIONS ----------------

    public List<Booking> bookings() {
        return em.createQuery(
                "SELECT b FROM Booking b ORDER BY b.date",
                Booking.class).getResultList();
    }

    public Booking booking(Long id) {
        return em.find(Booking.class, id);
    }

    public List<Booking> bookingsForCustomer(Long customerId) {
        return em.createQuery(
                "SELECT b FROM Booking b WHERE b.customer.id = :id ORDER BY b.date",
                Booking.class)
                .setParameter("id", customerId)
                .getResultList();
    }

    @Transactional
    public Booking save(Booking booking) {
        em.persist(booking);
        em.flush();
        return booking;
    }

    public boolean bookingExists(Long hotelId, LocalDate date) {
        return !em.createQuery(
                "SELECT b.id FROM Booking b WHERE b.hotel.id = :hotelId AND b.date = :date",
                Long.class)
                .setParameter("hotelId", hotelId)
                .setParameter("date", date)
                .getResultList()
                .isEmpty();
    }

    // ---------------- DELETE OPERATIONS ----------------

    @Transactional
    public boolean deleteBooking(Long id) {

        Booking booking = em.find(Booking.class, id);

        if (booking == null) {
            return false;
        }

        em.remove(booking);
        em.flush();

        return true;
    }

    @Transactional
    public boolean deleteCustomer(Long id) {

        Customer customer = em.find(Customer.class, id);

        if (customer == null) {
            return false;
        }

        em.remove(customer);
        em.flush();

        return true;
    }

    @Transactional
    public boolean deleteHotel(Long id) {

        Hotel hotel = em.find(Hotel.class, id);

        if (hotel == null) {
            return false;
        }

        em.remove(hotel);
        em.flush();

        return true;
    }
}
