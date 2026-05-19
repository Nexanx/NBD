package app.rental.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("CAR")
public class Car extends MotorVehicle {
    @Enumerated(EnumType.STRING)
    private SegmentType segment;
    public Car(String number, int price, int engineDisplacement, SegmentType segment) {
        super(number, price, engineDisplacement);
        this.segment = segment;
    }

    public Car() {

    }

    public void setSegment(SegmentType s) { this.segment = s; }
    @Override public double getActualRentalPrice() {
        return switch (segment) {
            case A -> getBasePrice() * 1.0;
            case B -> getBasePrice() * 1.1;
            case C -> getBasePrice() * 1.2;
            case D -> getBasePrice() * 1.3;
            case E -> getBasePrice() * 1.5;
        };
    }
    @Override public String getInfo() { return super.getInfo() + ", segment: " + segment; }
}
