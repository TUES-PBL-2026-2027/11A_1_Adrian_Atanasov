package com.boardvault.domain.policy.state;

import com.boardvault.domain.model.value.CopyStateType;

/**
 * Заето копие, което се намира у член на клуба.
 * Позволява единствено връщане (чисто или с повреда).
 */
public record LoanedState() implements CopyState {

    public static final LoanedState INSTANCE = new LoanedState();

    @Override
    public CopyStateType type() {
        return CopyStateType.LOANED;
    }

    @Override
    public CopyState returnClean() {
        return AvailableState.INSTANCE;
    }

    @Override
    public CopyState returnDamaged(String reason) {
        return new UnderRepairState(reason);
    }
}
