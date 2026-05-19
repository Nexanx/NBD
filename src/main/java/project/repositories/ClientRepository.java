package project.repositories;

import project.model.Client;

import java.util.Collection;
import java.util.UUID;

public interface ClientRepository {

    void addClient(Client client);

    void removeClient(UUID uuid);

    Client findClient(UUID uuid);

    Collection<Client> getAllClients();
}
