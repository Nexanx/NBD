package project.mongo.repositories;

import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import project.model.Client;
import project.model.Service;
import project.mongo.AbstractMongoRepository;
import project.mongo.mapper.ClientMapper;
import project.mongo.mapper.ServiceMapper;
import project.mongo.model.ClientDocument;
import project.mongo.model.ServiceDocument;
import project.repositories.ClientRepository;
import project.repositories.ServiceRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

public class MongoServiceRepository extends AbstractMongoRepository implements ServiceRepository {

    private final MongoCollection<ServiceDocument> servicesCollection;
    private final MongoCollection<ClientDocument> clientsCollection;

    private final ClientRepository clientRepository;

    public MongoServiceRepository(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
        this.servicesCollection = getDatabase().getCollection("services", ServiceDocument.class);
        this.clientsCollection = getDatabase().getCollection("clients", ClientDocument.class);
        ensureIndexes();
    }

    private void ensureIndexes() {
        IndexOptions options = new IndexOptions()
                .unique(true)
                .partialFilterExpression(Filters.eq("endDate", null));
        servicesCollection.createIndex(Indexes.ascending("clientId"), options);
    }

    @Override
    public void addService(Service service) {
        ServiceDocument doc = ServiceMapper.toDocument(service);
        try {
            servicesCollection.insertOne(doc);
        } catch (MongoWriteException e) {
            throw new IllegalStateException("Client already has an active service", e);
        }
    }

    @Override
    public void endService(UUID uuid, LocalDateTime endDate) {
        servicesCollection.updateOne(
                Filters.eq("_id", uuid),
                Updates.set("endDate", endDate != null ? endDate.toString() : null)
        );
    }

    @Override
    public Service findService(UUID uuid) {
        ServiceDocument doc = servicesCollection
                .find(Filters.eq("_id", uuid))
                .first();
        if (doc == null) {
            return null;
        }
        UUID clientId = doc.getClientId();
        Client client = clientRepository.findClient(clientId);
        if (client == null) {
            ClientDocument clientDoc = clientsCollection
                    .find(Filters.eq("_id", clientId))
                    .first();
            client = ClientMapper.toDomain(clientDoc);
        }
        return ServiceMapper.toDomain(doc, client);
    }

    @Override
    public Collection<Service> getAllServices() {
        ArrayList<Service> result = new ArrayList<>();
        for (ServiceDocument doc : servicesCollection.find()) {
            UUID clientId = doc.getClientId();
            Client client = clientRepository.findClient(clientId);
            if (client == null) {
                ClientDocument clientDoc = clientsCollection
                        .find(Filters.eq("_id", clientId))
                        .first();
                client = ClientMapper.toDomain(clientDoc);
            }
            result.add(ServiceMapper.toDomain(doc, client));
        }
        return result;
    }


    public void clear() {
        servicesCollection.deleteMany(new Document());
    }
}
