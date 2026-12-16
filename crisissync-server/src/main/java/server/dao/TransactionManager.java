package server.dao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Controls one JDBC transaction on one connection (class diagram: TransactionManager).
 * All DAOs that work on the same connection take part in the same transaction.
 */
public class TransactionManager {

    private final Connection connection;

    /**
     * Creates a transaction manager for the provided JDBC connection.
     *
     * @param connection the database connection used for the transaction
     */
    public TransactionManager(Connection connection) {

        this.connection = connection;
    }


    /**
     * Disables auto-commit to allow multiple database operations
     * within a single transaction.
     *
     * @throws SQLException if the connection cannot be configured
     */
    public void beginTransaction() throws SQLException {
        connection.setAutoCommit(false);
    }

    /**
     * Commits the transaction and releases its database locks.
     *
     * @throws SQLException if the commit or connection configuration fails
     */
    public void commit() throws SQLException {
        connection.commit();
        connection.setAutoCommit(true);
    }

    /**
     * Rolls back the transaction and releases its database locks.
     *
     * @throws SQLException if the rollback or connection configuration fails
     */
    public void rollback() throws SQLException {
        connection.rollback();
        connection.setAutoCommit(true);
    }
}
