package uk.ac.newcastle.enterprisemiddleware.travelagent;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class TravelAgentRepository {

    @PersistenceContext
    EntityManager em;

    @Transactional
    public TravelAgentBooking save(TravelAgentBooking booking) {
        em.persist(booking);
        em.flush();
        return booking;
    }

    public List<TravelAgentBooking> list() {
        return em.createQuery(
                "SELECT b FROM TravelAgentBooking b ORDER BY b.id",
                TravelAgentBooking.class
        ).getResultList();
    }

    public TravelAgentBooking find(Long id) {
        return em.find(TravelAgentBooking.class, id);
    }

    public List<TravelAgentBooking> listForCustomer(Long customerId) {
        return em.createQuery(
                "SELECT t FROM TravelAgentBooking t " +
                        "WHERE t.hotelBooking.customer.id = :customerId ORDER BY t.id",
                TravelAgentBooking.class
        ).setParameter("customerId", customerId).getResultList();
    }

    @Transactional
    public void update(TravelAgentBooking booking) {
        em.merge(booking);
        em.flush();
    }

    @Transactional
    public void deleteById(Long id) {
        TravelAgentBooking booking = em.find(TravelAgentBooking.class, id);
        if (booking != null) {
            em.remove(booking);
            em.flush();
        }
    }
}
