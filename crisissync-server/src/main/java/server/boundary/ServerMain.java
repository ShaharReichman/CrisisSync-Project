package server.boundary;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import server.control.CrisisSyncServer;

/** The server JavaFX application: collects startup configuration and opens the monitor screen. */
public class ServerMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        Dialog<ServerConfiguration> dialog = new Dialog<>();
        dialog.setTitle("CrisisSync Server Configuration");
        dialog.setHeaderText("Enter the database password and server port.");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Leave blank if no password is set");
        TextField portField = new TextField("5555");
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #b91c1c;");

        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(10);
        fields.setPadding(new Insets(10));
        fields.addRow(0, new Label("SQL password:"), passwordField);
        fields.addRow(1, new Label("Server port:"), portField);
        fields.add(errorLabel, 1, 2);
        dialog.getDialogPane().setContent(fields);

        ButtonType startButton = new ButtonType("Continue", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(startButton, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == startButton
                ? new ServerConfiguration(passwordField.getText(), parsePort(portField.getText()))
                : null);

        dialog.getDialogPane().lookupButton(startButton).addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {
                    try {
                        parsePort(portField.getText());
                    } catch (IllegalArgumentException ex) {
                        errorLabel.setText(ex.getMessage());
                        event.consume();
                    }
                });

        var configuration = dialog.showAndWait();
        if (configuration.isEmpty()) {
            Platform.exit();
            return;
        }

        CrisisSyncServer.configureDatabase(configuration.get().password());
        new ServerMonitorView().show(primaryStage, configuration.get().port());
    }

    private int parsePort(String value) {
        try {
            int port = Integer.parseInt(value.trim());
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1 and 65535.");
            }
            return port;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Port must be a number.", ex);
        }
    }

    private record ServerConfiguration(String password, int port) { }
}
