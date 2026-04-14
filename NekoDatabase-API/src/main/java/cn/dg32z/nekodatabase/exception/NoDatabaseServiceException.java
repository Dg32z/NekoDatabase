package cn.dg32z.nekodatabase.exception;

import cn.dg32z.nekodatabase.config.DatabaseBackend;

/**
 * 未找到对应数据库实现时抛出的异常。
 */
public final class NoDatabaseServiceException extends RuntimeException {
    public NoDatabaseServiceException(DatabaseBackend backend) {
        super("No database service registered for backend: " + backend.displayName());
    }
}
