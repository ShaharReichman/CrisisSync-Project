package common.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One equipment item - one row of the MySQL Equipment table (class diagram: Equipment extends Resource).
 */
public class Equipment extends Resource {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final EquipmentType type;
    private final int currentStationId;
    private final int engineHours;
    private final LocalDateTime lastStatusUpdate;

    public Equipment(int resourceId, EquipmentType type, ResourceStatus status, int currentStationId,
                     int engineHours, LocalDateTime lastStatusUpdate, int version) {
        super(resourceId, status, version);
        this.type = type;
        this.currentStationId = currentStationId;
        this.engineHours = engineHours;
        this.lastStatusUpdate = lastStatusUpdate;
    }

    public EquipmentType getType() {
        return type;
    }

    public int getCurrentStationId() {
        return currentStationId;
    }

    public int getEngineHours() {
        return engineHours;
    }

    public LocalDateTime getLastStatusUpdate() {
        return lastStatusUpdate;
    }

    /** lastStatusUpdate as text for the screen, e.g. 2026-12-13 17:30:00. */
    public String getFormattedLastUpdate() {
        return lastStatusUpdate == null ? "" : lastStatusUpdate.format(DISPLAY_FORMAT);
    }
}
