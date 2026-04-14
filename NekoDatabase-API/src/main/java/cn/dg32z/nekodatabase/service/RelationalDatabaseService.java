package cn.dg32z.nekodatabase.service;

import cn.dg32z.nekodatabase.NekoDatabase;
import com.j256.ormlite.support.ConnectionSource;

/**
 * 关系型数据库服务抽象。
 */
public abstract class RelationalDatabaseService extends DatabaseService {
    protected RelationalDatabaseService(NekoDatabase database) {
        super(database);
    }

    public abstract ConnectionSource connectionSource();

    public abstract void createTableIfNotExists(Class<?> tableClass);
}
