package server.boundary;

import javafx.application.Application;
import javafx.stage.Stage;

/** The server JavaFX application: opens the server monitor screen (class diagram: ServerMain). */
public class ServerMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        new ServerMonitorView().show(primaryStage);
    }
}
