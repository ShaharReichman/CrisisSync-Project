package server.control;

/**
 * Observer: the server reports events through it, and the server screen (ServerMonitorView) extends it
 * (class diagram: abstract class ServerEventListener).
 * This way server.control never depends on server.boundary or on JavaFX.
 *
 * Note: these methods are called from server threads, not from the JavaFX thread,
 * so the screen must update itself through Platform.runLater.
 */
public abstract class ServerEventListener {

    /** A client connected or disconnected. */
    public abstract void showClientStatus(String clientId, String ip, String host, ConnectionStatus status);

    /** One line for the concurrency & audit log. */
    public abstract void appendLog(String message);
}
