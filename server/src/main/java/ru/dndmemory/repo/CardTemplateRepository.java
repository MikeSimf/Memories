package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.CardTemplate;
import ru.dndmemory.domain.entity.CardTemplateImpl;

import java.util.List;
import java.util.UUID;

public interface CardTemplateRepository extends JpaRepository<CardTemplateImpl, UUID> {
    List<CardTemplateImpl> findAllByOrderByObjectTypeAscPriorityDesc();
    List<CardTemplateImpl> findAllByObjectTypeAndKindOrderByPriorityDesc(String objectType, String kind);
}
