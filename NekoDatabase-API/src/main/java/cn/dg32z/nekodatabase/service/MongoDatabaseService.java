package cn.dg32z.nekodatabase.service;

import cn.dg32z.nekodatabase.NekoDatabase;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import org.bson.Document;
import org.bson.conversions.Bson;

/**
 * Mongo 数据库服务抽象。
 */
public abstract class MongoDatabaseService extends DatabaseService {
    protected MongoDatabaseService(NekoDatabase database) {
        super(database);
    }

    public abstract MongoDatabase mongoDatabase();

    public abstract MongoCollection<Document> collection(String name);

    public abstract void ensureIndex(String collectionName, Bson bson, IndexOptions options);
}
