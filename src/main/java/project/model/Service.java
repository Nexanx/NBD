package project.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Service {

    private final int serviceId;
    private final LocalDateTime startDate;
    private LocalDateTime endDate;
    private final ServiceType serviceType;
    private final Client client;
    private final UUID uuid;

    private static final double SERVICE_BASE_PRICE = 100.0;

    public Service(int serviceId,
                   LocalDateTime startDate,
                   LocalDateTime endDate,
                   ServiceType serviceType,
                   Client client,
                   UUID uuid) {

        if (serviceId < 0) {
            throw new IllegalArgumentException(" serviceId must be bigger or equal to 0");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("startDate cannot be null");
        }
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate cannot be before startDate");
        }

        this.serviceId = serviceId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.serviceType = Objects.requireNonNull(serviceType);
        this.client = Objects.requireNonNull(client);
        this.uuid = Objects.requireNonNull(uuid);

        this.client.addService(this);
    }

    public int getServiceId() {
        return serviceId;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate cannot be before startDate");
        }
        this.endDate = endDate;
    }

    public ServiceType getServiceType() {
        return serviceType;
    }

    public Client getClient() {
        return client;
    }

    public UUID getUuid() {
        return uuid;
    }

    public static double getServiceBasePrice() {
        return SERVICE_BASE_PRICE;
    }

    public int getRentDays() {
        LocalDateTime effectiveEnd = (endDate != null) ? endDate : LocalDateTime.now();
        long days = Duration.between(startDate, effectiveEnd).toDays();
        return (int) Math.max(days, 0);
    }

    public double getFullPrice() {
        double price = getPrice(serviceType) * getRentDays();
        return price * Client.getDiscount();
    }

    public double getPrice(ServiceType serviceType) {
        return serviceType.getPrice();
    }

    public String getInfo() {
        StringBuilder info = new StringBuilder();
        info.append(" ServiceId: ").append(serviceId);
        info.append("\n Service start date: ").append(startDate);
        info.append(" \nSerivce end date: ").append(endDate);
        info.append(" \nService price: ").append(getFullPrice());
        return info.toString();
    }

    public String getClientInfo() {
        return client.getInfo() + "\n" + getInfo();
    }
}
