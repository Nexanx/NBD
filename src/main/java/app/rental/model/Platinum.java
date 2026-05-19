package app.rental.model;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PLATINUM")
public class Platinum extends ClientType {
    @Override public int getMaxVehicles() { return 5; }
    @Override public double applyDiscount(double price) { return price - price * 0.10; }
    @Override public String getInfo() { return "Klient Platinum - Max pojazdow: " + getMaxVehicles() + ", znizka 10%"; }
}

