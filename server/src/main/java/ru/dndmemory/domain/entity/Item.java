package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import ru.dndmemory.domain.extender.GameEntity;

import javax.persistence.Column;
import javax.persistence.Table;
import java.util.UUID;

/** Предмет. */
@Table(name = Item.TABLE_NAME)
public interface Item extends GameEntity {

    String ENTITY_NAME = "Item";
    String TABLE_NAME = "items";

    @Column(name = "item_type", length = 40)
    String getItemType();
    void setItemType(String itemType);

    @Column(name = "owner_name")
    String getOwnerName();
    void setOwnerName(String ownerName);

    @Column(name = "owner_hero_id")
    UUID getOwnerHeroId();
    void setOwnerHeroId(UUID ownerHeroId);

    @Column(name = "owner_character_id")
    UUID getOwnerCharacterId();
    void setOwnerCharacterId(UUID ownerCharacterId);

    Boolean getMagic();
    void setMagic(Boolean magic);

    @DefaultValue("false")
    @Column(name = "has_setting", nullable = false)
    boolean isHasSetting();
    void setHasSetting(boolean hasSetting);

    @Column(name = "configured_hero_id")
    UUID getConfiguredHeroId();
    void setConfiguredHeroId(UUID configuredHeroId);

    @DefaultValue("true")
    @Column(nullable = false)
    boolean isIntact();
    void setIntact(boolean intact);

    @Override
    default String matchKey() {
        return GameEntity.normalizePart(getName());
    }
}
