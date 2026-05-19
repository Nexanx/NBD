package project.redis;

import redis.clients.jedis.JedisPooled;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class RedisConnectionProvider implements AutoCloseable {

    private static final String CONFIG_FILE = "redis.properties";

    private final JedisPooled jedis;

    public RedisConnectionProvider() {
        Properties properties = loadProperties();
        String host = properties.getProperty("redis.host", "localhost");
        int port = Integer.parseInt(properties.getProperty("redis.port", "6379"));

        this.jedis = new JedisPooled(host, port);
    }

    private Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (is == null) {
                throw new IllegalStateException("Nie znaleziono pliku konfiguracyjnego " + CONFIG_FILE);
            }
            properties.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Błąd podczas wczytywania konfiguracji Redis z " + CONFIG_FILE, e);
        }
        return properties;
    }

    public JedisPooled getJedis() {
        return jedis;
    }

    @Override
    public void close() {
        jedis.close();
    }
}
