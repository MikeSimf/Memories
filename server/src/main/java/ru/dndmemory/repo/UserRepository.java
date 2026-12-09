package ru.dndmemory.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dndmemory.domain.entity.User;
import ru.dndmemory.domain.entity.UserImpl;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserImpl, UUID> {

    Optional<UserImpl> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    /** Логин хранится в нижнем регистре, поэтому поиск точный. */
    Optional<UserImpl> findByLogin(String login);

    boolean existsByLogin(String login);

    /** Телефон хранится в нормализованном виде (+7XXXXXXXXXX). */
    Optional<UserImpl> findByPhone(String phone);

    boolean existsByPhone(String phone);
}
