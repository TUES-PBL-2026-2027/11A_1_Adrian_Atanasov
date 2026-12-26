package com.boardvault.domain.repository;

import com.boardvault.domain.model.entity.BoardGame;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Репозитори интерфейс за каталога от настолни игри (Dependency Inversion).
 */
public interface BoardGameRepository {

    BoardGame save(BoardGame game);

    Optional<BoardGame> findById(UUID id);

    List<BoardGame> findAll();

    List<BoardGame> search(String query, Integer playerCount);
}
