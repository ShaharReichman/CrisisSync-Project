package client.control;

import common.entity.StatusUpdate;

/**
 * Defines an observer for resource updates in the CrisisSync client.
 *
 * Provides an abstraction that allows client controllers to notify
 * user interface components when updated resource data is received.
 *
 * Concrete subclasses, such as LogisticsView, implement refreshBoard
 * to display the latest resource information.
 *
 * This abstraction keeps the client control layer independent
 * of JavaFX and the client boundary layer.
 *
 * Notifications may originate from background threads.
 * Implementations that update JavaFX components must ensure
 * that UI changes are executed on the JavaFX Application Thread.
 */
public abstract class TaskListener {  // Observer: the screen implements this; the controller depends only on it

    /**
     * Notifies the observer that new resource data is available.
     *
     * Implementations should refresh their displayed resources
     * using the provided status update.
     *
     * @param update the latest resource information received from the server
     */
    public abstract void refreshBoard(StatusUpdate update);  // called on every update from the server
}
