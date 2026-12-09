package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.ChangeOp;
import ru.dndmemory.domain.ObjectType;
import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Table(name = ChangeLog.TABLE_NAME)
public interface ChangeLog {
    String ENTITY_NAME = "ChangeLog";
    String TABLE_NAME = "change_log";

    @Id UUID getId(); void setId(UUID id);
    @Column(name = "campaign_id", nullable = false) UUID getCampaignId(); void setCampaignId(UUID campaignId);
    @Column(nullable = false) long getRevision(); void setRevision(long revision);
    @Enumerated(EnumType.STRING) @Column(name = "object_type", nullable = false, length = 20) ObjectType getObjectType(); void setObjectType(ObjectType objectType);
    @Column(name = "object_id", nullable = false) UUID getObjectId(); void setObjectId(UUID objectId);
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) ChangeOp getOp(); void setOp(ChangeOp op);
    @Column(columnDefinition = "text") String getPayload(); void setPayload(String payload);
    @Column(name = "actor_user_id", nullable = false) UUID getActorUserId(); void setActorUserId(UUID actorUserId);
    @Column(name = "client_change_id", length = 64) String getClientChangeId(); void setClientChangeId(String clientChangeId);
    @Column(name = "device_id") String getDeviceId(); void setDeviceId(String deviceId);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
}
