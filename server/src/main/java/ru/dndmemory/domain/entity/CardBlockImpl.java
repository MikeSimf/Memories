package ru.dndmemory.domain.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.ManyToOne;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import java.util.UUID;

@Entity(name = CardBlock.ENTITY_NAME)
@Table(name = CardBlock.TABLE_NAME)
@Access(AccessType.FIELD)
public class CardBlockImpl implements CardBlock {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private CardTemplateImpl template;

    @Column(length = 40)
    private String field;

    @Column(nullable = false, length = 20)
    private String display = "TEXT";

    @Column(nullable = false)
    private float x;

    @Column(nullable = false)
    private float y;

    @Column(nullable = false)
    private float width = 100;

    @Column(nullable = false)
    private float height = 24;

    @Column(name = "font_size", nullable = false)
    private float fontSize = 14;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "text_value", columnDefinition = "text")
    private String textValue;

    @Column
    private String color;

    @Column(name = "z_index", nullable = false)
    private int zIndex;

    public CardBlockImpl() {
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
    public CardTemplate getTemplate() {
        return template;
    }

    @Override
    public void setTemplate(CardTemplate value) {
        this.template = (CardTemplateImpl) value;
    }

    @Override
    public String getField() {
        return field;
    }

    @Override
    public void setField(String value) {
        this.field = value;
    }

    @Override
    public String getDisplay() {
        return display;
    }

    @Override
    public void setDisplay(String value) {
        this.display = value;
    }

    @Override
    public float getX() {
        return x;
    }

    @Override
    public void setX(float value) {
        this.x = value;
    }

    @Override
    public float getY() {
        return y;
    }

    @Override
    public void setY(float value) {
        this.y = value;
    }

    @Override
    public float getWidth() {
        return width;
    }

    @Override
    public void setWidth(float value) {
        this.width = value;
    }

    @Override
    public float getHeight() {
        return height;
    }

    @Override
    public void setHeight(float value) {
        this.height = value;
    }

    @Override
    public float getFontSize() {
        return fontSize;
    }

    @Override
    public void setFontSize(float value) {
        this.fontSize = value;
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
    public String getTextValue() {
        return textValue;
    }

    @Override
    public void setTextValue(String value) {
        this.textValue = value;
    }

    @Override
    public String getColor() {
        return color;
    }

    @Override
    public void setColor(String value) {
        this.color = value;
    }

    @Override
    public int getZIndex() {
        return zIndex;
    }

    @Override
    public void setZIndex(int value) {
        this.zIndex = value;
    }
}
