package com.boardvault.domain.model.entity;

import com.boardvault.domain.model.value.Money;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Заглавие на настолна игра в каталога (отделено от физическите копия по 3NF).
 */
public final class BoardGame {

    private static final int MAX_TITLE_LENGTH = 150;
    private static final int MAX_CATEGORY_LENGTH = 80;

    private final UUID id;
    private final String title;
    private final String category;
    private final int minPlayers;
    private final int maxPlayers;
    private final Money deposit;
    private final Instant createdAt;

    public BoardGame(
            UUID id,
            String title,
            String category,
            int minPlayers,
            int maxPlayers,
            Money deposit,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "Game id cannot be null");
        this.title = requireText(title, "Title", MAX_TITLE_LENGTH);
        this.category = requireText(category, "Category", MAX_CATEGORY_LENGTH);
        if (minPlayers < 1 || maxPlayers < minPlayers) {
            throw new IllegalArgumentException(
                    "Invalid player range: min=" + minPlayers + ", max=" + maxPlayers);
        }
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.deposit = Objects.requireNonNull(deposit, "Deposit cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created timestamp cannot be null");
    }

    public boolean supportsPlayerCount(int players) {
        return players >= minPlayers && players <= maxPlayers;
    }

    public UUID id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String category() {
        return category;
    }

    public int minPlayers() {
        return minPlayers;
    }

    public int maxPlayers() {
        return maxPlayers;
    }

    public Money deposit() {
        return deposit;
    }

    public Instant createdAt() {
        return createdAt;
    }

    private static String requireText(String raw, String fieldName, int maxLength) {
        Objects.requireNonNull(raw, fieldName + " cannot be null");
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " must be between 1 and " + maxLength + " characters");
        }
        return trimmed;
    }
}
