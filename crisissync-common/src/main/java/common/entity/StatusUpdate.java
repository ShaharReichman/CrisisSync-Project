package common.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * The current state of the resources, sent by the server to the clients
 * (class diagram: StatusUpdate). The prototype sends only equipment resources.
 */
public class StatusUpdate implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ArrayList<Equipment> resources;

    public StatusUpdate(List<Equipment> resources) {
        this.resources = new ArrayList<>(resources);
    }

    public List<Equipment> getResources() {
        return resources;
    }
}
