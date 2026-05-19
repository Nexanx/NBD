package project.kafka.dto;

public class RentalEvent {
    public int schemaVersion;
    public String eventId;
    public String workshopName;
    public String serviceUuid;
    public String clientUuid;
    public int serviceId;
    public String serviceType;
    public String startDate;
    public String endDate;
    public double fullPrice;
    public String createdAt;

    public RentalEvent() {
    }
}
