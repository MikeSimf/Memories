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
import ru.dndmemory.domain.RetellingStatus;

@Entity(name = Retelling.ENTITY_NAME)
@Table(name = Retelling.TABLE_NAME)
@Access(AccessType.FIELD)
public class RetellingImpl implements Retelling {

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(nullable = false)
    private long revision;

    @Column(nullable = false)
    private boolean deleted;

    @Id
    private UUID id;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "text")
    private String body;

    @Column(name = "author_entity_id")
    private UUID authorEntityId;

    @Column(name = "chronicle_id")
    private UUID chronicleId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RetellingStatus status;

    public RetellingImpl() {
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
    public UUID getCreatedBy() {
        return createdBy;
    }

    @Override
    public void setCreatedBy(UUID value) {
        this.createdBy = value;
    }

    @Override
    public UUID getUpdatedBy() {
        return updatedBy;
    }

    @Override
    public void setUpdatedBy(UUID value) {
        this.updatedBy = value;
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

    @Override
    public long getRevision() {
        return revision;
    }

    @Override
    public void setRevision(long value) {
        this.revision = value;
    }

    @Override
    public boolean isDeleted() {
        return deleted;
    }

    @Override
    public void setDeleted(boolean value) {
        this.deleted = value;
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
    public UUID getClientId() {
        return clientId;
    }

    @Override
    public void setClientId(UUID value) {
        this.clientId = value;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void setTitle(String value) {
        this.title = value;
    }

    @Override
    public String getBody() {
        return body;
    }

    @Override
    public void setBody(String value) {
        this.body = value;
    }

    @Override
    public UUID getAuthorEntityId() {
        return authorEntityId;
    }

    @Override
    public void setAuthorEntityId(UUID value) {
        this.authorEntityId = value;
    }

    @Override
    public UUID getChronicleId() {
        return chronicleId;
    }

    @Override
    public void setChronicleId(UUID value) {
        this.chronicleId = value;
    }

    @Override
    public RetellingStatus getStatus() {
        return status;
    }

    @Override
    public void setStatus(RetellingStatus value) {
        this.status = value;
    }
}
