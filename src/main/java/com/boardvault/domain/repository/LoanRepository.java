package com.boardvault.domain.repository;

import com.boardvault.domain.model.entity.Loan;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Репозитори интерфейс за активни и приключени заеми.
 */
public interface LoanRepository {

    Loan save(Loan loan);

    Optional<Loan> findById(UUID id);

    Optional<Loan> findActiveByCopyId(UUID copyId);

    List<Loan> findActiveByMemberId(UUID memberId);

    int countActiveByMemberId(UUID memberId);

    List<Loan> findOverdue(Instant now);

    List<Loan> findAllByMemberId(UUID memberId);
}
