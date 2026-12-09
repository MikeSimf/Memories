package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import java.util.UUID;
import java.time.Instant;

@Entity(name = StoredFile.ENTITY_NAME)
@Table(name = StoredFile.TABLE_NAME)
@Access(AccessType.FIELD)
public class StoredFileImpl implements StoredFile {

    @Id
    private UUID id;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "storage_path", nullable = false)
    private String storagePath;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public StoredFileImpl() {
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
    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    @Override
    public void setOwnerUserId(UUID value) {
        this.ownerUserId = value;
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    @Override
    public void setFileName(String value) {
        this.fileName = value;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public void setContentType(String value) {
        this.contentType = value;
    }

    @Override
    public long getSizeBytes() {
        return sizeBytes;
    }

    @Override
    public void setSizeBytes(long value) {
        this.sizeBytes = value;
    }

    @Override
    public String getStoragePath() {
        return storagePath;
    }

    @Override
    public void setStoragePath(String value) {
        this.storagePath = value;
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
