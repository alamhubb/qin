package com.qin.orm;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceConfiguration;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;

/** Standalone connection for queries over an existing database. */
public final class QinOrmDatabase implements AutoCloseable {
    private static final String POSTGRESQL = "jdbc:postgresql://";
    private static final String H2_MEMORY = "jdbc:h2:mem:";

    private final String jdbcUrl;
    private final String username;
    private final String password;
    private final Map<Class<?>, EntityManagerFactory> factories = new LinkedHashMap<>();
    private final ReentrantReadWriteLock lifecycle = new ReentrantReadWriteLock();
    private boolean closed;

    public QinOrmDatabase(String url, String username, String password, String databaseName) {
        jdbcUrl = resolveJdbcUrl(url, databaseName);
        this.username = Objects.requireNonNull(username, "username");
        this.password = Objects.requireNonNull(password, "password");
    }

    public int select(int value) {
        return execute(void.class, session -> session.nativeQuery(
                "select cast(:qin_value as integer)", Integer.class).bind("qin_value", value).one());
    }

    public <E, V> QinOrmScalarQuery<E, V> select(QinOrmExpression<E, V> expression) {
        return new QinOrmScalarQuery<>(this, expression);
    }

    public QinOrmNativeQuery<Object> nativeQuery(String sql) {
        return new QinOrmNativeQuery<>(this, sql, Object.class);
    }

    public <R> QinOrmNativeQuery<R> nativeQuery(String sql, Class<R> resultType) {
        return new QinOrmNativeQuery<>(this, sql, resultType);
    }

    <R> R execute(Class<?> entityType, Function<QinOrmSession, R> query) {
        lifecycle.readLock().lock();
        try {
            try (var manager = factory(entityType).createEntityManager()) {
                return query.apply(QinOrm.session(manager));
            }
        } finally {
            lifecycle.readLock().unlock();
        }
    }

    private synchronized EntityManagerFactory factory(Class<?> entityType) {
        if (closed) {
            throw new IllegalStateException("Qin ORM database is closed");
        }
        return factories.computeIfAbsent(entityType, this::connect);
    }

    private EntityManagerFactory connect(Class<?> entityType) {
        var configuration = new PersistenceConfiguration("qin-orm-standalone")
                .property(PersistenceConfiguration.JDBC_URL, jdbcUrl)
                .property(PersistenceConfiguration.JDBC_USER, username)
                .property(PersistenceConfiguration.JDBC_PASSWORD, password)
                .property(PersistenceConfiguration.SCHEMAGEN_DATABASE_ACTION, "none");
        if (entityType != void.class) {
            configuration.managedClass(entityType);
        }
        return configuration.createEntityManagerFactory();
    }

    @Override
    public void close() {
        lifecycle.writeLock().lock();
        try {
            closed = true;
            RuntimeException failure = null;
            for (EntityManagerFactory factory : factories.values()) {
                try {
                    factory.close();
                } catch (RuntimeException error) {
                    if (failure == null) {
                        failure = error;
                    } else {
                        failure.addSuppressed(error);
                    }
                }
            }
            factories.clear();
            if (failure != null) {
                throw failure;
            }
        } finally {
            lifecycle.writeLock().unlock();
        }
    }

    static String resolveJdbcUrl(String url, String databaseName) {
        String source = Objects.requireNonNull(url, "url").trim();
        String name = Objects.requireNonNull(databaseName, "databaseName");
        if (source.startsWith("postgresql://")) {
            source = "jdbc:" + source;
        }
        if (!source.startsWith("jdbc:") || source.length() == "jdbc:".length()) {
            throw new IllegalArgumentException("Expected a JDBC URL or a postgresql:// URL");
        }
        if (name.isBlank()) {
            return source;
        }
        if (source.startsWith(POSTGRESQL)) {
            int options = source.indexOf('?');
            String address = options < 0 ? source : source.substring(0, options);
            String query = options < 0 ? "" : source.substring(options);
            int slash = address.indexOf('/', POSTGRESQL.length());
            if (slash == POSTGRESQL.length() || address.equals(POSTGRESQL)) {
                throw new IllegalArgumentException("PostgreSQL URL must include a server");
            }
            String path = "/" + URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20");
            if (slash == -1) {
                return address + path + query;
            }
            requireDatabaseName(address.substring(slash + 1), path.substring(1));
            return address.substring(0, slash) + path + query;
        }
        if (source.startsWith(H2_MEMORY)) {
            if (name.indexOf(';') >= 0) {
                throw new IllegalArgumentException("H2 database name cannot contain URL options");
            }
            int options = source.indexOf(';', H2_MEMORY.length());
            String existing = source.substring(H2_MEMORY.length(), options < 0 ? source.length() : options);
            requireDatabaseName(existing, name);
            return H2_MEMORY + name + (options < 0 ? "" : source.substring(options));
        }
        throw new IllegalArgumentException("For this database, put its name in the JDBC URL and pass an empty databaseName");
    }

    private static void requireDatabaseName(String existing, String requested) {
        if (!existing.isEmpty() && !existing.equals(requested)) {
            throw new IllegalArgumentException("JDBC URL and databaseName refer to different databases");
        }
    }
}
