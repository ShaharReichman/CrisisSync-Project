package client;

import client.boundary.ClientLoginView;
import javafx.application.Application;
import javafx.stage.Stage;

public class ClientMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        new ClientLoginView().show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}