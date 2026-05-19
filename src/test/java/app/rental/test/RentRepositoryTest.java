package app.rental.test;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import app.rental.model.*;
import app.rental.repo.RentRepository;
import app.rental.repo.jpa.RentRepositoryJPA;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class RentRepositoryTest extends JpaTestBase {


    @Test
    void start_and_finish_rent() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Bronze bronze = new Bronze();
            em.persist(bronze);
            em.flush();
            assertNotNull(bronze.getId());

            Client client = new Client();
            client.setFirstName("Ala");
            client.setLastName("Nowak");
            client.setClientType(bronze);
            em.persist(client);

            Address addr = new Address("Łódź", "Politechniki", 5);
            addr.setClient(client);
            em.persist(addr);

            Bicycle bicycle = new Bicycle();
            bicycle.setPlateNumber("Plate123");
            em.persist(bicycle);

            Rent rent = new Rent(client, bicycle, LocalDateTime.now());
            em.persist(rent);

            RentRepository repo = new RentRepositoryJPA(em);
            assertNotNull(rent.getId());
            assertEquals(1, repo.countActiveByClient(client.getId()));

            repo.finishRent(rent.getId(), LocalDateTime.now().plusHours(2));
            assertEquals(0, repo.countActiveByClient(client.getId()));

            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            em.close();
        }
    }
}
