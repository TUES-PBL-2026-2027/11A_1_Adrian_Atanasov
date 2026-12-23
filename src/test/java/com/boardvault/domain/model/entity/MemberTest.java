package com.boardvault.domain.model.entity;

import com.boardvault.domain.exception.InvalidOperationException;
import com.boardvault.domain.exception.LoanLimitExceededException;
import com.boardvault.domain.model.value.Email;
import com.boardvault.domain.model.value.MembershipTier;
import com.boardvault.domain.model.value.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-01T10:00:00Z");

    private static Member memberWith(MembershipTier tier, long fineCents) {
        return new Member(
                UUID.randomUUID(),
                "Ivan Petrov",
                new Email("ivan.petrov@club.bg"),
                tier,
                Money.ofCents(fineCents),
                CREATED_AT
        );
    }

    @Test
    void shouldNotBeBlockedOneCentBelowThreshold() {
        Member member = memberWith(MembershipTier.BASIC, 999);

        assertThat(member.isBlocked()).isFalse();
    }

    @Test
    void shouldBeBlockedAtExactBlockingThreshold() {
        Member member = memberWith(MembershipTier.BASIC, 1000);

        assertThat(member.isBlocked()).isTrue();
    }

    @Test
    void shouldUnblockMemberAfterPartialPaymentDropsBalanceBelowThreshold() {
        Member member = memberWith(MembershipTier.BASIC, 1000);

        member.payFine(Money.ofCents(1));

        assertThat(member.fineBalance()).isEqualTo(Money.ofCents(999));
        assertThat(member.isBlocked()).isFalse();
    }

    @Test
    void shouldChargeFineAndIgnoreZeroCharge() {
        Member member = memberWith(MembershipTier.STUDENT, 200);

        member.chargeFine(Money.ZERO);
        assertThat(member.fineBalance()).isEqualTo(Money.ofCents(200));

        member.chargeFine(Money.ofCents(350));
        assertThat(member.fineBalance()).isEqualTo(Money.ofCents(550));
    }

    @Test
    void shouldRejectZeroOrOverpaymentWhenPayingFine() {
        Member member = memberWith(MembershipTier.BASIC, 500);

        assertThatThrownBy(() -> member.payFine(Money.ZERO))
                .isInstanceOf(InvalidOperationException.class);
        assertThatThrownBy(() -> member.payFine(Money.ofCents(501)))
                .isInstanceOf(InvalidOperationException.class);
    }

    @Test
    void shouldPreventTierDowngradeWhenActiveLoansExceedNewLimit() {
        Member member = memberWith(MembershipTier.PREMIUM, 0);

        assertThatThrownBy(() -> member.changeTier(MembershipTier.BASIC, 3))
                .isInstanceOf(LoanLimitExceededException.class);
        assertThat(member.tier()).isEqualTo(MembershipTier.PREMIUM);
    }

    @Test
    void shouldAllowTierDowngradeWhenActiveLoansFitWithinNewLimit() {
        Member member = memberWith(MembershipTier.PREMIUM, 0);

        member.changeTier(MembershipTier.BASIC, 2);

        assertThat(member.tier()).isEqualTo(MembershipTier.BASIC);
    }
}
