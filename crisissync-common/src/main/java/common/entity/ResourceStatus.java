package common.entity;

/**
 * Closed list of resource statuses (class diagram: enum ResourceStatus).
 * The prototype uses AVAILABLE, RESERVED and OUT_OF_SERVICE (assignment Part B).
 * Each value also keeps the exact text stored in the MySQL Equipment table.
 */
public enum ResourceStatus {
    AVAILABLE("Available"),
    RESERVED("Reserved"),
    UNAVAILABLE("Unavailable"),
    FAULTY("Faulty"),
    OUT_OF_SERVICE("OutOfService");

    private final String dbValue;

    ResourceStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** The text stored in the database column "status". */
    public String getDbValue() {
        return dbValue;
    }

    /** Converts the database text back to the enum value. */
    public static ResourceStatus fromDbValue(String value) {
        for (ResourceStatus s : values()) {
            if (s.dbValue.equalsIgnoreCase(value)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown resource status: " + value);
    }

    @Override
    public String toString() {
        return dbValue;
    }
}
