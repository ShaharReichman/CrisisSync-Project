package common.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * The result of a reservation / update attempt (class diagram: ReservationResult).
 * When success is false, unavailableResourceIds lists the resources that were taken.
 */
public class ReservationResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final ArrayList<Integer> unavailableResourceIds;
    private final String message;

    public ReservationResult(boolean success, List<Integer> unavailableResourceIds, String message) {
        this.success = success;
        this.unavailableResourceIds = new ArrayList<>(unavailableResourceIds);
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public List<Integer> getUnavailableResourceIds() {
        return unavailableResourceIds;
    }

    public String getMessage() {
        return message;
    }
}
