package cn.dg32z.nekodatabase.mongo;

import cn.dg32z.nekodatabase.NekoDatabase;
import cn.dg32z.nekodatabase.config.DatabaseBackend;
import cn.dg32z.nekodatabase.config.MongoConnectConfig;
import cn.dg32z.nekodatabase.service.MongoDatabaseService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * MongoDB 数据库实现。
 */
public final class MongoDatabaseServiceImpl extends MongoDatabaseService {
    private MongoClient mongoClient;
    private MongoDatabase database;

    public MongoDatabaseServiceImpl(NekoDatabase database) {
        super(database);
    }

    @Override
    public DatabaseBackend backend() {
        return DatabaseBackend.MONGODB;
    }

    @Override
    public void start() {
        MongoConnectConfig connect = config().mongo();
        String connectionString = buildConnectionString(connect);
        mongoClient = MongoClients.create(connectionString);
        database = mongoClient.getDatabase(connect.database());
    }

    @Override
    public void stop() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    @Override
    public MongoDatabase mongoDatabase() {
        return database;
    }

    @Override
    public MongoCollection<Document> collection(String name) {
        return database.getCollection(name);
    }

    @Override
    public void ensureIndex(String collectionName, Bson bson, IndexOptions options) {
        collection(collectionName).createIndex(bson, options);
    }

    private String buildConnectionString(MongoConnectConfig connect) {
        StringBuilder builder = new StringBuilder("mongodb://");
        if (!connect.username().isBlank()) {
            builder.append(connect.username())
                    .append(":")
                    .append(connect.password())
                    .append("@");
        }
        builder.append(connect.host())
                .append(":")
                .append(connect.port())
                .append("/")
                .append(connect.database());

        List<String> options = new ArrayList<>();
        if (!connect.authenticationDatabase().isBlank()) {
            options.add("authSource=" + connect.authenticationDatabase());
        }
        connect.options().forEach((key, value) -> options.add(key + "=" + value));
        if (!options.isEmpty()) {
            builder.append("?").append(String.join("&", options));
        }
        return builder.toString();
    }
}
