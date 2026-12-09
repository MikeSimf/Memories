package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.Race;
import ru.dndmemory.domain.entity.RaceImpl;

import java.util.List;

public interface RaceRepository extends JpaRepository<RaceImpl, String> {

    List<RaceImpl> findAllByOrderBySortOrderAscNameAsc();
}
