package vn.edu.hcmute.englishweb.data;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public final class DBUtil implements AutoCloseable {
    private final HikariDataSource pool;
    private final EntityManagerFactory factory;

    private DBUtil(HikariDataSource pool, EntityManagerFactory factory) {
        this.pool = pool;
        this.factory = factory;
    }

    public static DBUtil start() {
        String action = System.getenv().getOrDefault("DB_SCHEMA_ACTION", "validate");
        if (!java.util.Set.of("init", "create", "validate").contains(action)) {
            throw new IllegalStateException("DB_SCHEMA_ACTION must be init, create or validate");
        }
        HikariConfig config = new HikariConfig();
        config.setDriverClassName("org.postgresql.Driver");
        config.setJdbcUrl(requiredEnvironment("DB_URL"));
        config.setUsername(requiredEnvironment("DB_USER"));
        config.setPassword(requiredEnvironment("DB_PASSWORD"));
        config.addDataSourceProperty("currentSchema", "public");
        config.setMinimumIdle(0);
        config.setMaximumPoolSize(8);
        config.setConnectionTimeout(5_000);
        config.setInitializationFailTimeout(5_000);
        config.setConnectionInitSql("SET TIME ZONE 'UTC'");

        HikariDataSource pool = new HikariDataSource(config);
        try {
            if (!action.equals("validate")) {
                boolean empty = isSchemaEmpty(pool);
                if (action.equals("create") && !empty) {
                    throw new IllegalStateException("create requires an empty public schema; use init or validate");
                }
                action = empty ? "create" : "validate";
            }
            Map<String, Object> properties = schemaProperties(action);
            properties.put("jakarta.persistence.nonJtaDataSource", pool);
            EntityManagerFactory factory = Persistence.createEntityManagerFactory("english-web", properties);
            java.util.logging.Logger.getLogger(DBUtil.class.getName()).info("JPA schema action: " + action);
            return new DBUtil(pool, factory);
        } catch (RuntimeException | Error failure) {
            pool.close();
            throw failure;
        }
    }

    public EntityManager openEntityManager() {
        return factory.createEntityManager();
    }

    @Override
    public void close() {
        try {
            factory.close();
        } finally {
            pool.close();
        }
    }

    private static boolean isSchemaEmpty(HikariDataSource pool) {
        // Infrastructure metadata only; entity reads and writes use JPA.
        try (Connection connection = pool.getConnection();
             ResultSet tables = connection.getMetaData().getTables(null, "public", "%", null)) {
            return !tables.next();
        } catch (SQLException failure) {
            throw new IllegalStateException("Cannot inspect public schema", failure);
        }
    }

    private static Map<String, Object> schemaProperties(String action) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.default_schema", "public");
        switch (action) {
            case "validate" -> properties.put("hibernate.hbm2ddl.auto", "validate");
            case "create" -> {
                URL constraints = DBUtil.class.getResource("/database/jpa-constraints.sql");
                if (constraints == null) {
                    throw new IllegalStateException("Missing JPA schema constraints resource");
                }
                properties.put("jakarta.persistence.schema-generation.database.action", "create");
                properties.put("jakarta.persistence.schema-generation.create-source", "metadata-then-script");
                properties.put("jakarta.persistence.schema-generation.create-script-source", constraints.toExternalForm());
            }
            default -> throw new IllegalStateException("DB_SCHEMA_ACTION must be validate or create");
        }
        return properties;
    }

    private static String requiredEnvironment(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing database environment variable " + name);
        }
        return value;
    }
}
