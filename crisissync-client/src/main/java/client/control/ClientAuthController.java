package client.control;

import il.ac.braude.ocsfplus.client.EnhancedClient;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Opens and closes the connection to the server (class diagram: ClientAuthController).
 * The prototype has no user accounts: login only connects to the server IP and port
 * typed on the login screen (no localhost in the code).
 */
public class ClientAuthController {

    private EnhancedClient client;

    /** Connects without blocking the JavaFX thread; completes with the connected client. */
    public CompletableFuture<EnhancedClient> login(String ip, int port) {
        return CompletableFuture.supplyAsync(() -> {
            EnhancedClient newClient = new EnhancedClient(ip, port);
            try {
                newClient.connect();
            } catch (Exception ex) {
                throw new CompletionException(ex);
            }
            client = newClient;
            return newClient;
        });
    }

    /** Disconnects from the server (called when the window is closed). */
    public void logout() {
        if (client != null) {
            client.disconnect();
            client = null;
        }
    }
}
