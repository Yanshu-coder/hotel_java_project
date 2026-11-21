package uk.ac.newcastle.enterprisemiddleware.hotel;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="hotels", uniqueConstraints=@UniqueConstraint(columnNames="phone_number"))
public class Hotel {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=49) @Pattern(regexp="[A-Za-z]+", message="Name must contain alphabetic characters only")
    @Column(nullable=false, length=49) private String name;
    @NotBlank @Pattern(regexp="0[0-9]{10}", message="Phone number must start with 0 and contain 11 digits")
    @Column(name="phone_number", nullable=false, unique=true, length=11) private String phoneNumber;
    @NotBlank @Size(min=6,max=6) @Pattern(regexp="[A-Za-z0-9]{6}", message="Postcode must be six alphanumeric characters")
    @Column(nullable=false, length=6) private String postcode;
    @OneToMany(mappedBy="hotel", cascade=CascadeType.REMOVE, orphanRemoval=true)
    @JsonIgnore private List<Booking> bookings = new ArrayList<>();
    public Long getId(){return id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getPhoneNumber(){return phoneNumber;} public void setPhoneNumber(String phoneNumber){this.phoneNumber=phoneNumber;}
    public String getPostcode(){return postcode;} public void setPostcode(String postcode){this.postcode=postcode;}
    public List<Booking> getBookings(){return bookings;} public void setBookings(List<Booking> bookings){this.bookings=bookings;}
}
