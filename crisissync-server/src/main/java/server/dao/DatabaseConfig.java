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
 * The database password is retrieved from an environment variable
 * to avoid storing sensitive credentials in the source code.
 */
public final class DatabaseConfig {

    private static final String URL = "jdbc:mysql://localhost:3306/crisissync_proto";
    private static final String USER = "root";
    /** Database password loaded from the server environment. */
    private static final String PASSWORD =
            System.getenv("CRISISSYNC_DB_PASSWORD");

    /**
     * Prevents instantiation of this configuration class.
     */
    private DatabaseConfig() {
    }

    /**
     * Creates a new JDBC connection to the CrisisSync database.
     *
     * @return an active database connection
     * @throws SQLException if the database connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
