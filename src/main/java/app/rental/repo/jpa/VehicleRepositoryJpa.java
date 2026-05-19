package app.rental.repo.jpa;
import app.rental.model.Vehicle;
import app.rental.repo.VehicleRepository;
import jakarta.persistence.EntityManager;
import java.util.*;

public class VehicleRepositoryJpa implements VehicleRepository {
    private final EntityManager em;


    public VehicleRepositoryJpa(EntityManager em) { this.em = em; }


    @Override
    public Vehicle save(Vehicle v) {
        if (v.getId() == null) { em.persist(v); return v; }
        return em.merge(v);
    }


    @Override
    public Optional<Vehicle> findById(UUID id) {
        return Optional.ofNullable(em.find(Vehicle.class, id));
    }


    @Override
    public List<Vehicle> findAll() {
        return em.createQuery("select v from Vehicle v", Vehicle.class).getResultList();
    }


    @Override
    public void deleteById(UUID id) {
        Vehicle ref = em.getReference(Vehicle.class, id);
        em.remove(ref);
    }
}
