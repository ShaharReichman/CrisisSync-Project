package server.boundary;

import javafx.application.Application;

/**
 * Entry point of G05_Prototype_Server.jar.
 * A plain class (not a JavaFX Application) that starts ServerMain - the same technique as
 * ParkingGuiLauncher in exercise 6, to avoid the "JavaFX runtime components are missing" launch error.
 */
public final class ServerLauncher {

    /** Not instantiated: the class only holds main(). */
    private ServerLauncher() {
    }

    /**
     * Starts the server JavaFX application (ServerMain).
     *
     * @param args command-line arguments, passed on to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(ServerMain.class, args);
    }
}
