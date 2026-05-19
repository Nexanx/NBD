package app.rental.repo.jpa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import app.rental.model.Rent;
import app.rental.repo.RentRepository;

import java.time.LocalDateTime;
import java.util.*;

public class RentRepositoryJPA implements RentRepository {
    private final EntityManager em;
    public RentRepositoryJPA(EntityManager em) {
        this.em = em;
    }


    @Override
    public Rent save(Rent rent) {
        if (rent.getId() == null) { em.persist(rent); return rent; }
        return em.merge(rent);
    }


    @Override
    public Optional<Rent> findById(UUID id) {
        return Optional.ofNullable(em.find(Rent.class, id));
    }


    @Override
    public List<Rent> findAll() {
        return em.createQuery("select r from Rent r", Rent.class).getResultList();
    }


    @Override
    public List<Rent> findActiveByVehicle(UUID vehicleId) {
        return em.createQuery(
                "select r from Rent r where r.vehicle.id = :vid and r.endTime is null",
                Rent.class
        ).setParameter("vid", vehicleId).getResultList();
    }


    @Override
    public long countActiveByClient(UUID clientId) {
        return em.createQuery(
                "select count(r) from Rent r where r.client.id = :cid and r.endTime is null",
                Long.class
        ).setParameter("cid", clientId).getSingleResult();
    }


    @Override
    public void finishRent(UUID rentId, LocalDateTime finishedAt) {
        Rent r = em.find(Rent.class, rentId, LockModeType.PESSIMISTIC_WRITE);
        if (r == null) return;
        r.endRent(finishedAt);
        em.merge(r);
    }
}
