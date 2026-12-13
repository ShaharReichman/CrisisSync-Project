package client.boundary;

import client.control.ClientAuthController;
import client.control.ClientResourceController;
import client.control.TaskListener;
import common.entity.Equipment;
import common.entity.ResourceStatus;
import common.entity.StatusUpdate;
import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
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
 * Equipment screen of the logistics officer (class diagram: LogisticsView extends TaskListener).
 * - Table of ALL equipment items from the server.
 * - Update: select a row, choose a status from a closed list and type a new station.
 * - Live sync: refreshBoard is called whenever the server pushes RESOURCES_UPDATED.
 *
 * Talks only to client.control. Every screen change from a background thread goes through Platform.runLater.
 */
public class LogisticsView extends TaskListener {

    /** The three statuses the prototype allows (assignment Part B). */
    private static final List<ResourceStatus> PROTOTYPE_STATUSES =
            List.of(ResourceStatus.AVAILABLE, ResourceStatus.RESERVED, ResourceStatus.OUT_OF_SERVICE);

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ClientAuthController authController;
    private final ClientResourceController resourceController;
    private final String serverInfo;
    private final ObservableList<Equipment> equipmentData = FXCollections.observableArrayList();

    private TableView<Equipment> equipmentTable;
    private ComboBox<ResourceStatus> statusComboBox;
    private TextField stationIdField;
    private Label selectedItemLabel;
    private Label alertBannerLabel;
    private Label lastSyncLabel;

    public LogisticsView(ClientAuthController authController, EnhancedClient client, String serverInfo) {
        this.authController = authController;
        this.resourceController = new ClientResourceController(client, this);
        this.serverInfo = serverInfo;
    }

    public void show(Stage stage) {
        Label headerLabel = new Label("CrisisSync - Live Equipment & Resource Control");
        headerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label connLabel = new Label("Connected to: " + serverInfo);
        connLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");

        lastSyncLabel = new Label("");
        lastSyncLabel.setStyle("-fx-text-fill: #475569;");

        Button reloadButton = new Button("Reload Data");
        reloadButton.setOnAction(e -> clickReload());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(15, headerLabel, spacer, lastSyncLabel, connLabel, reloadButton);
        topBar.setAlignment(Pos.CENTER_LEFT);

        alertBannerLabel = new Label("Ready. Select an equipment row below to update or reserve.");
        alertBannerLabel.setMaxWidth(Double.MAX_VALUE);
        alertBannerLabel.setPadding(new Insets(10, 14, 10, 14));
        alertBannerLabel.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; "
                + "-fx-font-weight: bold; -fx-background-radius: 6;");

        equipmentTable = new TableView<>(equipmentData);
        equipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Lambda cell value factories (exercise 6 style, no PropertyValueFactory)
        TableColumn<Equipment, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getResourceId()));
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
        versionCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getVersion()));
        equipmentTable.getColumns().add(idCol);
        equipmentTable.getColumns().add(typeCol);
        equipmentTable.getColumns().add(statusCol);
        equipmentTable.getColumns().add(stationCol);
        equipmentTable.getColumns().add(hoursCol);
        equipmentTable.getColumns().add(updatedCol);
        equipmentTable.getColumns().add(versionCol);

        selectedItemLabel = new Label("Selected Equipment: None");
        selectedItemLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        statusComboBox = new ComboBox<>(FXCollections.observableArrayList(PROTOTYPE_STATUSES));
        statusComboBox.setPromptText("Select Status");

        stationIdField = new TextField();
        stationIdField.setPromptText("New Station ID");
        stationIdField.setPrefWidth(120);

        Button updateButton = new Button("Update / Reserve Equipment");
        updateButton.setStyle("-fx-background-color: #0284c7; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 7 16;");

        equipmentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedItemLabel.setText("Selected: #" + newSel.getResourceId() + " (" + newSel.getType()
                        + ") [v" + newSel.getVersion() + "]");
                statusComboBox.setValue(newSel.getStatus());
                stationIdField.setText(String.valueOf(newSel.getCurrentStationId()));
            }
        });

        updateButton.setOnAction(e -> onUpdateButton());

        HBox controlsBox = new HBox(12, selectedItemLabel, new Label("New Status:"), statusComboBox,
                new Label("Station ID:"), stationIdField, updateButton);
        controlsBox.setAlignment(Pos.CENTER_LEFT);
        controlsBox.setPadding(new Insets(12));
        controlsBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; "
                + "-fx-border-radius: 6; -fx-background-radius: 6;");

        VBox root = new VBox(14, topBar, alertBannerLabel, equipmentTable, controlsBox);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f1f5f9;");
        VBox.setVgrow(equipmentTable, Priority.ALWAYS);

        stage.setOnCloseRequest(event -> authController.logout());
        stage.setTitle("CrisisSync - Client Workstation");
        stage.setScene(new Scene(root, 980, 560));
        stage.show();

        clickReload(); // first load of the table
    }

    /** "Reload Data" button: asks the server for the full equipment table. */
    public void clickReload() {
        resourceController.loadResources().exceptionally(error -> {
            Platform.runLater(() -> showConflictAlert("Could not load data: " + rootMessage(error)));
            return null;
        });
    }

    /** "Update / Reserve Equipment" button: sends the update without freezing the screen. */
    public void clickUpdateEquipment(int equipmentId, ResourceStatus status, int stationId) {
        resourceController.updateEquipment(equipmentId, status, stationId)
                .whenComplete((response, error) -> Platform.runLater(() -> showResult(equipmentId, response, error)));
    }

    /** Live sync (TaskListener): called from a background thread with the newest resource state. */
    @Override
    public void refreshBoard(StatusUpdate update) {
        if (update == null) {
            return;
        }
        Platform.runLater(() -> {
            if (equipmentTable == null) {
                return; // a push arrived before the screen was built; the first load will fill the table
            }
            updateTableData(update.getResources());
            lastSyncLabel.setText("Last sync: " + LocalTime.now().format(TIME));
        });
    }

    // ---------------- Private helpers (screen only) ----------------

    private void onUpdateButton() {
        Equipment selected = equipmentTable.getSelectionModel().getSelectedItem();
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
            newStationId = Integer.parseInt(stationIdField.getText().trim());
        } catch (NumberFormatException ex) {
            showConflictAlert("Station ID must be a valid integer.");
            return;
        }
        clickUpdateEquipment(selected.getResourceId(), newStatus, newStationId);
    }

    private void showResult(int equipmentId, MessageEnvelope response, Throwable error) {
        if (error != null) {
            showConflictAlert("Request failed: " + rootMessage(error));
        } else if (response.isOk()) {
            showSuccessAlert("Equipment #" + equipmentId + " updated successfully.");
        } else {
            showConflictAlert(response.getStatus() + ": " + response.getErrorMessage());
        }
    }

    /** Replaces the table rows and keeps the selected row selected. */
    private void updateTableData(List<Equipment> updatedList) {
        Equipment currentSel = equipmentTable.getSelectionModel().getSelectedItem();
        Integer selectedId = (currentSel != null) ? currentSel.getResourceId() : null;
        equipmentData.setAll(updatedList);
        if (selectedId != null) {
            for (Equipment item : equipmentData) {
                if (item.getResourceId() == selectedId) {
                    equipmentTable.getSelectionModel().select(item);
                    break;
                }
            }
        }
    }

    private void showSuccessAlert(String message) {
        alertBannerLabel.setText("SUCCESS: " + message);
        alertBannerLabel.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-border-color: #86efac; "
                + "-fx-border-radius: 6; -fx-background-radius: 6; -fx-font-weight: bold;");
    }

    private void showConflictAlert(String message) {
        alertBannerLabel.setText(message);
        alertBannerLabel.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-border-color: #fca5a5; "
                + "-fx-border-radius: 6; -fx-background-radius: 6; -fx-font-weight: bold;");
    }

    private String rootMessage(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage();
    }
}
