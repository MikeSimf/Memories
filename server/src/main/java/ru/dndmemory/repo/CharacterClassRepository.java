package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.CharacterClass;
import ru.dndmemory.domain.entity.CharacterClassImpl;

import java.util.List;

public interface CharacterClassRepository extends JpaRepository<CharacterClassImpl, String> {

    List<CharacterClassImpl> findAllByOrderBySortOrderAscNameAsc();
}
