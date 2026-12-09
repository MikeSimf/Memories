package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.StoredFile;
import ru.dndmemory.domain.entity.StoredFileImpl;

import java.util.UUID;

public interface StoredFileRepository extends JpaRepository<StoredFileImpl, UUID> {
}
