package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.extender.GameEntity;

import javax.persistence.Column;
import javax.persistence.Table;

/** Фото-материал кампании. */
@Table(name = Material.TABLE_NAME)
public interface Material extends GameEntity {

    String ENTITY_NAME = "Material";
    String TABLE_NAME = "materials";

    @DefaultValue("false")
    @Column(name = "private_flag", nullable = false)
    boolean isPrivateMaterial();
    void setPrivateMaterial(boolean privateMaterial);
}
