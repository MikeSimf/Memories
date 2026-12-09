package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Table(name = CardTemplate.TABLE_NAME)
public interface CardTemplate {
    String ENTITY_NAME = "CardTemplate";
    String TABLE_NAME = "card_templates";
    @Id UUID getId(); void setId(UUID id);
    @Column(nullable = false, length = 200) String getName(); void setName(String name);
    @Column(name = "object_type", nullable = false, length = 20) String getObjectType(); void setObjectType(String objectType);
    @DefaultValue("LIST") @Column(nullable = false, length = 20) String getKind(); void setKind(String kind);
    @DefaultValue("true") @Column(columnDefinition = "text") String getFormula(); void setFormula(String formula);
    @Column(nullable = false) int getPriority(); void setPriority(int priority);
    @Column(name = "is_default", nullable = false) boolean isDefault(); void setDefault(boolean isDefault);
    @DefaultValue("Instant.now()") @Column(name = "created_at", nullable = false) Instant getCreatedAt(); void setCreatedAt(Instant createdAt);
    @DefaultValue("Instant.now()") @Column(name = "updated_at", nullable = false) Instant getUpdatedAt(); void setUpdatedAt(Instant updatedAt);
    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("sortOrder ASC")
    List<CardBlock> getBlocks(); void setBlocks(List<CardBlock> blocks);
}
