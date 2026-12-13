package server.control;

/**
 * What the server monitor shows about one client: its id, IP address, host name and connection status.
 */
public record ClientInfo(String clientId, String ipAddress, String hostName, String status) {

    public static final String CONNECTED = "CONNECTED";
    public static final String DISCONNECTED = "DISCONNECTED";

    public ClientInfo withStatus(String newStatus) {
        return new ClientInfo(clientId, ipAddress, hostName, newStatus);
    }
}
