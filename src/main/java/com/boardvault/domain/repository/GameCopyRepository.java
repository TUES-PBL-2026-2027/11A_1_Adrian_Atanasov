package com.boardvault.domain.repository;

import com.boardvault.domain.model.entity.GameCopy;
import com.boardvault.domain.model.value.InventoryCode;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Репозитори интерфейс за физическите копия на настолните игри.
 */
public interface GameCopyRepository {

    GameCopy save(GameCopy copy);

    Optional<GameCopy> findById(UUID id);

    Optional<GameCopy> findByInventoryCode(InventoryCode inventoryCode);

    List<GameCopy> findByGameId(UUID gameId);

    List<GameCopy> findAvailableByGameId(UUID gameId);

    List<GameCopy> findExpiredReservations(Instant now);
}
