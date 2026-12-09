package ru.dndmemory.domain.extender;

import javax.persistence.Column;
import javax.persistence.Id;
import java.util.UUID;

/** Общие поля объекта справочника. */
public interface GameEntity extends CampaignOwned, Auditable, Syncable, Named, ImageExtender,
        GameEntityExtender, NamedExtender, SyncExtended {

    @Id
    UUID getId();
    void setId(UUID id);

    @Column(columnDefinition = "text")
    String getDescription();
    void setDescription(String description);

    static String normalizePart(String value) {
        return value == null ? "" : value.trim().toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", " ");
    }

    default String matchKey() {
        return normalizePart(getName());
    }

    default String matchReason() {
        return "matched_by_name";
    }

    @Column(name = "gm_note", columnDefinition = "text")
    String getGmNote();
    void setGmNote(String gmNote);
}
