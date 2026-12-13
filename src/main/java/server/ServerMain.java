package server;

import javafx.application.Application;
import javafx.stage.Stage;
import server.boundary.ServerMonitorView;

/** Entry point of the server application (main class of G05_Prototype_Server.jar). */
public class ServerMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        new ServerMonitorView().show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
