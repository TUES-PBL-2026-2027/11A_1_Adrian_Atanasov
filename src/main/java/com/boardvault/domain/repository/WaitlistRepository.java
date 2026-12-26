package com.boardvault.domain.repository;

import com.boardvault.domain.model.entity.WaitlistEntry;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Репозитори интерфейс за FIFO опашката на чакащите членове.
 */
public interface WaitlistRepository {

    WaitlistEntry save(WaitlistEntry entry);

    Optional<WaitlistEntry> findById(UUID id);

    Optional<WaitlistEntry> findNextWaitingByGameId(UUID gameId);

    Optional<WaitlistEntry> findActiveByGameAndMember(UUID gameId, UUID memberId);

    List<WaitlistEntry> findActiveByGameId(UUID gameId);
}
