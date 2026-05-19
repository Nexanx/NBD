package app.rental;

import app.rental.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDateTime;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("rentPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            ClientType defaultType = new DefaultType();
            em.persist(defaultType);

            Client ala = new Client("Ala", "Nowak", "11111111111",
                    new Address("Łódź", "Kilińskiego", 1), defaultType);
            Client ola = new Client("Ola", "Kowalska", "22222222222",
                    new Address("Łódź", "Piotrkowska", 2), defaultType);
            em.persist(ala);
            em.persist(ola);

            Moped moped = new Moped("EL MOPED", 45, 90);
            em.persist(moped);

            em.getTransaction().commit();

            var service = new app.rental.model.RentService(em);

            service.startRent(ala.getId(), moped.getId());

            try {
                service.startRent(ola.getId(), moped.getId());
            } catch (IllegalStateException ex) {
                System.out.println(ex.getMessage());
            }

            UUID alaActiveRentId = em.createQuery(
                            "select r.id from Rent r where r.client.id=:cid and r.endTime is null",
                            UUID.class
                    ).setParameter("cid", ala.getId())
                    .setMaxResults(1)
                    .getSingleResult();

            service.endRent(alaActiveRentId, LocalDateTime.now());

            service.startRent(ola.getId(), moped.getId());

            long olaActive = em.createQuery(
                    "select count(r) from Rent r where r.client.id=:cid and r.endTime is null",
                    Long.class
            ).setParameter("cid", ola.getId()).getSingleResult();

        } catch (RuntimeException ex) {
            System.err.println(ex.getMessage());
            throw ex;
        } finally {
            em.close();
            emf.close();
        }
    }
}
