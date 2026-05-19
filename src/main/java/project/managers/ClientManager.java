package project.managers;

import project.model.Client;
import project.repositories.ClientRepository;

import java.util.UUID;

public class ClientManager {

    private final ClientRepository clientRepository;

    public ClientManager(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public void addClient(Client client) {
        clientRepository.addClient(client);
    }

    public void removeClient(UUID uuid) {
        clientRepository.removeClient(uuid);
    }

    public Client findClient(UUID uuid) {
        return clientRepository.findClient(uuid);
    }
}
