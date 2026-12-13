package client.boundary;

import client.control.ClientController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ClientLoginView {

    public void show(Stage primaryStage) {
        Label titleLabel = new Label("CrisisSync Dispatcher Workstation");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label subtitleLabel = new Label("Connect to Central Command Server");
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setHgap(12);
        formGrid.setVgap(12);

        Label ipLabel = new Label("Server IP Address:");
        TextField ipField = new TextField();
        ipField.setPromptText("e.g., 192.168.1.10");
        ipField.setPrefWidth(200);

        Label portLabel = new Label("Server Port:");
        TextField portField = new TextField();
        portField.setPromptText("e.g., 5555");
        portField.setPrefWidth(200);

        formGrid.add(ipLabel, 0, 0);
        formGrid.add(ipField, 1, 0);
        formGrid.add(portLabel, 0, 1);
        formGrid.add(portField, 1, 1);

        Button connectButton = new Button("Connect to Server");
        connectButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20;");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");

        connectButton.setOnAction(event -> {
            String host = ipField.getText().trim();
            String portText = portField.getText().trim();

            if (host.isEmpty() || portText.isEmpty()) {
                statusLabel.setText("Please enter both Server IP and Port.");
                return;
            }

            int port;
            try {
                port = Integer.parseInt(portText);
            } catch (NumberFormatException ex) {
                statusLabel.setText("Port must be a valid integer.");
                return;
            }

            try {
                ClientController controller = new ClientController(host, port);
                controller.connectToServer();

                ClientDashboardView dashboard = new ClientDashboardView(controller, host, port);
                controller.setDashboardView(dashboard);
                dashboard.show(primaryStage);
                controller.requestAllEquipment();
            } catch (Exception ex) {
                statusLabel.setText("Connection failed: " + ex.getMessage());
            }
        });

        VBox root = new VBox(16, titleLabel, subtitleLabel, formGrid, connectButton, statusLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8fafc;");

        Scene scene = new Scene(root, 440, 320);
        primaryStage.setTitle("CrisisSync - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}