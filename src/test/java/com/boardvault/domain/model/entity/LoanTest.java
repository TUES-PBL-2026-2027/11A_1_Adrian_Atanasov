package com.boardvault.domain.model.entity;

import com.boardvault.domain.exception.LoanAlreadyReturnedException;
import com.boardvault.domain.model.value.Money;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanTest {

    private static final Instant BORROWED_AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant DUE_AT = BORROWED_AT.plus(Duration.ofDays(7));

    private static Loan activeLoan() {
        return Loan.start(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BORROWED_AT, DUE_AT);
    }

    @Test
    void shouldRejectDueDateNotAfterBorrowDate() {
        assertThatThrownBy(() -> Loan.start(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BORROWED_AT, BORROWED_AT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldCalculateZeroOverdueDaysWhenReturnedOnOrBeforeDueDate() {
        Loan loan = activeLoan();

        assertThat(loan.overdueDaysAt(DUE_AT.minusSeconds(60))).isZero();
        assertThat(loan.overdueDaysAt(DUE_AT)).isZero();
    }

    @Test
    void shouldRoundPartialOverdueDayUpToNextWholeDay() {
        Loan loan = activeLoan();

        assertThat(loan.overdueDaysAt(DUE_AT.plus(Duration.ofDays(2)))).isEqualTo(2L);
        assertThat(loan.overdueDaysAt(DUE_AT.plus(Duration.ofHours(1)))).isEqualTo(1L);
        assertThat(loan.overdueDaysAt(DUE_AT.plus(Duration.ofDays(2)).plusSeconds(1))).isEqualTo(3L);
    }

    @Test
    void shouldMarkLoanReturnedAndRejectSecondReturn() {
        Loan loan = activeLoan();
        Instant returnTime = DUE_AT.plus(Duration.ofDays(1));

        loan.markReturned(returnTime, Money.ofCents(500), true, "Missing dice");

        assertThat(loan.isActive()).isFalse();
        assertThat(loan.returnedAt()).contains(returnTime);
        assertThat(loan.fineCharged()).isEqualTo(Money.ofCents(500));
        assertThat(loan.damaged()).isTrue();
        assertThat(loan.damageNotes()).contains("Missing dice");

        assertThatThrownBy(() -> loan.markReturned(returnTime.plusSeconds(10), Money.ZERO, false, null))
                .isInstanceOf(LoanAlreadyReturnedException.class);
    }

    @Test
    void shouldRejectDamageNotesWhenLoanIsNotMarkedDamaged() {
        Loan loan = activeLoan();

        assertThatThrownBy(() -> loan.markReturned(DUE_AT, Money.ZERO, false, "Scratched box"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
