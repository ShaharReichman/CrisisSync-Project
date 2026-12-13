package common.entity;

/**
 * Closed list of equipment types (class diagram: enum EquipmentType).
 * Each value also keeps the exact text stored in the MySQL Equipment table.
 */
public enum EquipmentType {
    AMBULANCE("Ambulance"),
    FIRE_TRUCK("FireTruck"),
    BULLDOZER("Bulldozer"),
    DECONTAMINATION_TENT("DecontaminationTent"),
    GENERATOR("Generator");

    private final String dbValue;

    EquipmentType(String dbValue) {
        this.dbValue = dbValue;
    }

    /** The text stored in the database column "equipment_type". */
    public String getDbValue() {
        return dbValue;
    }

    /** Converts the database text back to the enum value. */
    public static EquipmentType fromDbValue(String value) {
        for (EquipmentType t : values()) {
            if (t.dbValue.equalsIgnoreCase(value)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown equipment type: " + value);
    }

    @Override
    public String toString() {
        return dbValue;
    }
}
