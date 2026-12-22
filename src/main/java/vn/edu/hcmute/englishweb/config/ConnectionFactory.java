package vn.edu.hcmute.englishweb.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.postgresql.ds.PGSimpleDataSource;

public final class ConnectionFactory {
    private static final Logger LOGGER = Logger.getLogger(ConnectionFactory.class.getName());

    private ConnectionFactory() {
    }

    public static Connection open() throws SQLException {
        String url = requiredEnvironment("DB_URL");
        String user = requiredEnvironment("DB_USER");
        String password = requiredEnvironment("DB_PASSWORD");

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        try {
            dataSource.setUrl(url);
        } catch (IllegalArgumentException invalidUrl) {
            throw configurationError("DB_URL is not a valid PostgreSQL JDBC URL");
        }
        dataSource.setUser(user);
        dataSource.setPassword(password);

        try {
            return dataSource.getConnection();
        } catch (SQLException failure) {
            String sqlState = failure.getSQLState();
            LOGGER.log(Level.WARNING, "PostgreSQL connection failed (SQLSTATE {0})", sqlState);
            throw new SQLException("Unable to connect to PostgreSQL", sqlState);
        }
    }

    private static String requiredEnvironment(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw configurationError("Missing database environment variable " + name);
        }
        return value;
    }

    private static SQLException configurationError(String reason) {
        LOGGER.warning(reason);
        return new SQLException("Invalid database configuration", "08001");
    }
}
