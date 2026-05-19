package project.model;

public class Detailing extends ServiceType {

    private final double multiplier;

    public Detailing() {
        this(1.2);
    }

    public Detailing(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double getPrice() {
        return multiplier * Service.getServiceBasePrice();
    }

    @Override
    public String getServiceTypeName() {
        return "Detailing";
    }

    @Override
    public String getInfo() {
        return "Detailing, price = " + getPrice();
    }
}
