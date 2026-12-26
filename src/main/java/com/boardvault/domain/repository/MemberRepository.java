package com.boardvault.domain.repository;

import com.boardvault.domain.model.entity.Member;
import com.boardvault.domain.model.value.Email;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Репозитори интерфейс за членовете на клуба.
 */
public interface MemberRepository {

    Member save(Member member);

    Optional<Member> findById(UUID id);

    Optional<Member> findByEmail(Email email);

    List<Member> findAll();
}
