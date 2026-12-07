package common.protocol;

import common.entity.Equipment;
import java.io.Serializable;
import java.util.List;

public class CrisisSyncMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ActionType {
        GET_ALL_EQUIPMENT,
        EQUIPMENT_LIST_RESPONSE,
        UPDATE_EQUIPMENT_REQUEST,
        UPDATE_SUCCESS_BROADCAST,
        UPDATE_CONFLICT_ERROR
    }

    private ActionType action;
    private List<Equipment> equipmentList;
    private Equipment targetEquipment;
    private String messageText;

    public CrisisSyncMessage(ActionType action) {
        this.action = action;
    }

    public CrisisSyncMessage(ActionType action, Equipment targetEquipment) {
        this.action = action;
        this.targetEquipment = targetEquipment;
    }

    public CrisisSyncMessage(ActionType action, List<Equipment> equipmentList, String messageText) {
        this.action = action;
        this.equipmentList = equipmentList;
        this.messageText = messageText;
    }

    public ActionType getAction() { return action; }
    public List<Equipment> getEquipmentList() { return equipmentList; }
    public Equipment getTargetEquipment() { return targetEquipment; }
    public String getMessageText() { return messageText; }
}