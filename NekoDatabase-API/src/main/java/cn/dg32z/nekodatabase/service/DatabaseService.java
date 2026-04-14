package cn.dg32z.nekodatabase.service;

import cn.dg32z.nekodatabase.NekoDatabase;
import cn.dg32z.nekodatabase.config.DatabaseBackend;
import cn.dg32z.nekodatabase.config.DatabaseConfig;

/**
 * 数据库实现的统一抽象。
 */
public abstract class DatabaseService {
    private final NekoDatabase database;
    private DatabaseConfig config;

    protected DatabaseService(NekoDatabase database) {
        this.database = database;
    }

    public abstract DatabaseBackend backend();

    /**
     * 判断当前实现是否支持指定后端。
     *
     * @param backend 目标后端
     * @return 是否支持
     */
    public boolean supports(DatabaseBackend backend) {
        return backend() == backend;
    }

    public final void configure(DatabaseConfig config) {
        this.config = config;
        onConfigure(config);
    }

    protected void onConfigure(DatabaseConfig config) {
    }

    public abstract void start();

    public abstract void stop();

    public NekoDatabase database() {
        return database;
    }

    public DatabaseConfig config() {
        return config;
    }
}
