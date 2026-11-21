package uk.ac.newcastle.enterprisemiddleware.hotel;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
@ApplicationScoped
public class CustomerService {
    @Inject HotelRepository repository;
    @Transactional public Customer create(Customer customer){
        if(customer==null) throw new IllegalArgumentException("Customer is required");
        if(repository.emailExists(customer.getEmail())) throw new IllegalArgumentException("Customer email already exists");
        return repository.save(customer);
    }
}
