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
import ru.dndmemory.domain.ChangeOp;

@Entity(name = ChangeLog.ENTITY_NAME)
@Table(name = ChangeLog.TABLE_NAME)
@Access(AccessType.FIELD)
public class ChangeLogImpl implements ChangeLog {

    @Id
    private UUID id;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(nullable = false)
    private long revision;

    @Enumerated(EnumType.STRING)
    @Column(name = "object_type", nullable = false, length = 20)
    private ObjectType objectType;

    @Column(name = "object_id", nullable = false)
    private UUID objectId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChangeOp op;

    @Column(columnDefinition = "text")
    private String payload;

    @Column(name = "actor_user_id", nullable = false)
    private UUID actorUserId;

    @Column(name = "client_change_id", length = 64)
    private String clientChangeId;

    @Column(name = "device_id")
    private String deviceId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public ChangeLogImpl() {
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
    public long getRevision() {
        return revision;
    }

    @Override
    public void setRevision(long value) {
        this.revision = value;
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
    public ChangeOp getOp() {
        return op;
    }

    @Override
    public void setOp(ChangeOp value) {
        this.op = value;
    }

    @Override
    public String getPayload() {
        return payload;
    }

    @Override
    public void setPayload(String value) {
        this.payload = value;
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
    public String getClientChangeId() {
        return clientChangeId;
    }

    @Override
    public void setClientChangeId(String value) {
        this.clientChangeId = value;
    }

    @Override
    public String getDeviceId() {
        return deviceId;
    }

    @Override
    public void setDeviceId(String value) {
        this.deviceId = value;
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
