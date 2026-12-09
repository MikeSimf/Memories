package ru.dndmemory.domain.entity;

import ru.dndmemory.codegen.DefaultValue;
import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.UUID;

@Table(name = CardBlock.TABLE_NAME)
public interface CardBlock {
    String ENTITY_NAME = "CardBlock";
    String TABLE_NAME = "card_blocks";
    @Id UUID getId(); void setId(UUID id);
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "template_id", nullable = false) CardTemplate getTemplate(); void setTemplate(CardTemplate template);
    @Column(length = 40) String getField(); void setField(String field);
    @DefaultValue("TEXT") @Column(nullable = false, length = 20) String getDisplay(); void setDisplay(String display);
    @Column(nullable = false) float getX(); void setX(float x);
    @Column(nullable = false) float getY(); void setY(float y);
    @DefaultValue("100") @Column(nullable = false) float getWidth(); void setWidth(float width);
    @DefaultValue("24") @Column(nullable = false) float getHeight(); void setHeight(float height);
    @DefaultValue("14") @Column(name = "font_size", nullable = false) float getFontSize(); void setFontSize(float fontSize);
    @Column(name = "sort_order", nullable = false) int getSortOrder(); void setSortOrder(int sortOrder);
    @Column(name = "text_value", columnDefinition = "text") String getTextValue(); void setTextValue(String textValue);
    @Column String getColor(); void setColor(String color);
    @Column(name = "z_index", nullable = false) int getZIndex(); void setZIndex(int zIndex);
}
