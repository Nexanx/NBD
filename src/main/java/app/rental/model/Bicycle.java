package app.rental.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("BICYCLE")
public class Bicycle extends Vehicle {
    public Bicycle(String id, int price) { super(id, price); }

    public Bicycle() {

    }
}
