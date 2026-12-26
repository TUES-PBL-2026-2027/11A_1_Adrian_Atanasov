package com.boardvault.domain.policy.state;

import com.boardvault.domain.exception.InvalidCopyStateException;
import com.boardvault.domain.model.value.CopyStateType;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Копие, временно запазено за първия чакащ член от опашката до {@code reservedUntil}.
 */
public record ReservedState(UUID memberId, Instant reservedUntil) implements CopyState {

    public ReservedState {
        Objects.requireNonNull(memberId, "Reserved member id cannot be null");
        Objects.requireNonNull(reservedUntil, "Reserved until timestamp cannot be null");
    }

    @Override
    public CopyStateType type() {
        return CopyStateType.RESERVED;
    }

    @Override
    public CopyState borrow(UUID borrowerId, Instant now) {
        Objects.requireNonNull(borrowerId, "Borrower id cannot be null");
        Objects.requireNonNull(now, "Timestamp cannot be null");
        if (!this.memberId.equals(borrowerId)) {
            throw new InvalidCopyStateException("Copy is reserved for another member.");
        }
        if (now.isAfter(this.reservedUntil)) {
            throw new InvalidCopyStateException("Reservation has expired at " + this.reservedUntil);
        }
        return LoanedState.INSTANCE;
    }

    @Override
    public CopyState expireReservation(Instant now) {
        Objects.requireNonNull(now, "Timestamp cannot be null");
        if (!now.isAfter(this.reservedUntil)) {
            throw new InvalidCopyStateException("Reservation has not expired yet (expires at " + this.reservedUntil + ")");
        }
        return AvailableState.INSTANCE;
    }

    @Override
    public CopyState sendToRepair(String reason) {
        return new UnderRepairState(reason);
    }
}
