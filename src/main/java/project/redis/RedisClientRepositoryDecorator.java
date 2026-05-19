package project.redis;

import project.model.Client;
import project.repositories.ClientRepository;
import redis.clients.jedis.JedisPooled;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class RedisClientRepositoryDecorator implements ClientRepository {

    private static final String CLIENT_KEY_PREFIX = "client:";
    private static final String ALL_CLIENTS_KEY = "client:all";

    private static final int CLIENT_TTL_SECONDS = 10 * 60;      // 10 minut
    private static final int ALL_CLIENTS_TTL_SECONDS = 60;      // 1 minuta

    private final ClientRepository delegate;
    private final JedisPooled jedis;

    public RedisClientRepositoryDecorator(ClientRepository delegate, JedisPooled jedis) {
        this.delegate = delegate;
        this.jedis = jedis;
    }

    private String keyForClient(UUID uuid) {
        return CLIENT_KEY_PREFIX + uuid;
    }

    private String keyForAllClients() {
        return ALL_CLIENTS_KEY;
    }

    @Override
    public void addClient(Client client) {
        delegate.addClient(client);
        try {
            cacheClient(client);
            invalidateAllClients();
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    public void removeClient(UUID uuid) {
        delegate.removeClient(uuid);
        try {
            invalidateClient(uuid);
            invalidateAllClients();
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    public Client findClient(UUID uuid) {
        String key = keyForClient(uuid);
        try {
            String cached = jedis.get(key);
            if (cached != null) {
                return deserializeClient(cached);
            }
        } catch (RuntimeException e) {
            return loadClientFromDatabase(uuid);
        }

        Client fromDb = loadClientFromDatabase(uuid);
        if (fromDb != null) {
            try {
                cacheClient(fromDb);
            } catch (RuntimeException ignored) {
            }
        }
        return fromDb;
    }


    private Client loadClientFromDatabase(UUID uuid) {
        return delegate.findClient(uuid);
    }

    @Override
    public Collection<Client> getAllClients() {
        String key = keyForAllClients();
        try {
            String cached = jedis.get(key);
            if (cached != null) {
                return deserializeClientList(cached);
            }
        } catch (RuntimeException e) {
            return delegate.getAllClients();
        }

        Collection<Client> fromDb = delegate.getAllClients();
        try {
            jedis.setex(key, ALL_CLIENTS_TTL_SECONDS, serializeClientList(fromDb));
        } catch (RuntimeException ignored) {
        }
        return fromDb;
    }

    private void cacheClient(Client client) {
        String serialized = serializeClient(client);
        jedis.setex(keyForClient(client.getUuid()), CLIENT_TTL_SECONDS, serialized);
    }

    public void invalidateClient(UUID uuid) {
        try {
            jedis.del(keyForClient(uuid));
        } catch (RuntimeException ignored) {
        }
    }

    public void invalidateAllClients() {
        try {
            jedis.del(keyForAllClients());
        } catch (RuntimeException ignored) {
        }
    }

    private String serializeClient(Client client) {
        return client.getFirstName() + "|" +
               client.getLastName() + "|" +
               client.getEmail() + "|" +
               client.getPhoneNumber() + "|" +
               client.getUuid();
    }

    private Client deserializeClient(String data) {
        String[] parts = data.split("\\|", -1);
        if (parts.length != 5) {
            throw new IllegalStateException("Nieprawidłowy format danych klienta w cache: " + data);
        }
        String firstName = parts[0];
        String lastName = parts[1];
        String email = parts[2];
        int phone = Integer.parseInt(parts[3]);
        UUID id = UUID.fromString(parts[4]);
        return new Client(firstName, lastName, email, phone, id);
    }

    private String serializeClientList(Collection<Client> clients) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Client c : clients) {
            if (!first) {
                sb.append("\n");
            }
            sb.append(serializeClient(c));
            first = false;
        }
        return sb.toString();
    }

    private Collection<Client> deserializeClientList(String data) {
        List<Client> result = new ArrayList<>();
        if (data.isEmpty()) {
            return result;
        }
        String[] lines = data.split("\n");
        for (String line : lines) {
            if (!line.isBlank()) {
                result.add(deserializeClient(line));
            }
        }
        return result;
    }
}
