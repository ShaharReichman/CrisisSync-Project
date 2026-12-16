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
public class ServerMain extends Application {  // JavaFX application of the server JAR

    /**
     * Shows the startup dialog for the MySQL password and the server port, passes the password
     * to the control layer and opens the server monitor screen. Cancel closes the application.
     *
     * @param primaryStage the main JavaFX window, reused by the monitor screen
     */
    @Override
    public void start(Stage primaryStage) {
        Dialog<ServerConfiguration> dialog = new Dialog<>();  // startup dialog for the SQL password and the port
        dialog.setTitle("CrisisSync Server Configuration");
        dialog.setHeaderText("Enter the database password and server port.");

        PasswordField passwordField = new PasswordField();  // PasswordField hides the typed characters
        passwordField.setPromptText("Leave blank if no password is set");
        TextField portField = new TextField("5555");  // default OCSF port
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
        dialog.setResultConverter(button -> button == startButton  // turn the dialog result into a ServerConfiguration
                ? new ServerConfiguration(passwordField.getText(), parsePort(portField.getText()))
                : null);

        dialog.getDialogPane().lookupButton(startButton).addEventFilter(  // validate the port before the dialog closes
                javafx.event.ActionEvent.ACTION, event -> {
                    try {
                        parsePort(portField.getText());
                    } catch (IllegalArgumentException ex) {
                        errorLabel.setText(ex.getMessage());
                        event.consume();  // invalid port: keep the dialog open
                    }
                });

        var configuration = dialog.showAndWait();  // wait until the user clicks Continue or Cancel
        if (configuration.isEmpty()) {
            Platform.exit();  // Cancel closes the server application
            return;
        }

        CrisisSyncServer.configureDatabase(configuration.get().password());  // password goes to the control layer, never directly to the DAO (ECB)
        new ServerMonitorView().show(primaryStage, configuration.get().port());  // open the monitor screen with the chosen port
    }

    /**
     * Checks the port typed in the dialog.
     *
     * @param value the text from the port field
     * @return the port number
     * @throws IllegalArgumentException if the text is not a number between 1 and 65535
     */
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

    /**
     * The two values entered in the startup dialog.
     *
     * @param password the MySQL password
     * @param port     the server port
     */
    private record ServerConfiguration(String password, int port) { }  // holds the two values entered in the dialog
}
