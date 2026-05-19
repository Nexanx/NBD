package project.mongo.mapper;

import project.model.Client;
import project.mongo.model.ClientDocument;

import java.util.UUID;

public final class ClientMapper {

    private ClientMapper() {
    }

    public static ClientDocument toDocument(Client client) {
        if (client == null) {
            return null;
        }
        return new ClientDocument(
                client.getUuid(),
                client.getFirstName(),
                client.getLastName(),
                client.getEmail(),
                client.getPhoneNumber()
        );
    }

    public static Client toDomain(ClientDocument doc) {
        if (doc == null) {
            return null;
        }
        UUID id = doc.getId();
        return new Client(
                doc.getFirstName(),
                doc.getLastName(),
                doc.getEmail(),
                doc.getPhone(),
                id
        );
    }
}
