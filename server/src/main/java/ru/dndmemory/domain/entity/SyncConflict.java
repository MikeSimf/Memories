package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.ObjectType;
import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Table(name = SyncConflict.TABLE_NAME)
public interface SyncConflict {
    String ENTITY_NAME = "SyncConflict";
    String TABLE_NAME = "sync_conflicts";

    @Id UUID getId(); void setId(UUID id);
    @Column(name = "campaign_id", nullable = false) UUID getCampaignId(); void setCampaignId(UUID campaignId);
    @Enumerated(EnumType.STRING) @Column(name = "object_type", nullable = false, length = 20) ObjectType getObjectType(); void setObjectType(ObjectType objectType);
    @Column(name = "object_id", nullable = false) UUID getObjectId(); void setObjectId(UUID objectId);
    @Column(name = "client_change_id", length = 64) String getClientChangeId(); void setClientChangeId(String clientChangeId);
    @Column(name = "actor_user_id", nullable = false) UUID getActorUserId(); void setActorUserId(UUID actorUserId);
    @Column(length = 40) String getReason(); void setReason(String reason);
    @Column(name = "server_payload", columnDefinition = "text") String getServerPayload(); void setServerPayload(String serverPayload);
    @Column(name = "client_payload", columnDefinition = "text") String getClientPayload(); void setClientPayload(String clientPayload);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
}
