package ru.dndmemory.codegen;

import java.lang.Class;
import java.lang.reflect.Field;
import java.util.Locale;

/**
 * Описание интерфейса-доменной сущности: имя, таблица, вид.
 */
public final class EntityInterfaceDescriptor {

    public enum Kind { HERO, CHARACTER, LOCATION, ITEM, MATERIAL }

    private final Class<?> type;
    private final String entityName;
    private final String tableName;
    private final Kind kind;

    private EntityInterfaceDescriptor(Class<?> type, String entityName, String tableName, Kind kind) {
        this.type = type;
        this.entityName = entityName;
        this.tableName = tableName;
        this.kind = kind;
    }

    /** Описывает интерфейс по его простому имени и константам {@code ENTITY_NAME}/{@code TABLE_NAME}. */
    public static EntityInterfaceDescriptor of(Class<?> type) {
        String simpleName = type.getSimpleName();
        String entityName = simpleName;
        String tableName = simpleName + "s";
        Kind kind = Kind.MATERIAL;
        switch (simpleName.toLowerCase(Locale.ROOT)) {
            case "hero":
                kind = Kind.HERO;
                break;
            case "character":
                kind = Kind.CHARACTER;
                break;
            case "location":
                kind = Kind.LOCATION;
                break;
            case "item":
                kind = Kind.ITEM;
                break;
            case "material":
                kind = Kind.MATERIAL;
                break;
            default:
                kind = Kind.MATERIAL;
        }
        try {
            Field tableField = type.getField("TABLE_NAME");
            tableName = (String) tableField.get(null);
        } catch (Exception ignored) {
            // Таблица не объявлена константой — используем значение по умолчанию.
        }
        return new EntityInterfaceDescriptor(type, entityName, tableName, kind);
    }

    public Class<?> type() {
        return type;
    }

    public String entityName() {
        return entityName;
    }

    public String tableName() {
        return tableName;
    }

    public Kind kind() {
        return kind;
    }
}
