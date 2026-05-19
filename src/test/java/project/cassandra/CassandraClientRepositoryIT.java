package project.cassandra;

import org.junit.jupiter.api.Test;
import project.cassandra.repositories.CassandraClientRepository;
import project.model.Client;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CassandraClientRepositoryIT extends CassandraITBase {

    @Test
    void shouldPerformClientCrud() {
        try (CassandraConnectionProvider provider = new CassandraConnectionProvider()) {
            CassandraClientRepository repo = new CassandraClientRepository(provider);

            UUID id = UUID.randomUUID();
            Client c = new Client("Jan", "Kowalski", "jan@test.pl", 123456789, id);
            repo.addClient(c);

            Client found = repo.findClient(id);
            assertNotNull(found);
            assertEquals("Jan", found.getFirstName());
            assertEquals("Kowalski", found.getLastName());
            assertEquals("jan@test.pl", found.getEmail());
            assertEquals(123456789, found.getPhoneNumber());

            assertTrue(repo.getAllClients().stream().anyMatch(x -> x.getUuid().equals(id)));

            repo.removeClient(id);
            assertNull(repo.findClient(id));
        }
    }
}
