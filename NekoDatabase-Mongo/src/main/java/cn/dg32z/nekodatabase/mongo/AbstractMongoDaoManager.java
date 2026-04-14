package cn.dg32z.nekodatabase.mongo;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

/**
 * Mongo DAO 基类。
 */
public abstract class AbstractMongoDaoManager {
    private final MongoCollection<Document> collection;

    protected AbstractMongoDaoManager(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    public MongoCollection<Document> collection() {
        return collection;
    }
}
