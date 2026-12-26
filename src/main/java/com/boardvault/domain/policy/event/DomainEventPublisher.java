package com.boardvault.domain.policy.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Observer Subject, който разпраща домейн събития към регистрираните слушатели.
 * Използва типобезопасен wrapper без unchecked cast предупреждения.
 */
public final class DomainEventPublisher {

    private final List<Consumer<DomainEvent>> subscribers = new ArrayList<>();

    public <T extends DomainEvent> void subscribe(Class<T> eventType, DomainEventListener<T> listener) {
        Objects.requireNonNull(eventType, "Event type cannot be null");
        Objects.requireNonNull(listener, "Listener cannot be null");
        subscribers.add(event -> {
            if (eventType.isInstance(event)) {
                listener.onEvent(eventType.cast(event));
            }
        });
    }

    public void subscribeAll(DomainEventListener<DomainEvent> listener) {
        Objects.requireNonNull(listener, "Listener cannot be null");
        subscribers.add(listener::onEvent);
    }

    public void publish(DomainEvent event) {
        Objects.requireNonNull(event, "Event cannot be null");
        for (Consumer<DomainEvent> subscriber : List.copyOf(subscribers)) {
            subscriber.accept(event);
        }
    }
}
