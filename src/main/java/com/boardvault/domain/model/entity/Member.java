package com.boardvault.domain.model.entity;

import com.boardvault.domain.constants.DomainRules;
import com.boardvault.domain.exception.InvalidOperationException;
import com.boardvault.domain.exception.LoanLimitExceededException;
import com.boardvault.domain.model.value.Email;
import com.boardvault.domain.model.value.MembershipTier;
import com.boardvault.domain.model.value.Money;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Член на клуба с абонаментно ниво и баланс на неплатените глоби.
 */
public final class Member {

    private static final int MAX_NAME_LENGTH = 120;
    private static final Money BLOCKING_THRESHOLD = Money.ofCents(DomainRules.BLOCKING_DEBT_THRESHOLD_CENTS);

    private final UUID id;
    private final String fullName;
    private final Email email;
    private final Instant createdAt;
    private MembershipTier tier;
    private Money fineBalance;

    public Member(
            UUID id,
            String fullName,
            Email email,
            MembershipTier tier,
            Money fineBalance,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "Member id cannot be null");
        this.fullName = requireName(fullName);
        this.email = Objects.requireNonNull(email, "Email cannot be null");
        this.tier = Objects.requireNonNull(tier, "Membership tier cannot be null");
        this.fineBalance = Objects.requireNonNull(fineBalance, "Fine balance cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created timestamp cannot be null");
    }

    public boolean isBlocked() {
        return fineBalance.isAtLeast(BLOCKING_THRESHOLD);
    }

    public void chargeFine(Money amount) {
        Objects.requireNonNull(amount, "Fine amount cannot be null");
        if (!amount.isPositive()) {
            return;
        }
        this.fineBalance = this.fineBalance.plus(amount);
    }

    public void payFine(Money amount) {
        Objects.requireNonNull(amount, "Payment amount cannot be null");
        if (!amount.isPositive()) {
            throw new InvalidOperationException("Payment amount must be strictly positive.");
        }
        if (amount.cents() > this.fineBalance.cents()) {
            throw new InvalidOperationException(
                    "Payment " + amount.formatEur() + " exceeds outstanding balance " + fineBalance.formatEur());
        }
        this.fineBalance = this.fineBalance.minus(amount);
    }

    public void changeTier(MembershipTier newTier, int activeLoansCount) {
        Objects.requireNonNull(newTier, "New membership tier cannot be null");
        if (activeLoansCount < 0) {
            throw new IllegalArgumentException("Active loans count cannot be negative: " + activeLoansCount);
        }
        if (activeLoansCount > newTier.maxActiveLoans()) {
            throw new LoanLimitExceededException(
                    "Cannot change tier to " + newTier + " while holding " + activeLoansCount
                            + " active loans (limit is " + newTier.maxActiveLoans() + ").");
        }
        this.tier = newTier;
    }

    public UUID id() {
        return id;
    }

    public String fullName() {
        return fullName;
    }

    public Email email() {
        return email;
    }

    public MembershipTier tier() {
        return tier;
    }

    public Money fineBalance() {
        return fineBalance;
    }

    public Instant createdAt() {
        return createdAt;
    }

    private static String requireName(String raw) {
        Objects.requireNonNull(raw, "Full name cannot be null");
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Full name must be between 1 and " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }
}
