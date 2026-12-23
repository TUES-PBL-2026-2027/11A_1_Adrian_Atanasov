package com.boardvault.domain.model.entity;

import com.boardvault.domain.exception.LoanAlreadyReturnedException;
import com.boardvault.domain.model.value.Money;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Запис за заемане и връщане на конкретно физическо копие от член на клуба.
 */
public final class Loan {

    private static final int MAX_DAMAGE_NOTES_LENGTH = 255;

    private final UUID id;
    private final UUID copyId;
    private final UUID memberId;
    private final Instant borrowedAt;
    private final Instant dueAt;
    private Instant returnedAt;
    private Money fineCharged;
    private boolean damaged;
    private String damageNotes;

    public Loan(
            UUID id,
            UUID copyId,
            UUID memberId,
            Instant borrowedAt,
            Instant dueAt,
            Instant returnedAt,
            Money fineCharged,
            boolean damaged,
            String damageNotes
    ) {
        this.id = Objects.requireNonNull(id, "Loan id cannot be null");
        this.copyId = Objects.requireNonNull(copyId, "Copy id cannot be null");
        this.memberId = Objects.requireNonNull(memberId, "Member id cannot be null");
        this.borrowedAt = Objects.requireNonNull(borrowedAt, "Borrowed timestamp cannot be null");
        this.dueAt = Objects.requireNonNull(dueAt, "Due timestamp cannot be null");
        if (!dueAt.isAfter(borrowedAt)) {
            throw new IllegalArgumentException("Due timestamp must be strictly after borrowed timestamp");
        }
        if (returnedAt != null && returnedAt.isBefore(borrowedAt)) {
            throw new IllegalArgumentException("Return timestamp cannot be before borrowed timestamp");
        }
        String normalizedNotes = normalizeDamageNotes(damaged, damageNotes);
        this.returnedAt = returnedAt;
        this.fineCharged = Objects.requireNonNull(fineCharged, "Fine charged cannot be null");
        this.damaged = damaged;
        this.damageNotes = normalizedNotes;
    }

    public static Loan start(UUID id, UUID copyId, UUID memberId, Instant borrowedAt, Instant dueAt) {
        return new Loan(id, copyId, memberId, borrowedAt, dueAt, null, Money.ZERO, false, null);
    }

    public boolean isActive() {
        return returnedAt == null;
    }

    /**
     * Изчислява пълните започнати дни закъснение спрямо {@code returnTime}.
     * Връща 0, ако връщането е в рамките на срока.
     */
    public long overdueDaysAt(Instant returnTime) {
        Objects.requireNonNull(returnTime, "Return timestamp cannot be null");
        if (!returnTime.isAfter(dueAt)) {
            return 0L;
        }
        Duration overdue = Duration.between(dueAt, returnTime);
        long wholeDays = overdue.toDays();
        return overdue.minusDays(wholeDays).isZero() ? wholeDays : wholeDays + 1L;
    }

    public void markReturned(Instant returnTime, Money fine, boolean isDamaged, String notes) {
        if (!isActive()) {
            throw new LoanAlreadyReturnedException("Loan " + id + " has already been returned at " + returnedAt);
        }
        Objects.requireNonNull(returnTime, "Return timestamp cannot be null");
        if (returnTime.isBefore(borrowedAt)) {
            throw new IllegalArgumentException("Return timestamp cannot be before borrowed timestamp");
        }
        Objects.requireNonNull(fine, "Fine cannot be null");
        String normalizedNotes = normalizeDamageNotes(isDamaged, notes);

        this.returnedAt = returnTime;
        this.fineCharged = fine;
        this.damaged = isDamaged;
        this.damageNotes = normalizedNotes;
    }

    public UUID id() {
        return id;
    }

    public UUID copyId() {
        return copyId;
    }

    public UUID memberId() {
        return memberId;
    }

    public Instant borrowedAt() {
        return borrowedAt;
    }

    public Instant dueAt() {
        return dueAt;
    }

    public Optional<Instant> returnedAt() {
        return Optional.ofNullable(returnedAt);
    }

    public Money fineCharged() {
        return fineCharged;
    }

    public boolean damaged() {
        return damaged;
    }

    public Optional<String> damageNotes() {
        return Optional.ofNullable(damageNotes);
    }

    private static String normalizeDamageNotes(boolean isDamaged, String rawNotes) {
        if (rawNotes == null) {
            return null;
        }
        String trimmed = rawNotes.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (!isDamaged) {
            throw new IllegalArgumentException("Damage notes cannot be set when the copy is not damaged");
        }
        if (trimmed.length() > MAX_DAMAGE_NOTES_LENGTH) {
            throw new IllegalArgumentException(
                    "Damage notes must not exceed " + MAX_DAMAGE_NOTES_LENGTH + " characters");
        }
        return trimmed;
    }
}
