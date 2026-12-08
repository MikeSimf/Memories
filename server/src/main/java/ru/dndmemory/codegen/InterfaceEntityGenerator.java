package ru.dndmemory.codegen;

import java.util.ArrayList;
import java.util.List;

/**
 * Генератор JPA-реализаций для интерфейсов-доменных сущностей.
 *
 * <p>Для каждого интерфейса с аннотацией {@link EntityInterface} генерирует класс-реализацию:
 * наследует {@code ru.dndmemory.domain.GameEntitySupport} (общие поля и контракты) и
 * реализует интерфейс, с {@code @Entity} и {@code @Table} из констант.</p>
 */
public final class InterfaceEntityGenerator {

    public static final String GENERATED_PACKAGE = "ru.dndmemory.codegen.generated";

    private InterfaceEntityGenerator() {
    }

    public static List<EntityInterfaceDescriptor> describe(Class<?>... interfaces) {
        List<EntityInterfaceDescriptor> result = new ArrayList<>();
        for (Class<?> type : interfaces) {
            result.add(EntityInterfaceDescriptor.of(type));
        }
        return result;
    }

    public static List<GeneratedEntity> generate(Class<?>... interfaces) {
        List<GeneratedEntity> result = new ArrayList<>();
        for (Class<?> type : interfaces) {
            EntityInterfaceDescriptor descriptor = EntityInterfaceDescriptor.of(type);
            String source = generateSource(descriptor);
            result.add(new GeneratedEntity(descriptor.entityName() + "Entity", source));
        }
        return result;
    }

    public static String generateSource(EntityInterfaceDescriptor descriptor) {
        String simpleName = descriptor.type().getSimpleName();
        String entityName = descriptor.entityName();
        String generatedClassName = entityName + "Entity";
        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(GENERATED_PACKAGE).append(";\n\n");
        sb.append("import javax.persistence.Entity;\n");
        sb.append("import javax.persistence.Table;\n\n");
        sb.append("import ru.dndmemory.domain.GameEntitySupport;\n");
        sb.append("import ru.dndmemory.domain.").append(simpleName).append(";\n\n");
        sb.append("@Entity(name = \"").append(entityName).append("\")\n");
        sb.append("@Table(name = \"").append(descriptor.tableName()).append("\")\n");
        sb.append("public class ").append(generatedClassName)
          .append(" extends GameEntitySupport implements ")
          .append(simpleName).append(" {\n\n");
        sb.append("    @Override\n");
        sb.append("    public String matchKey() {\n");
        sb.append("        return ").append(matchKeyExpression(descriptor)).append(";\n");
        sb.append("    }\n");
        if (descriptor.kind() == EntityInterfaceDescriptor.Kind.CHARACTER) {
            sb.append("\n    @Override\n");
            sb.append("    public String matchReason() {\n");
            sb.append("        return \"matched_by_name_and_race\";\n");
            sb.append("    }\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    private static String matchKeyExpression(EntityInterfaceDescriptor descriptor) {
        switch (descriptor.kind()) {
            case CHARACTER:
                return "normalizePart(getName()) + \"|\" + normalizePart(getRace())";
            default:
                return "normalizePart(getName())";
        }
    }
}
