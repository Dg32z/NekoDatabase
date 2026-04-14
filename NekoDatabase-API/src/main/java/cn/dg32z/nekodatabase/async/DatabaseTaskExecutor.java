package cn.dg32z.nekodatabase.async;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 数据库异步任务执行器。
 */
public final class DatabaseTaskExecutor {
    private static final AtomicInteger PENDING_WRITES = new AtomicInteger();
    private static final Object QUIESCENCE_MONITOR = new Object();
    private static volatile Executor executor = Runnable::run;

    @FunctionalInterface
    public interface DatabaseTask {
        void run() throws Exception;
    }

    private DatabaseTaskExecutor() {
    }

    public static void setExecutor(Executor executor) {
        DatabaseTaskExecutor.executor = Objects.requireNonNull(executor, "executor");
    }

    public static void run(String errorMessage, DatabaseTask task) {
        try {
            task.run();
        } catch (RuntimeException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new RuntimeException(errorMessage, exception);
        }
    }

    public static void async(String errorMessage, DatabaseTask task) {
        PENDING_WRITES.incrementAndGet();
        executor.execute(() -> {
            try {
                run(errorMessage, task);
            } finally {
                if (PENDING_WRITES.decrementAndGet() <= 0) {
                    synchronized (QUIESCENCE_MONITOR) {
                        QUIESCENCE_MONITOR.notifyAll();
                    }
                }
            }
        });
    }

    public static int pendingWrites() {
        return PENDING_WRITES.get();
    }

    public static boolean awaitQuiescence(long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        synchronized (QUIESCENCE_MONITOR) {
            while (PENDING_WRITES.get() > 0) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0L) {
                    return false;
                }
                try {
                    QUIESCENCE_MONITOR.wait(remaining);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        return true;
    }
}
