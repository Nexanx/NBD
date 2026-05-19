package project.redis;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import project.model.Client;
import project.mongo.repositories.MongoClientRepository;
import project.repositories.ClientRepository;
import redis.clients.jedis.JedisPooled;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@BenchmarkMode(Mode.AverageTime)
public class ClientReadMongoBenchmark {

    private JedisPooled jedis;
    private MongoClientRepository mongoRepo;
    private RedisClientRepositoryDecorator cacheRepository;
    private UUID clientId;

    @Setup(Level.Trial)
    public void setUp() {
        jedis = new JedisPooled("localhost", 6379);
        jedis.flushAll();

        mongoRepo = new MongoClientRepository();
        mongoRepo.clear();

        cacheRepository = new RedisClientRepositoryDecorator(mongoRepo, jedis);

        Client client = new Client("Benchmark", "Client",
                "bench@example.com", 123456789, UUID.randomUUID());
        clientId = client.getUuid();
        mongoRepo.addClient(client);

        cacheRepository.findClient(clientId);
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        if (jedis != null) {
            jedis.close();
        }
    }

    @Benchmark
    public Client readDirectFromMongo() {
        return mongoRepo.findClient(clientId);
    }

    @Benchmark
    public Client readFromCacheHit() {
        return cacheRepository.findClient(clientId);
    }

    @Benchmark
    public Client readFromCacheMiss() {
        jedis.del("client:" + clientId);
        return cacheRepository.findClient(clientId);
    }

    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder()
                .include(ClientReadMongoBenchmark.class.getSimpleName())
                .warmupIterations(3)
                .measurementIterations(5)
                .forks(1)
                .build();

        new Runner(opt).run();
    }
}
