package app.rental.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DIAMOND")
public class Diamond extends ClientType {
    @Override public int getMaxVehicles() { return 10; }
    @Override public double applyDiscount(double price) {
        if (price > 0 && price <= 125) return price - price * 0.10;
        else if (price > 125 && price <= 250) return price - price * 0.20;
        else if (price > 250 && price <= 500) return price - price * 0.30;
        else if (price > 500) return price - price * 0.40;
        return price;
    }
    @Override public String getInfo() { return "Klient Diamond - Max pojazdow: " + getMaxVehicles() + ", znizka zalezna od ceny"; }
}
