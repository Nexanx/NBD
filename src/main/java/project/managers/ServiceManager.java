package project.managers;

import project.model.Service;
import project.repositories.ServiceRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public class ServiceManager {

    private final ServiceRepository serviceRepository;

    public ServiceManager(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public void addService(Service service) {
        serviceRepository.addService(service);
    }

    public void endService(UUID uuid, LocalDateTime endDate) {
        serviceRepository.endService(uuid, endDate);
    }

    public Service findService(UUID uuid) {
        return serviceRepository.findService(uuid);
    }
}
