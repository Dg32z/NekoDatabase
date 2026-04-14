package cn.dg32z.nekodatabase.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MongoDB 连接配置。
 */
public final class MongoConnectConfig {
    private String host = "localhost";
    private int port = 27017;
    private String database = "";
    private String username = "";
    private String password = "";
    private String authenticationDatabase = "admin";
    private final Map<String, String> options = new LinkedHashMap<>();

    public String host() {
        return host;
    }

    public MongoConnectConfig host(String host) {
        this.host = host;
        return this;
    }

    public int port() {
        return port;
    }

    public MongoConnectConfig port(int port) {
        this.port = port;
        return this;
    }

    public String database() {
        return database;
    }

    public MongoConnectConfig database(String database) {
        this.database = database;
        return this;
    }

    public String username() {
        return username;
    }

    public MongoConnectConfig username(String username) {
        this.username = username;
        return this;
    }

    public String password() {
        return password;
    }

    public MongoConnectConfig password(String password) {
        this.password = password;
        return this;
    }

    public String authenticationDatabase() {
        return authenticationDatabase;
    }

    public MongoConnectConfig authenticationDatabase(String authenticationDatabase) {
        this.authenticationDatabase = authenticationDatabase;
        return this;
    }

    public Map<String, String> options() {
        return Collections.unmodifiableMap(options);
    }

    public MongoConnectConfig option(String key, String value) {
        this.options.put(key, value);
        return this;
    }
}
