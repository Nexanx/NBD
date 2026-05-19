package app.rental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;


import java.util.UUID;
import java.time.*;

@Entity
public class Rent {
    @Version
    private long version;
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;
    @NotNull
    @Column(name = "begin_time", nullable = false)
    private LocalDateTime beginTime;
    @Column(name = "end_time")
    private LocalDateTime endTime;
    @PositiveOrZero
    @Column(name = "total_cost", nullable = false)
    private double totalCost;

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Rent(Client client, Vehicle vehicle, LocalDateTime beginTime) {
        this.client = client; this.vehicle = vehicle; this.beginTime = beginTime;
        this.totalCost = 0.0;
    }

    public Rent(){}

    public void endRent(LocalDateTime end) {
        this.endTime = end;
        if (endTime == null || endTime.isBefore(beginTime)) return;
        if (beginTime.toLocalDate().isEqual(endTime.toLocalDate())) {
            long minutes = Duration.between(beginTime, endTime).toMinutes();
            long hours = Math.max(1, (int)Math.ceil(minutes / 60.0));
            totalCost = hours * vehicle.getBasePrice();
        } else {
            long totalHours = Duration.between(beginTime, endTime).toHours();
            long fullDays = totalHours / 24;
            long rest = totalHours % 24;
            long days = rest > 0 ? fullDays + 1 : fullDays;
            totalCost = days * vehicle.getBasePrice();
        }
        totalCost = client.getClientType().applyDiscount(totalCost);
    }
    public double getRentCost() { return totalCost; }

    @AssertTrue(message = "endTime musi być >= beginTime")
    private boolean isEndAfterBegin() {
        return endTime == null || !endTime.isBefore(beginTime);
    }

    @PrePersist
    private void ensureBegin() {
        if (beginTime == null) beginTime = LocalDateTime.now();
    }

    public String getInfo(){
        return "Klasa Rent, Id: " + id + " BT: " + beginTime + " ET: " + endTime + " " + client.getInfo() + " " + vehicle.getInfo();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}