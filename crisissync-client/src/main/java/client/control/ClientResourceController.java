package client.control;

import common.entity.Equipment;
import common.entity.ReservationResult;
import common.entity.ResourceStatus;
import common.entity.StatusUpdate;
import common.protocol.ActionType;
import common.protocol.PushType;
import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Controls resource-related operations on the CrisisSync client.
 *
 * Acts as an intermediary between the logistics user interface
 * and the central server, using EnhancedClient for communication.
 *
 * Supports asynchronous retrieval and modification of equipment
 * and handles real-time resource updates sent by the server.
 *
 * The controller contains no JavaFX dependencies.
 * UI updates are delegated to TaskListener implementations.
 */
public class ClientResourceController {
    /** Communication client used to send requests to the server. */
    private final EnhancedClient client;
    /** Listener responsible for displaying resource updates. */
    private final TaskListener listener;

    /**
     * Creates a resource controller and registers a push listener.
     *
     * The listener receives RESOURCES_UPDATED notifications from
     * the server and forwards the updated resource data to the screen.
     *
     * Created only by ClientAuthController, so screens never handle the connection.
     *
     * @param client the active OCSF client connection
     * @param listener the listener that receives resource updates
     */
    ClientResourceController(EnhancedClient client, TaskListener listener) {
        this.client = client;
        this.listener = listener;
        // Live sync: every push from the server refreshes the screen.
        client.onPush(PushType.RESOURCES_UPDATED,
                envelope -> listener.refreshBoard(envelope.payloadAs(StatusUpdate.class)));
    }

    /**
     * Requests the complete equipment list from the server.
     *
     * Sends a GET_RESOURCES request asynchronously.
     * If the response is successful, the returned StatusUpdate
     * is forwarded to the listener to refresh the resource view.
     *
     * If the server returns an unsuccessful response,
     * the returned future completes exceptionally.
     *
     * @return a CompletableFuture containing the latest resource data
     */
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
     * Sends a request to update or reserve an equipment item.
     *
     * Creates an Equipment object containing the equipment ID,
     * requested status, and destination station ID.
     *
     * Sends the update request asynchronously to the server.
     * The server determines whether the operation succeeds
     * or fails, including conflicts caused by concurrent updates.
     *
     * @param equipmentId the unique identifier of the equipment
     * @param status the requested equipment status
     * @param stationId the destination station identifier
     * @return a CompletableFuture containing the result (success, or the conflict message)
     */
    public CompletableFuture<ReservationResult> updateEquipment(int equipmentId, ResourceStatus status, int stationId) {
        // Construct a request object with the values used by the server.
        Equipment request = new Equipment(equipmentId, null, status, stationId, 0, null, 0);
        return client.sendRequest(ActionType.UPDATE_EQUIPMENT, request).thenApply(response -> toResult(equipmentId, response));
    }

    /** Translates the server reply into a ReservationResult, so the screen never reads protocol messages. */
    private ReservationResult toResult(int equipmentId, MessageEnvelope response) {
        if (response.isOk()) {
            return new ReservationResult(true, List.of(), "Equipment #" + equipmentId + " updated successfully.");
        }
        return new ReservationResult(false, List.of(equipmentId),
                response.getStatus() + ": " + response.getErrorMessage());
    }
}
