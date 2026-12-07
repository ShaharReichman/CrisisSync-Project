package client.control;

import client.boundary.ClientDashboardView;
import common.entity.Equipment;
import il.ac.braude.ocsfplus.client.EnhancedClient;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.protocol.ResponseStatus;
import javafx.application.Platform;

import java.util.Arrays;
import java.util.List;

public class ClientController {

    public enum EquipmentAction {
        GET_ALL_EQUIPMENT,
        UPDATE_EQUIPMENT,
        EQUIPMENT_UPDATED_PUSH
    }

    private final EnhancedClient client;
    private ClientDashboardView dashboardView;

    public ClientController(String host, int port) {
        this.client = new EnhancedClient(host, port);
        registerListeners();
    }

    public void setDashboardView(ClientDashboardView dashboardView) {
        this.dashboardView = dashboardView;
    }

    public void connectToServer() throws Exception {
        client.connect();
    }

    public void disconnectFromServer() {
        try {
            client.disconnect();
        } catch (Exception ignored) {
        }
    }

    private void registerListeners() {
        client.onPush(EquipmentAction.EQUIPMENT_UPDATED_PUSH, envelope -> {
            List<Equipment> updatedList = extractEquipmentList(envelope);
            String info = (envelope.message() != null && !envelope.message().isBlank())
                    ? envelope.message()
                    : "Live Sync: Equipment table updated by server broadcast.";

            Platform.runLater(() -> {
                if (dashboardView != null) {
                    if (updatedList != null) {
                        dashboardView.updateTableData(updatedList);
                    }
                    dashboardView.showSuccessAlert(info);
                }
            });
        });
    }

    public void requestAllEquipment() {
        new Thread(() -> {
            try {
                MessageEnvelope response = client.sendRequestSync(
                        EquipmentAction.GET_ALL_EQUIPMENT,
                        null,
                        5
                );
                if (response != null && response.getStatus() == ResponseStatus.OK) {
                    List<Equipment> list = extractEquipmentList(response);
                    Platform.runLater(() -> {
                        if (dashboardView != null && list != null) {
                            dashboardView.updateTableData(list);
                        }
                    });
                } else {
                    String err = (response != null && response.message() != null)
                            ? response.message()
                            : "Failed to load equipment list from server.";
                    notifyError(err);
                }
            } catch (Exception e) {
                notifyError("Communication error while fetching equipment: " + e.getMessage());
            }
        }).start();
    }

    public void sendUpdateEquipmentRequest(Equipment updatedItem) {
        new Thread(() -> {
            try {
                MessageEnvelope response = client.sendRequestSync(
                        EquipmentAction.UPDATE_EQUIPMENT,
                        updatedItem,
                        5
                );

                if (response != null && response.getStatus() == ResponseStatus.OK) {
                    List<Equipment> list = extractEquipmentList(response);
                    String successMsg = (response.message() != null && !response.message().isBlank())
                            ? response.message()
                            : "Equipment #" + updatedItem.getEquipmentId() + " updated successfully.";

                    Platform.runLater(() -> {
                        if (dashboardView != null) {
                            if (list != null) {
                                dashboardView.updateTableData(list);
                            }
                            dashboardView.showSuccessAlert(successMsg);
                        }
                    });
                } else {
                    List<Equipment> latestList = (response != null) ? extractEquipmentList(response) : null;
                    String conflictMsg = (response != null && response.message() != null && !response.message().isBlank())
                            ? response.message()
                            : "CONFLICT ALERT: Equipment #" + updatedItem.getEquipmentId() + " was already modified (version mismatch / race condition).";

                    Platform.runLater(() -> {
                        if (dashboardView != null) {
                            if (latestList != null) {
                                dashboardView.updateTableData(latestList);
                            }
                            dashboardView.showConflictAlert(conflictMsg);
                        }
                    });
                }
            } catch (Exception e) {
                notifyError("Failed to send update request: " + e.getMessage());
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    private List<Equipment> extractEquipmentList(MessageEnvelope envelope) {
        if (envelope == null) {
            return null;
        }
        Object payload = envelope.payload();
        if (payload instanceof List<?> rawList) {
            return (List<Equipment>) rawList;
        }
        if (payload instanceof Equipment[] arr) {
            return Arrays.asList(arr);
        }
        return null;
    }

    private void notifyError(String message) {
        Platform.runLater(() -> {
            if (dashboardView != null) {
                dashboardView.showConflictAlert(message);
            }
        });
    }
}