package server.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Connection details for the MySQL database.
 * Only the server uses this class - clients never connect to the database directly.
 */
public final class DatabaseConfig {

    private static final String URL = "jdbc:mysql://localhost:3306/crisissync_proto";
    private static final String USER = "root";

    // Change this to your own local MySQL password (the one you used in exercise 5).
    private static final String PASSWORD = "Dana585825";

    private DatabaseConfig() {
    }

    /** Opens a new connection to the crisissync_proto database. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
