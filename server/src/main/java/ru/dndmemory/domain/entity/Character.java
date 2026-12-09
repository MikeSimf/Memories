package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.extender.GameEntity;

import javax.persistence.Column;
import javax.persistence.Table;

/** Встреченный персонаж. */
@Table(name = Character.TABLE_NAME)
public interface Character extends GameEntity {

    String ENTITY_NAME = "Character";
    String TABLE_NAME = "characters";

    @Column(length = 120)
    String getRace();
    void setRace(String race);

    @Column(length = 120)
    String getKlass();
    void setKlass(String klass);

    @DefaultValue("true")
    Boolean getAlive();
    void setAlive(Boolean alive);

    @DefaultValue("\"unknown\"")
    @Column(length = 16, nullable = false)
    String getGender();
    void setGender(String gender);

    @Column(name = "short_description", columnDefinition = "text")
    String getShortDescription();
    void setShortDescription(String shortDescription);

    @Override
    default String matchReason() {
        return "matched_by_name_and_race";
    }

    @Override
    default String matchKey() {
        return GameEntity.normalizePart(getName()) + "|" + GameEntity.normalizePart(getRace());
    }
}
