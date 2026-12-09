package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.extender.GameEntity;

import javax.persistence.Column;
import javax.persistence.Table;

/** Локация мира. */
@Table(name = Location.TABLE_NAME)
public interface Location extends GameEntity {

    String ENTITY_NAME = "Location";
    String TABLE_NAME = "locations";

    @Column(name = "location_type", length = 40)
    String getLocationType();
    void setLocationType(String locationType);

    @DefaultValue("true")
    @Column(nullable = false)
    boolean isIntact();
    void setIntact(boolean intact);

    @Override
    default String matchKey() {
        return GameEntity.normalizePart(getName());
    }
}
