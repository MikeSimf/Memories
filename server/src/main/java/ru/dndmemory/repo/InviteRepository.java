package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.dndmemory.domain.entity.Invite;
import ru.dndmemory.domain.entity.InviteImpl;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InviteRepository extends JpaRepository<InviteImpl, UUID> {

    Optional<InviteImpl> findByToken(String token);

    List<InviteImpl> findAllByCampaignIdOrderByCreatedAtDesc(UUID campaignId);

    Optional<InviteImpl> findByIdAndCampaignId(UUID id, UUID campaignId);

    @Modifying
    @Query("update Invite i set i.revoked = true where i.expiresAt < :now and i.revoked = false")
    int revokeExpired(@Param("now") Instant now);
}
