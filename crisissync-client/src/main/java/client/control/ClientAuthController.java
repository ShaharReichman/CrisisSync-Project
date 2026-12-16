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
public class ClientAuthController {  // control class: owns the connection to the server
    /** The active connection to the central server. */
    private EnhancedClient client;  // the OCSF connection stays here; screens never receive it (ECB)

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
        return CompletableFuture.runAsync(() -> {  // runs on a background thread so the UI does not freeze
            EnhancedClient newClient = new EnhancedClient(ip, port);  // client for the IP and port the user typed
            try {
                newClient.connect();  // opens the TCP connection to the server
            } catch (Exception ex) {
                throw new CompletionException(ex);  // failure is passed to the screen through the future
            }
            client = newClient;  // save the connection only after it opened successfully
        });
    }

    /**
     * Creates the resource controller that works over the current server connection.
     *
     * @param listener the screen that receives resource updates
     * @return a resource controller bound to the open connection
     * @throws IllegalStateException if the client is not connected
     */
    public ClientResourceController createResourceController(TaskListener listener) {  // screens get a controller, never the connection itself
        if (client == null) {
            throw new IllegalStateException("Not connected to the server.");  // guard: login() must succeed first
        }
        return new ClientResourceController(client, listener);  // the new controller works over the open connection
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
            client.disconnect();  // close the socket; the server marks this client DISCONNECTED
            client = null;  // forget the closed connection
        }
    }
}
