package cn.dg32z.nekodatabase.ormlite;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;

import java.sql.SQLException;

/**
 * ORMLite DAO 基类。
 */
public abstract class AbstractOrmLiteDaoManager<T, ID> {
    private final Dao<T, ID> dao;
    private final ConnectionSource connectionSource;

    protected AbstractOrmLiteDaoManager(ConnectionSource connectionSource, Class<T> entityType) {
        try {
            this.connectionSource = connectionSource;
            this.dao = DaoManager.createDao(connectionSource, entityType);
        } catch (SQLException exception) {
            throw new RuntimeException(exception);
        }
    }

    public Dao<T, ID> dao() {
        return dao;
    }

    public ConnectionSource connectionSource() {
        return connectionSource;
    }
}
