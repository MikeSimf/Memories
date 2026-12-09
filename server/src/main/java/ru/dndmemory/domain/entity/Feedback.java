package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Table(name = Feedback.TABLE_NAME)
public interface Feedback {
    String ENTITY_NAME = "Feedback";
    String TABLE_NAME = "feedback";

    @Id UUID getId(); void setId(UUID id);
    @Column(name = "user_id") UUID getUserId(); void setUserId(UUID userId);
    @Column String getEmail(); void setEmail(String email);
    @Column(columnDefinition = "text") String getMessage(); void setMessage(String message);
    @Column String getPage(); void setPage(String page);
    @DefaultValue("NEW") @Column(nullable = false, length = 20) String getStatus(); void setStatus(String status);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
}
