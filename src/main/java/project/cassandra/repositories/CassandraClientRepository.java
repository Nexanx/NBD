package project.cassandra.repositories;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.ConsistencyLevel;
import com.datastax.oss.driver.api.core.cql.*;
import project.cassandra.CassandraConnectionProvider;
import project.cassandra.mapper.ClientCassandraMapper;
import project.model.Client;
import project.repositories.ClientRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

public class CassandraClientRepository implements ClientRepository, AutoCloseable {

    private final CqlSession session;
    private final ConsistencyLevel readCL;
    private final ConsistencyLevel writeCL;

    private final PreparedStatement insertStmt;
    private final PreparedStatement deleteStmt;
    private final PreparedStatement selectByIdStmt;
    private final PreparedStatement selectAllStmt;

    public CassandraClientRepository(CassandraConnectionProvider provider) {
        this.session = provider.getSession();
        this.readCL = provider.getReadConsistency();
        this.writeCL = provider.getWriteConsistency();

        this.insertStmt = session.prepare(
                "INSERT INTO workshop_service.clients_by_id (client_id, first_name, last_name, email, phone_number) VALUES (?,?,?,?,?)");
        this.deleteStmt = session.prepare(
                "DELETE FROM workshop_service.clients_by_id WHERE client_id=?");
        this.selectByIdStmt = session.prepare(
                "SELECT client_id, first_name, last_name, email, phone_number FROM workshop_service.clients_by_id WHERE client_id=?");
        this.selectAllStmt = session.prepare(
                "SELECT client_id, first_name, last_name, email, phone_number FROM workshop_service.clients_by_id");
    }

    @Override
    public void addClient(Client client) {
        BoundStatement bs = insertStmt.bind(
                client.getUuid(),
                client.getFirstName(),
                client.getLastName(),
                client.getEmail(),
                client.getPhoneNumber()
        ).setConsistencyLevel(writeCL);
        session.execute(bs);
    }

    @Override
    public void removeClient(UUID uuid) {
        BoundStatement bs = deleteStmt.bind(uuid).setConsistencyLevel(writeCL);
        session.execute(bs);
    }

    @Override
    public Client findClient(UUID uuid) {
        BoundStatement bs = selectByIdStmt.bind(uuid).setConsistencyLevel(readCL);
        Row row = session.execute(bs).one();
        return ClientCassandraMapper.fromRow(row);
    }

    @Override
    public Collection<Client> getAllClients() {
        BoundStatement bs = selectAllStmt.bind().setConsistencyLevel(readCL);
        ResultSet rs = session.execute(bs);
        ArrayList<Client> list = new ArrayList<>();
        for (Row row : rs) {
            list.add(ClientCassandraMapper.fromRow(row));
        }
        return list;
    }

    @Override
    public void close() {
    }
}
