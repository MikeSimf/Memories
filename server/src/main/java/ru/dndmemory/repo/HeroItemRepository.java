package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.HeroItem;
import ru.dndmemory.domain.entity.HeroItemImpl;

import java.util.List;
import java.util.UUID;

public interface HeroItemRepository extends JpaRepository<HeroItemImpl, UUID> {

    List<HeroItemImpl> findAllByHeroIdOrderByPositionAsc(UUID heroId);

    List<HeroItemImpl> findAllByHeroIdIn(List<UUID> heroIds);

    void deleteAllByHeroId(UUID heroId);
}
