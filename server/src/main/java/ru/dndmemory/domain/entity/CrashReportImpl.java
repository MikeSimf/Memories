package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import java.util.UUID;
import java.time.Instant;

@Entity(name = CrashReport.ENTITY_NAME)
@Table(name = CrashReport.TABLE_NAME)
@Access(AccessType.FIELD)
public class CrashReportImpl implements CrashReport {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "app_version")
    private String appVersion;

    @Column
    private String device;

    @Column(columnDefinition = "text")
    private String stacktrace;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public CrashReportImpl() {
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
    public String getAppVersion() {
        return appVersion;
    }

    @Override
    public void setAppVersion(String value) {
        this.appVersion = value;
    }

    @Override
    public String getDevice() {
        return device;
    }

    @Override
    public void setDevice(String value) {
        this.device = value;
    }

    @Override
    public String getStacktrace() {
        return stacktrace;
    }

    @Override
    public void setStacktrace(String value) {
        this.stacktrace = value;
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
