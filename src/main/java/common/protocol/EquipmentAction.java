package common.protocol;

/**
 * The message types that the client and the server exchange for equipment.
 * Shared by both sides, so the action names always match.
 */
public enum EquipmentAction {
    /** Client asks for the full equipment table. */
    GET_ALL_EQUIPMENT,
    /** Client asks to update / reserve one equipment item. */
    UPDATE_EQUIPMENT,
    /** Server pushes the updated table to all connected clients (live sync). */
    EQUIPMENT_UPDATED_PUSH
}
