package com.boardvault.domain.model.entity;

import com.boardvault.domain.model.value.CopyStateType;
import com.boardvault.domain.model.value.InventoryCode;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Физическо копие (конкретна кутия на рафта) на заглавие от каталога.
 * Гарантира инвариантите за състоянията RESERVED и UNDER_REPAIR (в синхрон с db/init.sql).
 */
public final class GameCopy {

    private static final int MAX_REPAIR_REASON_LENGTH = 255;

    private final UUID id;
    private final UUID gameId;
    private final InventoryCode inventoryCode;
    private CopyStateType stateType;
    private UUID reservedForMemberId;
    private Instant reservedUntil;
    private String repairReason;

    public GameCopy(
            UUID id,
            UUID gameId,
            InventoryCode inventoryCode,
            CopyStateType stateType,
            UUID reservedForMemberId,
            Instant reservedUntil,
            String repairReason
    ) {
        this.id = Objects.requireNonNull(id, "Copy id cannot be null");
        this.gameId = Objects.requireNonNull(gameId, "Game id cannot be null");
        this.inventoryCode = Objects.requireNonNull(inventoryCode, "Inventory code cannot be null");
        String normalizedReason = normalizeReason(repairReason);
        validateStateConsistency(stateType, reservedForMemberId, reservedUntil, normalizedReason);
        this.stateType = stateType;
        this.reservedForMemberId = reservedForMemberId;
        this.reservedUntil = reservedUntil;
        this.repairReason = normalizedReason;
    }

    public static GameCopy createAvailable(UUID id, UUID gameId, InventoryCode inventoryCode) {
        return new GameCopy(id, gameId, inventoryCode, CopyStateType.AVAILABLE, null, null, null);
    }

    public void applyState(
            CopyStateType newStateType,
            UUID newReservedForMemberId,
            Instant newReservedUntil,
            String newRepairReason
    ) {
        String normalizedReason = normalizeReason(newRepairReason);
        validateStateConsistency(newStateType, newReservedForMemberId, newReservedUntil, normalizedReason);
        this.stateType = newStateType;
        this.reservedForMemberId = newReservedForMemberId;
        this.reservedUntil = newReservedUntil;
        this.repairReason = normalizedReason;
    }

    public UUID id() {
        return id;
    }

    public UUID gameId() {
        return gameId;
    }

    public InventoryCode inventoryCode() {
        return inventoryCode;
    }

    public CopyStateType stateType() {
        return stateType;
    }

    public Optional<UUID> reservedForMemberId() {
        return Optional.ofNullable(reservedForMemberId);
    }

    public Optional<Instant> reservedUntil() {
        return Optional.ofNullable(reservedUntil);
    }

    public Optional<String> repairReason() {
        return Optional.ofNullable(repairReason);
    }

    private static String normalizeReason(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > MAX_REPAIR_REASON_LENGTH) {
            throw new IllegalArgumentException(
                    "Repair reason must not exceed " + MAX_REPAIR_REASON_LENGTH + " characters");
        }
        return trimmed;
    }

    private static void validateStateConsistency(
            CopyStateType stateType,
            UUID reservedForMemberId,
            Instant reservedUntil,
            String repairReason
    ) {
        Objects.requireNonNull(stateType, "Copy state type cannot be null");
        if (stateType == CopyStateType.RESERVED) {
            if (reservedForMemberId == null || reservedUntil == null) {
                throw new IllegalArgumentException(
                        "RESERVED copy must specify both reservedForMemberId and reservedUntil");
            }
        } else if (reservedForMemberId != null || reservedUntil != null) {
            throw new IllegalArgumentException(
                    "Reservation fields must be null unless state is RESERVED (got " + stateType + ")");
        }

        if (stateType == CopyStateType.UNDER_REPAIR) {
            if (repairReason == null) {
                throw new IllegalArgumentException("UNDER_REPAIR copy must specify a repair reason");
            }
        } else if (repairReason != null) {
            throw new IllegalArgumentException(
                    "Repair reason must be null unless state is UNDER_REPAIR (got " + stateType + ")");
        }
    }
}
