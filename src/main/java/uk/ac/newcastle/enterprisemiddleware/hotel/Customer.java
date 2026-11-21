package uk.ac.newcastle.enterprisemiddleware.hotel;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="customers", uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class Customer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=49) @Pattern(regexp="[A-Za-z]+", message="Name must contain alphabetic characters only")
    @Column(nullable=false, length=49) private String name;
    @NotBlank @Email @Column(nullable=false, unique=true) private String email;
    @NotBlank @Pattern(regexp="0[0-9]{10}", message="Phone number must start with 0 and contain 11 digits")
    @Column(name="phone_number", nullable=false, length=11) private String phoneNumber;
    @OneToMany(mappedBy="customer", cascade=CascadeType.REMOVE, orphanRemoval=true)
    @JsonIgnore private List<Booking> bookings = new ArrayList<>();
    public Long getId(){return id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getPhoneNumber(){return phoneNumber;} public void setPhoneNumber(String phoneNumber){this.phoneNumber=phoneNumber;}
    public List<Booking> getBookings(){return bookings;} public void setBookings(List<Booking> bookings){this.bookings=bookings;}
}
