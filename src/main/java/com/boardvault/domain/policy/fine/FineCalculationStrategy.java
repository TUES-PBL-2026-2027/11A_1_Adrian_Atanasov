package com.boardvault.domain.policy.fine;

import com.boardvault.domain.model.value.Money;

/**
 * Strategy интерфейс за изчисляване на глоба при просрочено връщане на игра.
 */
@FunctionalInterface
public interface FineCalculationStrategy {

    Money calculateFine(long overdueDays);
}
