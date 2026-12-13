package client.control;

import common.entity.Equipment;
import common.entity.ResourceStatus;
import common.entity.StatusUpdate;
import common.protocol.ActionType;
import common.protocol.PushType;
import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;

import java.util.concurrent.CompletableFuture;

/**
 * Client-side logic for resources (class diagram: ClientResourceController).
 * - Sends requests through EnhancedClient without blocking (CompletableFuture), as in exercise 6.
 * - Notifies the screen (TaskListener) when the server pushes RESOURCES_UPDATED (live sync).
 * - ZERO JavaFX imports: the screen is responsible for Platform.runLater.
 */
public class ClientResourceController {

    private final EnhancedClient client;
    private final TaskListener listener;

    public ClientResourceController(EnhancedClient client, TaskListener listener) {
        this.client = client;
        this.listener = listener;
        // Live sync: every push from the server refreshes the screen.
        client.onPush(PushType.RESOURCES_UPDATED,
                envelope -> listener.refreshBoard(envelope.payloadAs(StatusUpdate.class)));
    }

    /** READ: loads the full equipment table and passes it to the screen. */
    public CompletableFuture<StatusUpdate> loadResources() {
        return client.sendRequest(ActionType.GET_RESOURCES, null).thenApply(response -> {
            if (!response.isOk()) {
                throw new IllegalStateException("Loading resources failed: " + response.getErrorMessage());
            }
            StatusUpdate update = response.payloadAs(StatusUpdate.class);
            listener.refreshBoard(update);
            return update;
        });
    }

    /**
     * WRITE: asks the server to update / reserve one equipment item.
     * The answer is OK, or CONFLICT when another client already took the item.
     */
    public CompletableFuture<MessageEnvelope> updateEquipment(int equipmentId, ResourceStatus status, int stationId) {
        // Only the id, the new status and the new station are read by the server.
        Equipment request = new Equipment(equipmentId, null, status, stationId, 0, null, 0);
        return client.sendRequest(ActionType.UPDATE_EQUIPMENT, request);
    }
}
