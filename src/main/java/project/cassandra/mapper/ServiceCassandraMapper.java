package project.cassandra.mapper;

import com.datastax.oss.driver.api.core.cql.Row;
import project.model.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

public class ServiceCassandraMapper {

    public static Service fromRow(Row row, Client client) {
        if (row == null) return null;
        UUID serviceUuid = row.getUuid("service_uuid");
        Integer serviceId = row.getInt("service_id");
        Instant start = row.getInstant("start_date");
        Instant end = row.getInstant("end_date");
        String typeName = row.getString("service_type");

        LocalDateTime startLdt = start != null ? LocalDateTime.ofInstant(start, ZoneId.systemDefault()) : null;
        LocalDateTime endLdt = end != null ? LocalDateTime.ofInstant(end, ZoneId.systemDefault()) : null;

        ServiceType type = typeFromName(typeName);

        return new Service(serviceId != null ? serviceId : 0, startLdt, endLdt, type, client, serviceUuid);
    }

    public static ServiceType typeFromName(String typeName) {
        if (typeName == null) return new Detailing();
        return switch (typeName) {
            case "Mechanical" -> new Mechanical();
            case "Electronical" -> new Electronical();
            default -> new Detailing();
        };
    }
}
