package ru.dndmemory.domain.extender;

import javax.persistence.Column;

/** У сущности есть отображаемое имя. */
public interface Named {
    @Column(nullable = false, length = 200)
    String getName();
    void setName(String name);
}
