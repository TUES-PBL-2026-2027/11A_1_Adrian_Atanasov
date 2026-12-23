package com.boardvault.domain.model.value;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipTierTest {

    @Test
    void shouldExposeConfiguredRulesForEachTier() {
        assertThat(MembershipTier.BASIC.maxActiveLoans()).isEqualTo(2);
        assertThat(MembershipTier.BASIC.loanDurationDays()).isEqualTo(7);
        assertThat(MembershipTier.BASIC.gracePeriodDays()).isZero();
        assertThat(MembershipTier.BASIC.waitlistHoldHours()).isEqualTo(24);

        assertThat(MembershipTier.STUDENT.maxActiveLoans()).isEqualTo(3);
        assertThat(MembershipTier.STUDENT.loanDurationDays()).isEqualTo(10);
        assertThat(MembershipTier.STUDENT.gracePeriodDays()).isEqualTo(2);
        assertThat(MembershipTier.STUDENT.waitlistHoldHours()).isEqualTo(24);

        assertThat(MembershipTier.PREMIUM.maxActiveLoans()).isEqualTo(5);
        assertThat(MembershipTier.PREMIUM.loanDurationDays()).isEqualTo(14);
        assertThat(MembershipTier.PREMIUM.gracePeriodDays()).isEqualTo(3);
        assertThat(MembershipTier.PREMIUM.waitlistHoldHours()).isEqualTo(48);
    }
}
