package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrOptionalCallExpression;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrProgram;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Nullable functions and bound methods must preserve lazy arguments and receivers. */
public final class QinDeclaredOptionalCallableSmokeTestMain {
    private QinDeclaredOptionalCallableSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-declared-optional-callable-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                class Service {
                  effects: number = 0;
                  lookups: number = 0;
                  label: string = 'qin';
                  argument(): string { this.effects++; return 'qin'; }
                  run(callback: ((text: string) => string) | null) { return callback?.(this.argument()); }
                  invoke(callback: (() => number) | null) { return callback?.(); }
                  statement(callback: (() => number) | null): number { callback?.(); return 7; }
                  object(callback: (() => number) | null) { return { value: callback?.() }; }
                  greet(text: string): string { return this.label + text; }
                  method() { return this.greet?.('!'); }
                  self(found: boolean): Service | null { this.lookups++; return found ? this : null; }
                  chained(found: boolean) { return this.self(found)?.greet?.(this.argument()); }
                }
                class Holder {
                  constructor(public callback: (() => number) | null) {}
                  invoke() { return this.callback?.(); }
                }
                const service = new Service();
                export const result = [
                  service.run(null) === null, service.run(text => text + '!') === 'qin!',
                  service.effects === 1, service.run(text => null) === null,
                  service.invoke(() => 0) === 0, service.invoke(null) === null,
                  service.statement(null) === 7, service.object(null).value === null,
                  service.method() === 'qin!', service.chained(false) === null,
                  service.chained(true) === 'qinqin', service.effects === 3,
                  service.lookups === 2, new Holder(null).invoke() === null,
                  new Holder(() => 42).invoke() === 42
                ];
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinDeclaredOptionalCallable", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(build.classFile() != null && Files.isRegularFile(build.classFile()), "Expected JVM class output");
        Object result;
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinDeclaredOptionalCallableSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        require(result instanceof List<?> && ((List<?>) result).size() == 15, "Unexpected result " + result);
        List<?> values = (List<?>) result;
        for (int index = 0; index < values.size(); index++) {
            require(Boolean.TRUE.equals(values.get(index)), "Optional invocation case " + index + " failed " + values);
        }
        QinIrProgram jsProgram = new QinIrProgram(List.of(
                new QinIrConstDeclaration("call", new QinIrOptionalCallExpression(new QinIrNullLiteral(), List.of()))),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        String js = new QinJsBackend().compileProgram(jsProgram);
        require(js.contains("null?.() ?? null"), "Expected null-safe callable output " + js);
        System.out.println("QinDeclaredOptionalCallableSmokeTestMain passed 15 JVM cases and JS output checks.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
