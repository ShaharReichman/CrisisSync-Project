package server.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the database connection configuration for the CrisisSync server.
 *
 * Provides JDBC connections to the MySQL database.
 * Database access is restricted to the server, while clients
 * communicate with the server through OCSF.
 *
 * The database password is provided at server startup and kept only in memory.
 */
public final class DatabaseConfig {

    private static final String URL = "jdbc:mysql://localhost:3306/crisissync_proto";
    private static final String USER = "root";
    private static volatile String password;

    /**
     * Prevents instantiation of this configuration class.
     */
    private DatabaseConfig() {
    }

    /**
     * Configures the database password provided at server startup.
     *
     * @param password the MySQL password entered by the server operator
     */
    public static void configurePassword(String password) {
        DatabaseConfig.password = password;
    }

    /**
     * Creates a new JDBC connection to the CrisisSync database.
     *
     * @return an active database connection
     * @throws SQLException if the database connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        String configuredPassword = password;
        if (configuredPassword == null) {
            throw new SQLException("Database password has not been configured.");
        }
        return DriverManager.getConnection(URL, USER, configuredPassword);
    }
}
