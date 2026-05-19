package project.redis;

import project.model.Client;
import project.model.Detailing;
import project.model.Electronical;
import project.model.Mechanical;
import project.model.Service;
import project.model.ServiceType;
import project.repositories.ClientRepository;
import project.repositories.ServiceRepository;
import redis.clients.jedis.JedisPooled;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class RedisServiceRepositoryDecorator implements ServiceRepository {

    private static final String SERVICE_KEY_PREFIX = "service:";
    private static final String ALL_SERVICES_KEY = "service:all";

    private static final int SERVICE_TTL_SECONDS = 5 * 60;
    private static final int ALL_SERVICES_TTL_SECONDS = 60;

    private final ServiceRepository delegate;
    private final ClientRepository clientRepository;
    private final JedisPooled jedis;

    public RedisServiceRepositoryDecorator(ServiceRepository delegate,
                                           ClientRepository clientRepository,
                                           JedisPooled jedis) {
        this.delegate = delegate;
        this.clientRepository = clientRepository;
        this.jedis = jedis;
    }

    private String keyForService(UUID uuid) {
        return SERVICE_KEY_PREFIX + uuid;
    }

    private String keyForAllServices() {
        return ALL_SERVICES_KEY;
    }

    @Override
    public void addService(Service service) {
        delegate.addService(service);
        try {
            cacheService(service);
            invalidateAllServices();
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    public void endService(UUID uuid, LocalDateTime endDate) {
        delegate.endService(uuid, endDate);
        try {
            invalidateService(uuid);
            invalidateAllServices();
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    public Service findService(UUID uuid) {
        String key = keyForService(uuid);
        try {
            String cached = jedis.get(key);
            if (cached != null) {
                return deserializeService(cached);
            }
        } catch (RuntimeException e) {
            return loadServiceFromDatabase(uuid);
        }

        Service fromDb = loadServiceFromDatabase(uuid);
        if (fromDb != null) {
            try {
                cacheService(fromDb);
            } catch (RuntimeException ignored) {
            }
        }
        return fromDb;
    }

    private Service loadServiceFromDatabase(UUID uuid) {
        return delegate.findService(uuid);
    }

    @Override
    public Collection<Service> getAllServices() {
        String key = keyForAllServices();
        try {
            String cached = jedis.get(key);
            if (cached != null) {
                return deserializeServiceList(cached);
            }
        } catch (RuntimeException e) {
            return delegate.getAllServices();
        }

        Collection<Service> fromDb = delegate.getAllServices();
        try {
            jedis.setex(key, ALL_SERVICES_TTL_SECONDS, serializeServiceList(fromDb));
        } catch (RuntimeException ignored) {
        }
        return fromDb;
    }

    private void cacheService(Service service) {
        String serialized = serializeService(service);
        jedis.setex(keyForService(service.getUuid()), SERVICE_TTL_SECONDS, serialized);
    }

    public void invalidateService(UUID uuid) {
        try {
            jedis.del(keyForService(uuid));
        } catch (RuntimeException ignored) {
        }
    }

    public void invalidateAllServices() {
        try {
            jedis.del(keyForAllServices());
        } catch (RuntimeException ignored) {
        }
    }

    private String serializeService(Service service) {
        int serviceId = service.getServiceId();
        LocalDateTime start = service.getStartDate();
        LocalDateTime end = service.getEndDate();
        ServiceType type = service.getServiceType();
        Client client = service.getClient();
        UUID clientId = client.getUuid();
        UUID id = service.getUuid();

        String typeName = type.getServiceTypeName();

        String endStr = (end == null) ? "" : end.toString();

        return serviceId + "|" +
                start.toString() + "|" +
                endStr + "|" +
                typeName + "|" +
                clientId + "|" +
                id;
    }

    private Service deserializeService(String data) {
        String[] parts = data.split("\\|", -1);
        if (parts.length != 6) {
            throw new IllegalStateException("Nieprawidłowy format danych usługi w cache: " + data);
        }
        int serviceId = Integer.parseInt(parts[0]);
        LocalDateTime start = LocalDateTime.parse(parts[1]);
        LocalDateTime end = parts[2].isEmpty() ? null : LocalDateTime.parse(parts[2]);
        String typeName = parts[3];
        UUID clientId = UUID.fromString(parts[4]);
        UUID id = UUID.fromString(parts[5]);

        ServiceType type = createServiceType(typeName);
        Client client = clientRepository.findClient(clientId);
        if (client == null) {
            throw new IllegalStateException("Nie znaleziono klienta " + clientId + " wymaganego do odtworzenia Service z cache.");
        }
        return new Service(serviceId, start, end, type, client, id);
    }

    private ServiceType createServiceType(String typeName) {
        return switch (typeName) {
            case "Detailing" -> new Detailing();
            case "Mechanical" -> new Mechanical();
            case "Electronical" -> new Electronical();
            default -> throw new IllegalArgumentException("Nieznany typ usługi: " + typeName);
        };
    }

    private String serializeServiceList(Collection<Service> services) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Service s : services) {
            if (!first) {
                sb.append("\n");
            }
            sb.append(serializeService(s));
            first = false;
        }
        return sb.toString();
    }

    private Collection<Service> deserializeServiceList(String data) {
        List<Service> result = new ArrayList<>();
        if (data.isEmpty()) {
            return result;
        }
        String[] lines = data.split("\\n");
        for (String line : lines) {
            if (!line.isBlank()) {
                result.add(deserializeService(line));
            }
        }
        return result;
    }
}
