package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Кампания — корень справочника. */
@Table(name = Campaign.TABLE_NAME)
public interface Campaign {

    String ENTITY_NAME = "Campaign";
    String TABLE_NAME = "campaigns";

    @Id
    UUID getId();
    void setId(UUID id);

    @Column(nullable = false, length = 200)
    String getTitle();
    void setTitle(String title);

    @Column(columnDefinition = "text")
    String getDescription();
    void setDescription(String description);

    @Column(name = "team_color", length = 16)
    String getTeamColor();
    void setTeamColor(String teamColor);

    @Column(name = "owner_user_id", nullable = false)
    UUID getOwnerUserId();
    void setOwnerUserId(UUID ownerUserId);

    @Column(nullable = false)
    long getRevision();
    void setRevision(long revision);

    @Column(nullable = false)
    boolean isDeleted();
    void setDeleted(boolean deleted);

    @DefaultValue("Instant.now()")
    @Column(name = "created_at", nullable = false)
    Instant getCreatedAt();
    void setCreatedAt(Instant createdAt);

    @DefaultValue("Instant.now()")
    @Column(name = "updated_at", nullable = false)
    Instant getUpdatedAt();
    void setUpdatedAt(Instant updatedAt);

    default void touch() {
        setUpdatedAt(Instant.now());
    }
}
