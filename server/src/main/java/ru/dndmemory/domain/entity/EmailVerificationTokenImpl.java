package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import java.util.UUID;
import java.time.Instant;

@Entity(name = EmailVerificationToken.ENTITY_NAME)
@Table(name = EmailVerificationToken.TABLE_NAME)
@Access(AccessType.FIELD)
public class EmailVerificationTokenImpl implements EmailVerificationToken {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean used;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public EmailVerificationTokenImpl() {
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
    public String getTokenHash() {
        return tokenHash;
    }

    @Override
    public void setTokenHash(String value) {
        this.tokenHash = value;
    }

    @Override
    public Instant getExpiresAt() {
        return expiresAt;
    }

    @Override
    public void setExpiresAt(Instant value) {
        this.expiresAt = value;
    }

    @Override
    public boolean isUsed() {
        return used;
    }

    @Override
    public void setUsed(boolean value) {
        this.used = value;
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
