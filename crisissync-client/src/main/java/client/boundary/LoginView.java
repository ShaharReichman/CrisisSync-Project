package client.boundary;

import client.control.ClientAuthController;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Represents the login screen of the CrisisSync client application.
 *
 * Allows users to enter the central server's IP address and port
 * dynamically, without using hard-coded connection settings.
 *
 * Handles input validation, displays connection status messages,
 * and delegates the connection process to ClientAuthController.
 *
 * After a successful connection, the LogisticsView is displayed.
 */
public class LoginView {
    /** Controller responsible for establishing the server connection. */
    private final ClientAuthController authController = new ClientAuthController();
    /** Primary JavaFX window used to display application screens. */
    private Stage stage;
    /** Label used to display connection status and error messages. */
    private Label statusLabel;
    /** Button that initiates the connection process. */
    private Button connectButton;

    /**
     * Builds and displays the client login interface.
     *
     * Creates the input fields, labels, and connect button.
     * Validates the entered IP address and port before
     * attempting to establish a server connection.
     *
     * @param primaryStage the main JavaFX application window
     */
    public void show(Stage primaryStage) {
        this.stage = primaryStage;

        Label titleLabel = new Label("CrisisSync Logistics Workstation");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label subtitleLabel = new Label("Connect to Central Command Server");
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        TextField ipField = new TextField();
        ipField.setPromptText("e.g., 192.168.1.10");
        ipField.setPrefWidth(200);

        TextField portField = new TextField();
        portField.setPromptText("e.g., 5555");
        portField.setPrefWidth(200);

        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setHgap(12);
        formGrid.setVgap(12);
        formGrid.add(new Label("Server IP Address:"), 0, 0);
        formGrid.add(ipField, 1, 0);
        formGrid.add(new Label("Server Port:"), 0, 1);
        formGrid.add(portField, 1, 1);

        connectButton = new Button("Connect to Server");
        connectButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20;");

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");

        connectButton.setOnAction(event -> {
            String ip = ipField.getText().trim();
            String portText = portField.getText().trim();
            if (ip.isEmpty() || portText.isEmpty()) {
                showError("Please enter both Server IP and Port.");
                return;
            }
            try {
                clickLogin(ip, Integer.parseInt(portText));
            } catch (NumberFormatException ex) {
                showError("Port must be a valid integer.");
            }
        });

        VBox root = new VBox(16, titleLabel, subtitleLabel, formGrid, connectButton, statusLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8fafc;");

        primaryStage.setTitle("CrisisSync - Login");
        primaryStage.setScene(new Scene(root, 440, 320));
        primaryStage.show();
    }

    /**
     * Initiates an asynchronous connection to the central server.
     *
     * Disables the connect button while the connection is in progress.
     * Uses ClientAuthController to establish the connection without
     * blocking the JavaFX application thread.
     *
     * Updates the UI using Platform.runLater after completion.
     * Opens LogisticsView when the connection succeeds, or
     * displays an error message if the connection fails.
     *
     * @param ip the server IP address or hostname
     * @param port the server port number
     */
    public void clickLogin(String ip, int port) {
        connectButton.setDisable(true);
        statusLabel.setText("Connecting to " + ip + ":" + port + "...");
        authController.login(ip, port).whenComplete((client, error) -> Platform.runLater(() -> {
            connectButton.setDisable(false);
            if (error != null) {
                Throwable cause = (error.getCause() != null) ? error.getCause() : error;
                showError("Connection failed: " + cause.getMessage());
                return;
            }
            new LogisticsView(authController, client, ip + ":" + port).show(stage);
        }));
    }

    /**
     * Displays an error or status message on the login screen.
     *
     * @param message the message to display to the user
     */
    public void showError(String message) {
        statusLabel.setText(message);
    }
}
