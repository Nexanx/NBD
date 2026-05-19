package app.rental.repo.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import app.rental.model.Client;
import app.rental.repo.ClientRepository;
import java.util.*;


public class ClientRepositoryJpa implements ClientRepository {
    private final EntityManager em;


    public ClientRepositoryJpa(EntityManager em) { this.em = em; }


    @Override
    public Client save(Client client) {
        if (client.getId() == null) {
            em.persist(client);
            return client;
        }
        return em.merge(client);
    }


    @Override
    public Optional<Client> findById(UUID id) {
        return Optional.ofNullable(em.find(Client.class, id));
    }


    @Override
    public List<Client> findAll() {
        return em.createQuery("select c from Client c", Client.class).getResultList();
    }


    @Override
    public void deleteById(UUID id) {
        Client ref = em.getReference(Client.class, id);
        em.remove(ref);
    }


    @Override
    public long countActiveRents(UUID clientId) {
        return em.createQuery(
                "select count(r) from Rent r where r.client.id = :cid and r.endTime is null",
                Long.class
        ).setParameter("cid", clientId).getSingleResult();
    }


    public Optional<Client> findByIdForUpdate(UUID id) {
        return Optional.ofNullable(em.find(Client.class, id, LockModeType.PESSIMISTIC_WRITE));
    }
}
