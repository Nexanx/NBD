package project.repositories;

import project.model.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

public interface ServiceRepository {

    void addService(Service service);

    void endService(UUID uuid, LocalDateTime endDate);

    Service findService(UUID uuid);

    Collection<Service> getAllServices();
}
