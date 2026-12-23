package com.boardvault.domain.model.value;

import com.boardvault.domain.constants.DomainRules;

/**
 * Членски нива на клуба и техните параметри, дефинирани чрез {@link DomainRules}.
 */
public enum MembershipTier {
    BASIC(
            DomainRules.BASIC_MAX_ACTIVE_LOANS,
            DomainRules.BASIC_LOAN_DURATION_DAYS,
            DomainRules.BASIC_GRACE_PERIOD_DAYS,
            DomainRules.BASIC_WAITLIST_HOLD_HOURS
    ),
    STUDENT(
            DomainRules.STUDENT_MAX_ACTIVE_LOANS,
            DomainRules.STUDENT_LOAN_DURATION_DAYS,
            DomainRules.STUDENT_GRACE_PERIOD_DAYS,
            DomainRules.STUDENT_WAITLIST_HOLD_HOURS
    ),
    PREMIUM(
            DomainRules.PREMIUM_MAX_ACTIVE_LOANS,
            DomainRules.PREMIUM_LOAN_DURATION_DAYS,
            DomainRules.PREMIUM_GRACE_PERIOD_DAYS,
            DomainRules.PREMIUM_WAITLIST_HOLD_HOURS
    );

    private final int maxActiveLoans;
    private final int loanDurationDays;
    private final int gracePeriodDays;
    private final int waitlistHoldHours;

    MembershipTier(int maxActiveLoans, int loanDurationDays, int gracePeriodDays, int waitlistHoldHours) {
        this.maxActiveLoans = maxActiveLoans;
        this.loanDurationDays = loanDurationDays;
        this.gracePeriodDays = gracePeriodDays;
        this.waitlistHoldHours = waitlistHoldHours;
    }

    public int maxActiveLoans() {
        return maxActiveLoans;
    }

    public int loanDurationDays() {
        return loanDurationDays;
    }

    public int gracePeriodDays() {
        return gracePeriodDays;
    }

    public int waitlistHoldHours() {
        return waitlistHoldHours;
    }
}
