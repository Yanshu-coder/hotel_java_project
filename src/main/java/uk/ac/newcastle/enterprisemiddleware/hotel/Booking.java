package uk.ac.newcastle.enterprisemiddleware.hotel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name="bookings", uniqueConstraints=@UniqueConstraint(columnNames={"hotel_id","booking_date"}))
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotNull @ManyToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="customer_id", nullable=false)
    @JsonIgnoreProperties("bookings") private Customer customer;
    @NotNull @ManyToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="hotel_id", nullable=false)
    @JsonIgnoreProperties("bookings") private Hotel hotel;
    @NotNull @Column(name="booking_date", nullable=false) private LocalDate date;
    public Long getId(){return id;}
    public Customer getCustomer(){return customer;} public void setCustomer(Customer customer){this.customer=customer;}
    public Hotel getHotel(){return hotel;} public void setHotel(Hotel hotel){this.hotel=hotel;}
    public LocalDate getDate(){return date;} public void setDate(LocalDate date){this.date=date;}
}
