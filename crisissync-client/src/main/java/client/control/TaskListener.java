package client.control;

import common.entity.StatusUpdate;

/**
 * Observer: a client controller notifies the screens through it when new data arrives
 * (class diagram: abstract class TaskListener). Screens extend it, so client.control
 * never depends on client.boundary or on JavaFX.
 *
 * Note: refreshBoard is called from a background thread (OCSF reader / CompletableFuture),
 * so the screen must update itself through Platform.runLater.
 */
public abstract class TaskListener {

    public abstract void refreshBoard(StatusUpdate update);
}
