package cn.dg32z.nekodatabase.config;

/**
 * `NekoDatabase` 顶层配置对象。
 */
public final class DatabaseConfig {
    private DatabaseBackend backend = DatabaseBackend.SQLITE;
    private String serverName = "ServerName";
    private RelationalConnectConfig relational = new RelationalConnectConfig();
    private MongoConnectConfig mongo = new MongoConnectConfig();

    public DatabaseBackend backend() {
        return backend;
    }

    public DatabaseConfig backend(DatabaseBackend backend) {
        this.backend = backend;
        return this;
    }

    public String serverName() {
        return serverName;
    }

    public DatabaseConfig serverName(String serverName) {
        this.serverName = serverName;
        return this;
    }

    public RelationalConnectConfig relational() {
        return relational;
    }

    public DatabaseConfig relational(RelationalConnectConfig relational) {
        this.relational = relational;
        return this;
    }

    public MongoConnectConfig mongo() {
        return mongo;
    }

    public DatabaseConfig mongo(MongoConnectConfig mongo) {
        this.mongo = mongo;
        return this;
    }
}
