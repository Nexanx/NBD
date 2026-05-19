package project.mongo.repositories;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import project.managers.ClientManager;
import project.model.Client;
import project.mongo.AbstractMongoRepository;
import project.mongo.mapper.ClientMapper;
import project.mongo.model.ClientDocument;
import project.repositories.ClientRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

public class MongoClientRepository extends AbstractMongoRepository implements ClientRepository {

    private final MongoCollection<ClientDocument> clientsCollection;

    public MongoClientRepository() {
        clientsCollection = getDatabase().getCollection("clients", ClientDocument.class);
    }

    @Override
    public void addClient(Client client) {
        ClientDocument doc = ClientMapper.toDocument(client);
        clientsCollection.insertOne(doc);
    }

    @Override
    public void removeClient(UUID uuid) {
        clientsCollection.deleteOne(Filters.eq("_id", uuid));
    }

    @Override
    public Client findClient(UUID uuid) {
        ClientDocument doc = clientsCollection
                .find(Filters.eq("_id", uuid))
                .first();
        return ClientMapper.toDomain(doc);
    }

    @Override
    public Collection<Client> getAllClients() {
        ArrayList<Client> result = new ArrayList<>();
        for (ClientDocument doc : clientsCollection.find()) {
            result.add(ClientMapper.toDomain(doc));
        }
        return result;
    }


    public void clear() {
        clientsCollection.deleteMany(new Document());
    }
}
