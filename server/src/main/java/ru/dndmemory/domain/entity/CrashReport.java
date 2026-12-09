package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Table(name = CrashReport.TABLE_NAME)
public interface CrashReport {
    String ENTITY_NAME = "CrashReport";
    String TABLE_NAME = "crash_reports";

    @Id UUID getId(); void setId(UUID id);
    @Column(name = "user_id") UUID getUserId(); void setUserId(UUID userId);
    @Column(name = "app_version") String getAppVersion(); void setAppVersion(String appVersion);
    @Column String getDevice(); void setDevice(String device);
    @Column(columnDefinition = "text") String getStacktrace(); void setStacktrace(String stacktrace);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
}
