package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import java.util.UUID;

@Entity(name = HeroItem.ENTITY_NAME)
@Table(name = HeroItem.TABLE_NAME)
@Access(AccessType.FIELD)
public class HeroItemImpl implements HeroItem {

    @Id
    private UUID id;

    @Column(name = "hero_id", nullable = false)
    private UUID heroId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "item_id")
    private UUID itemId;

    @Column
    private Integer quantity;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(nullable = false)
    private int position = 0;

    public HeroItemImpl() {
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public void setId(UUID value) {
        this.id = value;
    }

    @Override
    public UUID getHeroId() {
        return heroId;
    }

    @Override
    public void setHeroId(UUID value) {
        this.heroId = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String value) {
        this.name = value;
    }

    @Override
    public UUID getItemId() {
        return itemId;
    }

    @Override
    public void setItemId(UUID value) {
        this.itemId = value;
    }

    @Override
    public Integer getQuantity() {
        return quantity;
    }

    @Override
    public void setQuantity(Integer value) {
        this.quantity = value;
    }

    @Override
    public String getNotes() {
        return notes;
    }

    @Override
    public void setNotes(String value) {
        this.notes = value;
    }

    @Override
    public int getPosition() {
        return position;
    }

    @Override
    public void setPosition(int value) {
        this.position = value;
    }
}
