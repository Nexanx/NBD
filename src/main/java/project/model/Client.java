package project.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Client {

    private final String firstName;
    private final String lastName;
    private final UUID uuid;
    private final String email;
    private final int phoneNumber;
    private final List<Service> services = new ArrayList<>();

    private static final double DISCOUNT = 0.95;

    public Client(String firstName, String lastName, String email, int phoneNumber, UUID uuid) {
        this.firstName = Objects.requireNonNull(firstName);
        this.lastName = Objects.requireNonNull(lastName);
        this.uuid = Objects.requireNonNull(uuid);
        this.email = Objects.requireNonNull(email);
        this.phoneNumber = phoneNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public int getPhoneNumber() {
        return phoneNumber;
    }

    public UUID getUuid() {
        return uuid;
    }

    public List<Service> getServices() {
        return services;
    }

    public void addService(Service service) {
        if (service != null && !services.contains(service)) {
            services.add(service);
        }
    }

    public void removeService(Service service) {
        services.remove(service);
    }

    public String getInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Client name: ").append(firstName)
            .append(" Client surname: ").append(lastName)
            .append(" Client email: ").append(email)
            .append(" Client phone number: ").append(phoneNumber);
        return info.toString();
    }

    public static double getDiscount() {
        return DISCOUNT;
    }
}
