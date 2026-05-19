package app.rental.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SILVER")
public class Silver extends ClientType {
    @Override public int getMaxVehicles() { return 3; }
    @Override public double applyDiscount(double price) { return price - 6; }
    @Override public String getInfo() { return "Klient Silver - Max pojazdow: " + getMaxVehicles() + ", znizka -6"; }
}

