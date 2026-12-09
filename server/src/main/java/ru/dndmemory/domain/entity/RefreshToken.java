package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Table(name = RefreshToken.TABLE_NAME)
public interface RefreshToken {
    String ENTITY_NAME = "RefreshToken";
    String TABLE_NAME = "refresh_tokens";
    @Id UUID getId(); void setId(UUID id);
    @Column(name = "user_id", nullable = false) UUID getUserId(); void setUserId(UUID userId);
    @Column(name = "token_hash", nullable = false, unique = true, length = 64) String getTokenHash(); void setTokenHash(String tokenHash);
    @Column(name = "expires_at", nullable = false) Instant getExpiresAt(); void setExpiresAt(Instant expiresAt);
    @Column(nullable = false) boolean isRevoked(); void setRevoked(boolean revoked);
    @Column(name = "user_agent") String getUserAgent(); void setUserAgent(String userAgent);
    @Column String getPlatform(); void setPlatform(String platform);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
}
