package project.kafka.db;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;

import java.time.LocalDateTime;

public final class MongoRentalEventStore implements AutoCloseable {

    private static final String DEFAULT_URI =
            "mongodb://admin:adminpassword@localhost:27017,localhost:27018,localhost:27019/"
                    + "?replicaSet=replica_set_single&authSource=admin";

    private static final String DEFAULT_DB = "workshopdb";
    private static final String DEFAULT_COLLECTION = "rental_events";

    private final MongoClient mongoClient;
    private final MongoCollection<Document> collection;

    public MongoRentalEventStore() {
        String uri = System.getProperty("MONGO_URI");
        if (uri == null || uri.isBlank()) {
            uri = System.getenv("MONGO_URI");
        }
        if (uri == null || uri.isBlank()) {
            uri = DEFAULT_URI;
        }

        String dbName = System.getProperty("MONGO_DB");
        if (dbName == null || dbName.isBlank()) {
            dbName = System.getenv("MONGO_DB");
        }
        if (dbName == null || dbName.isBlank()) {
            dbName = DEFAULT_DB;
        }

        String colName = System.getProperty("MONGO_EVENTS_COLLECTION");
        if (colName == null || colName.isBlank()) {
            colName = System.getenv("MONGO_EVENTS_COLLECTION");
        }
        if (colName == null || colName.isBlank()) {
            colName = DEFAULT_COLLECTION;
        }

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .build();

        this.mongoClient = MongoClients.create(settings);
        MongoDatabase db = mongoClient.getDatabase(dbName);
        this.collection = db.getCollection(colName);
    }

    public boolean upsert(String eventId, Document doc) {
        UpdateOptions opts = new UpdateOptions().upsert(true);
        UpdateResult r = collection.updateOne(
                Filters.eq("_id", eventId),
                new Document("$setOnInsert", doc),
                opts
        );
        return r.getUpsertedId() != null;
    }

    public static Document toDocument(String payloadJson, project.kafka.dto.RentalEvent event, int partition, long offset) {
        Document d = new Document();
        String id = requireId(event.eventId);
        d.put("_id", id);
        d.put("eventId", id);
        d.put("workshopName", event.workshopName);
        d.put("serviceUuid", event.serviceUuid);
        d.put("clientUuid", event.clientUuid);
        d.put("serviceId", event.serviceId);
        d.put("serviceType", event.serviceType);
        d.put("startDate", event.startDate);
        d.put("endDate", event.endDate);
        d.put("fullPrice", event.fullPrice);
        d.put("createdAt", event.createdAt);
        d.put("kafkaPartition", partition);
        d.put("kafkaOffset", offset);
        d.put("receivedAt", LocalDateTime.now().toString());
        d.put("payloadJson", payloadJson);
        return d;
    }

    private static String requireId(String s) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException("eventId is required");
        }
        return s;
    }

    @Override
    public void close() {
        mongoClient.close();
    }
}
