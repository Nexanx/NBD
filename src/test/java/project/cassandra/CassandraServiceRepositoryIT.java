package project.cassandra;

import org.junit.jupiter.api.Test;
import project.cassandra.repositories.CassandraClientRepository;
import project.cassandra.repositories.CassandraServiceRepository;
import project.model.*;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CassandraServiceRepositoryIT extends CassandraITBase {

    @Test
    void shouldPerformServiceCrudAndBusinessRule() {
        try (CassandraConnectionProvider provider = new CassandraConnectionProvider()) {
            CassandraClientRepository clientRepo = new CassandraClientRepository(provider);
            CassandraServiceRepository serviceRepo = new CassandraServiceRepository(provider);

            UUID clientId = UUID.randomUUID();
            Client client = new Client("Anna", "Nowak", "anna@test.pl", 987654321, clientId);
            clientRepo.addClient(client);

            UUID serviceId1 = UUID.randomUUID();
            Service s1 = new Service(1, LocalDateTime.now(), null, new Mechanical(), client, serviceId1);
            serviceRepo.addService(s1);

            Service found = serviceRepo.findService(serviceId1);
            assertNotNull(found);
            assertEquals(serviceId1, found.getUuid());
            assertEquals(clientId, found.getClient().getUuid());
            assertNull(found.getEndDate());

            UUID serviceId2 = UUID.randomUUID();
            Service s2 = new Service(2, LocalDateTime.now(), null, new Detailing(), client, serviceId2);
            assertThrows(IllegalStateException.class, () -> serviceRepo.addService(s2));

            LocalDateTime end = LocalDateTime.now().plusMinutes(1);
            serviceRepo.endService(serviceId1, end);

            Service ended = serviceRepo.findService(serviceId1);
            assertNotNull(ended);
            assertNotNull(ended.getEndDate());

            serviceRepo.addService(s2);
            assertNotNull(serviceRepo.findService(serviceId2));

            serviceRepo.removeService(serviceId2);
            assertNull(serviceRepo.findService(serviceId2));
        }
    }
}
