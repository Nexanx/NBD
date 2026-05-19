package project.mongo.mapper;

import project.model.Client;
import project.model.Detailing;
import project.model.Electronical;
import project.model.Mechanical;
import project.model.Service;
import project.model.ServiceType;
import project.mongo.model.ServiceDocument;
import project.mongo.model.ServiceTypeName;

import java.time.LocalDateTime;
import java.util.UUID;

public final class ServiceMapper {

    private ServiceMapper() {
    }

    public static ServiceDocument toDocument(Service service) {
        if (service == null) {
            return null;
        }
        ServiceTypeName typeName = fromDomainType(service.getServiceType());
        String startIso = service.getStartDate().toString();
        String endIso = service.getEndDate() != null ? service.getEndDate().toString() : null;

        return new ServiceDocument(
                service.getUuid(),
                service.getServiceId(),
                startIso,
                endIso,
                service.getClient().getUuid(),
                typeName
        );
    }

    public static Service toDomain(ServiceDocument doc, Client client) {
        if (doc == null || client == null) {
            return null;
        }
        LocalDateTime start = LocalDateTime.parse(doc.getStartDateIso());
        LocalDateTime end = doc.getEndDateIso() != null ? LocalDateTime.parse(doc.getEndDateIso()) : null;
        ServiceType serviceType = toDomainType(doc.getServiceType());
        UUID id = doc.getId();
        return new Service(
                doc.getServiceId(),
                start,
                end,
                serviceType,
                client,
                id
        );
    }

    private static ServiceTypeName fromDomainType(ServiceType type) {
        if (type instanceof Detailing) {
            return ServiceTypeName.DETAILING;
        } else if (type instanceof Mechanical) {
            return ServiceTypeName.MECHANICAL;
        } else if (type instanceof Electronical) {
            return ServiceTypeName.ELECTRONICAL;
        } else {
            throw new IllegalArgumentException("Unknown service type: " + type);
        }
    }

    private static ServiceType toDomainType(ServiceTypeName name) {
        return switch (name) {
            case DETAILING -> new Detailing();
            case MECHANICAL -> new Mechanical();
            case ELECTRONICAL -> new Electronical();
        };
    }
}
