package project.mongo.repositories;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import project.model.Client;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MongoClientRepositoryTest {

    private MongoClientRepository clientRepository;

    @BeforeEach
    void setUp() {
        clientRepository = new MongoClientRepository();
        clientRepository.clear();
    }

    @AfterEach
    void tearDown() {
        clientRepository.close();
    }

    @Test
    void shouldAddAndFindClient() {
        UUID id = UUID.randomUUID();
        Client client = new Client("Jan", "Kowalski", "123@gmail.com", 123, id);

        clientRepository.addClient(client);

        Client found = clientRepository.findClient(id);
        assertNotNull(found);
        assertEquals(client.getFirstName(), found.getFirstName());
        assertEquals(client.getLastName(), found.getLastName());
        assertEquals(client.getEmail(), found.getEmail());
        assertEquals(client.getPhoneNumber(), found.getPhoneNumber());

    }

    @Test
    void shouldRemoveClient() {
        UUID id = UUID.randomUUID();
        Client client = new Client("Anna", "Nowak", "321@gmail.com",321, id);

        clientRepository.addClient(client);
        assertNotNull(clientRepository.findClient(id));

        clientRepository.removeClient(id);
        assertNull(clientRepository.findClient(id));
    }
}
