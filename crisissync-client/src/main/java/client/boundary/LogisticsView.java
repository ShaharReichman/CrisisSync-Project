package client.boundary;

import client.control.ClientAuthController;
import client.control.ClientResourceController;
import client.control.TaskListener;
import common.entity.Equipment;
import common.entity.ReservationResult;
import common.entity.ResourceStatus;
import common.entity.StatusUpdate;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * JavaFX workstation for viewing and updating CrisisSync equipment.
 *
 * Displays the resource list received from the server, lets an officer select
 * a new status and station, and shows success or conflict feedback.
 * It delegates network operations to client-side controllers and implements
 * the TaskListener callback to refresh the table after server push updates.
 * UI changes triggered by asynchronous responses are scheduled on the
 * JavaFX Application Thread using Platform.runLater.
 */
public class LogisticsView extends TaskListener {  // extends TaskListener so the controller can push updates to this screen (Observer)

    /** The three statuses the prototype allows (assignment Part B). */
    private static final List<ResourceStatus> PROTOTYPE_STATUSES =  // the three statuses offered in the ComboBox
            List.of(ResourceStatus.AVAILABLE, ResourceStatus.RESERVED, ResourceStatus.OUT_OF_SERVICE);
    /** Formats the timestamp shown after each live synchronization. */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    /** Controls the client connection, including logout on window close. */
    private final ClientAuthController authController;
    /** Delegates equipment loading and update requests to the server. */
    private final ClientResourceController resourceController;
    /** Server address displayed in the connection indicator. */
    private final String serverInfo;
    /** Observable rows backing the equipment table. */
    private final ObservableList<Equipment> equipmentData = FXCollections.observableArrayList();  // table rows; the TableView redraws automatically when this list changes

    private TableView<Equipment> equipmentTable;
    private ComboBox<ResourceStatus> statusComboBox;
    private TextField stationIdField;
    private Label selectedItemLabel;
    private Label alertBannerLabel;
    private Label lastSyncLabel;

    /**
     * Creates the logistics screen and its resource controller.
     *
     * @param authController controller managing the client connection
     * @param serverInfo server address text shown in the screen header
     */
    public LogisticsView(ClientAuthController authController, String serverInfo) {
        this.authController = authController;
        this.resourceController = authController.createResourceController(this);  // controller that sends requests and listens for server pushes
        this.serverInfo = serverInfo;
    }

    /**
     * Builds and displays the equipment management screen.
     *
     * Configures table columns, user controls, selection behavior and event
     * handlers, then requests an initial load of equipment from the server.
     *
     * @param stage the JavaFX stage used to display this screen
     */
    public void show(Stage stage) {
        Label headerLabel = new Label("CrisisSync - Live Equipment & Resource Control");
        headerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label connLabel = new Label("Connected to: " + serverInfo);
        connLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");

        lastSyncLabel = new Label("");
        lastSyncLabel.setStyle("-fx-text-fill: #475569;");

        Button reloadButton = new Button("Reload Data");
        reloadButton.setOnAction(e -> clickReload());  // Reload Data asks the server for the full list again

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);  // spacer pushes the sync/connection labels to the right
        HBox topBar = new HBox(15, headerLabel, spacer, lastSyncLabel, connLabel, reloadButton);
        topBar.setAlignment(Pos.CENTER_LEFT);

        alertBannerLabel = new Label("Ready. Select an equipment row below to update or reserve.");  // green/red banner for success and conflict messages
        alertBannerLabel.setMaxWidth(Double.MAX_VALUE);
        alertBannerLabel.setPadding(new Insets(10, 14, 10, 14));
        alertBannerLabel.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; "
                + "-fx-font-weight: bold; -fx-background-radius: 6;");

        equipmentTable = new TableView<>(equipmentData);  // the table is bound to equipmentData
        equipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Lambda cell value factories (exercise 6 style, no PropertyValueFactory)
        TableColumn<Equipment, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getResourceId()));  // each column reads one getter of the Equipment row
        TableColumn<Equipment, String> typeCol = new TableColumn<>("Equipment Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getType())));
        TableColumn<Equipment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStatus())));
        TableColumn<Equipment, Integer> stationCol = new TableColumn<>("Station ID");
        stationCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCurrentStationId()));
        TableColumn<Equipment, Integer> hoursCol = new TableColumn<>("Engine Hours");
        hoursCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEngineHours()));
        TableColumn<Equipment, String> updatedCol = new TableColumn<>("Last Status Update");
        updatedCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFormattedLastUpdate()));
        TableColumn<Equipment, Integer> versionCol = new TableColumn<>("Version");
        versionCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVersion()));  // version shows how many times the row was updated
        equipmentTable.getColumns().add(idCol);
        equipmentTable.getColumns().add(typeCol);
        equipmentTable.getColumns().add(statusCol);
        equipmentTable.getColumns().add(stationCol);
        equipmentTable.getColumns().add(hoursCol);
        equipmentTable.getColumns().add(updatedCol);
        equipmentTable.getColumns().add(versionCol);

        selectedItemLabel = new Label("Selected Equipment: None");
        selectedItemLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        statusComboBox = new ComboBox<>(FXCollections.observableArrayList(PROTOTYPE_STATUSES));  // ComboBox with Available / Reserved / OutOfService
        statusComboBox.setPromptText("Select Status");

        stationIdField = new TextField();
        stationIdField.setPromptText("New Station ID");
        stationIdField.setPrefWidth(120);

        Button updateButton = new Button("Update / Reserve Equipment");
        updateButton.setStyle("-fx-background-color: #0284c7; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 7 16;");

        equipmentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {  // fill the edit fields when the user selects a row
            if (newSel != null) {
                selectedItemLabel.setText("Selected: #" + newSel.getResourceId() + " (" + newSel.getType()
                        + ") [v" + newSel.getVersion() + "]");
                statusComboBox.setValue(newSel.getStatus());
                stationIdField.setText(String.valueOf(newSel.getCurrentStationId()));
            }
        });

        updateButton.setOnAction(e -> onUpdateButton());  // Update / Reserve button sends the request

        HBox controlsBox = new HBox(12, selectedItemLabel, new Label("New Status:"), statusComboBox,
                new Label("Station ID:"), stationIdField, updateButton);
        controlsBox.setAlignment(Pos.CENTER_LEFT);
        controlsBox.setPadding(new Insets(12));
        controlsBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; "
                + "-fx-border-radius: 6; -fx-background-radius: 6;");

        VBox root = new VBox(14, topBar, alertBannerLabel, equipmentTable, controlsBox);  // page layout: top bar, banner, table, edit controls
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f1f5f9;");
        VBox.setVgrow(equipmentTable, Priority.ALWAYS);  // the table takes all remaining height

        stage.setOnCloseRequest(event -> authController.logout());  // closing the window disconnects from the server (server shows DISCONNECTED)
        stage.setTitle("CrisisSync - Client Workstation");
        stage.setScene(new Scene(root, 980, 560));  // 980x560 main window
        stage.show();

        clickReload(); // first load of the table
    }

    /**
     * Requests the latest equipment list from the server.
     *
     * The request is asynchronous. If it fails, an error banner is shown
     * on the JavaFX Application Thread.
     */
    public void clickReload() {
        resourceController.loadResources().exceptionally(error -> {  // async request; the table is filled by refreshBoard when the reply arrives
            Platform.runLater(() -> showConflictAlert("Could not load data: " + rootMessage(error)));  // UI changes must run on the JavaFX thread
            return null;
        });
    }

    /**
     * Requests a change to an equipment item's status and station.
     *
     * The server response is handled asynchronously and the result is
     * displayed on the JavaFX Application Thread.
     *
     * @param equipmentId identifier of the equipment to update
     * @param status requested equipment status
     * @param stationId requested station identifier
     */
    public void clickUpdateEquipment(int equipmentId, ResourceStatus status, int stationId) {
        resourceController.updateEquipment(equipmentId, status, stationId)  // the server decides success or conflict (row lock in MySQL)
                .whenComplete((result, error) -> Platform.runLater(() -> showResult(result, error)));  // show the result on the JavaFX thread
    }

    /**
     * Refreshes the equipment table after a resource update is received.
     *
     * Schedules the table and last-sync label changes on the JavaFX thread.
     * Ignores null updates or updates arriving before the table is initialized.
     *
     * @param update latest equipment snapshot delivered to the listener
     */
    @Override
    public void refreshBoard(StatusUpdate update) {  // called by the controller on every RESOURCES_UPDATED push from the server
        if (update == null) {
            return;
        }
        Platform.runLater(() -> {  // pushes arrive on a network thread; move to the JavaFX thread
            if (equipmentTable == null) {
                return; // a push arrived before the screen was built; the first load will fill the table
            }
            updateTableData(update.getResources());  // replace the table contents with the server's current data
            lastSyncLabel.setText("Last sync: " + LocalTime.now().format(TIME));  // show when the screen was last synchronized
        });
    }

    // ---------------- Private helpers (screen only) ----------------
    /**
     * Validates the selected row, status and station before requesting an update.
     * Displays an error message when required input is missing or invalid.
     */
    private void onUpdateButton() {
        Equipment selected = equipmentTable.getSelectionModel().getSelectedItem();  // the row the user selected in the table
        if (selected == null) {
            showConflictAlert("Please select an equipment item from the table first.");
            return;
        }
        ResourceStatus newStatus = statusComboBox.getValue();
        if (newStatus == null) {
            showConflictAlert("Please choose a status.");
            return;
        }
        int newStationId;
        try {
            newStationId = Integer.parseInt(stationIdField.getText().trim());  // station ID must be a number
        } catch (NumberFormatException ex) {
            showConflictAlert("Station ID must be a valid integer.");
            return;
        }
        clickUpdateEquipment(selected.getResourceId(), newStatus, newStationId);  // validated input goes to the controller
    }

    /**
     * Displays the outcome of an equipment update request.
     *
     * @param result outcome returned by ClientResourceController when the request completed normally
     * @param error asynchronous failure, if one occurred
     */
    private void showResult(ReservationResult result, Throwable error) {
        if (error != null) {
            showConflictAlert("Request failed: " + rootMessage(error));
        } else if (result.isSuccess()) {  // green banner: this client won the update
            showSuccessAlert(result.getMessage());
        } else {
            showConflictAlert(result.getMessage());  // red banner: another client reserved it first (conflict)
        }
    }

    /**
     * Replaces the displayed equipment rows with the newest snapshot.
     * Attempts to preserve the previously selected equipment by its ID.
     *
     * @param updatedList current equipment items received from the server
     */
    private void updateTableData(List<Equipment> updatedList) {
        Equipment currentSel = equipmentTable.getSelectionModel().getSelectedItem();
        Integer selectedId = (currentSel != null) ? currentSel.getResourceId() : null;  // remember the selected row before refreshing
        equipmentData.setAll(updatedList);  // update all rows at once
        if (selectedId != null) {
            for (Equipment item : equipmentData) {
                if (item.getResourceId() == selectedId) {
                    equipmentTable.getSelectionModel().select(item);  // select the same item again after the refresh
                    break;
                }
            }
        }
    }

    /**
     * Displays a green banner after a successful operation.
     *
     * @param message success message shown to the user
     */
    private void showSuccessAlert(String message) {
        alertBannerLabel.setText("SUCCESS: " + message);
        alertBannerLabel.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-border-color: #86efac; "
                + "-fx-border-radius: 6; -fx-background-radius: 6; -fx-font-weight: bold;");
    }

    /**
     * Displays a green banner after a successful operation.
     *
     * @param message success message shown to the user
     */
    private void showConflictAlert(String message) {
        alertBannerLabel.setText(message);
        alertBannerLabel.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-border-color: #fca5a5; "
                + "-fx-border-radius: 6; -fx-background-radius: 6; -fx-font-weight: bold;");
    }

    /**
     * Unwraps nested exceptions to obtain the underlying error message.
     *
     * @param error exception raised during asynchronous processing
     * @return message of the deepest nested exception
     */
    private String rootMessage(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage();
    }
}
