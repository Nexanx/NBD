package project.cassandra.mapper;

import com.datastax.oss.driver.api.core.cql.Row;
import project.model.Client;

import java.util.UUID;

public class ClientCassandraMapper {

    public static Client fromRow(Row row) {
        if (row == null) return null;
        UUID id = row.getUuid("client_id");
        String firstName = row.getString("first_name");
        String lastName = row.getString("last_name");
        String email = row.getString("email");
        Integer phone = row.getInt("phone_number");
        return new Client(firstName, lastName, email, phone != null ? phone : 0, id);
    }
}
