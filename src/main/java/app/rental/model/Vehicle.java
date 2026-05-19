package app.rental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.UUID;
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "VEHICLE_TYPE", discriminatorType = DiscriminatorType.STRING)
public abstract class Vehicle {
    @NotBlank
    @Size(max = 16)
    @Column(name = "plate_number", length = 16, nullable = false, unique = true)
    private String plateNumber;
    @PositiveOrZero
    @Column(name = "base_price", nullable = false)
    private int basePrice;
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    public Vehicle(String number, int price) {
        this.plateNumber = number; this.basePrice = price;
    }

    public Vehicle() {}

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String number) { if (this.plateNumber == null || this.plateNumber.isEmpty()) this.plateNumber = number; }
    public int getBasePrice() { return basePrice; }
    public void setBasePrice(int price) { this.basePrice = price; }
    public double getActualRentalPrice() { return basePrice; }
    public String getInfo() { return "Rejestracja: " + plateNumber + ", Cena bazowa: " + basePrice; }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }
}
