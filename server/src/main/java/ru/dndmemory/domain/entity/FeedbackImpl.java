package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import java.util.UUID;
import java.time.Instant;

@Entity(name = Feedback.ENTITY_NAME)
@Table(name = Feedback.TABLE_NAME)
@Access(AccessType.FIELD)
public class FeedbackImpl implements Feedback {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column
    private String email;

    @Column(columnDefinition = "text")
    private String message;

    @Column
    private String page;

    @Column(nullable = false, length = 20)
    private String status = "NEW";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public FeedbackImpl() {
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
    public UUID getUserId() {
        return userId;
    }

    @Override
    public void setUserId(UUID value) {
        this.userId = value;
    }

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public void setEmail(String value) {
        this.email = value;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public void setMessage(String value) {
        this.message = value;
    }

    @Override
    public String getPage() {
        return page;
    }

    @Override
    public void setPage(String value) {
        this.page = value;
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public void setStatus(String value) {
        this.status = value;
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
