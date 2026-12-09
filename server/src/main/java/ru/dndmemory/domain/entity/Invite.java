package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.MemberRole;
import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Table(name = Invite.TABLE_NAME)
public interface Invite {
    String ENTITY_NAME = "Invite";
    String TABLE_NAME = "invites";
    int MAX_USES = 10;
    @Id UUID getId(); void setId(UUID id);
    @Column(name = "campaign_id", nullable = false) UUID getCampaignId(); void setCampaignId(UUID campaignId);
    @Column(nullable = false, unique = true, length = 32) String getToken(); void setToken(String token);
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) MemberRole getRole(); void setRole(MemberRole role);
    @Column(name = "linked_hero_id") UUID getLinkedHeroId(); void setLinkedHeroId(UUID linkedHeroId);
    @Column(name = "created_by") UUID getCreatedBy(); void setCreatedBy(UUID createdBy);
    @Column(name = "expires_at", nullable = false) Instant getExpiresAt(); void setExpiresAt(Instant expiresAt);
    @DefaultValue("MAX_USES") @Column(name = "max_uses", nullable = false) int getMaxUses(); void setMaxUses(int maxUses);
    @Column(nullable = false) int getUses(); void setUses(int uses);
    @Column(nullable = false) boolean isRevoked(); void setRevoked(boolean revoked);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
    default boolean isValid() { return !isRevoked() && getUses() < getMaxUses() && getExpiresAt() != null && getExpiresAt().isAfter(Instant.now()); }
    default void consume() { setUses(getUses() + 1); }
}
