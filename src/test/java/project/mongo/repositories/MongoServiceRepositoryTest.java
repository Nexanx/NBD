package project.mongo.repositories;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import project.model.*;
import project.repositories.ClientRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MongoServiceRepositoryTest {

    private MongoClientRepository clientRepository;
    private MongoServiceRepository serviceRepository;

    @BeforeEach
    void setUp() {
        clientRepository = new MongoClientRepository();
        serviceRepository = new MongoServiceRepository(clientRepository);
        clientRepository.clear();
        serviceRepository.clear();
    }

    @AfterEach
    void tearDown() {
        serviceRepository.close();
        clientRepository.close();
    }

    @Test
    void shouldAddAndFindService() {
        UUID clientId = UUID.randomUUID();
        Client client = new Client("Piotr", "Zielinski", "10@gmail.com",10, clientId);
        clientRepository.addClient(client);

        UUID serviceId = UUID.randomUUID();
        Service service = new Service(
                100,
                LocalDateTime.now().minusDays(1),
                null,
                new Detailing(),
                client,
                serviceId
        );

        serviceRepository.addService(service);

        Service found = serviceRepository.findService(serviceId);
        assertNotNull(found);
        assertEquals(service.getServiceId(), found.getServiceId());
        assertEquals(service.getClient().getUuid(), found.getClient().getUuid());
    }

    @Test
    void shouldEnforceSingleActiveServicePerClient() {
        UUID clientId = UUID.randomUUID();
        Client client = new Client("Kasia", "Nowak", "22@gmail.com",22, clientId);
        clientRepository.addClient(client);

        UUID s1Id = UUID.randomUUID();
        Service s1 = new Service(
                200,
                LocalDateTime.now().minusDays(1),
                null,
                new Mechanical(),
                client,
                s1Id
        );
        serviceRepository.addService(s1);

        UUID s2Id = UUID.randomUUID();
        Service s2 = new Service(
                201,
                LocalDateTime.now(),
                null,
                new Electronical(),
                client,
                s2Id
        );

        assertThrows(IllegalStateException.class, () -> serviceRepository.addService(s2));
    }

    @Test
    void shouldEndService() {
        UUID clientId = UUID.randomUUID();
        Client client = new Client("Marek", "Nowak", "wp@wp.pl", 782342122, clientId);
        clientRepository.addClient(client);

        UUID serviceId = UUID.randomUUID();
        Service service = new Service(
                300,
                LocalDateTime.now().minusDays(2),
                null,
                new Detailing(),
                client,
                serviceId
        );
        serviceRepository.addService(service);

        LocalDateTime end = LocalDateTime.now();
        serviceRepository.endService(serviceId, end);

        Service updated = serviceRepository.findService(serviceId);
        assertNotNull(updated.getEndDate());
    }
}
