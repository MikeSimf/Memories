package ru.dndmemory.domain.extender;

import javax.persistence.Column;
import java.time.Instant;
import java.util.UUID;

/** Кто и когда создал и изменил запись. */
public interface Auditable {
    @Column(name = "created_by", nullable = false)
    UUID getCreatedBy();
    void setCreatedBy(UUID createdBy);

    @Column(name = "updated_by", nullable = false)
    UUID getUpdatedBy();
    void setUpdatedBy(UUID updatedBy);

    @Column(name = "created_at", nullable = false)
    Instant getCreatedAt();
    void setCreatedAt(Instant createdAt);

    @Column(name = "updated_at", nullable = false)
    Instant getUpdatedAt();
    void setUpdatedAt(Instant updatedAt);
}
