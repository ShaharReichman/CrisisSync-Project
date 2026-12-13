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
 * Data Access Object for resources (class diagram: ResourceDAO).
 * All SQL on the Equipment table lives here. It queries through the connection it receives,
 * so it takes part in the transaction of that connection (see TransactionManager).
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

    public ResourceDAO(Connection connection) {
        this.connection = connection;
    }

    /** Returns all resources (the full equipment table), ordered by id. */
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
     * Locks one resource row with SELECT ... FOR UPDATE and returns it.
     * If another transaction holds the lock, this call waits until it is released.
     * Must be called inside a transaction. Returns null if the resource does not exist.
     */
    public Resource lockResource(int resourceId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(LOCK_ROW)) {
            ps.setInt(1, resourceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Saves the new status and station of a resource, and raises its version by 1. */
    public void updateResource(Resource resource) throws SQLException {
        if (!(resource instanceof Equipment equipment)) {
            throw new IllegalArgumentException("The prototype stores only equipment resources.");
        }
        try (PreparedStatement ps = connection.prepareStatement(UPDATE_ROW)) {
            ps.setString(1, equipment.getStatus().getDbValue());
            ps.setInt(2, equipment.getCurrentStationId());
            ps.setInt(3, equipment.getResourceId());
            ps.executeUpdate();
        }
    }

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
