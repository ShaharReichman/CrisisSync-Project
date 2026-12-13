package common.protocol;

/**
 * Messages the server pushes to ALL connected clients (class diagram: enum PushType).
 * The prototype implements only RESOURCES_UPDATED (live sync).
 */
public enum PushType {
    RESOURCES_UPDATED
}
