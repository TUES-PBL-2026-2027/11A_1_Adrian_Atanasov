package com.boardvault.domain.policy.event;

/**
 * Observer интерфейс за реакция при конкретно или общо домейн събитие.
 */
@FunctionalInterface
public interface DomainEventListener<T extends DomainEvent> {

    void onEvent(T event);
}
