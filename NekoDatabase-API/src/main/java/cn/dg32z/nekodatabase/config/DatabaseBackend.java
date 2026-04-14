package cn.dg32z.nekodatabase.config;

import java.util.Locale;

/**
 * 数据库后端类型定义。
 */
public enum DatabaseBackend {
    SQLITE("sqlite", true, false, false),
    H2("h2", true, false, true),
    MYSQL("mysql", true, true, true),
    MARIADB("mariadb", true, true, true),
    MONGODB("mongodb", false, false, true);

    private final String configKey;
    private final boolean relational;
    private final boolean mysqlFamily;
    private final boolean preferAsyncWrites;

    DatabaseBackend(String configKey, boolean relational, boolean mysqlFamily, boolean preferAsyncWrites) {
        this.configKey = configKey;
        this.relational = relational;
        this.mysqlFamily = mysqlFamily;
        this.preferAsyncWrites = preferAsyncWrites;
    }

    /**
     * 根据配置值解析数据库后端。
     *
     * @param configuredType 配置中的数据库类型
     * @return 匹配到的后端，未知值默认回退到 SQLITE
     */
    public static DatabaseBackend fromConfigValue(String configuredType) {
        if (configuredType == null || configuredType.isBlank()) {
            return SQLITE;
        }

        return switch (configuredType.toLowerCase(Locale.ROOT)) {
            case "mongodb" -> MONGODB;
            case "mysql" -> MYSQL;
            case "mariadb" -> MARIADB;
            case "h2" -> H2;
            case "sqlite" -> SQLITE;
            default -> SQLITE;
        };
    }

    public String configKey() {
        return configKey;
    }

    public boolean isRelational() {
        return relational;
    }

    public boolean isMongo() {
        return this == MONGODB;
    }

    public boolean isMysqlFamily() {
        return mysqlFamily;
    }

    public boolean preferAsyncWrites() {
        return preferAsyncWrites;
    }

    public String displayName() {
        return configKey.toLowerCase(Locale.ROOT);
    }
}
