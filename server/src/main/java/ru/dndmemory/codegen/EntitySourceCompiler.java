package ru.dndmemory.codegen;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaCompiler.CompilationTask;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Компилирует сгенерированные источники интерфейс-сущностей и загружает их классы.
 *
 * <p>Механика повторяет идею фреймворка retools, но на более примитивном уровне: источник →
 * компиляция через {@link javax.tools.JavaCompiler} → загрузка через {@link ClassLoader}.</p>
 */
public final class EntitySourceCompiler {

    private EntitySourceCompiler() {
    }

    public static ClassLoader compileAndLoad(List<GeneratedEntity> entities) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("Java compiler is not available on this JVM");
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager fileManager =
                compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8);

        Path outDir = Files.createTempDirectory("dnd-codegen-classes");
        Path srcDir = Files.createTempDirectory("dnd-codegen-src");
        List<File> sourceFiles = new ArrayList<>();
        for (int i = 0; i < entities.size(); i++) {
            GeneratedEntity entity = entities.get(i);
            File source = srcDir.resolve(entity.className() + ".java").toFile();
            Files.write(source.toPath(), entity.source().getBytes(StandardCharsets.UTF_8));
            sourceFiles.add(source);
        }

        fileManager.setLocation(StandardLocation.CLASS_OUTPUT, Collections.singleton(outDir.toFile()));
        Iterable<? extends JavaFileObject> units = fileManager.getJavaFileObjectsFromFiles(sourceFiles);
        List<String> compilerOptions = new ArrayList<>();
        compilerOptions.add("-classpath");
        compilerOptions.add(System.getProperty("java.class.path", ""));
        JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, diagnostics, compilerOptions, null, units);
        Boolean ok = task.call();
        if (!Boolean.TRUE.equals(ok)) {
            StringBuilder message = new StringBuilder();
            for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                message.append(diagnostic).append(System.lineSeparator());
            }
            throw new IllegalStateException("Interface entity codegen compilation failed:" + System.lineSeparator() + message);
        }

        fileManager.close();
        try {
            URLClassLoader classLoader = new URLClassLoader(
                    new URL[] { outDir.toUri().toURL() },
                    Thread.currentThread().getContextClassLoader());
            return classLoader;
        } finally {
            deleteRecursively(srcDir.toFile());
        }
    }

    private static void deleteRecursively(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
