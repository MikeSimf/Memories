package ru.dndmemory.domain.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.UUID;

@Table(name = Race.TABLE_NAME)
public interface Race {
    String ENTITY_NAME = "Race";
    String TABLE_NAME = "races";

    @Id
    String getCode();
    void setCode(String code);

    @Column(nullable = false, length = 120)
    String getName();
    void setName(String name);

    @Column(name = "sort_order", nullable = false)
    int getSortOrder();
    void setSortOrder(int sortOrder);

    @Column(name = "icon_file_id")
    UUID getIconFileId();
    void setIconFileId(UUID iconFileId);
}
