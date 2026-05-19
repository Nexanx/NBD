package project.cassandra;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.ConsistencyLevel;
import com.datastax.oss.driver.api.core.DefaultConsistencyLevel;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.util.*;

public class CassandraConnectionProvider implements AutoCloseable {

    private final CqlSession session;
    private final DefaultConsistencyLevel readConsistency;
    private final DefaultConsistencyLevel writeConsistency;

    public CassandraConnectionProvider() {
        Properties props = new Properties();
        try (InputStream is = CassandraConnectionProvider.class.getClassLoader().getResourceAsStream("cassandra.properties")) {
            if (is != null) props.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load cassandra.properties", e);
        }

        String contactPoints = System.getProperty(
                "cassandra.contactPoints",
                props.getProperty("cassandra.contactPoints", "127.0.0.1:9042")
        );
        String localDc = System.getProperty(
                "cassandra.localDatacenter",
                props.getProperty("cassandra.localDatacenter", "datacenter1")
        );
        String keyspace = System.getProperty(
                "cassandra.keyspace",
                props.getProperty("cassandra.keyspace", "")
        );

        this.readConsistency = parseConsistency(System.getProperty(
                "cassandra.consistency.read",
                props.getProperty("cassandra.consistency.read", "LOCAL_QUORUM")
        ));
        this.writeConsistency = parseConsistency(System.getProperty(
                "cassandra.consistency.write",
                props.getProperty("cassandra.consistency.write", "LOCAL_QUORUM")
        ));

        List<InetSocketAddress> cps = parseContactPoints(contactPoints);


        var builder = CqlSession.builder()
                .withLocalDatacenter(localDc);

        for (InetSocketAddress cp : cps) {
            builder.addContactPoint(cp);
        }

        if (keyspace != null && !keyspace.isBlank()) {
            builder.withKeyspace(CqlIdentifier.fromCql(keyspace));
        }

        this.session = builder.build();
    }

    private static List<InetSocketAddress> parseContactPoints(String raw) {
        List<InetSocketAddress> result = new ArrayList<>();
        for (String part : raw.split(",")) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            String[] hp = p.split(":");
            String host = hp[0].trim();
            int port = (hp.length > 1) ? Integer.parseInt(hp[1].trim()) : 9042;
            result.add(new InetSocketAddress(host, port));
        }
        return result;
    }

    private static DefaultConsistencyLevel parseConsistency(String raw) {
        if (raw == null || raw.isBlank()) return DefaultConsistencyLevel.LOCAL_QUORUM;
        try {
            return DefaultConsistencyLevel.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            return DefaultConsistencyLevel.LOCAL_QUORUM;
        }
    }

    public CqlSession getSession() {
        return session;
    }

    public ConsistencyLevel getReadConsistency() {
        return readConsistency;
    }

    public ConsistencyLevel getWriteConsistency() {
        return writeConsistency;
    }

    @Override
    public void close() {
        session.close();
    }
}
