package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.MemberRole;
import ru.dndmemory.domain.MemberStatus;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Участник кампании. */
@Table(name = Member.TABLE_NAME)
public interface Member {

    String ENTITY_NAME = "Member";
    String TABLE_NAME = "members";

    @Id
    UUID getId();
    void setId(UUID id);

    @Column(name = "campaign_id", nullable = false)
    UUID getCampaignId();
    void setCampaignId(UUID campaignId);

    @Column(name = "user_id", nullable = false)
    UUID getUserId();
    void setUserId(UUID userId);

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    MemberRole getRole();
    void setRole(MemberRole role);

    @Column(name = "linked_hero_id")
    UUID getLinkedHeroId();
    void setLinkedHeroId(UUID linkedHeroId);

    @DefaultValue("MemberStatus.ACTIVE")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    MemberStatus getStatus();
    void setStatus(MemberStatus status);

    @DefaultValue("Instant.now()")
    @Column(name = "created_at", nullable = false)
    Instant getCreatedAt();
    void setCreatedAt(Instant createdAt);

    @DefaultValue("Instant.now()")
    @Column(name = "updated_at", nullable = false)
    Instant getUpdatedAt();
    void setUpdatedAt(Instant updatedAt);

    default boolean isOwner() {
        return getRole() == MemberRole.OWNER;
    }

    default boolean canEditObjects() {
        return getRole() == MemberRole.OWNER || getRole() == MemberRole.EDITOR_MASTER || getRole() == MemberRole.EDITOR_HERO;
    }
}
