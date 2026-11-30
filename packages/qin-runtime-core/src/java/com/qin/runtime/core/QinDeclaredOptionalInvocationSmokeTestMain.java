package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Null-safe indexing and receiver calls must skip their dependent expressions. */
public final class QinDeclaredOptionalInvocationSmokeTestMain {
    private QinDeclaredOptionalInvocationSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-declared-optional-invocation-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                class User {
                  greet(suffix: string): string { return 'qin' + suffix; }
                  zero(): number { return 0; }
                  inactive(): boolean { return false; }
                  touch(): void {}
                }
                class Service {
                  calls: number = 0;
                  effects: number = 0;
                  find(found: boolean): User | null { this.calls++; return found ? new User() : null; }
                  values(found: boolean): string[] | null { this.calls++; return found ? ['a', 'b'] : null; }
                  key(): number { this.effects++; return 1; }
                  suffix(): string { this.effects++; return '!'; }
                  element(found: boolean) { return this.values(found)?.[this.key()]; }
                  greet(found: boolean) { return this.find(found)?.greet(this.suffix()); }
                  zero(found: boolean) { return this.find(found)?.zero(); }
                  active(found: boolean) { return this.find(found)?.inactive(); }
                  touch(found: boolean) { return this.find(found)?.touch(); }
                  fallback(found: boolean): number { return this.find(found)?.zero() ?? 42; }
                  text(found: boolean): string | null { return found ? 'qin' : null; }
                  uppercase(found: boolean) { return this.text(found)?.toUpperCase(); }
                }
                const service = new Service();
                export const result = [service.element(true) === 'b', service.element(false) === null,
                service.greet(true) === 'qin!', service.greet(false) === null,
                service.zero(true) === 0, service.zero(false) === null,
                service.active(true) === false, service.active(false) === null,
                service.touch(true) === null, service.touch(false) === null,
                service.fallback(true) === 0, service.fallback(false) === 42,
                service.uppercase(true) === 'QIN', service.uppercase(false) === null,
                service.calls === 12, service.effects === 2];
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinDeclaredOptionalInvocation", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(build.classFile() != null && Files.isRegularFile(build.classFile()), "Expected JVM class output");
        Object result;
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinDeclaredOptionalInvocationSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        require(result instanceof List<?> && ((List<?>) result).size() == 16, "Unexpected result " + result);
        List<?> values = (List<?>) result;
        for (int index = 0; index < values.size(); index++) {
            require(Boolean.TRUE.equals(values.get(index)), "Optional invocation case " + index + " failed " + values);
        }
        QinIrProgram jsProgram = new QinIrProgram(List.of(
                new QinIrConstDeclaration("element", new QinIrElementAccessExpression(
                        new QinIrNullLiteral(), new QinIrNumberLiteral(1), true)),
                new QinIrConstDeclaration("call", new QinIrInstanceMethodCallExpression(
                        new QinIrNullLiteral(), null, "greet", List.of(), true))),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        String js = new QinJsBackend().compileProgram(jsProgram);
        require(js.contains("null?.[1.0] ?? null"), "Expected null-safe element output " + js);
        require(js.contains("null?.greet() ?? null"), "Expected null-safe invocation output " + js);
        System.out.println("QinDeclaredOptionalInvocationSmokeTestMain passed 16 JVM cases and JS output checks.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
