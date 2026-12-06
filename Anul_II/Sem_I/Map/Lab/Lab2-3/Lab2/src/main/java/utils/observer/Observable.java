package utils.observer;

import utils.events.Event;

/**
 * An object that keeps a list of observers and notifies them when it changes (the subject of the Observer pattern)
 *
 * @param <E> the type of the events it sends
 */
public interface Observable<E extends Event> {
    // * subiectul, la noi service-ul

    /**
     * @param observer the observer that will be notified from now on
     */
    void addObserver(Observer<E> observer);

    /**
     * @param observer the observer that will not be notified anymore
     */
    void removeObserver(Observer<E> observer);

    /**
     * Calls update on every registered observer
     *
     * @param event the event sent to the observers
     */
    void notifyObservers(E event);
}
