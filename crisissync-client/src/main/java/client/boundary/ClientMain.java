package client.boundary;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX application class for the CrisisSync client.
 *
 * Responsible for initializing the client user interface
 * and displaying the login screen when the application starts.
 */
public class ClientMain extends Application {  // JavaFX application of the client JAR
    /**
     * Initializes and displays the primary JavaFX window.
     *
     * Creates the login view and displays it on the provided stage.
     *
     * @param primaryStage the main application window provided by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        new LoginView().show(primaryStage);  // first screen: server IP and port
    }
}
