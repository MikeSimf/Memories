package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.Feedback;
import ru.dndmemory.domain.entity.FeedbackImpl;

import java.util.List;
import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<FeedbackImpl, UUID> {
    List<FeedbackImpl> findAllByOrderByCreatedAtDesc();
}
