package project.model;

public class Mechanical extends ServiceType {

    private final double multiplier;

    public Mechanical() {
        this(1.5);
    }

    public Mechanical(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double getPrice() {
        return multiplier * Service.getServiceBasePrice();
    }

    @Override
    public String getServiceTypeName() {
        return "Mechanical";
    }

    @Override
    public String getInfo() {
        return "Mechanical, price = " + getPrice();
    }
}
