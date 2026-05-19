package app.rental.model;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DEFAULT")
public class DefaultType extends ClientType {
    @Override public int getMaxVehicles() { return 1; }
    @Override public double applyDiscount(double price) { return price; }
    @Override public String getInfo() { return "Klient Default - Max pojazdow: " + getMaxVehicles() + ", brak znizki"; }
}
