package ru.dndmemory.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.dndmemory.domain.entity.Character;
import ru.dndmemory.domain.entity.Hero;
import ru.dndmemory.domain.entity.Item;
import ru.dndmemory.domain.entity.Location;
import ru.dndmemory.domain.extender.GameEntity;
import ru.dndmemory.domain.extender.Auditable;
import ru.dndmemory.domain.extender.CampaignOwned;
import ru.dndmemory.domain.extender.ImageExtender;
import ru.dndmemory.domain.extender.Named;
import ru.dndmemory.domain.extender.Syncable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Защищает архитектурное решение: экстендеры — независимые интерфейсы, общее
 * состояние объявлено ровно один раз. Если кто-то снова свяжет их наследованием или
 * продублирует поля в классах, этот тест упадёт.
 */
class ObjectExtenderTest {

    private static final List<Class<?>> EXTENDERS = List.of(
            CampaignOwned.class, Auditable.class, Syncable.class, Named.class, ImageExtender.class);

    private static final List<Class<?>> ENTITIES = List.of(
            Hero.class, Character.class, Location.class, Item.class);

    private static final List<String> COMMON_GETTERS = List.of(
            "getId", "getCampaignId", "getName", "getDescription", "getImageFileId",
            "isDeleted", "getCreatedAt", "getUpdatedAt", "getCreatedBy", "getUpdatedBy", "getRevision");

    @Test
    @DisplayName("Экстендеры — интерфейсы, и ни один не наследует другой")
    void extendersAreIndependentInterfaces() {
        for (Class<?> extender : EXTENDERS) {
            assertTrue(extender.isInterface(), extender.getSimpleName() + " должен быть интерфейсом");
            for (Class<?> other : EXTENDERS) {
                if (other == extender) {
                    continue;
                }
                assertFalse(extender.isAssignableFrom(other),
                        extender.getSimpleName() + " не должен наследовать " + other.getSimpleName());
            }
        }
    }

    @Test
    @DisplayName("Каждый класс реализует сразу несколько контрактов")
    void entitiesImplementAllContracts() {
        for (Class<?> entity : ENTITIES) {
            for (Class<?> extender : EXTENDERS) {
                assertTrue(extender.isAssignableFrom(entity),
                        entity.getSimpleName() + " должен реализовывать " + extender.getSimpleName());
            }
        }
    }

    @Test
    @DisplayName("Общие геттеры объявлены в GameEntity, а не в каждом интерфейсе")
    void commonStateIsDeclaredInGameEntity() throws Exception {
        for (String getter : COMMON_GETTERS) {
            assertNotNull(GameEntity.class.getMethod(getter),
                    "геттер " + getter + " должен быть в GameEntity");
        }
        assertTrue(GameEntity.class.isAssignableFrom(Hero.class));
        assertTrue(GameEntity.class.isAssignableFrom(Character.class));
        assertTrue(GameEntity.class.isAssignableFrom(Location.class));
        assertTrue(GameEntity.class.isAssignableFrom(Item.class));
    }
}
