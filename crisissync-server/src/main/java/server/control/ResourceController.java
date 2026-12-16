package server.control;

import common.entity.Equipment;
import common.entity.ReservationResult;
import common.entity.Resource;
import common.entity.ResourceStatus;
import server.dao.DatabaseConfig;
import server.dao.ResourceDAO;
import server.dao.TransactionManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Server-side logic for resources (class diagram: ResourceController).
 * CrisisSyncServer delegates every resource request to this class; only this class uses ResourceDAO.
 *
 * Concurrency control: PESSIMISTIC LOCKING (assignment Part B, option B).
 */
public class ResourceController {

    /**
     * Retrieves all equipment records from the database.
     *
     * @return a list of all equipment items
     * @throws SQLException if a database error occurs
     */
    public List<Equipment> getAllResources() throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            return new ResourceDAO(connection).findAllResources();
        }
    }

    /**
     * Updates an equipment item's status and station using pessimistic locking.
     * Locks the row, checks availability, performs the update and commits
     * the transaction. If the equipment cannot be reserved, the transaction
     * is rolled back and a conflict result is returned.
     *
     * @param equipmentId the ID of the equipment to update
     * @param status the requested new resource status
     * @param stationId the destination station ID
     * @param officerId the workstation number identifying the operator
     * @return the result of the update, including success or conflict details
     * @throws SQLException if a database operation fails
     */
    public ReservationResult updateEquipment(int equipmentId, ResourceStatus status, int stationId, int officerId)
            throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            TransactionManager transaction = new TransactionManager(connection);
            ResourceDAO resourceDao = new ResourceDAO(connection);
            transaction.beginTransaction();
            try {
                // 1. Lock the row. A second client that reaches this line waits here.
                Resource locked = resourceDao.lockResource(equipmentId);
                if (locked == null) {
                    transaction.rollback();
                    return new ReservationResult(false, List.of(equipmentId),
                            "Equipment #" + equipmentId + " does not exist.");
                }

                // 2. Check: a resource can be reserved only while it is still Available.
                if (status == ResourceStatus.RESERVED && !locked.isAvailable()) {
                    transaction.rollback();
                    return new ReservationResult(false, List.of(equipmentId),
                            "Reservation failed: Equipment #" + equipmentId + " is not available (status: "
                                    + locked.getStatus() + ").");
                }

                // 3. Update the row (version + 1) and commit - the lock is released here.
                Equipment current = (Equipment) locked;
                Equipment updated = new Equipment(current.getResourceId(), current.getType(), status, stationId,
                        current.getEngineHours(), current.getLastStatusUpdate(), current.getVersion());
                resourceDao.updateResource(updated);
                transaction.commit();
                return new ReservationResult(true, List.of(),
                        "Equipment #" + equipmentId + " updated to " + status + " at station " + stationId
                                + " by workstation " + officerId + ".");
            } catch (SQLException | RuntimeException ex) {
                transaction.rollback();
                throw ex;
            }
        }
    }
}
