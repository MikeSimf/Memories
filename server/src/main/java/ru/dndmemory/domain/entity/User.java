package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Пользователь. */
@Table(name = User.TABLE_NAME)
public interface User {

    String ENTITY_NAME = "User";
    String TABLE_NAME = "users";

    @Id
    UUID getId();
    void setId(UUID id);

    @Column(nullable = false, unique = true, length = 32)
    String getLogin();
    void setLogin(String login);

    @Column(nullable = false, unique = true, length = 320)
    String getEmail();
    void setEmail(String email);

    @Column(nullable = false)
    boolean isSuperuser();
    void setSuperuser(boolean superuser);

    @Column(name = "email_verified", nullable = false)
    boolean isEmailVerified();
    void setEmailVerified(boolean emailVerified);

    @Column(name = "password_hash", nullable = false, length = 120)
    String getPasswordHash();
    void setPasswordHash(String passwordHash);

    @Column(name = "display_name", nullable = false, length = 120)
    String getDisplayName();
    void setDisplayName(String displayName);

    @Column(name = "avatar_file_id")
    UUID getAvatarFileId();
    void setAvatarFileId(UUID avatarFileId);

    @Column(length = 32)
    String getPhone();
    void setPhone(String phone);

    @DefaultValue("Instant.now()")
    @Column(name = "created_at", nullable = false)
    Instant getCreatedAt();
    void setCreatedAt(Instant createdAt);

    @DefaultValue("Instant.now()")
    @Column(name = "updated_at", nullable = false)
    Instant getUpdatedAt();
    void setUpdatedAt(Instant updatedAt);

    default boolean hasPassword() {
        return getPasswordHash() != null && !getPasswordHash().isEmpty();
    }
}
