package app.rental.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("GOLD")
public class Gold extends ClientType {
    @Override public int getMaxVehicles() { return 4; }
    @Override public double applyDiscount(double price) { return price - price * 0.05; }
    @Override public String getInfo() { return "Klient Gold - Max pojazdow: " + getMaxVehicles() + ", znizka 5%"; }
}

