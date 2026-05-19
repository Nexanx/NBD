package project.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import project.model.Client;
import project.mongo.repositories.MongoClientRepository;
import project.repositories.ClientRepository;
import redis.clients.jedis.JedisPooled;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RedisClientRepositoryDecoratorTest {

    private JedisPooled jedis;
    private MongoClientRepository mongoRepo;
    private ClientRepository repo;

    @BeforeEach
    void setUp() {
        jedis = new JedisPooled("localhost", 6379);
        jedis.flushAll();

        mongoRepo = new MongoClientRepository();
        mongoRepo.clear();

        repo = new RedisClientRepositoryDecorator(mongoRepo, jedis);
    }

    @Test
    void shouldWriteClientToRedisOnAdd() {
        UUID id = UUID.randomUUID();
        Client client = new Client("Jan", "Kowalski", "jan@example.com", 123456789, id);

        repo.addClient(client);

        String cached = jedis.get("client:" + id);
        assertNotNull(cached, "Klient powinien zostać zapisany w Redis");
    }

    @Test
    void shouldFallbackToMongoWhenRedisIsDown() {
        UUID id = UUID.randomUUID();
        Client client = new Client("Piotr", "Zieliński", "piotr@example.com", 555555555, id);

        mongoRepo.addClient(client);

        jedis.close();

        Client result = repo.findClient(id);

        assertNotNull(result);
        assertEquals(id, result.getUuid());
    }
}
