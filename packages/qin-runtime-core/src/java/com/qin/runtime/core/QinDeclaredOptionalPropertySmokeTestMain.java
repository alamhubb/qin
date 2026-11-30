package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Verifies optional reads in declared methods using actual JVM class outputs. */
public final class QinDeclaredOptionalPropertySmokeTestMain {
    private QinDeclaredOptionalPropertySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-declared-optional-property-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                class User {
                  name: string;
                  age: number;
                  active: boolean;
                  constructor(name: string, age: number, active: boolean) {
                    this.name = name; this.age = age; this.active = active;
                  }
                }
                class Service {
                  calls: number = 0;
                  find(found: boolean): User | null {
                    this.calls++;
                    return found ? new User('qin', 0, false) : null;
                  }
                  name(found: boolean): string { return this.find(found)?.name ?? 'unknown'; }
                  age(found: boolean) { const value = this.find(found)?.age; return value; }
                  active(found: boolean) { return this.find(found)?.active; }
                  nested(found: boolean) { return this.find(found)?.name?.length; }
                }
                const service = new Service();
                export const result = [
                  service.name(true) === 'qin', service.name(false) === 'unknown',
                  service.age(true) === 0, service.age(false) === null,
                  service.active(true) === false, service.active(false) === null,
                  service.nested(true) === 3, service.nested(false) === null,
                  service.calls === 8
                ];
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinDeclaredOptionalProperty", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output");
        }
        Object result;
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinDeclaredOptionalPropertySmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        if (!(result instanceof List<?> values) || values.size() != 9) {
            throw new IllegalStateException("Unexpected optional property results " + result);
        }
        for (int index = 0; index < values.size(); index++) {
            if (!Boolean.TRUE.equals(values.get(index))) {
                throw new IllegalStateException("Optional property case " + index + " failed " + values);
            }
        }
        QinIrProgram jsProgram = new QinIrProgram(
                List.of(new QinIrConstDeclaration("empty",
                        new QinIrPropertyAccessExpression(new QinIrNullLiteral(), "name", true))),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        String js = new QinJsBackend().compileProgram(jsProgram);
        if (!js.contains("null?.name ?? null")) {
            throw new IllegalStateException("Expected null-preserving optional property output " + js);
        }
        System.out.println("QinDeclaredOptionalPropertySmokeTestMain passed 9 cases.");
    }
}
