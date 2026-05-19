package project.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.UuidRepresentation;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.Conventions;
import org.bson.codecs.pojo.PojoCodecProvider;

import java.util.List;

public abstract class AbstractMongoRepository implements AutoCloseable {

    private static final String DEFAULT_URI =
            "mongodb://admin:adminpassword@localhost:27017,localhost:27018,localhost:27019/"
                    + "?replicaSet=replica_set_single&authSource=admin";

    private static final String DEFAULT_DB = "workshopdb";

    private final MongoClient mongoClient;
    private final MongoDatabase database;

    protected AbstractMongoRepository() {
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

        ConnectionString connectionString = new ConnectionString(uri);

        PojoCodecProvider pojoCodecProvider = PojoCodecProvider.builder()
                .automatic(true)
                .conventions(List.of(Conventions.ANNOTATION_CONVENTION))
                .build();

        CodecRegistry pojoCodecRegistry = CodecRegistries.fromProviders(pojoCodecProvider);

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .codecRegistry(
                        CodecRegistries.fromRegistries(
                                MongoClientSettings.getDefaultCodecRegistry(),
                                pojoCodecRegistry
                        )
                )
                .build();

        this.mongoClient = MongoClients.create(settings);
        this.database = mongoClient.getDatabase(dbName);
    }

    protected MongoDatabase getDatabase() {
        return database;
    }

    @Override
    public void close() {
        mongoClient.close();
    }
}
