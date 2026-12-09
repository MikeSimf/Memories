package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.EmailVerificationToken;
import ru.dndmemory.domain.entity.EmailVerificationTokenImpl;

import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationRepository extends JpaRepository<EmailVerificationTokenImpl, UUID> {
    Optional<EmailVerificationTokenImpl> findByTokenHash(String tokenHash);
}
