package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.UUID;

@Table(name = HeroItem.TABLE_NAME)
public interface HeroItem {
    String ENTITY_NAME = "HeroItem";
    String TABLE_NAME = "hero_items";
    @Id UUID getId(); void setId(UUID id);
    @Column(name = "hero_id", nullable = false) UUID getHeroId(); void setHeroId(UUID heroId);
    @Column(nullable = false, length = 200) String getName(); void setName(String name);
    @Column(name = "item_id") UUID getItemId(); void setItemId(UUID itemId);
    @Column Integer getQuantity(); void setQuantity(Integer quantity);
    @Column(columnDefinition = "text") String getNotes(); void setNotes(String notes);
    @DefaultValue("0") @Column(nullable = false) int getPosition(); void setPosition(int position);
}
