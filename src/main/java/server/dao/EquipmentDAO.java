package server.dao;

import common.entity.Equipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the Equipment table.
 * All SQL for equipment lives here, so the rest of the server never writes SQL.
 *
 * Concurrency control: PESSIMISTIC LOCKING (assignment option B).
 * An update opens a JDBC transaction, locks the row with SELECT ... FOR UPDATE,
 * checks that nobody changed the item since the client saw it, and then
 * either commits the update or rolls back and reports a conflict.
 * A second client that tries to lock the same row waits until the first one finishes.
 */
public class EquipmentDAO {

    private static final String SELECT_ALL =
            "SELECT equipment_id, equipment_type, status, current_station_id, "
                    + "engine_hours, last_status_update, version "
                    + "FROM Equipment ORDER BY equipment_id";

    private static final String SELECT_ONE =
            "SELECT equipment_id, equipment_type, status, current_station_id, "
                    + "engine_hours, last_status_update, version "
                    + "FROM Equipment WHERE equipment_id = ?";

    private static final String LOCK_ROW =
            "SELECT status, version FROM Equipment WHERE equipment_id = ? FOR UPDATE";

    private static final String UPDATE_ROW =
            "UPDATE Equipment SET status = ?, current_station_id = ?, "
                    + "last_status_update = NOW(), version = version + 1 "
                    + "WHERE equipment_id = ?";

    /** Returns all equipment items, ordered by id. */
    public List<Equipment> getAllEquipment() throws SQLException {
        List<Equipment> result = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    /**
     * Tries to update one equipment item with pessimistic locking.
     *
     * @param requested the item as the client wants it: new status and new station,
     *                  together with the version number the client saw in its table
     */
    public UpdateResult updateEquipment(Equipment requested) throws SQLException {
        int id = requested.getEquipmentId();

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false); // beginTransaction()
            try {
                // 1. Lock the row. If another client holds the lock, this line waits.
                String currentStatus;
                int currentVersion;
                try (PreparedStatement lock = conn.prepareStatement(LOCK_ROW)) {
                    lock.setInt(1, id);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return new UpdateResult(UpdateResult.Outcome.NOT_FOUND, null,
                                    "Equipment #" + id + " does not exist.");
                        }
                        currentStatus = rs.getString("status");
                        currentVersion = rs.getInt("version");
                    }
                }

                // 2. Check: did someone change the item since this client saw it?
                if (currentVersion != requested.getVersion()) {
                    conn.rollback();
                    return new UpdateResult(UpdateResult.Outcome.CONFLICT, null,
                            "Reservation failed: Equipment #" + id + " was already updated by another client"
                                    + " (it is now " + currentStatus + "). Your screen shows the current state.");
                }

                // 3. Check: an item can be reserved only while it is Available.
                if ("Reserved".equals(requested.getStatus()) && !"Available".equals(currentStatus)) {
                    conn.rollback();
                    return new UpdateResult(UpdateResult.Outcome.CONFLICT, null,
                            "Reservation failed: Equipment #" + id + " is not available (status: "
                                    + currentStatus + ").");
                }

                // 4. Update the row and raise the version by 1.
                try (PreparedStatement update = conn.prepareStatement(UPDATE_ROW)) {
                    update.setString(1, requested.getStatus());
                    update.setInt(2, requested.getCurrentStationId());
                    update.setInt(3, id);
                    update.executeUpdate();
                }

                Equipment updated = findById(conn, id);
                conn.commit(); // the lock is released here
                return new UpdateResult(UpdateResult.Outcome.SUCCESS, updated,
                        "Equipment #" + id + " updated to " + updated.getStatus()
                                + " at station " + updated.getCurrentStationId() + ".");
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private Equipment findById(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_ONE)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    private Equipment mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("last_status_update");
        LocalDateTime lastUpdate = (ts != null) ? ts.toLocalDateTime() : null;
        return new Equipment(
                rs.getInt("equipment_id"),
                rs.getString("equipment_type"),
                rs.getString("status"),
                rs.getInt("current_station_id"),
                rs.getInt("engine_hours"),
                lastUpdate,
                rs.getInt("version")
        );
    }
}
