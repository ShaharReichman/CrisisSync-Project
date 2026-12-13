package common.entity;

import java.io.Serializable;

/**
 * Base class of every resource that can be reserved (class diagram: abstract class Resource).
 * version is raised by 1 on every update of the row in the database.
 */
public abstract class Resource implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int resourceId;
    private final ResourceStatus status;
    private final int version;

    protected Resource(int resourceId, ResourceStatus status, int version) {
        this.resourceId = resourceId;
        this.status = status;
        this.version = version;
    }

    public int getResourceId() {
        return resourceId;
    }

    public ResourceStatus getStatus() {
        return status;
    }

    public int getVersion() {
        return version;
    }

    /** A resource can be reserved only while it is AVAILABLE. */
    public boolean isAvailable() {
        return status == ResourceStatus.AVAILABLE;
    }
}
