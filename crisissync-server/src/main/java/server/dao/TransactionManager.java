package server.dao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Controls one JDBC transaction on one connection (class diagram: TransactionManager).
 * All DAOs that work on the same connection take part in the same transaction.
 */
public class TransactionManager {

    private final Connection connection;

    public TransactionManager(Connection connection) {
        this.connection = connection;
    }

    /** Starts the transaction: from now on nothing is saved until commit(). */
    public void beginTransaction() throws SQLException {
        connection.setAutoCommit(false);
    }

    /** Saves all changes of the transaction and releases the row locks. */
    public void commit() throws SQLException {
        connection.commit();
        connection.setAutoCommit(true);
    }

    /** Cancels all changes of the transaction and releases the row locks. */
    public void rollback() throws SQLException {
        connection.rollback();
        connection.setAutoCommit(true);
    }
}
