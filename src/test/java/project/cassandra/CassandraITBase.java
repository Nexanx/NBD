package project.cassandra;

import com.datastax.oss.driver.api.core.CqlSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.CassandraContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;


@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class CassandraITBase {

    @Container
    protected static final CassandraContainer<?> cassandra =
            new CassandraContainer<>("cassandra:4.1");

    @BeforeAll
    void initSchema() {
        String host = cassandra.getHost();
        int port = cassandra.getMappedPort(9042);

        System.setProperty("cassandra.contactPoints", host + ":" + port);
        System.setProperty("cassandra.localDatacenter", "datacenter1");
        System.setProperty("cassandra.keyspace", "");

        try (CqlSession session = CqlSession.builder()
                .addContactPoint(new InetSocketAddress(host, port))
                .withLocalDatacenter("datacenter1")
                .build()) {

            String cql = new BufferedReader(new InputStreamReader(
                    CassandraITBase.class.getClassLoader().getResourceAsStream("cassandra/test_schema.cql"),
                    StandardCharsets.UTF_8
            )).lines().collect(Collectors.joining("\n"));

            for (String stmt : cql.split(";")) {
                String s = stmt.trim();
                if (s.isEmpty()) continue;
                session.execute(s);
            }
        }
    }
}
