package cn.dg32z.nekodatabase;

import cn.dg32z.nekodatabase.async.DatabaseTaskExecutor;
import cn.dg32z.nekodatabase.config.DatabaseConfig;
import cn.dg32z.nekodatabase.exception.NoDatabaseServiceException;
import cn.dg32z.nekodatabase.service.DatabaseService;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * `NekoDatabase` 主入口。
 */
public final class NekoDatabase {
    private final DatabaseConfig config;
    private final List<Class<? extends DatabaseService>> serviceTypes;
    private final Executor asyncExecutor;
    private DatabaseService service;

    private NekoDatabase(DatabaseConfig config, List<Class<? extends DatabaseService>> serviceTypes, Executor asyncExecutor) {
        this.config = config;
        this.serviceTypes = serviceTypes;
        this.asyncExecutor = asyncExecutor == null ? Runnable::run : asyncExecutor;
    }

    public static Builder builder(DatabaseConfig config) {
        return new Builder(config);
    }

    public void start() {
        DatabaseTaskExecutor.setExecutor(asyncExecutor);
        for (Class<? extends DatabaseService> serviceType : serviceTypes) {
            DatabaseService candidate = instantiate(serviceType);
            candidate.configure(config);
            if (!candidate.supports(config.backend())) {
                continue;
            }
            candidate.start();
            this.service = candidate;
            return;
        }

        throw new NoDatabaseServiceException(config.backend());
    }

    public void stop() {
        if (service != null) {
            service.stop();
        }
    }

    public DatabaseConfig config() {
        return config;
    }

    public DatabaseService service() {
        return service;
    }

    @SuppressWarnings("unchecked")
    public <T extends DatabaseService> T requireService(Class<T> serviceClass) {
        if (serviceClass.isInstance(service)) {
            return (T) service;
        }
        throw new IllegalStateException("Current database service is not " + serviceClass.getName());
    }

    private DatabaseService instantiate(Class<? extends DatabaseService> serviceType) {
        try {
            return serviceType.getConstructor(NekoDatabase.class).newInstance(this);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException exception) {
            throw new RuntimeException("Failed to create database service: " + serviceType.getName(), exception);
        }
    }

    public static final class Builder {
        private final DatabaseConfig config;
        private final List<Class<? extends DatabaseService>> serviceTypes = new ArrayList<>();
        private Executor asyncExecutor;

        private Builder(DatabaseConfig config) {
            this.config = Objects.requireNonNull(config, "config");
        }

        @SafeVarargs
        public final Builder services(Class<? extends DatabaseService>... services) {
            this.serviceTypes.addAll(List.of(services));
            return this;
        }

        public Builder asyncExecutor(Executor asyncExecutor) {
            this.asyncExecutor = asyncExecutor;
            return this;
        }

        public NekoDatabase build() {
            return new NekoDatabase(config, List.copyOf(serviceTypes), asyncExecutor);
        }
    }
}
