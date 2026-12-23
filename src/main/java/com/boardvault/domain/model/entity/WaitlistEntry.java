package com.boardvault.domain.model.entity;

import com.boardvault.domain.exception.WaitlistRuleException;
import com.boardvault.domain.model.value.WaitlistStatus;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Запис в FIFO опашката за чакащи за конкретно заглавие.
 */
public final class WaitlistEntry {

    private final UUID id;
    private final UUID gameId;
    private final UUID memberId;
    private final Instant requestedAt;
    private WaitlistStatus status;

    public WaitlistEntry(UUID id, UUID gameId, UUID memberId, Instant requestedAt, WaitlistStatus status) {
        this.id = Objects.requireNonNull(id, "Waitlist entry id cannot be null");
        this.gameId = Objects.requireNonNull(gameId, "Game id cannot be null");
        this.memberId = Objects.requireNonNull(memberId, "Member id cannot be null");
        this.requestedAt = Objects.requireNonNull(requestedAt, "Requested timestamp cannot be null");
        this.status = Objects.requireNonNull(status, "Waitlist status cannot be null");
    }

    public static WaitlistEntry waiting(UUID id, UUID gameId, UUID memberId, Instant requestedAt) {
        return new WaitlistEntry(id, gameId, memberId, requestedAt, WaitlistStatus.WAITING);
    }

    public boolean isActive() {
        return status.isActive();
    }

    public void markReserved() {
        if (status != WaitlistStatus.WAITING) {
            throw new WaitlistRuleException("Only WAITING entry can transition to RESERVED (was " + status + ")");
        }
        this.status = WaitlistStatus.RESERVED;
    }

    public void markFulfilled() {
        if (status != WaitlistStatus.RESERVED) {
            throw new WaitlistRuleException("Only RESERVED entry can transition to FULFILLED (was " + status + ")");
        }
        this.status = WaitlistStatus.FULFILLED;
    }

    public void markExpired() {
        if (status != WaitlistStatus.RESERVED) {
            throw new WaitlistRuleException("Only RESERVED entry can transition to EXPIRED (was " + status + ")");
        }
        this.status = WaitlistStatus.EXPIRED;
    }

    public void markCancelled() {
        if (!status.isActive()) {
            throw new WaitlistRuleException("Cannot cancel waitlist entry in final status " + status);
        }
        this.status = WaitlistStatus.CANCELLED;
    }

    public UUID id() {
        return id;
    }

    public UUID gameId() {
        return gameId;
    }

    public UUID memberId() {
        return memberId;
    }

    public Instant requestedAt() {
        return requestedAt;
    }

    public WaitlistStatus status() {
        return status;
    }
}
