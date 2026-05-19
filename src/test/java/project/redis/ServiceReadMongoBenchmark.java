package project.redis;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import project.model.Client;
import project.model.Detailing;
import project.model.Service;
import project.mongo.repositories.MongoClientRepository;
import project.mongo.repositories.MongoServiceRepository;
import redis.clients.jedis.JedisPooled;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@BenchmarkMode(Mode.AverageTime)
public class ServiceReadMongoBenchmark {

    private JedisPooled jedis;
    private MongoClientRepository clientRepository;
    private MongoServiceRepository serviceRepository;
    private RedisServiceRepositoryDecorator cacheRepository;

    private UUID serviceUuid;

    @Setup(Level.Trial)
    public void setUp() {
        jedis = new JedisPooled("localhost", 6379);
        jedis.flushAll();

        clientRepository = new MongoClientRepository();
        serviceRepository = new MongoServiceRepository(clientRepository);

        clientRepository.clear();
        serviceRepository.clear();

        cacheRepository = new RedisServiceRepositoryDecorator(serviceRepository, clientRepository, jedis);

        Client client = new Client("Bench", "Service", "bench-service@example.com",
                111222333, UUID.randomUUID());
        clientRepository.addClient(client);

        serviceUuid = UUID.randomUUID();
        Service service = new Service(
                200,
                LocalDateTime.now().minusHours(1),
                null,
                new Detailing(),
                client,
                serviceUuid
        );

        serviceRepository.addService(service);

        cacheRepository.findService(serviceUuid);
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        if (serviceRepository != null) {
            serviceRepository.close();
        }
        if (clientRepository != null) {
            clientRepository.close();
        }
        if (jedis != null) {
            jedis.close();
        }
    }

    @Benchmark
    public Service readDirectFromMongo() {
        return serviceRepository.findService(serviceUuid);
    }

    @Benchmark
    public Service readFromCacheHit() {
        return cacheRepository.findService(serviceUuid);
    }

    @Benchmark
    public Service readFromCacheMiss() {
        jedis.del("service:" + serviceUuid);
        return cacheRepository.findService(serviceUuid);
    }

    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder()
                .include(ServiceReadMongoBenchmark.class.getSimpleName())
                .warmupIterations(3)
                .measurementIterations(5)
                .forks(1)
                .build();

        new Runner(opt).run();
    }
}
