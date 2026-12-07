package client.boundary;

import client.control.ClientController;
import common.entity.Equipment;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class ClientDashboardView {

    private final ClientController controller;
    private final String serverInfo;
    private final ObservableList<Equipment> equipmentData = FXCollections.observableArrayList();

    private TableView<Equipment> equipmentTable;
    private ComboBox<String> statusComboBox;
    private TextField stationIdField;
    private Label selectedItemLabel;
    private Label alertBannerLabel;

    public ClientDashboardView(ClientController controller, String host, int port) {
        this.controller = controller;
        this.serverInfo = host + ":" + port;
    }

    public void show(Stage stage) {
        Label headerLabel = new Label("CrisisSync - Live Equipment & Resource Control");
        headerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label connLabel = new Label("Connected to: " + serverInfo);
        connLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");

        Button refreshBtn = new Button("Reload Data");
        refreshBtn.setOnAction(e -> controller.requestAllEquipment());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(15, headerLabel, spacer, connLabel, refreshBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        alertBannerLabel = new Label("Ready. Select an equipment row below to update or reserve.");
        alertBannerLabel.setMaxWidth(Double.MAX_VALUE);
        alertBannerLabel.setPadding(new Insets(10, 14, 10, 14));
        alertBannerLabel.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-background-radius: 6;");

        equipmentTable = new TableView<>(equipmentData);
        equipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Equipment, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("equipmentId"));

        TableColumn<Equipment, String> typeCol = new TableColumn<>("Equipment Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("equipmentType"));

        TableColumn<Equipment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<Equipment, Integer> stationCol = new TableColumn<>("Station ID");
        stationCol.setCellValueFactory(new PropertyValueFactory<>("currentStationId"));

        TableColumn<Equipment, Integer> hoursCol = new TableColumn<>("Engine Hours");
        hoursCol.setCellValueFactory(new PropertyValueFactory<>("engineHours"));

        TableColumn<Equipment, String> updatedCol = new TableColumn<>("Last Status Update");
        updatedCol.setCellValueFactory(new PropertyValueFactory<>("formattedLastUpdate"));

        TableColumn<Equipment, Integer> versionCol = new TableColumn<>("Version");
        versionCol.setCellValueFactory(new PropertyValueFactory<>("version"));

        equipmentTable.getColumns().addAll(idCol, typeCol, statusCol, stationCol, hoursCol, updatedCol, versionCol);

        selectedItemLabel = new Label("Selected Equipment: None");
        selectedItemLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll("Available", "Reserved", "OutOfService");
        statusComboBox.setPromptText("Select Status");

        stationIdField = new TextField();
        stationIdField.setPromptText("New Station ID");
        stationIdField.setPrefWidth(120);

        Button updateButton = new Button("Update / Reserve Equipment");
        updateButton.setStyle("-fx-background-color: #0284c7; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 7 16;");

        equipmentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedItemLabel.setText("Selected: #" + newSel.getEquipmentId() + " (" + newSel.getEquipmentType() + ") [v" + newSel.getVersion() + "]");
                statusComboBox.setValue(newSel.getStatus());
                stationIdField.setText(String.valueOf(newSel.getCurrentStationId()));
            }
        });

        updateButton.setOnAction(e -> handleUpdateAction());

        HBox controlsBox = new HBox(12,
                selectedItemLabel,
                new Label("New Status:"), statusComboBox,
                new Label("Station ID:"), stationIdField,
                updateButton
        );
        controlsBox.setAlignment(Pos.CENTER_LEFT);
        controlsBox.setPadding(new Insets(12));
        controlsBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox root = new VBox(14, topBar, alertBannerLabel, equipmentTable, controlsBox);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f1f5f9;");
        VBox.setVgrow(equipmentTable, Priority.ALWAYS);

        stage.setOnCloseRequest(event -> controller.disconnectFromServer());

        Scene scene = new Scene(root, 920, 560);
        stage.setTitle("CrisisSync - Client Workstation");
        stage.setScene(scene);
        stage.show();
    }

    private void handleUpdateAction() {
        Equipment selected = equipmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showConflictAlert("Please select an equipment item from the table first.");
            return;
        }

        String newStatus = statusComboBox.getValue();
        if (newStatus == null || newStatus.isBlank()) {
            showConflictAlert("Please choose a valid status.");
            return;
        }

        int newStationId;
        try {
            newStationId = Integer.parseInt(stationIdField.getText().trim());
        } catch (NumberFormatException ex) {
            showConflictAlert("Station ID must be a valid integer.");
            return;
        }

        Equipment requestPayload = new Equipment(
                selected.getEquipmentId(),
                selected.getEquipmentType(),
                newStatus,
                newStationId,
                selected.getEngineHours(),
                selected.getLastStatusUpdate(),
                selected.getVersion()
        );

        controller.sendUpdateEquipmentRequest(requestPayload);
    }

    public void updateTableData(List<Equipment> updatedList) {
        Integer selectedId = null;
        Equipment currentSel = equipmentTable.getSelectionModel().getSelectedItem();
        if (currentSel != null) {
            selectedId = currentSel.getEquipmentId();
        }

        equipmentData.setAll(updatedList);

        if (selectedId != null) {
            for (Equipment item : equipmentData) {
                if (item.getEquipmentId() == selectedId) {
                    equipmentTable.getSelectionModel().select(item);
                    break;
                }
            }
        }
    }

    public void showSuccessAlert(String message) {
        alertBannerLabel.setText("SUCCESS: " + message);
        alertBannerLabel.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-border-color: #86efac; -fx-border-radius: 6; -fx-background-radius: 6; -fx-font-weight: bold;");
    }

    public void showConflictAlert(String message) {
        alertBannerLabel.setText("CONFLICT / ERROR: " + message);
        alertBannerLabel.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-border-color: #fca5a5; -fx-border-radius: 6; -fx-background-radius: 6; -fx-font-weight: bold;");
    }
}