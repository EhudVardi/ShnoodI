package com.shnoodi.game.common.events;

import java.util.EventListener;
import java.util.Vector;

/**
 * Per-instance typed event dispatcher. Replaces the repeated
 * Vector<EventListener> + cast + iterate pattern.
 *
 * @param <L> listener interface (e.g. IEventListenerPressButton)
 * @param <E> event class    (e.g. EventClassGameController)
 */
public class EventBus<L extends EventListener, E> {

    @FunctionalInterface
    public interface Dispatcher<L, E> {
        void dispatch(L listener, E event);
    }

    private final Vector<L> listeners = new Vector<>();

    public synchronized void subscribe(L listener) {
        listeners.add(listener);
    }

    public synchronized void unsubscribe(L listener) {
        listeners.remove(listener);
    }

    public synchronized void publish(E event, Dispatcher<L, E> dispatcher) {
        // Snapshot to avoid ConcurrentModificationException if a handler unsubscribes
        for (L listener : new Vector<>(listeners)) {
            dispatcher.dispatch(listener, event);
        }
    }
}
