package project.cassandra.repositories;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.ConsistencyLevel;
import com.datastax.oss.driver.api.core.cql.*;
import project.cassandra.CassandraConnectionProvider;
import project.cassandra.mapper.ClientCassandraMapper;
import project.cassandra.mapper.ServiceCassandraMapper;
import project.model.Client;
import project.model.Service;
import project.repositories.ServiceRepository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class CassandraServiceRepository implements ServiceRepository, AutoCloseable {

    private final CqlSession session;
    private final ConsistencyLevel readCL;
    private final ConsistencyLevel writeCL;

    private final PreparedStatement insertActiveIfNotExistsStmt;
    private final PreparedStatement deleteActiveIfMatchStmt;

    private final PreparedStatement insertByIdStmt;
    private final PreparedStatement insertByClientStmt;
    private final PreparedStatement insertByTypeStmt;

    private final PreparedStatement selectByIdStmt;
    private final PreparedStatement selectAllStmt;

    private final PreparedStatement updateByIdEndDateStmt;
    private final PreparedStatement updateByClientEndDateStmt;
    private final PreparedStatement updateByTypeEndDateStmt;

    private final PreparedStatement deleteByIdStmt;
    private final PreparedStatement deleteByClientStmt;
    private final PreparedStatement deleteByTypeStmt;

    private final PreparedStatement selectClientByIdStmt;
    private final PreparedStatement selectServiceKeysByIdStmt;
    private final PreparedStatement selectByClientStmt;

    public CassandraServiceRepository(CassandraConnectionProvider provider) {
        this.session = provider.getSession();
        this.readCL = provider.getReadConsistency();
        this.writeCL = provider.getWriteConsistency();

        this.insertActiveIfNotExistsStmt = session.prepare(
                "INSERT INTO workshop_service.active_service_by_client (client_id, service_uuid, service_id, start_date, service_type) VALUES (?,?,?,?,?) IF NOT EXISTS");
        this.deleteActiveIfMatchStmt = session.prepare(
                "DELETE FROM workshop_service.active_service_by_client WHERE client_id=? IF service_uuid=?");

        this.insertByIdStmt = session.prepare(
                "INSERT INTO workshop_service.services_by_id (service_uuid, service_id, start_date, end_date, service_type, client_id, client_first_name, client_last_name, client_email, client_phone_number) VALUES (?,?,?,?,?,?,?,?,?,?)");
        this.insertByClientStmt = session.prepare(
                "INSERT INTO workshop_service.services_by_client (client_id, start_date, service_uuid, service_id, end_date, service_type) VALUES (?,?,?,?,?,?)");
        this.insertByTypeStmt = session.prepare(
                "INSERT INTO workshop_service.services_by_type (service_type, start_date, service_uuid, service_id, end_date, client_id) VALUES (?,?,?,?,?,?)");

        this.selectByIdStmt = session.prepare(
                "SELECT * FROM workshop_service.services_by_id WHERE service_uuid=?");
        this.selectAllStmt = session.prepare(
                "SELECT * FROM workshop_service.services_by_id");

        this.updateByIdEndDateStmt = session.prepare(
                "UPDATE workshop_service.services_by_id SET end_date=? WHERE service_uuid=?");
        this.updateByClientEndDateStmt = session.prepare(
                "UPDATE workshop_service.services_by_client SET end_date=? WHERE client_id=? AND start_date=? AND service_uuid=?");
        this.updateByTypeEndDateStmt = session.prepare(
                "UPDATE workshop_service.services_by_type SET end_date=? WHERE service_type=? AND start_date=? AND service_uuid=?");

        this.deleteByIdStmt = session.prepare(
                "DELETE FROM workshop_service.services_by_id WHERE service_uuid=?");
        this.deleteByClientStmt = session.prepare(
                "DELETE FROM workshop_service.services_by_client WHERE client_id=? AND start_date=? AND service_uuid=?");
        this.deleteByTypeStmt = session.prepare(
                "DELETE FROM workshop_service.services_by_type WHERE service_type=? AND start_date=? AND service_uuid=?");

        this.selectClientByIdStmt = session.prepare(
                "SELECT client_id, first_name, last_name, email, phone_number FROM workshop_service.clients_by_id WHERE client_id=?");
        this.selectServiceKeysByIdStmt = session.prepare(
                "SELECT service_uuid, client_id, service_type, start_date, service_id, client_first_name, client_last_name, client_email, client_phone_number, end_date FROM workshop_service.services_by_id WHERE service_uuid=?");
        this.selectByClientStmt = session.prepare(
                "SELECT client_id, start_date, service_uuid, service_id, end_date, service_type FROM workshop_service.services_by_client WHERE client_id=?");
    }

    @Override
    public void addService(Service service) {
        UUID serviceUuid = service.getUuid();
        UUID clientId = service.getClient().getUuid();

        Instant start = toInstant(service.getStartDate());
        Instant end = toInstant(service.getEndDate());
        String serviceType = service.getServiceType().getServiceTypeName();

        BoundStatement lwt = insertActiveIfNotExistsStmt.bind(
                clientId, serviceUuid, service.getServiceId(), start, serviceType
        ).setConsistencyLevel(writeCL);

        Row appliedRow = session.execute(lwt).one();
        boolean applied = appliedRow != null && appliedRow.getBoolean("[applied]");
        if (!applied) {
            throw new IllegalStateException("Client already has an active service");
        }

        try {
            BatchStatementBuilder batch = BatchStatement.builder(DefaultBatchType.UNLOGGED);

            batch.addStatement(insertByIdStmt.bind(
                    serviceUuid,
                    service.getServiceId(),
                    start,
                    end,
                    serviceType,
                    clientId,
                    service.getClient().getFirstName(),
                    service.getClient().getLastName(),
                    service.getClient().getEmail(),
                    service.getClient().getPhoneNumber()
            ));

            batch.addStatement(insertByClientStmt.bind(
                    clientId,
                    start,
                    serviceUuid,
                    service.getServiceId(),
                    end,
                    serviceType
            ));

            batch.addStatement(insertByTypeStmt.bind(
                    serviceType,
                    start,
                    serviceUuid,
                    service.getServiceId(),
                    end,
                    clientId
            ));

            session.execute(batch.build().setConsistencyLevel(writeCL));
        } catch (RuntimeException ex) {
            session.execute(
                    SimpleStatement.builder("DELETE FROM workshop_service.active_service_by_client WHERE client_id=?")
                            .addPositionalValue(clientId)
                            .setConsistencyLevel(writeCL)
                            .build()
            );
            throw ex;
        }
    }

    @Override
    public void endService(UUID uuid, LocalDateTime endDate) {
        BoundStatement bs = selectServiceKeysByIdStmt.bind(uuid).setConsistencyLevel(readCL);
        Row row = session.execute(bs).one();
        if (row == null) return;

        UUID clientId = row.getUuid("client_id");
        String serviceType = row.getString("service_type");
        Instant start = row.getInstant("start_date");

        Instant end = toInstant(endDate);

        BatchStatementBuilder batch = BatchStatement.builder(DefaultBatchType.UNLOGGED);

        batch.addStatement(updateByIdEndDateStmt.bind(end, uuid));
        batch.addStatement(updateByClientEndDateStmt.bind(end, clientId, start, uuid));
        batch.addStatement(updateByTypeEndDateStmt.bind(end, serviceType, start, uuid));

        session.execute(batch.build().setConsistencyLevel(writeCL));

        session.execute(deleteActiveIfMatchStmt.bind(clientId, uuid).setConsistencyLevel(writeCL));
    }

    @Override
    public Service findService(UUID uuid) {
        BoundStatement bs = selectByIdStmt.bind(uuid).setConsistencyLevel(readCL);
        Row row = session.execute(bs).one();
        if (row == null) return null;

        Client client = new Client(
                row.getString("client_first_name"),
                row.getString("client_last_name"),
                row.getString("client_email"),
                row.getInt("client_phone_number"),
                row.getUuid("client_id")
                );

        return ServiceCassandraMapper.fromRow(row, client);
    }

    @Override
    public Collection<Service> getAllServices() {
        BoundStatement bs = selectAllStmt.bind().setConsistencyLevel(readCL);
        ResultSet rs = session.execute(bs);

        ArrayList<Service> list = new ArrayList<>();
        for (Row row : rs) {
            Client client = new Client(
                    row.getString("client_first_name"),
                    row.getString("client_last_name"),
                    row.getString("client_email"),
                    row.getInt("client_phone_number"),
                    row.getUuid("client_id")
                    );
            list.add(ServiceCassandraMapper.fromRow(row, client));
        }
        return list;
    }


    public void removeService(UUID serviceUuid) {
        BoundStatement bs = selectServiceKeysByIdStmt.bind(serviceUuid).setConsistencyLevel(readCL);
        Row row = session.execute(bs).one();
        if (row == null) return;

        UUID clientId = row.getUuid("client_id");
        String serviceType = row.getString("service_type");
        Instant start = row.getInstant("start_date");

        BatchStatementBuilder batch = BatchStatement.builder(DefaultBatchType.UNLOGGED);
        batch.addStatement(deleteByIdStmt.bind(serviceUuid));
        batch.addStatement(deleteByClientStmt.bind(clientId, start, serviceUuid));
        batch.addStatement(deleteByTypeStmt.bind(serviceType, start, serviceUuid));
        session.execute(batch.build().setConsistencyLevel(writeCL));

        session.execute(deleteActiveIfMatchStmt.bind(clientId, serviceUuid).setConsistencyLevel(writeCL));
    }


    private static Instant toInstant(LocalDateTime ldt) {
        if (ldt == null) return null;
        return ldt.atZone(ZoneId.systemDefault()).toInstant();
    }

    @Override
    public void close() {
    }
}
