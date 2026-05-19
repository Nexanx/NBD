package app.rental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
@Entity
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(name = "first_name", length = 50, nullable = false)
    private String firstName;
    @NotBlank
    @Size(max = 50)
    @Column(name = "last_name", length = 50, nullable = false)
    private String lastName;
    @NotBlank
    @Pattern(regexp = "\\d{11}", message = "PESEL musi mieć 11 cyfr")
    @Column(name = "personal_id", length = 11, nullable = false, unique = true)
    private String personalId;

    @OneToOne(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private Address address;
    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "client_type_id", nullable = false)
    private ClientType clientType;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Rent> currentRents = new ArrayList<>();

    public void setClientType(ClientType clientType) {
        this.clientType = clientType;
    }

    public Client(String firstName, String lastName, String personalId, Address address, ClientType clientType) {
        this.firstName = firstName; this.lastName = lastName; this.personalId = personalId;
        setAddress(address); this.clientType = clientType;
    }

    public Client() {}
    public String getInfo() {
        return "Klient: " + firstName + " " + lastName + " (" + personalId + "), " + address.getInfo() + ", " + clientType.getInfo();
    }
    public void addRent(Rent r) { if (r != null) currentRents.add(r); }
    public void removeRent(Rent r) { currentRents.remove(r); }
    public List<Rent> getCurrentRents() { return Collections.unmodifiableList(currentRents); }
    public ClientType getClientType() { return clientType; }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPersonalId() {
        return personalId;
    }

    public void setPersonalId(String personalId) {
        this.personalId = personalId;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
        if (address != null) {
            address.setClient(this);
        }
    }
}