package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.ToolProvider;

public final class QinProjectJavaDependencySmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-project-java-dependency-");
        Path dependency = root.resolve("dependency");
        Path javaSource = dependency.resolve("fixture/ProjectClient.java");
        Files.createDirectories(javaSource.getParent());
        Files.writeString(javaSource, """
                package fixture;
                public class ProjectClient {
                    public int getValue() { return 3; }
                    public ProjectClient() {}
                    public int answer() { return 17; }
                    public static int twice(int value) { return 2 * value; }
                }
                """, StandardCharsets.UTF_8);
        if (ToolProvider.getSystemJavaCompiler().run(null, null, null, "-encoding", "UTF-8",
                "-d", dependency.toString(), javaSource.toString()) != 0) {
            throw new AssertionError("Failed to compile the fixture dependency");
        }
        Path source = root.resolve("main/main.qin");
        Files.createDirectories(source.getParent());
        Files.writeString(root.resolve("qin.config.js"), "export default { name: 'java-dependency-smoke', dependencies: {} };",
                StandardCharsets.UTF_8);
        Files.writeString(source, """
                import { ProjectClient } from 'java:fixture';
                class Service {
                    run(): number {
                        const client: ProjectClient = new ProjectClient();
                        return client.answer() + ProjectClient.twice(client.value);
                    }
                }
                new Service().run();
                """, StandardCharsets.UTF_8);
        ClassLoader parent = QinProjectJavaDependencySmokeTestMain.class.getClassLoader();
        try {
            Class.forName("fixture.ProjectClient", false, parent);
            throw new AssertionError("Fixture dependency leaked onto the host classpath");
        } catch (ClassNotFoundException expected) {
            // Only the project dependency loader can see this class.
        }
        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        Path classes = root.resolve("classes");
        String name = "com.qin.runtime.generated.ProjectJavaDependency";
        try (URLClassLoader project = new URLClassLoader(new URL[]{dependency.toUri().toURL()}, parent)) {
            thread.setContextClassLoader(project);
            new QinBuildCoordinator().build(new QinBuildRequest(root, source, QinBuildTarget.JVM, name,
                    classes, root.resolve("app.js"), false));
            try (URLClassLoader application = new URLClassLoader(new URL[]{classes.toUri().toURL()}, project)) {
                Object result = Class.forName(name, true, application).getMethod("run").invoke(null);
                if (!(result instanceof Number number) || number.intValue() != 23) {
                    throw new AssertionError("Expected 23, got " + result);
                }
            }
        } finally {
            thread.setContextClassLoader(previous);
        }
        System.out.println("QinProjectJavaDependencySmokeTestMain passed");
    }
}
