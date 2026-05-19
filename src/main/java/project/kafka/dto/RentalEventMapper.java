package project.kafka.dto;

import project.model.Service;

import java.time.LocalDateTime;
import java.util.UUID;

public final class RentalEventMapper {

    private RentalEventMapper() {
    }

    public static RentalEvent from(Service service, String workshopName) {
        RentalEvent e = new RentalEvent();
        e.schemaVersion = 1;
        e.eventId = UUID.randomUUID().toString();
        e.workshopName = workshopName;
        e.serviceUuid = service.getUuid().toString();
        e.clientUuid = service.getClient().getUuid().toString();
        e.serviceId = service.getServiceId();
        e.serviceType = service.getServiceType().getClass().getSimpleName();
        e.startDate = service.getStartDate().toString();
        e.endDate = service.getEndDate() == null ? null : service.getEndDate().toString();
        e.fullPrice = service.getFullPrice();
        e.createdAt = LocalDateTime.now().toString();
        return e;
    }
}
