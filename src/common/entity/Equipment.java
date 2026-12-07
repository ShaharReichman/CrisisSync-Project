package common.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Equipment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int equipmentId;
    private String equipmentType;
    private String status;
    private int currentStationId;
    private int engineHours;
    private LocalDateTime lastStatusUpdate;
    private int version;

    public Equipment(int equipmentId, String equipmentType, String status,
                     int currentStationId, int engineHours,
                     LocalDateTime lastStatusUpdate, int version) {
        this.equipmentId = equipmentId;
        this.equipmentType = equipmentType;
        this.status = status;
        this.currentStationId = currentStationId;
        this.engineHours = engineHours;
        this.lastStatusUpdate = lastStatusUpdate;
        this.version = version;
    }

    public int getEquipmentId() { return equipmentId; }
    public String getEquipmentType() { return equipmentType; }
    public String getStatus() { return status; }
    public int getCurrentStationId() { return currentStationId; }
    public int getEngineHours() { return engineHours; }
    public LocalDateTime getLastStatusUpdate() { return lastStatusUpdate; }
    public int getVersion() { return version; }

    public String getFormattedLastUpdate() {
        if (lastStatusUpdate == null) return "";
        return lastStatusUpdate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}