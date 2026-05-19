package project.model;

public class Electronical extends ServiceType {

    private final double multiplier;

    public Electronical() {
        this(1.3);
    }

    public Electronical(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double getPrice() {
        return multiplier * Service.getServiceBasePrice();
    }

    @Override
    public String getServiceTypeName() {
        return "Electronical";
    }

    @Override
    public String getInfo() {
        return "Electronical, price = " + getPrice();
    }
}
