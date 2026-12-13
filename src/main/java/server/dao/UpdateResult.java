package server.dao;

import common.entity.Equipment;

/**
 * The result of an update attempt in EquipmentDAO.
 *
 * @param outcome SUCCESS, CONFLICT or NOT_FOUND
 * @param updated the equipment item after the update (only when outcome is SUCCESS)
 * @param message a short explanation that can be shown to the user and written to the server log
 */
public record UpdateResult(Outcome outcome, Equipment updated, String message) {

    public enum Outcome {
        SUCCESS,
        CONFLICT,
        NOT_FOUND
    }
}
