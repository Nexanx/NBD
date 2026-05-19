package app.rental.repo;

import app.rental.model.Client;
import java.util.*;


public interface ClientRepository {
    Client save(Client client);
    Optional<Client> findById(UUID id);
    List<Client> findAll();
    void deleteById(UUID id);


    long countActiveRents(UUID clientId);
}
