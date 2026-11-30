package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Boolean string conversion must work on primitive values and nullable chains. */
public final class QinDeclaredBooleanStringSmokeTestMain {
    private QinDeclaredBooleanStringSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-declared-boolean-string-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                class User { active: boolean = false; }
                class Service {
                  calls: number = 0;
                  stringify(value: boolean) { return value.toString(); }
                  nullable(value: boolean | null) { return value?.toString(); }
                  find(found: boolean): User | null { this.calls++; return found ? new User() : null; }
                  chain(found: boolean) { return this.find(found)?.active.toString(); }
                  value(): boolean { this.calls++; return false; }
                  once() { return this.value().toString(); }
                  nullThrows(value: boolean | null) {
                    try { return value.toString(); } catch (error) { return 'thrown'; }
                  }
                }
                const service = new Service();
                export const result = [
                  service.stringify(false) === 'false', service.stringify(true) === 'true',
                  service.nullable(null) === null, service.nullable(false) === 'false',
                  service.nullable(true) === 'true', service.chain(true) === 'false',
                  service.chain(false) === null, service.calls === 2,
                  service.once() === 'false', service.calls === 3,
                  service.nullThrows(null) === 'thrown', service.nullThrows(false) === 'false'
                ];
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinDeclaredBooleanString", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(build.classFile() != null && Files.isRegularFile(build.classFile()), "Expected JVM class output");
        Object result;
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinDeclaredBooleanStringSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        require(result instanceof List<?> && ((List<?>) result).size() == 12, "Unexpected result " + result);
        List<?> values = (List<?>) result;
        for (int index = 0; index < values.size(); index++) {
            require(Boolean.TRUE.equals(values.get(index)), "Boolean string case " + index + " failed " + values);
        }
        System.out.println("QinDeclaredBooleanStringSmokeTestMain passed 12 JVM cases.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
