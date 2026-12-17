package server.control;

import common.entity.Equipment;
import common.entity.ReservationResult;
import common.entity.StatusUpdate;
import common.protocol.ActionType;
import common.protocol.PushType;
import il.ac.braude.ocsfplus.protocol.MessageEnvelope;
import il.ac.braude.ocsfplus.server.EnhancedServer;
import ocsf.server.ConnectionToClient;
import server.dao.DatabaseConfig;

import java.net.InetAddress;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The CrisisSync server (class diagram: CrisisSyncServer extends EnhancedServer).
 * - Receives client requests; every client is handled on its own server thread.
 * - Delegates resource requests to ResourceController.
 * - After a successful update, pushes the new state to ALL connected clients (live sync).
 * - Reports connections and events to the server screen through ServerEventListener.
 */
public class CrisisSyncServer extends EnhancedServer {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    /** Handles resource-related business operations. */
    private final ResourceController resourceController = new ResourceController();
    /** Receives server events and forwards them to the monitoring UI. */
    private final ServerEventListener listener;
    /** IP address of every client, kept so it can still be shown after the client disconnects. */
    private final Map<String, String[]> clientAddresses = new ConcurrentHashMap<>();

    /**
     * Creates the server and registers one request handler for every client action type.
     * The server does not accept clients until {@code listen()} is called.
     *
     * @param port     the TCP port the server listens on (entered by the operator, default 5555)
     * @param listener the server screen that receives connection events and log lines (Observer)
     */
    public CrisisSyncServer(int port, ServerEventListener listener) {
        super(port);
        this.listener = listener;
        registerHandler(ActionType.GET_RESOURCES, this::handleGetResources);
        registerHandler(ActionType.UPDATE_EQUIPMENT, this::handleUpdateEquipment);
    }

    /**
     * Passes the database password entered by the server operator to the data layer.
     * Called once at startup, so the server screen (boundary) never accesses server.dao directly.
     *
     * @param password the MySQL password typed in the startup dialog
     */
    public static void configureDatabase(String password) {
        DatabaseConfig.configurePassword(password);
    }

    // ---------------- Request handlers ----------------

    /**
     * READ: sends the full equipment table to the requesting client.
     *
     * @param request the GET_RESOURCES request envelope
     * @param client  the connection of the requesting client
     * @return an OK response with the current equipment list
     * @throws Exception if the database cannot be read
     */
    private MessageEnvelope handleGetResources(MessageEnvelope request, ConnectionToClient client) throws Exception {
        List<Equipment> resources = resourceController.getAllResources();
        log(who(client) + " READ: SELECT * FROM Equipment -> " + resources.size() + " rows");
        return MessageEnvelope.ok(request, new StatusUpdate(resources));
    }

    /**
     * WRITE: tries to update one equipment item inside a locked transaction.
     * On success, the new state is pushed to ALL connected clients with
     * {@code sendToAllClients(...)} (RESOURCES_UPDATED), so every screen refreshes without polling.
     * On a conflict, only the requesting client gets a CONFLICT response.
     *
     * @param request the UPDATE_EQUIPMENT request envelope; its payload is the requested Equipment
     * @param client  the connection of the requesting client
     * @return OK with the new state, CONFLICT if the item is already taken, or BAD_REQUEST if data is missing
     * @throws Exception if the database cannot be updated
     */
    private MessageEnvelope handleUpdateEquipment(MessageEnvelope request, ConnectionToClient client)
            throws Exception {
        Equipment requested = request.payloadAs(Equipment.class);
        if (requested == null) {
            return MessageEnvelope.badRequest(request, "Missing equipment data in the request.");
        }

        String who = who(client);
        log(who + " WRITE request: Equipment #" + requested.getResourceId() + " -> " + requested.getStatus()
                + ", station " + requested.getCurrentStationId() + " - trying to lock the row");

        ReservationResult result = resourceController.updateEquipment(requested.getResourceId(),
                requested.getStatus(), requested.getCurrentStationId(), workstationNumber(client));

        if (!result.isSuccess()) {
            log(who + " BLOCKED (conflict): transaction rolled back. " + result.getMessage());
            return MessageEnvelope.conflict(request, result.getMessage());
        }

        log(who + " WON the lock: UPDATE committed. " + result.getMessage());
        StatusUpdate update = new StatusUpdate(resourceController.getAllResources());
        sendToAllClients(MessageEnvelope.push(PushType.RESOURCES_UPDATED, update)); // inherited from AbstractServer
        int delivered = getSessionManager().getConnectedCount();
        log("Broadcast: RESOURCES_UPDATED sent to " + delivered + " connected clients (sendToAllClients)");
        return MessageEnvelope.ok(request, update);
    }

    // ---------------- Connection monitoring ----------------

    /**
     * Called by the OCSF layer when a new client connects.
     * Stores the client's IP address and host name and shows the client as CONNECTED on the server screen.
     *
     * @param clientId the id given by the session manager, for example "CLIENT-2"
     * @param client   the new client connection
     */
    @Override
    protected void onClientConnected(String clientId, ConnectionToClient client) {
        InetAddress address = client.getInetAddress();
        String ip = (address != null) ? address.getHostAddress() : "unknown";
        String host = (address != null) ? address.getHostName() : "unknown";
        clientAddresses.put(clientId, new String[]{ip, host});
        listener.showClientStatus(clientId, ip, host, ConnectionStatus.CONNECTED);
        log(clientId + " (" + ip + ") CONNECTED, host " + host);
    }

    /**
     * Called by the OCSF layer when a client disconnects or its connection fails.
     * Shows the client as DISCONNECTED, using the address saved when it connected.
     *
     * @param clientId the id of the client that disconnected
     * @param client   the closed client connection
     * @param reason   why the connection ended
     */
    @Override
    protected void onClientDisconnected(String clientId, ConnectionToClient client, String reason) {
        String[] address = clientAddresses.getOrDefault(clientId, new String[]{"unknown", "unknown"});
        listener.showClientStatus(clientId, address[0], address[1], ConnectionStatus.DISCONNECTED);
        log(clientId + " (" + address[0] + ") DISCONNECTED (" + reason + ")");
    }

    /**
     * Called by OCSF when the server starts listening.
     * Also checks the database connection once, so a wrong password or a stopped MySQL
     * is shown on the server screen immediately.
     */
    @Override
    protected void serverStarted() {
        log("Server started, listening on port " + getPort());
        try {
            int rows = resourceController.getAllResources().size();
            log("Database connected: crisissync_proto (" + rows + " equipment rows)");
        } catch (Exception ex) {
            log("Database connection FAILED: " + ex.getMessage() + " - check DatabaseConfig and MySQL");
        }
    }

    /** Called by OCSF when the server stops accepting new clients. */
    @Override
    protected void serverStopped() {
        log("Server stopped listening for new clients");
    }

    // ---------------- Helpers ----------------

    /** "CLIENT-2 (172.20.10.5)" - used in the log to show which client won or was blocked. */
    private String who(ConnectionToClient client) {
        String clientId = getSessionManager().getClientId(client);
        String[] address = (clientId != null) ? clientAddresses.get(clientId) : null;
        return (clientId != null ? clientId : "UNKNOWN-CLIENT") + " (" + (address != null ? address[0] : "?") + ")";
    }

    /**
     * Extracts the workstation number from the client ID.
     * In this prototype, CLIENT-3 maps to officer ID 3.
     * Returns 0 if the client ID cannot be parsed.
     *
     * @param client the client connection
     * @return the workstation number, or 0 if parsing fails
     */
    private int workstationNumber(ConnectionToClient client) {
        String clientId = getSessionManager().getClientId(client);
        try {
            return Integer.parseInt(clientId.substring(clientId.lastIndexOf('-') + 1));
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    /**
     * Writes one time-stamped line to the console and to the server screen's log.
     *
     * @param text the event to log
     */
    private void log(String text) {
        String line = "[" + LocalTime.now().format(TIME) + "] " + text;
        System.out.println(line);
        listener.appendLog(line);
    }
}
