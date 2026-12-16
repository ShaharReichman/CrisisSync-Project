package client.boundary;

import javafx.application.Application;

/**
 * Entry point for the CrisisSync client application.
 *
 * Launches the JavaFX application through ClientMain.
 * This class does not extend Application directly,
 * allowing the client to start from a standard Java
 * main method when packaged as an executable JAR.
 */
public final class ClientLauncher {  // main class of G05_Prototype_Client.jar
    /**
     * Prevents creating instances of this launcher class.
     */
    private ClientLauncher() {
    }

    /**
     * Starts the CrisisSync JavaFX client application.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(ClientMain.class, args);  // starts the JavaFX application (ClientMain)
    }
}
