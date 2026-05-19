package project.redis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisConnectionProviderTest {

    @Test
    void shouldPingRedis() {
        try (RedisConnectionProvider provider = new RedisConnectionProvider()) {
            String pong = provider.getJedis().ping();
            assertEquals("PONG", pong);
        }
    }
}
