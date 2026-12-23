package com.boardvault.domain.model.value;

/**
 * Статус на запис в опашката за чакащи (съвпада с CHECK в waitlist_entries.status).
 */
public enum WaitlistStatus {
    WAITING,
    RESERVED,
    FULFILLED,
    EXPIRED,
    CANCELLED;

    public boolean isActive() {
        return this == WAITING || this == RESERVED;
    }
}
