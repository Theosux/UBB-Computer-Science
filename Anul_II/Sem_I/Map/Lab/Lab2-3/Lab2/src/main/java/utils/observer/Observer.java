package utils.observer;

import utils.events.Event;

/**
 * An object that wants to be told when an Observable changes (Observer pattern)
 *
 * @param <E> the type of the events it receives
 */
public interface Observer<E extends Event> {
    // * observatorul, la noi controllerul

    /**
     * Called by the Observable after every change
     *
     * @param event the event that describes the change
     */
    void update(E event);
}
