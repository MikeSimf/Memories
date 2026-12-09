package ru.dndmemory.domain.entity;

import ru.dndmemory.domain.RetellingStatus;
import ru.dndmemory.domain.extender.Auditable;
import ru.dndmemory.domain.extender.CampaignOwned;
import ru.dndmemory.domain.extender.Syncable;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.UUID;

/** Описание сущности «пересказ». JPA-класс генерируется в RetellingImpl. */
@Table(name = Retelling.TABLE_NAME)
public interface Retelling extends CampaignOwned, Auditable, Syncable {

    String ENTITY_NAME = "Retelling";
    String TABLE_NAME = "retellings";

    @Id
    UUID getId();
    void setId(UUID id);

    @Column(name = "client_id", nullable = false)
    UUID getClientId();
    void setClientId(UUID clientId);

    @Column(nullable = false, length = 200)
    String getTitle();
    void setTitle(String title);

    @Column(columnDefinition = "text")
    String getBody();
    void setBody(String body);

    @Column(name = "author_entity_id")
    UUID getAuthorEntityId();
    void setAuthorEntityId(UUID authorEntityId);

    @Column(name = "chronicle_id")
    UUID getChronicleId();
    void setChronicleId(UUID chronicleId);

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    RetellingStatus getStatus();
    void setStatus(RetellingStatus status);
}
