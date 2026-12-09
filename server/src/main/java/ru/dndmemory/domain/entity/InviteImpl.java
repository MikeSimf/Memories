package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.UUID;
import java.time.Instant;
import ru.dndmemory.domain.MemberRole;

@Entity(name = Invite.ENTITY_NAME)
@Table(name = Invite.TABLE_NAME)
@Access(AccessType.FIELD)
public class InviteImpl implements Invite {

    @Id
    private UUID id;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(nullable = false, unique = true, length = 32)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberRole role;

    @Column(name = "linked_hero_id")
    private UUID linkedHeroId;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "max_uses", nullable = false)
    private int maxUses = MAX_USES;

    @Column(nullable = false)
    private int uses;

    @Column(nullable = false)
    private boolean revoked;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public InviteImpl() {
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public void setId(UUID value) {
        this.id = value;
    }

    @Override
    public UUID getCampaignId() {
        return campaignId;
    }

    @Override
    public void setCampaignId(UUID value) {
        this.campaignId = value;
    }

    @Override
    public String getToken() {
        return token;
    }

    @Override
    public void setToken(String value) {
        this.token = value;
    }

    @Override
    public MemberRole getRole() {
        return role;
    }

    @Override
    public void setRole(MemberRole value) {
        this.role = value;
    }

    @Override
    public UUID getLinkedHeroId() {
        return linkedHeroId;
    }

    @Override
    public void setLinkedHeroId(UUID value) {
        this.linkedHeroId = value;
    }

    @Override
    public UUID getCreatedBy() {
        return createdBy;
    }

    @Override
    public void setCreatedBy(UUID value) {
        this.createdBy = value;
    }

    @Override
    public Instant getExpiresAt() {
        return expiresAt;
    }

    @Override
    public void setExpiresAt(Instant value) {
        this.expiresAt = value;
    }

    @Override
    public int getMaxUses() {
        return maxUses;
    }

    @Override
    public void setMaxUses(int value) {
        this.maxUses = value;
    }

    @Override
    public int getUses() {
        return uses;
    }

    @Override
    public void setUses(int value) {
        this.uses = value;
    }

    @Override
    public boolean isRevoked() {
        return revoked;
    }

    @Override
    public void setRevoked(boolean value) {
        this.revoked = value;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public void setCreatedAt(Instant value) {
        this.createdAt = value;
    }
}
