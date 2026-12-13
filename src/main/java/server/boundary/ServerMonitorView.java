package server.boundary;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import server.control.ClientInfo;
import server.control.CrisisSyncServer;
import server.control.ServerEventListener;
import server.dao.EquipmentDAO;

import java.net.InetAddress;

/**
 * Server JavaFX Monitor UI (one central instance):
 * - live table of connected clients (IP, host name, CONNECTED / DISCONNECTED)
 * - live concurrency & audit log (requests, lock winners, blocked clients)
 *
 * Implements ServerEventListener (Observer). Server events arrive on server threads,
 * so every screen change is wrapped in Platform.runLater.
 */
public class ServerMonitorView implements ServerEventListener {

    private final ObservableList<ClientInfo> clientRows = FXCollections.observableArrayList();
    private final ObservableList<String> logLines = FXCollections.observableArrayList();

    private CrisisSyncServer server;
    private Label statusLabel;
    private ListView<String> logView;

    public void show(Stage stage) {
        Label header = new Label("CrisisSync - Central Server Monitor");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label ipLabel = new Label("Server IP: " + localIp());
        ipLabel.setStyle("-fx-font-weight: bold;");

        TextField portField = new TextField("5555");
        portField.setPrefWidth(80);
        Button startButton = new Button("Start Server");
        statusLabel = new Label("Server is not running");
        statusLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");

        startButton.setOnAction(e -> {
            int port;
            try {
                port = Integer.parseInt(portField.getText().trim());
            } catch (NumberFormatException ex) {
                setStatus("Port must be a number", false);
                return;
            }
            startServer(port);
            if (server != null && server.isListening()) {
                startButton.setDisable(true);
                portField.setDisable(true);
            }
        });

        HBox topBar = new HBox(12, header, ipLabel, new Label("Port:"), portField, startButton, statusLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Connected clients table
        TableView<ClientInfo> clientsTable = new TableView<>(clientRows);
        clientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        clientsTable.setPrefHeight(170);

        TableColumn<ClientInfo, String> idCol = new TableColumn<>("Client");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().clientId()));
        TableColumn<ClientInfo, String> ipCol = new TableColumn<>("IP Address");
        ipCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().ipAddress()));
        TableColumn<ClientInfo, String> hostCol = new TableColumn<>("Host Name");
        hostCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().hostName()));
        TableColumn<ClientInfo, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status()));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(value);
                    setStyle(ClientInfo.CONNECTED.equals(value)
                            ? "-fx-text-fill: #15803d; -fx-font-weight: bold;"
                            : "-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
                }
            }
        });
        clientsTable.getColumns().addAll(idCol, ipCol, hostCol, statusCol);

        // Concurrency & audit log
        logView = new ListView<>(logLines);
        VBox.setVgrow(logView, Priority.ALWAYS);

        VBox root = new VBox(10,
                topBar,
                new Label("Connected Clients"), clientsTable,
                new Label("Concurrency & Audit Log"), logView);
        root.setPadding(new Insets(16));

        stage.setOnCloseRequest(e -> {
            stopServer();
            Platform.exit();
            System.exit(0); // make sure no server thread keeps the program alive
        });
        stage.setTitle("CrisisSync - Server");
        stage.setScene(new Scene(root, 1000, 620));
        stage.show();
    }

    private void startServer(int port) {
        EquipmentDAO dao = new EquipmentDAO();
        try {
            int rows = dao.getAllEquipment().size(); // checks the database connection before starting
            onLog("Database connected: crisissync_proto (" + rows + " equipment rows)");
        } catch (Exception ex) {
            setStatus("Database connection failed: " + ex.getMessage(), false);
            onLog("Database connection failed: " + ex.getMessage());
            return;
        }
        try {
            server = new CrisisSyncServer(port, dao, this);
            server.listen();
            setStatus("Running on port " + port, true);
        } catch (Exception ex) {
            setStatus("Could not start server: " + ex.getMessage(), false);
            onLog("Could not start server: " + ex.getMessage());
            server = null;
        }
    }

    private void stopServer() {
        if (server != null) {
            try {
                server.close();
            } catch (Exception ignored) {
            }
        }
    }

    private void setStatus(String text, boolean ok) {
        statusLabel.setText(text);
        statusLabel.setStyle(ok
                ? "-fx-text-fill: #15803d; -fx-font-weight: bold;"
                : "-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
    }

    private String localIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception ex) {
            return "unknown";
        }
    }

    // ---------------- ServerEventListener (called from server threads) ----------------

    @Override
    public void onClientStatusChanged(ClientInfo info) {
        Platform.runLater(() -> {
            for (int i = 0; i < clientRows.size(); i++) {
                if (clientRows.get(i).clientId().equals(info.clientId())) {
                    clientRows.set(i, info);
                    return;
                }
            }
            clientRows.add(info);
        });
    }

    @Override
    public void onLog(String line) {
        Platform.runLater(() -> {
            logLines.add(line);
            logView.scrollTo(logLines.size() - 1);
        });
    }
}
