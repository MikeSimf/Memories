package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.CrashReport;
import ru.dndmemory.domain.entity.CrashReportImpl;

import java.util.List;
import java.util.UUID;

public interface CrashReportRepository extends JpaRepository<CrashReportImpl, UUID> {
    List<CrashReportImpl> findAllByOrderByCreatedAtDesc();
}
