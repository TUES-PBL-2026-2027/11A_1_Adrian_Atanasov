package com.boardvault.domain.repository;

import com.boardvault.domain.model.entity.AuditEntry;

import java.util.List;
import java.util.UUID;

/**
 * Репозитори интерфейс за одит дневника на клуба.
 */
public interface AuditLogRepository {

    void append(AuditEntry entry);

    List<AuditEntry> findByEntityId(UUID entityId);

    List<AuditEntry> findRecent(int limit);
}
