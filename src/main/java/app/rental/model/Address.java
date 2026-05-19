package app.rental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.UUID;
@Entity
public class Address {
    @Id
    private UUID id;
    @NotBlank
    @Size(max = 64)
    @Pattern(regexp = "^[\\p{L} .'-]+$", message = "Miasto zawiera niedozwolone znaki")
    @Column(name = "city", length = 64, nullable = false)
    private String cityName;
    @NotBlank
    @Size(max = 80)
    @Pattern(regexp = "^[\\p{L}0-9 .'-/]+$", message = "Ulica zawiera niedozwolone znaki")
    @Column(name = "street", length = 80, nullable = false)
    private String streetName;
    @NotNull
    @Min(1)
    @Column(name = "house_number", nullable = false)
    private int houseNumber;

    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "id")
    private Client client;

    public Address(String cityName, String streetName, int houseNumber) {
        this.cityName = cityName; this.streetName = streetName; this.houseNumber = houseNumber;
    }

    public Address() {}

    public String getCityName() { return cityName; }

    public String getStreetName() { return streetName; }

    public int getHouseNumber() { return houseNumber; }

    public void setCityName(String v) { this.cityName = v; }

    public void setStreetName(String v) { this.streetName = v; }

    public void setHouseNumber(int v) { this.houseNumber = v; }

    public String getInfo() {
        return "Miasto: " + cityName + ", Ulica: " + streetName + ", Numer: " + houseNumber;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }
}