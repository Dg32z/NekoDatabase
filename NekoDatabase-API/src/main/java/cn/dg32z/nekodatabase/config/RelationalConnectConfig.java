package cn.dg32z.nekodatabase.config;

import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 关系型数据库连接配置。
 */
public final class RelationalConnectConfig {
    private String host = "localhost";
    private int port = 3306;
    private String database = "";
    private String username = "";
    private String password = "";
    private boolean ssl;
    private File file;
    private final Map<String, String> parameters = new LinkedHashMap<>();

    public String host() {
        return host;
    }

    public RelationalConnectConfig host(String host) {
        this.host = host;
        return this;
    }

    public int port() {
        return port;
    }

    public RelationalConnectConfig port(int port) {
        this.port = port;
        return this;
    }

    public String database() {
        return database;
    }

    public RelationalConnectConfig database(String database) {
        this.database = database;
        return this;
    }

    public String username() {
        return username;
    }

    public RelationalConnectConfig username(String username) {
        this.username = username;
        return this;
    }

    public String password() {
        return password;
    }

    public RelationalConnectConfig password(String password) {
        this.password = password;
        return this;
    }

    public boolean ssl() {
        return ssl;
    }

    public RelationalConnectConfig ssl(boolean ssl) {
        this.ssl = ssl;
        return this;
    }

    public @Nullable File file() {
        return file;
    }

    public RelationalConnectConfig file(File file) {
        this.file = file;
        return this;
    }

    public Map<String, String> parameters() {
        return Collections.unmodifiableMap(parameters);
    }

    public RelationalConnectConfig parameter(String key, String value) {
        this.parameters.put(key, value);
        return this;
    }
}
