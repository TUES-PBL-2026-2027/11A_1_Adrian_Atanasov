package com.boardvault.domain.policy.state;

import com.boardvault.domain.exception.InvalidCopyStateException;
import com.boardvault.domain.model.value.CopyStateType;

import java.time.Instant;
import java.util.UUID;

/**
 * State Pattern за физическото копие на настолна игра.
 * Всяко състояние само определя кои преходи са допустими и носи само своите релевантни полета.
 */
public sealed interface CopyState permits AvailableState, LoanedState, ReservedState, UnderRepairState {

    CopyStateType type();

    default CopyState borrow(UUID memberId, Instant now) {
        throw new InvalidCopyStateException("Cannot borrow a copy in state " + type());
    }

    default CopyState returnClean() {
        throw new InvalidCopyStateException("Cannot return a copy in state " + type());
    }

    default CopyState returnDamaged(String reason) {
        throw new InvalidCopyStateException("Cannot return damaged copy in state " + type());
    }

    default CopyState reserveFor(UUID memberId, Instant reservedUntil) {
        throw new InvalidCopyStateException("Cannot reserve a copy in state " + type());
    }

    default CopyState expireReservation(Instant now) {
        throw new InvalidCopyStateException("Cannot expire reservation for a copy in state " + type());
    }

    default CopyState sendToRepair(String reason) {
        throw new InvalidCopyStateException("Cannot send copy to repair from state " + type());
    }

    default CopyState finishRepair() {
        throw new InvalidCopyStateException("Cannot finish repair for a copy in state " + type());
    }
}
