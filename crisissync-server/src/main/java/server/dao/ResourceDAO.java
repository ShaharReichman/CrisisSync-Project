package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentType;
import common.entity.Resource;
import common.entity.ResourceStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for equipment resources.
 * Handles database queries, row locking and updates.
 * Uses the provided JDBC connection to participate in transactions.
 */
public class ResourceDAO {

    private static final String COLUMNS =
            "equipment_id, equipment_type, status, current_station_id, engine_hours, last_status_update, version";

    private static final String SELECT_ALL =
            "SELECT " + COLUMNS + " FROM Equipment ORDER BY equipment_id";

    /** Pessimistic lock: the row stays locked until commit / rollback. */
    private static final String LOCK_ROW =
            "SELECT " + COLUMNS + " FROM Equipment WHERE equipment_id = ? FOR UPDATE";

    private static final String UPDATE_ROW =
            "UPDATE Equipment SET status = ?, current_station_id = ?, last_status_update = NOW(), "
                    + "version = version + 1 WHERE equipment_id = ?";

    private final Connection connection;

    /**
     * Creates a DAO using the provided database connection.
     *
     * @param connection the JDBC connection used for database operations
     */
    public ResourceDAO(Connection connection) {

        this.connection = connection;
    }

    /**
     * Retrieves all equipment records ordered by equipment ID.
     *
     * @return the list of equipment records
     * @throws SQLException if the query fails
     */
    public List<Equipment> findAllResources() throws SQLException {
        List<Equipment> result = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    /**
     * Locks an equipment row using SELECT FOR UPDATE.
     * The lock is held until the transaction commits or rolls back.
     *
     * @param resourceId the ID of the equipment to lock
     * @return the locked resource, or null if it does not exist
     * @throws SQLException if the query or locking operation fails
     */
    public Resource lockResource(int resourceId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(LOCK_ROW)) {
            ps.setInt(1, resourceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Updates the equipment status and station, and increments its version.
     *
     * @param resource the equipment resource to update
     * @throws SQLException if the update fails
     * @throws IllegalArgumentException if the resource is not equipment
     */
    public void updateResource(Resource resource) throws SQLException {
        if (!(resource instanceof Equipment equipment)) {
            throw new IllegalArgumentException("The prototype stores only equipment resources.");
        }
        try (PreparedStatement ps = connection.prepareStatement(UPDATE_ROW)) {
            ps.setString(1, equipment.getStatus().getDbValue());
            ps.setInt(2, equipment.getCurrentStationId());
            ps.setInt(3, equipment.getResourceId());
            int updatedRows = ps.executeUpdate();

            if (updatedRows != 1) {
                throw new SQLException(
                        "Expected to update exactly one equipment row, but updated " + updatedRows);
            }
        }
    }

    /**
     * Converts a database result row into an Equipment object.
     *
     * @param rs the result set positioned at the current row
     * @return the equipment object created from the row
     * @throws SQLException if a column cannot be read
     */
    private Equipment mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("last_status_update");
        LocalDateTime lastUpdate = (ts != null) ? ts.toLocalDateTime() : null;
        return new Equipment(
                rs.getInt("equipment_id"),
                EquipmentType.fromDbValue(rs.getString("equipment_type")),
                ResourceStatus.fromDbValue(rs.getString("status")),
                rs.getInt("current_station_id"),
                rs.getInt("engine_hours"),
                lastUpdate,
                rs.getInt("version"));
    }
}
