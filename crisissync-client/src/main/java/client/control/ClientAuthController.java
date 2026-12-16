package client.control;

import il.ac.braude.ocsfplus.client.EnhancedClient;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Manages the connection lifecycle of the CrisisSync client.
 *
 * Establishes and closes connections to the central server
 * using the EnhancedClient communication infrastructure.
 *
 * The connection is established asynchronously to prevent
 * blocking the JavaFX Application Thread.
 *
 * This prototype does not implement user authentication.
 * The login operation only connects to the server using
 * the IP address and port provided by the user.
 */
public class ClientAuthController {
    /** The active connection to the central server. */
    private EnhancedClient client;

    /**
     * Establishes an asynchronous connection to the server.
     *
     * Creates a new EnhancedClient using the provided IP address
     * and port, then attempts to open the connection.
     *
     * The operation runs asynchronously using CompletableFuture,
     * allowing the JavaFX user interface to remain responsive.
     *
     * If the connection fails, the exception is wrapped in a
     * CompletionException and propagated through the future.
     *
     * The connection stays inside this controller; screens never receive it (ECB).
     *
     * @param ip the server IP address or hostname
     * @param port the server port number
     * @return a CompletableFuture that completes when the connection is open
     */
    public CompletableFuture<Void> login(String ip, int port) {
        return CompletableFuture.runAsync(() -> {
            EnhancedClient newClient = new EnhancedClient(ip, port);
            try {
                newClient.connect();
            } catch (Exception ex) {
                throw new CompletionException(ex);
            }
            client = newClient;
        });
    }

    /**
     * Creates the resource controller that works over the current server connection.
     *
     * @param listener the screen that receives resource updates
     * @return a resource controller bound to the open connection
     * @throws IllegalStateException if the client is not connected
     */
    public ClientResourceController createResourceController(TaskListener listener) {
        if (client == null) {
            throw new IllegalStateException("Not connected to the server.");
        }
        return new ClientResourceController(client, listener);
    }

    /**
     * Disconnects the client from the central server.
     *
     * Closes the active connection if one exists and clears
     * the stored client reference.
     *
     * This method is called when the client window is closed.
     */
    public void logout() {
        if (client != null) {
            client.disconnect();
            client = null;
        }
    }
}
