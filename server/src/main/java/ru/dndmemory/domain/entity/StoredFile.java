package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Table(name = StoredFile.TABLE_NAME)
public interface StoredFile {
    String ENTITY_NAME = "StoredFile";
    String TABLE_NAME = "stored_files";

    @Id
    UUID getId(); void setId(UUID id);
    @Column(name = "owner_user_id") UUID getOwnerUserId(); void setOwnerUserId(UUID ownerUserId);
    @Column(name = "file_name", nullable = false) String getFileName(); void setFileName(String fileName);
    @Column(name = "content_type", nullable = false) String getContentType(); void setContentType(String contentType);
    @Column(name = "size_bytes", nullable = false) long getSizeBytes(); void setSizeBytes(long sizeBytes);
    @Column(name = "storage_path", nullable = false) String getStoragePath(); void setStoragePath(String storagePath);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
}
