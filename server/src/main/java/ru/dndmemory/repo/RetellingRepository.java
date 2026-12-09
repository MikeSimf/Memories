package ru.dndmemory.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.RetellingImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RetellingRepository extends JpaRepository<RetellingImpl, UUID> {

    Optional<RetellingImpl> findByIdAndCampaignId(UUID id, UUID campaignId);

    Optional<RetellingImpl> findByCampaignIdAndClientId(UUID campaignId, UUID clientId);

    List<RetellingImpl> findAllByCampaignIdAndDeletedFalseOrderByCreatedAtDesc(UUID campaignId);

    Page<RetellingImpl> findAllByCampaignIdAndDeletedFalse(UUID campaignId, Pageable pageable);

    long countByCampaignIdAndDeletedFalse(UUID campaignId);
}
