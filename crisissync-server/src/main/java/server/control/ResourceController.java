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

    /** READ: returns all resources (the full equipment table). */
    public List<Equipment> getAllResources() throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            return new ResourceDAO(connection).findAllResources();
        }
    }

    /**
     * WRITE: updates the status and station of one equipment item, in one transaction:
     * lock the row (SELECT ... FOR UPDATE), check it is still available, update, commit -
     * or roll back and report a conflict.
     *
     * @param officerId who performs the update (in the prototype: the client workstation number)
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
