package app.rental.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("MOPED")
public class Moped extends MotorVehicle {
    public Moped(String number, int price, int engineDisplacement) { super(number, price, engineDisplacement); }

    public Moped() {

    }

    @Override public double getActualRentalPrice() { return getBasePrice(); }
}
