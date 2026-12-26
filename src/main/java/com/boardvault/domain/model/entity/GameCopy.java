package com.boardvault.domain.model.entity;

import com.boardvault.domain.model.value.CopyStateType;
import com.boardvault.domain.model.value.InventoryCode;
import com.boardvault.domain.policy.state.AvailableState;
import com.boardvault.domain.policy.state.CopyState;
import com.boardvault.domain.policy.state.LoanedState;
import com.boardvault.domain.policy.state.ReservedState;
import com.boardvault.domain.policy.state.UnderRepairState;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Физическо копие (конкретна кутия на рафта) на заглавие от каталога.
 * Делегира всички преходи към {@link CopyState} (State Pattern).
 */
public final class GameCopy {

    private final UUID id;
    private final UUID gameId;
    private final InventoryCode inventoryCode;
    private CopyState state;

    public GameCopy(UUID id, UUID gameId, InventoryCode inventoryCode, CopyState initialState) {
        this.id = Objects.requireNonNull(id, "Copy id cannot be null");
        this.gameId = Objects.requireNonNull(gameId, "Game id cannot be null");
        this.inventoryCode = Objects.requireNonNull(inventoryCode, "Inventory code cannot be null");
        this.state = Objects.requireNonNull(initialState, "Copy state cannot be null");
    }

    public static GameCopy createAvailable(UUID id, UUID gameId, InventoryCode inventoryCode) {
        return new GameCopy(id, gameId, inventoryCode, AvailableState.INSTANCE);
    }

    /**
     * Възстановява копие от суровите колони в базата данни, проверявайки консистентността на състоянието.
     */
    public static GameCopy reconstitute(
            UUID id,
            UUID gameId,
            InventoryCode inventoryCode,
            CopyStateType stateType,
            UUID reservedForMemberId,
            Instant reservedUntil,
            String repairReason
    ) {
        Objects.requireNonNull(stateType, "Copy state type cannot be null");
        String normalizedReason = (repairReason == null || repairReason.trim().isEmpty())
                ? null
                : repairReason.trim();

        CopyState restoredState = switch (stateType) {
            case AVAILABLE -> {
                requireNoReservationOrRepair(stateType, reservedForMemberId, reservedUntil, normalizedReason);
                yield AvailableState.INSTANCE;
            }
            case LOANED -> {
                requireNoReservationOrRepair(stateType, reservedForMemberId, reservedUntil, normalizedReason);
                yield LoanedState.INSTANCE;
            }
            case RESERVED -> {
                if (normalizedReason != null) {
                    throw new IllegalArgumentException("Repair reason must be null for RESERVED copy");
                }
                yield new ReservedState(reservedForMemberId, reservedUntil);
            }
            case UNDER_REPAIR -> {
                if (reservedForMemberId != null || reservedUntil != null) {
                    throw new IllegalArgumentException("Reservation fields must be null for UNDER_REPAIR copy");
                }
                if (normalizedReason == null) {
                    throw new IllegalArgumentException("UNDER_REPAIR copy must specify a repair reason");
                }
                yield new UnderRepairState(normalizedReason);
            }
        };

        return new GameCopy(id, gameId, inventoryCode, restoredState);
    }

    public void borrowBy(UUID memberId, Instant now) {
        this.state = this.state.borrow(memberId, now);
    }

    public void returnClean() {
        this.state = this.state.returnClean();
    }

    public void returnDamaged(String reason) {
        this.state = this.state.returnDamaged(reason);
    }

    public void reserveFor(UUID memberId, Instant reservedUntil) {
        this.state = this.state.reserveFor(memberId, reservedUntil);
    }

    public void expireReservation(Instant now) {
        this.state = this.state.expireReservation(now);
    }

    public void sendToRepair(String reason) {
        this.state = this.state.sendToRepair(reason);
    }

    public void finishRepair() {
        this.state = this.state.finishRepair();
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

    public CopyState state() {
        return state;
    }

    public CopyStateType stateType() {
        return state.type();
    }

    public Optional<UUID> reservedForMemberId() {
        return switch (state) {
            case ReservedState reserved -> Optional.of(reserved.memberId());
            case AvailableState ignored -> Optional.empty();
            case LoanedState ignored -> Optional.empty();
            case UnderRepairState ignored -> Optional.empty();
        };
    }

    public Optional<Instant> reservedUntil() {
        return switch (state) {
            case ReservedState reserved -> Optional.of(reserved.reservedUntil());
            case AvailableState ignored -> Optional.empty();
            case LoanedState ignored -> Optional.empty();
            case UnderRepairState ignored -> Optional.empty();
        };
    }

    public Optional<String> repairReason() {
        return switch (state) {
            case UnderRepairState repair -> Optional.of(repair.reason());
            case AvailableState ignored -> Optional.empty();
            case LoanedState ignored -> Optional.empty();
            case ReservedState ignored -> Optional.empty();
        };
    }

    private static void requireNoReservationOrRepair(
            CopyStateType stateType,
            UUID reservedForMemberId,
            Instant reservedUntil,
            String repairReason
    ) {
        if (reservedForMemberId != null || reservedUntil != null) {
            throw new IllegalArgumentException(
                    "Reservation fields must be null unless state is RESERVED (got " + stateType + ")");
        }
        if (repairReason != null) {
            throw new IllegalArgumentException(
                    "Repair reason must be null unless state is UNDER_REPAIR (got " + stateType + ")");
        }
    }
}
