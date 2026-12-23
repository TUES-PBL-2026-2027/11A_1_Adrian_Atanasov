package com.boardvault.domain.constants;

/**
 * Централизирани именувани константи за бизнес правилата на BoardVault.
 * Гарантира липса на "магически числа" в домейна.
 */
public final class DomainRules {

    private DomainRules() {
    }

    // Общи финансови прагове (в центове, EUR)
    public static final long BLOCKING_DEBT_THRESHOLD_CENTS = 1_000L; // 10.00 EUR
    public static final long DAMAGE_FEE_CENTS = 500L;                // 5.00 EUR

    // BASIC (Стандартен)
    public static final int BASIC_MAX_ACTIVE_LOANS = 2;
    public static final int BASIC_LOAN_DURATION_DAYS = 7;
    public static final int BASIC_GRACE_PERIOD_DAYS = 0;
    public static final int BASIC_WAITLIST_HOLD_HOURS = 24;
    public static final long BASIC_DAILY_FINE_CENTS = 100L;          // 1.00 EUR / ден

    // STUDENT (Ученик / Студент)
    public static final int STUDENT_MAX_ACTIVE_LOANS = 3;
    public static final int STUDENT_LOAN_DURATION_DAYS = 10;
    public static final int STUDENT_GRACE_PERIOD_DAYS = 2;
    public static final int STUDENT_WAITLIST_HOLD_HOURS = 24;
    public static final long STUDENT_DAILY_FINE_CENTS = 50L;         // 0.50 EUR / ден след гратиса

    // PREMIUM (Клубен VIP)
    public static final int PREMIUM_MAX_ACTIVE_LOANS = 5;
    public static final int PREMIUM_LOAN_DURATION_DAYS = 14;
    public static final int PREMIUM_GRACE_PERIOD_DAYS = 3;
    public static final int PREMIUM_WAITLIST_HOLD_HOURS = 48;
    public static final long PREMIUM_INITIAL_FINE_DAYS = 3L;
    public static final long PREMIUM_INITIAL_DAILY_FINE_CENTS = 50L; // 0.50 EUR / ден (дни 1-3)
    public static final long PREMIUM_LATE_DAILY_FINE_CENTS = 150L;   // 1.50 EUR / ден (след ден 3)
}
