package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.OneToMany;
import javax.persistence.CascadeType;
import javax.persistence.FetchType;
import javax.persistence.OrderBy;
import java.util.UUID;
import java.time.Instant;
import java.util.List;

@Entity(name = CardTemplate.ENTITY_NAME)
@Table(name = CardTemplate.TABLE_NAME)
@Access(AccessType.FIELD)
public class CardTemplateImpl implements CardTemplate {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "object_type", nullable = false, length = 20)
    private String objectType;

    @Column(nullable = false, length = 20)
    private String kind = "LIST";

    @Column(columnDefinition = "text")
    private String formula = "true";

    @Column(nullable = false)
    private int priority;

    @Column(name = "is_default", nullable = false)
    private boolean defaultValue;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("sortOrder ASC")
    private List<CardBlockImpl> blocks = new java.util.ArrayList<>();

    public CardTemplateImpl() {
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
    public String getName() {
        return name;
    }

    @Override
    public void setName(String value) {
        this.name = value;
    }

    @Override
    public String getObjectType() {
        return objectType;
    }

    @Override
    public void setObjectType(String value) {
        this.objectType = value;
    }

    @Override
    public String getKind() {
        return kind;
    }

    @Override
    public void setKind(String value) {
        this.kind = value;
    }

    @Override
    public String getFormula() {
        return formula;
    }

    @Override
    public void setFormula(String value) {
        this.formula = value;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public void setPriority(int value) {
        this.priority = value;
    }

    @Override
    public boolean isDefault() {
        return defaultValue;
    }

    @Override
    public void setDefault(boolean value) {
        this.defaultValue = value;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public void setCreatedAt(Instant value) {
        this.createdAt = value;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public void setUpdatedAt(Instant value) {
        this.updatedAt = value;
    }

    @Override
    public List<CardBlock> getBlocks() {
        return (List<CardBlock>) (List<?>) blocks;
    }

    @Override
    public void setBlocks(List<CardBlock> value) {
        this.blocks = (List<CardBlockImpl>) (List<?>) value;
    }
}
