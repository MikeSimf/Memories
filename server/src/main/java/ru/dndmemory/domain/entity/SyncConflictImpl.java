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
import ru.dndmemory.domain.ObjectType;

@Entity(name = SyncConflict.ENTITY_NAME)
@Table(name = SyncConflict.TABLE_NAME)
@Access(AccessType.FIELD)
public class SyncConflictImpl implements SyncConflict {

    @Id
    private UUID id;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Enumerated(EnumType.STRING)
    @Column(name = "object_type", nullable = false, length = 20)
    private ObjectType objectType;

    @Column(name = "object_id", nullable = false)
    private UUID objectId;

    @Column(name = "client_change_id", length = 64)
    private String clientChangeId;

    @Column(name = "actor_user_id", nullable = false)
    private UUID actorUserId;

    @Column(length = 40)
    private String reason;

    @Column(name = "server_payload", columnDefinition = "text")
    private String serverPayload;

    @Column(name = "client_payload", columnDefinition = "text")
    private String clientPayload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public SyncConflictImpl() {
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
    public ObjectType getObjectType() {
        return objectType;
    }

    @Override
    public void setObjectType(ObjectType value) {
        this.objectType = value;
    }

    @Override
    public UUID getObjectId() {
        return objectId;
    }

    @Override
    public void setObjectId(UUID value) {
        this.objectId = value;
    }

    @Override
    public String getClientChangeId() {
        return clientChangeId;
    }

    @Override
    public void setClientChangeId(String value) {
        this.clientChangeId = value;
    }

    @Override
    public UUID getActorUserId() {
        return actorUserId;
    }

    @Override
    public void setActorUserId(UUID value) {
        this.actorUserId = value;
    }

    @Override
    public String getReason() {
        return reason;
    }

    @Override
    public void setReason(String value) {
        this.reason = value;
    }

    @Override
    public String getServerPayload() {
        return serverPayload;
    }

    @Override
    public void setServerPayload(String value) {
        this.serverPayload = value;
    }

    @Override
    public String getClientPayload() {
        return clientPayload;
    }

    @Override
    public void setClientPayload(String value) {
        this.clientPayload = value;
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
