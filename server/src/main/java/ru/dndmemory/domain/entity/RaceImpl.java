package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import java.util.UUID;

@Entity(name = Race.ENTITY_NAME)
@Table(name = Race.TABLE_NAME)
@Access(AccessType.FIELD)
public class RaceImpl implements Race {

    @Id
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "icon_file_id")
    private UUID iconFileId;

    public RaceImpl() {
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public void setCode(String value) {
        this.code = value;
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
    public int getSortOrder() {
        return sortOrder;
    }

    @Override
    public void setSortOrder(int value) {
        this.sortOrder = value;
    }

    @Override
    public UUID getIconFileId() {
        return iconFileId;
    }

    @Override
    public void setIconFileId(UUID value) {
        this.iconFileId = value;
    }
}
