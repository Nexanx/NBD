package app.rental.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "CLIENT_TYPE", discriminatorType = DiscriminatorType.STRING)
public abstract class ClientType {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    public abstract int getMaxVehicles();

    public abstract double applyDiscount(double price);

    public abstract String getInfo();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
