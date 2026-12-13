package server.control;

import common.entity.Equipment;
import common.protocol.EquipmentAction;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.server.EnhancedServer;
import ocsf.server.ConnectionToClient;
import server.dao.EquipmentDAO;
import server.dao.UpdateResult;

import java.net.InetAddress;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The CrisisSync prototype server.
 * - Receives requests from the clients (each client runs on its own server thread).
 * - Uses EquipmentDAO for every database access.
 * - After a successful update, broadcasts the new table to ALL connected clients.
 * - Reports connections and events to the server screen through ServerEventListener.
 */
public class CrisisSyncServer extends EnhancedServer {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final EquipmentDAO equipmentDao;
    private final ServerEventListener listener;
    private final Map<String, ClientInfo> clients = new ConcurrentHashMap<>();

    public CrisisSyncServer(int port, EquipmentDAO equipmentDao, ServerEventListener listener) {
        super(port);
        this.equipmentDao = equipmentDao;
        this.listener = listener;
        registerHandler(EquipmentAction.GET_ALL_EQUIPMENT, this::handleGetAllEquipment);
        registerHandler(EquipmentAction.UPDATE_EQUIPMENT, this::handleUpdateEquipment);
    }

    // ---------------- Request handlers ----------------

    /** READ: returns the full equipment table to the requesting client. */
    private MessageEnvelope handleGetAllEquipment(MessageEnvelope request, ConnectionToClient client)
            throws Exception {
        List<Equipment> list = equipmentDao.getAllEquipment();
        log(clientId(client) + " READ: SELECT * FROM Equipment -> " + list.size() + " rows");
        return MessageEnvelope.ok(request, MessageEnvelope.serializableList(list));
    }

    /** WRITE: tries to update one item; on success broadcasts the new table to everyone. */
    private MessageEnvelope handleUpdateEquipment(MessageEnvelope request, ConnectionToClient client)
            throws Exception {
        String who = clientId(client);
        Equipment requested = request.payloadAs(Equipment.class);
        if (requested == null) {
            return MessageEnvelope.badRequest(request, "Missing equipment data in the request.");
        }

        log(who + " WRITE request: Equipment #" + requested.getEquipmentId()
                + " -> " + requested.getStatus() + ", station " + requested.getCurrentStationId()
                + " (seen version " + requested.getVersion() + ") - trying to lock row");

        UpdateResult result = equipmentDao.updateEquipment(requested);

        switch (result.outcome()) {
            case SUCCESS -> {
                log(who + " WON the lock: UPDATE committed. " + result.message());
                List<Equipment> list = equipmentDao.getAllEquipment();
                int delivered = getSessionManager().broadcast(
                        MessageEnvelope.push(EquipmentAction.EQUIPMENT_UPDATED_PUSH,
                                MessageEnvelope.serializableList(list)));
                log("Broadcast: updated table sent to " + delivered + " connected clients (sendToAllClients)");
                return MessageEnvelope.ok(request, MessageEnvelope.serializableList(list));
            }
            case CONFLICT -> {
                log(who + " BLOCKED (conflict): transaction rolled back. " + result.message());
                return MessageEnvelope.conflict(request, result.message());
            }
            default -> {
                log(who + " request rejected: " + result.message());
                return MessageEnvelope.notFound(request, result.message());
            }
        }
    }

    // ---------------- Connection monitoring ----------------

    @Override
    protected void onClientConnected(String clientId, ConnectionToClient client) {
        InetAddress address = client.getInetAddress();
        String ip = (address != null) ? address.getHostAddress() : "unknown";
        String host = (address != null) ? address.getHostName() : "unknown";
        ClientInfo info = new ClientInfo(clientId, ip, host, ClientInfo.CONNECTED);
        clients.put(clientId, info);
        listener.onClientStatusChanged(info);
        log(clientId + " CONNECTED from " + ip + " (" + host + ")");
    }

    @Override
    protected void onClientDisconnected(String clientId, ConnectionToClient client, String reason) {
        ClientInfo old = clients.get(clientId);
        if (old == null) {
            return;
        }
        ClientInfo info = old.withStatus(ClientInfo.DISCONNECTED);
        clients.put(clientId, info);
        listener.onClientStatusChanged(info);
        log(clientId + " DISCONNECTED (" + reason + ")");
    }

    @Override
    protected void serverStarted() {
        log("Server started, listening on port " + getPort());
    }

    @Override
    protected void serverStopped() {
        log("Server stopped listening for new clients");
    }

    // ---------------- Helpers ----------------

    private String clientId(ConnectionToClient client) {
        String id = getSessionManager().getClientId(client);
        return (id != null) ? id : "UNKNOWN-CLIENT";
    }

    private void log(String text) {
        String line = "[" + LocalTime.now().format(TIME) + "] " + text;
        System.out.println(line);
        listener.onLog(line);
    }
}
