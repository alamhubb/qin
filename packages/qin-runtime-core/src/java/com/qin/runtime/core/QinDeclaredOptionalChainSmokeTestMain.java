package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrLetExpression;
import com.qin.lang.ir.QinIrLocalVariableDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** A null receiver short-circuits its continuous chain up to a parenthesis boundary. */
public final class QinDeclaredOptionalChainSmokeTestMain {
    private QinDeclaredOptionalChainSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-declared-optional-chain-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                const __qin_optional_chain_0 = 1;
                class User {
                  name: string = 'qin';
                  child: User | null = null;
                  zero: number = 0;
                  active: boolean = false;
                  getZero(): number { return this.zero; }
                  isActive(): boolean { return this.active; }
                  greet(text: string): string { return this.name + text; }
                  touch(): void {}
                }
                class Service {
                  calls: number = 0;
                  effects: number = 0;
                  find(found: boolean): User | null { this.calls++; return found ? new User() : null; }
                  collision(found: boolean) { return this.find(found)?.name.slice(__qin_optional_chain_0).length; }
                  localCollision(found: boolean, __qin_optional_chain_2: number) {
                    return this.find(found)?.name.slice(__qin_optional_chain_2).length;
                  }
                  argument(): string { this.effects++; return '!'; }
                  index(): number { this.effects++; return 0; }
                  length(found: boolean) { return this.find(found)?.name.length; }
                  greet(found: boolean) { return this.find(found)?.greet(this.argument()).length; }
                  indexed(found: boolean) { return this.find(found)?.name[this.index()].length; }
                  optionalIndex(values: string[] | null) { return values?.[this.index()].length; }
                  nested(found: boolean) { return this.find(found)?.child?.name.length; }
                  zero(found: boolean) { return this.find(found)?.getZero(); }
                  active(found: boolean) { return this.find(found)?.isActive(); }
                  touch(found: boolean) { return this.find(found)?.touch(); }
                  parenthesized(found: boolean) {
                    try { return (this.find(found)?.name).length; } catch (error) { return 'thrown'; }
                  }
                  nullChild(found: boolean) {
                    try { return this.find(found)?.child.name.length; } catch (error) { return 'thrown'; }
                  }
                  statement(found: boolean): number { this.find(found)?.name.length; return 7; }
                  object(found: boolean) { return { value: this.find(found)?.name.length }; }
                }
                const service = new Service();
                export const result = [
                  service.collision(true) === 2, service.collision(false) === null,
                  service.localCollision(true, 1) === 2, service.localCollision(false, 1) === null,
                  service.length(true) === 3, service.length(false) === null, service.calls === 6,
                  service.greet(false) === null, service.effects === 0,
                  service.greet(true) === 4, service.effects === 1,
                  service.indexed(false) === null, service.effects === 1,
                  service.indexed(true) === 1, service.effects === 2,
                  service.optionalIndex(null) === null, service.effects === 2,
                  service.optionalIndex(['qin']) === 3, service.effects === 3,
                  service.nested(false) === null, service.nested(true) === null,
                  service.zero(true) === 0, service.zero(false) === null,
                  service.active(true) === false, service.active(false) === null,
                  service.touch(true) === null, service.touch(false) === null,
                  service.parenthesized(true) === 3, service.parenthesized(false) === 'thrown',
                  service.nullChild(true) === 'thrown', service.nullChild(false) === null,
                  service.statement(false) === 7, service.object(false).value === null
                ];
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinDeclaredOptionalChain", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(build.classFile() != null && Files.isRegularFile(build.classFile()), "Expected JVM class output");
        Object result;
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinDeclaredOptionalChainSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        require(result instanceof List<?> && ((List<?>) result).size() == 33, "Unexpected result " + result);
        List<?> values = (List<?>) result;
        for (int index = 0; index < values.size(); index++) {
            require(Boolean.TRUE.equals(values.get(index)), "Optional chain case " + index + " failed " + values);
        }
        verifyLazyJavaScriptConditional(root);
        System.out.println("QinDeclaredOptionalChainSmokeTestMain passed 33 JVM cases and lazy JS execution.");
    }

    private static void verifyLazyJavaScriptConditional(Path root) throws Exception {
        QinIrLetExpression expression = new QinIrLetExpression(
                List.of(new QinIrLocalVariableDeclaration("receiver", new QinIrNullLiteral())), List.of(),
                new QinIrBuiltinCallExpression("Global", "__qin_conditional__", List.of(
                        new QinIrBooleanLiteral(true), new QinIrNumberLiteral(7),
                        new QinIrPropertyAccessExpression(new QinIrIdentifierReference("receiver"), "length"))));
        QinIrProgram program = new QinIrProgram(List.of(new QinIrConstDeclaration("value", expression)),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains(" ? ") && !generated.contains("__qin_conditional__("),
                "Expected a lazy conditional expression " + generated);
        Object value = new QinJsPackageRunner().runModuleSource(root, generated + "\nvalue;\n", "lazy_conditional");
        require(value instanceof Number && ((Number) value).intValue() == 7, "Unexpected JS result " + value);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
