package app.rental.test;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.HashMap;
import java.util.Map;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class JpaTestBase {

    @Container
    protected static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("rentdb")
                    .withUsername("rentuser")
                    .withPassword("rentpass");

    protected EntityManagerFactory emf;

    @BeforeAll
    void init() {
        Map<String, String> props = new HashMap<>();
        props.put("jakarta.persistence.jdbc.url", POSTGRES.getJdbcUrl());
        props.put("jakarta.persistence.jdbc.user", POSTGRES.getUsername());
        props.put("jakarta.persistence.jdbc.password", POSTGRES.getPassword());
        props.put("jakarta.persistence.jdbc.driver", "org.postgresql.Driver");

        props.put("hibernate.hbm2ddl.auto", "create-drop"); // tworzy schemat na start, usuwa po teście
        props.put("hibernate.show_sql", "false");
        props.put("hibernate.format_sql", "true");

        emf = Persistence.createEntityManagerFactory("rentPU", props);
    }

    @AfterAll
    void close() {
        if (emf != null) emf.close();
    }
}
