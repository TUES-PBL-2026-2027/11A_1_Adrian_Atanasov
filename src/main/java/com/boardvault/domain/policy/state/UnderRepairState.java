package com.boardvault.domain.policy.state;

import com.boardvault.domain.model.value.CopyStateType;

import java.util.Objects;

/**
 * Копие, изпратено в сервиз за ремонт или попълване на липсващи компоненти.
 */
public record UnderRepairState(String reason) implements CopyState {

    private static final int MAX_REASON_LENGTH = 255;

    public UnderRepairState {
        Objects.requireNonNull(reason, "Repair reason cannot be null");
        reason = reason.trim();
        if (reason.isEmpty() || reason.length() > MAX_REASON_LENGTH) {
            throw new IllegalArgumentException(
                    "Repair reason must be between 1 and " + MAX_REASON_LENGTH + " characters");
        }
    }

    @Override
    public CopyStateType type() {
        return CopyStateType.UNDER_REPAIR;
    }

    @Override
    public CopyState finishRepair() {
        return AvailableState.INSTANCE;
    }
}
