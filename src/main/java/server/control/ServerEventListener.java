package server.control;

/**
 * Observer interface: the server control layer reports events through it,
 * and the server screen (server.boundary) implements it.
 * This way server.control never depends on server.boundary (no circular dependency).
 *
 * Note: these methods are called from server threads, not from the JavaFX thread.
 * The screen must update itself through Platform.runLater.
 */
public interface ServerEventListener {

    /** A client connected, disconnected or lost its connection. */
    void onClientStatusChanged(ClientInfo info);

    /** A line for the server event log (requests, winners, blocked clients). */
    void onLog(String line);
}
