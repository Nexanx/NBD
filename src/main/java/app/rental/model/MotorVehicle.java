package app.rental.model;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
@Entity
@DiscriminatorValue("MOTOR_VEHICLE")
public class MotorVehicle extends Vehicle {
    private int engineDisplacement;
    public MotorVehicle(String number, int price, int engineDisplacement) {
        super(number, price);
        this.engineDisplacement = engineDisplacement;
    }

    public MotorVehicle() {

    }

    public int getEngineDisplacement() { return engineDisplacement; }
    @Override public double getActualRentalPrice() {
        if (engineDisplacement < 1000) return getBasePrice();
        else if (engineDisplacement <= 2000) return getBasePrice() * (1.0 + (engineDisplacement - 1000) / 1000.0 * 0.5);
        else return getBasePrice() * 2.0;
    }
    @Override public String getInfo() { return super.getInfo() + ", Pojemnosc silnika: " + engineDisplacement; }
}

