package ru.dndmemory.codegen;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация для интерфейсов, описывающих доменную сущность.
 *
 * <p>Подход, который мы повторяем из проекта на фреймворке retools: контракт сущности —
 * это интерфейс, расширяемый через наследование интерфейсов, а JPA-реализация
 * (класс с {@code @Entity} и {@code @Table}) генерируется отдельно.</p>
 *
 * <p>Интерфейс обязан объявлять константы {@code ENTITY_NAME} и {@code TABLE_NAME}
 * (например, {@code String ENTITY_NAME = "Hero"; String TABLE_NAME = "heroes";}),
 * чтобы кодген знал, какую реализацию и таблицу сгенерировать.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EntityInterface {
}
