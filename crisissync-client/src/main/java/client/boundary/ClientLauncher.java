package client.boundary;

import javafx.application.Application;

/**
 * Entry point of G05_Prototype_Client.jar.
 * A plain class (not a JavaFX Application) that starts ClientMain - the same technique as
 * ParkingGuiLauncher in exercise 6, to avoid the "JavaFX runtime components are missing" launch error.
 */
public final class ClientLauncher {

    private ClientLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(ClientMain.class, args);
    }
}
