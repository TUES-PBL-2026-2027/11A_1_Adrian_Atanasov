package com.boardvault.domain.policy.event;

import com.boardvault.domain.model.value.InventoryCode;
import com.boardvault.domain.model.value.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventPublisherTest {

    private static final Instant NOW = Instant.parse("2026-12-26T12:00:00Z");

    @Test
    void shouldDispatchTypedAndGlobalListenersInRegistrationOrder() {
        DomainEventPublisher publisher = new DomainEventPublisher();
        List<String> calls = new ArrayList<>();

        publisher.subscribe(CopyReturnedEvent.class, event -> calls.add("typed:" + event.eventType()));
        publisher.subscribe(CopyRepairedEvent.class, event -> calls.add("repaired:" + event.eventType()));
        publisher.subscribeAll(event -> calls.add("all:" + event.eventType()));

        CopyReturnedEvent returnedEvent = new CopyReturnedEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new InventoryCode("BV-0010"),
                false,
                Money.ZERO,
                NOW
        );

        publisher.publish(returnedEvent);

        assertThat(calls).containsExactly("typed:COPY_RETURNED", "all:COPY_RETURNED");
    }

    @Test
    void shouldNotInvokeUnrelatedTypedListeners() {
        DomainEventPublisher publisher = new DomainEventPublisher();
        List<DomainEvent> received = new ArrayList<>();

        publisher.subscribe(WaitlistReservedEvent.class, received::add);

        publisher.publish(new FinePaidEvent(
                UUID.randomUUID(),
                Money.ofCents(200),
                Money.ofCents(300),
                NOW
        ));

        assertThat(received).isEmpty();
    }
}
