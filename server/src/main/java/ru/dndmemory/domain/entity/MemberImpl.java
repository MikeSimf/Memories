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
import ru.dndmemory.domain.MemberStatus;

@Entity(name = Member.ENTITY_NAME)
@Table(name = Member.TABLE_NAME)
@Access(AccessType.FIELD)
public class MemberImpl implements Member {

    @Id
    private UUID id;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberRole role;

    @Column(name = "linked_hero_id")
    private UUID linkedHeroId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberStatus status = MemberStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public MemberImpl() {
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
    public UUID getUserId() {
        return userId;
    }

    @Override
    public void setUserId(UUID value) {
        this.userId = value;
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
    public MemberStatus getStatus() {
        return status;
    }

    @Override
    public void setStatus(MemberStatus value) {
        this.status = value;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public void setCreatedAt(Instant value) {
        this.createdAt = value;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public void setUpdatedAt(Instant value) {
        this.updatedAt = value;
    }
}
