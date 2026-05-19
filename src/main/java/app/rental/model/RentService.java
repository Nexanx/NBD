package app.rental.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.UUID;

public class RentService {
  private final EntityManager em;
  public RentService(EntityManager em) { this.em = em; }

  public void startRent(UUID clientId, UUID vehicleId) {
    em.getTransaction().begin();
    try {
      Client c = em.find(Client.class, clientId, LockModeType.PESSIMISTIC_WRITE);
      Vehicle v = em.find(Vehicle.class, vehicleId, LockModeType.PESSIMISTIC_WRITE);

      long active = em.createQuery(
                      "select count(r) from Rent r where r.client.id = :cid and r.endTime is null", Long.class)
              .setParameter("cid", clientId)
              .getSingleResult();

      if (active >= c.getClientType().getMaxVehicles()) {
        throw new IllegalStateException("Przekroczono limit aktywnych wypożyczeń");
      }

      Long activeForVehicle = em.createQuery(
                      "select count(r) from Rent r where r.vehicle.id = :vid and r.endTime is null", Long.class)
              .setParameter("vid", vehicleId)
              .getSingleResult();
      if (activeForVehicle > 0) {
        throw new IllegalStateException("Pojazd jest już wypożyczony");
      }

      em.persist(new Rent(c, v, LocalDateTime.now()));
      em.getTransaction().commit();
    } catch (RuntimeException ex) {
      if (em.getTransaction().isActive()) em.getTransaction().rollback();
      throw ex;
    }
  }

  public void endRent(UUID rentId, LocalDateTime end) {
    em.getTransaction().begin();
    try {
      Rent r = em.find(Rent.class, rentId, LockModeType.PESSIMISTIC_WRITE);
      if (r == null) return;
      r.endRent(end);
      em.getTransaction().commit();
    } catch (RuntimeException ex) {
      if (em.getTransaction().isActive()) em.getTransaction().rollback();
      throw ex;
    }
  }
}
