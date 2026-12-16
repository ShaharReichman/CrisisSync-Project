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
import server.control.ConnectionStatus;
import server.control.CrisisSyncServer;
import server.control.ServerEventListener;

import java.net.InetAddress;

/**
 * Server JavaFX Monitor UI (class diagram: ServerMonitorView extends ServerEventListener):
 * - live table of clients: IP address, host name, CONNECTED / DISCONNECTED
 * - live concurrency & audit log: requests, lock winners, blocked clients
 *
 * It talks only to server.control (CrisisSyncServer). Server events arrive on server threads,
 * so every screen change is wrapped in Platform.runLater.
 */
public class ServerMonitorView extends ServerEventListener {  // extends ServerEventListener so the server can report events to this screen (Observer)

    private static final int COL_CLIENT = 0;
    private static final int COL_IP = 1;
    private static final int COL_HOST = 2;
    private static final int COL_STATUS = 3;

    /** One row per client: {clientId, ip, host, status}. */
    private final ObservableList<String[]> clientRows = FXCollections.observableArrayList();  // one row per client: id, IP, host, status
    private final ObservableList<String> logLines = FXCollections.observableArrayList();  // lines of the concurrency and audit log

    private CrisisSyncServer server;
    private Label statusLabel;
    private ListView<String> logView;
    private TextField portField;
    private Button startButton;

    /**
     * Builds and shows the monitor window: server IP and port, the Start Server button,
     * the connected-clients table and the live log. Closing the window stops the server.
     *
     * @param stage       the JavaFX window to show the screen in
     * @param initialPort the port entered in the startup dialog, shown in the port field
     */
    public void show(Stage stage, int initialPort) {
        Label header = new Label("CrisisSync - Central Server Monitor");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label ipLabel = new Label("Server IP: " + localIp());  // server IP that the clients must type in
        ipLabel.setStyle("-fx-font-weight: bold;");

        portField = new TextField(Integer.toString(initialPort));
        portField.setPrefWidth(80);
        startButton = new Button("Start Server");
        statusLabel = new Label("Server is not running");
        setStatus("Server is not running", false);

        startButton.setOnAction(e -> {  // Start Server button
            try {
                clickStartServer(Integer.parseInt(portField.getText().trim()));
            } catch (NumberFormatException ex) {
                setStatus("Port must be a number", false);
            }
        });

        HBox topBar = new HBox(12, header, ipLabel, new Label("Port:"), portField, startButton, statusLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);

        TableView<String[]> clientsTable = new TableView<>(clientRows);  // table of connected clients
        clientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        clientsTable.setPrefHeight(170);
        TableColumn<String[], String> statusCol = column("Status", COL_STATUS);
        statusCol.setCellFactory(col -> new TableCell<>() {  // color the Status column
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : value);
                if (empty || value == null) {
                    setStyle("");
                } else if (ConnectionStatus.CONNECTED.name().equals(value)) {  // green when CONNECTED
                    setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");  // red when DISCONNECTED
                }
            }
        });
        clientsTable.getColumns().add(column("Client", COL_CLIENT));
        clientsTable.getColumns().add(column("IP Address", COL_IP));
        clientsTable.getColumns().add(column("Host Name", COL_HOST));
        clientsTable.getColumns().add(statusCol);

        logView = new ListView<>(logLines);  // live log of READ, WRITE, winner and blocked clients
        VBox.setVgrow(logView, Priority.ALWAYS);

        VBox root = new VBox(10,
                topBar,
                new Label("Connected Clients"), clientsTable,
                new Label("Concurrency & Audit Log"), logView);
        root.setPadding(new Insets(16));

        stage.setOnCloseRequest(e -> {  // closing the window stops the server
            stopServer();
            Platform.exit();
            System.exit(0); // make sure no server thread keeps the program alive
        });
        stage.setTitle("CrisisSync - Server");
        stage.setScene(new Scene(root, 1000, 620));
        stage.show();
    }

    /**
     * "Start Server" button: creates the CrisisSync server and starts listening for clients.
     * If the port is busy or invalid, the error is shown and the button stays enabled.
     *
     * @param port the TCP port to listen on
     */
    public void clickStartServer(int port) {
        try {
            server = new CrisisSyncServer(port, this);  // create the OCSF server and give it this screen as the listener
            server.listen();  // start accepting client connections
            setStatus("Running on port " + port, true);
            startButton.setDisable(true);
            portField.setDisable(true);
        } catch (Exception ex) {
            server = null;
            setStatus("Could not start server: " + ex.getMessage(), false);
        }
    }

    // ---------------- ServerEventListener (called from server threads) ----------------

    /**
     * Adds a new client row or updates an existing one in the connected-clients table.
     * Called on a server thread, so the change runs on the JavaFX thread with Platform.runLater.
     *
     * @param clientId the client id, for example "CLIENT-2"
     * @param ip       the client's IP address
     * @param host     the client's host name
     * @param status   CONNECTED or DISCONNECTED
     */
    @Override
    public void showClientStatus(String clientId, String ip, String host, ConnectionStatus status) {  // called by the server when a client connects or disconnects
        String[] row = {clientId, ip, host, status.name()};
        Platform.runLater(() -> {  // server threads are not the JavaFX thread
            for (int i = 0; i < clientRows.size(); i++) {
                if (clientRows.get(i)[COL_CLIENT].equals(clientId)) {
                    clientRows.set(i, row);  // existing client: update its row
                    return;
                }
            }
            clientRows.add(row);  // new client: add a row
        });
    }

    /**
     * Adds one line to the concurrency and audit log and scrolls to it.
     * Called on a server thread, so the change runs on the JavaFX thread with Platform.runLater.
     *
     * @param message the time-stamped log line
     */
    @Override
    public void appendLog(String message) {  // called by the server for every log message
        Platform.runLater(() -> {
            logLines.add(message);
            logView.scrollTo(logLines.size() - 1);  // keep the newest log line visible
        });
    }

    // ---------------- Helpers ----------------

    /**
     * Creates a table column that shows one cell of each client row.
     *
     * @param title the column header
     * @param index the position of the value in the row array
     * @return the new column
     */
    private TableColumn<String[], String> column(String title, int index) {
        TableColumn<String[], String> col = new TableColumn<>(title);
        col.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue()[index]));  // read one array cell per column
        return col;
    }

    /** Stops the server and closes all client connections, if the server was started. */
    private void stopServer() {
        if (server != null) {
            try {
                server.close();
            } catch (Exception ignored) {
                // closing anyway
            }
        }
    }

    /**
     * Shows the server status next to the Start Server button.
     *
     * @param text the status text
     * @param ok   true shows the text in green (running), false in red (stopped or error)
     */
    private void setStatus(String text, boolean ok) {
        statusLabel.setText(text);
        statusLabel.setStyle(ok
                ? "-fx-text-fill: #15803d; -fx-font-weight: bold;"
                : "-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
    }

    /**
     * Returns this computer's IP address, which the clients type in on their login screen.
     *
     * @return the local IP address, or "unknown" if it cannot be found
     */
    private String localIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();  // local IP address of this computer
        } catch (Exception ex) {
            return "unknown";
        }
    }
}
