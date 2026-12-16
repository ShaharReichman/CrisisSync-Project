package server.boundary;

import javafx.application.Application;

/**
 * Entry point for the CrisisSync server application.
 * Launches ServerMain as a JavaFX application.
 */
public final class ServerLauncher {

    /**
     * Prevents instantiation of this utility class.
     */
    private ServerLauncher() {
    }

    /**
     * Starts the server application.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(ServerMain.class, args);
    }
}
