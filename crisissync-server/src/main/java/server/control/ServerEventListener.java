package server.control;

/**
 * Defines callbacks for reporting server events to the monitoring view.
 * Separates server logic from the JavaFX user interface.
 *
 * Events may be triggered from server threads, so the monitoring view
 * must use Platform.runLater() when updating JavaFX components.
 */
public abstract class ServerEventListener {

    /**
     * Reports a change in a client's connection status.
     *
     * @param clientId the unique identifier of the client
     * @param ip the client's IP address
     * @param host the client's host name
     * @param status the current connection status
     */
    public abstract void showClientStatus(String clientId, String ip, String host, ConnectionStatus status);


    /**
     * Sends a server event message to the monitoring log.
     *
     * @param message the message to display
     */
    public abstract void appendLog(String message);
}
