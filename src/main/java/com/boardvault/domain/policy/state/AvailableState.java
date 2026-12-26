package com.boardvault.domain.policy.state;

import com.boardvault.domain.model.value.CopyStateType;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Свободно копие на рафта, достъпно за заемане, резервация или профилактика/ремонт.
 */
public record AvailableState() implements CopyState {

    public static final AvailableState INSTANCE = new AvailableState();

    @Override
    public CopyStateType type() {
        return CopyStateType.AVAILABLE;
    }

    @Override
    public CopyState borrow(UUID memberId, Instant now) {
        Objects.requireNonNull(memberId, "Member id cannot be null");
        Objects.requireNonNull(now, "Timestamp cannot be null");
        return LoanedState.INSTANCE;
    }

    @Override
    public CopyState reserveFor(UUID memberId, Instant reservedUntil) {
        return new ReservedState(memberId, reservedUntil);
    }

    @Override
    public CopyState sendToRepair(String reason) {
        return new UnderRepairState(reason);
    }
}
