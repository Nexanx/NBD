package project.redis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import project.model.Client;
import project.model.Detailing;
import project.model.Service;
import project.mongo.repositories.MongoClientRepository;
import project.mongo.repositories.MongoServiceRepository;
import project.repositories.ServiceRepository;
import redis.clients.jedis.JedisPooled;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RedisServiceRepositoryDecoratorTest {

    private JedisPooled jedis;
    private MongoClientRepository clientRepository;
    private MongoServiceRepository mongoServiceRepository;
    private ServiceRepository cacheRepo;

    @BeforeEach
    void setUp() {
        jedis = new JedisPooled("localhost", 6379);
        jedis.flushAll();

        clientRepository = new MongoClientRepository();
        mongoServiceRepository = new MongoServiceRepository(clientRepository);

        clientRepository.clear();
        mongoServiceRepository.clear();

        cacheRepo = new RedisServiceRepositoryDecorator(
                mongoServiceRepository,
                clientRepository,
                jedis
        );
    }

    @AfterEach
    void tearDown() {
        mongoServiceRepository.close();
        clientRepository.close();
        jedis.close();
    }

    @Test
    void shouldWriteServiceToRedisOnAdd() {
        Client client = createClient();
        clientRepository.addClient(client);

        UUID serviceUuid = UUID.randomUUID();
        Service service = new Service(
                100,
                LocalDateTime.now().minusDays(1),
                null,
                new Detailing(),
                client,
                serviceUuid
        );

        cacheRepo.addService(service);

        String cached = jedis.get("service:" + serviceUuid);
        assertNotNull(cached, "Usługa powinna zostać zapisana w Redis (cache)");
    }

    
    @Test
    void shouldFallbackToMongoWhenRedisIsDown() {
        Client client = createClient();
        clientRepository.addClient(client);

        UUID serviceUuid = UUID.randomUUID();
        Service service = new Service(
                102,
                LocalDateTime.now().minusHours(3),
                null,
                new Detailing(),
                client,
                serviceUuid
        );

        mongoServiceRepository.addService(service);

        jedis.close();

        Service result = cacheRepo.findService(serviceUuid);

        assertNotNull(result, "Przy braku Redis dekorator powinien użyć Mongo");
        assertEquals(serviceUuid, result.getUuid());
    }

    @Test
    void shouldInvalidateServiceCacheOnEndService() {
        Client client = createClient();
        clientRepository.addClient(client);

        UUID serviceUuid = UUID.randomUUID();
        Service service = new Service(
                103,
                LocalDateTime.now().minusHours(4),
                null,
                new Detailing(),
                client,
                serviceUuid
        );
        cacheRepo.addService(service);
        assertNotNull(jedis.get("service:" + serviceUuid));

        cacheRepo.endService(serviceUuid, LocalDateTime.now());

        String cached = jedis.get("service:" + serviceUuid);
        assertNull(cached, "Po endService wpis w Redisie powinien być unieważniony");
    }

    private Client createClient() {
        UUID id = UUID.randomUUID();
        return new Client("Test", "Client", "test@example.com", 123456789, id);
    }
}
