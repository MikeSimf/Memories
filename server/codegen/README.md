# Codegen сущностей

Интерфейсы в `src/main/java/ru/dndmemory/domain/entity` — единственное описание модели.
JPA-классы `*Impl` генерируются из них.

## Правила интерфейса

- `@Table(name = Entity.TABLE_NAME)` — маркер интерфейса-сущности.
- `@Entity` на интерфейсе не ставится: Hibernate начал бы мапить сам интерфейс.
- Поля описываются парой getter/setter с `javax.persistence`-аннотациями на getter.
- Общие поля — в `domain/extender` (`GameEntity`, `CampaignOwned`, `Auditable`, `Syncable`, `Named`).
- Связи — обычные `@ManyToOne`/`@OneToMany`; генератор подставляет `*Impl` по типу.
- Коллекции сущностей объявляются как `List<Interface>`, генератор делает `List<InterfaceImpl>`.
- Значение по умолчанию — `@DefaultValue("...")` из `ru.dndmemory.codegen`.

## Запуск

```bash
cd server
node codegen/generate.js
```

Сгенерированные файлы лежат рядом с интерфейсами и коммитятся: сборка не требует Node.
После изменения интерфейса нужно перегенерировать и закоммитить `*Impl`.

## Ограничения

- генератор не поддерживает `@EmbeddedId`, `@Inheritance`, `@DiscriminatorColumn`;
- для нестандартных связей используйте явный `targetEntity`;
- сложные каскады и `mappedBy` задаются в аннотации интерфейса.
