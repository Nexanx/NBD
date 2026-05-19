package app.rental.test;

import app.rental.model.*;
import app.rental.model.RentService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class RentServiceLimitTest extends JpaTestBase {

    @Test
    void cannotStartSecondActiveRentWhenClientLimitReached() {
        EntityManager em = emf.createEntityManager();
        try {
            // seed
            em.getTransaction().begin();
            ClientType defaultType = new DefaultType();
            em.persist(defaultType);

            Client c = new Client("Ala", "Nowak", "99000000000",
                    new Address("Łódź", "Narutowicza", 3), defaultType);
            em.persist(c);

            Car car = new Car("EL 1111", 100, 1400, SegmentType.A);
            Moped moped = new Moped("EL 2222", 40, 50);
            em.persist(car);
            em.persist(moped);
            em.getTransaction().commit();

            RentService svc = new RentService(em);

            svc.startRent(c.getId(), car.getId());

            assertThrows(IllegalStateException.class,
                    () -> svc.startRent(c.getId(), moped.getId()));

        } finally {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            em.close();
        }
    }
}
