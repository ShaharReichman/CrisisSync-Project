package common.protocol;

/**
 * Request types a client can send to the server (class diagram: enum ActionType).
 * The prototype implements only these two actions.
 */
public enum ActionType {
    /** Load all resources (the full equipment table). */
    GET_RESOURCES,
    /** Update / reserve one equipment item. */
    UPDATE_EQUIPMENT
}
