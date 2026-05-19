package app.rental.model;


import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("BRONZE")
public class Bronze extends ClientType {
    @Override public int getMaxVehicles() { return 2; }
    @Override public double applyDiscount(double price) { return price - 3; }
    @Override public String getInfo() { return "Klient Bronze - Max pojazdow: " + getMaxVehicles() + ", znizka -3"; }
}
