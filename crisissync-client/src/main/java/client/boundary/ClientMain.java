package client.boundary;

import javafx.application.Application;
import javafx.stage.Stage;

/** The client JavaFX application: opens the login screen (class diagram: ClientMain). */
public class ClientMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        new LoginView().show(primaryStage);
    }
}
