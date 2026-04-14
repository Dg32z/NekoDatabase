package cn.dg32z.nekodatabase.ormlite;

import cn.dg32z.nekodatabase.NekoDatabase;
import cn.dg32z.nekodatabase.config.DatabaseBackend;
import cn.dg32z.nekodatabase.config.DatabaseConfig;
import cn.dg32z.nekodatabase.config.RelationalConnectConfig;
import cn.dg32z.nekodatabase.service.RelationalDatabaseService;
import com.j256.ormlite.jdbc.DataSourceConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ORMLite 关系型数据库实现。
 */
public final class OrmLiteDatabaseService extends RelationalDatabaseService {
    private static final Logger LOGGER = Logger.getLogger("NekoDatabase");

    private HikariDataSource hikariDataSource;
    private ConnectionSource connectionSource;

    public OrmLiteDatabaseService(NekoDatabase database) {
        super(database);
    }

    @Override
    public DatabaseBackend backend() {
        return DatabaseBackend.SQLITE;
    }

    @Override
    public boolean supports(DatabaseBackend backend) {
        return backend.isRelational();
    }

    @Override
    public void start() {
        try {
            DatabaseBackend backend = config().backend();
            RelationalConnectConfig connect = config().relational();

            String jdbcUrl;
            HikariConfig config = new HikariConfig();

            switch (backend) {
                case MYSQL, MARIADB -> {
                    Class<?> driverClass = loadDriverClass(
                            backend == DatabaseBackend.MARIADB ? "org.mariadb.jdbc.Driver" : "com.mysql.cj.jdbc.Driver",
                            "com.mysql.jdbc.Driver"
                    );
                    config.setDriverClassName(driverClass.getName());
                    jdbcUrl = buildJdbcUrl(backend, connect);
                    config.setJdbcUrl(jdbcUrl);
                    config.setUsername(connect.username());
                    config.setPassword(connect.password());
                }
                case SQLITE -> {
                    Class.forName("org.sqlite.JDBC");
                    File file = connect.file() != null ? connect.file() : new File("data.sqlite");
                    jdbcUrl = "jdbc:sqlite:" + file.getAbsolutePath();
                    config.setJdbcUrl(jdbcUrl);
                    config.setConnectionTestQuery("SELECT 1");
                    config.setTransactionIsolation("TRANSACTION_SERIALIZABLE");
                }
                case H2 -> {
                    Class.forName("org.h2.Driver");
                    File file = connect.file() != null ? connect.file() : new File("h2");
                    jdbcUrl = "jdbc:h2:file:" + file.getAbsolutePath();
                    config.setJdbcUrl(jdbcUrl);
                }
                default -> throw new IllegalStateException("Unsupported relational backend: " + backend);
            }

            config.setPoolName("NekoDatabase-" + backend.displayName() + "-Pool");
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setValidationTimeout(5000);
            if (backend != DatabaseBackend.SQLITE) {
                config.setTransactionIsolation("TRANSACTION_REPEATABLE_READ");
            }
            config.setMaxLifetime(240000);
            config.setKeepaliveTime(120000);
            config.setIdleTimeout(180000);
            config.addDataSourceProperty("useUnicode", "true");
            config.addDataSourceProperty("characterEncoding", "utf8");
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            connect.parameters().forEach(config::addDataSourceProperty);

            hikariDataSource = new HikariDataSource(config);
            connectionSource = new DataSourceConnectionSource(hikariDataSource, config.getJdbcUrl());
        } catch (Exception exception) {
            throw new RuntimeException("Failed to connect relational database", exception);
        }
    }

    @Override
    public void stop() {
        if (connectionSource != null) {
            try {
                connectionSource.close();
            } catch (Exception exception) {
                LOGGER.log(Level.WARNING, "Failed to close connection source", exception);
            }
        }
        if (hikariDataSource != null && !hikariDataSource.isClosed()) {
            hikariDataSource.close();
        }
    }

    @Override
    public ConnectionSource connectionSource() {
        return connectionSource;
    }

    @Override
    public void createTableIfNotExists(Class<?> tableClass) {
        try {
            TableUtils.createTableIfNotExists(connectionSource, tableClass);
        } catch (SQLException exception) {
            if (isDuplicateIndexError(exception)) {
                LOGGER.log(Level.WARNING, "Skip duplicate relational index creation for " + tableClass.getSimpleName());
                return;
            }
            throw new RuntimeException("Failed to create table " + tableClass.getName(), exception);
        }
    }

    private String buildJdbcUrl(DatabaseBackend backend, RelationalConnectConfig connect) {
        String protocol = backend == DatabaseBackend.MARIADB ? "mariadb" : "mysql";
        StringBuilder jdbcUrl = new StringBuilder("jdbc:")
                .append(protocol)
                .append("://")
                .append(connect.host())
                .append(":")
                .append(connect.port())
                .append("/")
                .append(connect.database());

        List<String> params = new ArrayList<>();
        if (!connect.ssl()) {
            params.add("useSSL=false");
        }
        params.add("serverTimezone=" + TimeZone.getDefault().getID());
        params.add("useUnicode=true");
        params.add("characterEncoding=utf8");
        params.add("autoReconnect=true");
        if (backend == DatabaseBackend.MYSQL) {
            params.add("allowPublicKeyRetrieval=true");
            params.add("cacheServerConfiguration=true");
        }
        connect.parameters().forEach((key, value) -> params.add(key + "=" + value));
        if (!params.isEmpty()) {
            jdbcUrl.append("?").append(String.join("&", params));
        }
        return jdbcUrl.toString();
    }

    private boolean isDuplicateIndexError(SQLException exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof SQLException sqlException) {
                if (sqlException.getErrorCode() == 1061) {
                    return true;
                }
                String sqlState = sqlException.getSQLState();
                if ("42000".equals(sqlState)) {
                    String message = sqlException.getMessage();
                    if (message != null && message.toLowerCase(Locale.ROOT).contains("duplicate key name")) {
                        return true;
                    }
                }
            }

            String message = current.getMessage();
            if (message != null) {
                String lower = message.toLowerCase(Locale.ROOT);
                if (lower.contains("duplicate key name") || lower.contains("already exists") || lower.contains("errno: 1061")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }

    private Class<?> loadDriverClass(String... classNames) throws ClassNotFoundException {
        ClassNotFoundException last = null;
        for (String className : classNames) {
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException exception) {
                last = exception;
            }
        }
        throw last == null ? new ClassNotFoundException("No driver class candidates") : last;
    }
}
