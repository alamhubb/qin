package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Compile-time diagnostics for target-specific ESM runtime features.
 */
public final class QinEsmRuntimeFeatureCompileErrorTestMain {
    private QinEsmRuntimeFeatureCompileErrorTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinEsmTestPaths.resolveStage1Root();
        expectJvmError(root.resolve("main/invalid-dynamic-import.js"), "ESM3001");
        expectJvmError(root.resolve("main/invalid-top-level-await.js"), "QIN_JS_UNSUPPORTED_TOP_LEVEL_AWAIT");
        expectJvmError(root.resolve("main/invalid-import-meta.js"), "QIN_JS_UNSUPPORTED_IMPORT_META");
        expectJvmError(root.resolve("main/invalid-eval.js"), "QIN_JS_UNSUPPORTED_EVAL");
        expectJvmError(root.resolve("main/invalid-new-function.js"), "QIN_JS_UNSUPPORTED_NEW_FUNCTION");
        expectJvmError(root.resolve("main/invalid-with.js"), "QIN_JS_UNSUPPORTED_WITH");
        expectJvmError(root.resolve("main/invalid-proxy.js"), "QIN_JS_UNSUPPORTED_PROXY");
        expectJvmError(root.resolve("main/invalid-reflect.js"), "QIN_JS_UNSUPPORTED_REFLECT");
        expectJvmError(root.resolve("main/invalid-require.js"), "QIN_JS_UNSUPPORTED_REQUIRE");
        expectJvmError(root.resolve("main/invalid-arguments-object.js"), "QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT");
        expectJvmError(root.resolve("main/invalid-object-define-property.js"),
                "QIN_JS_UNSUPPORTED_OBJECT_DEFINE_PROPERTY");
        expectJvmError(root.resolve("main/invalid-builtin-prototype-mutation.js"),
                "QIN_JS_UNSUPPORTED_BUILTIN_PROTOTYPE_MUTATION");
        expectJvmError(root.resolve("main/invalid-weakmap.js"), "QIN_JS_UNSUPPORTED_WEAK_REF");
        expectJvmError(root.resolve("main/invalid-generator.js"), "QIN_JS_UNSUPPORTED_GENERATOR");
        expectJvmError(root.resolve("main/invalid-symbol.js"), "QIN_JS_UNSUPPORTED_SYMBOL");
        expectJvmError(root.resolve("main/invalid-intl.js"), "QIN_JS_UNSUPPORTED_INTL");
        Path project = Files.createTempDirectory("qin-dynamic-jvm-");
        Path source = Files.createDirectories(project.resolve("main")).resolve("dynamic.qin");
        expectJvmError(source, "const value = (eval)('1');", "QIN_JS_UNSUPPORTED_EVAL");
        expectJvmError(source, "const value = Function('return 1');", "QIN_JS_UNSUPPORTED_NEW_FUNCTION");
        expectJvmError(source, "const value = Proxy.revocable({}, {});", "QIN_JS_UNSUPPORTED_PROXY");
        expectJvmError(source, "const value = Reflect['get']({}, 'x');", "QIN_JS_UNSUPPORTED_REFLECT");
        expectJvmError(source, "Array['prototype'].first += 1;", "QIN_JS_UNSUPPORTED_BUILTIN_PROTOTYPE_MUTATION");
        expectJvmError(source, "delete Array.prototype.first;", "QIN_JS_UNSUPPORTED_BUILTIN_PROTOTYPE_MUTATION");
        expectJvmError(source, "++Array.prototype.first;", "QIN_JS_UNSUPPORTED_BUILTIN_PROTOTYPE_MUTATION");
        expectJvmError(source, "Object['setPrototypeOf']({}, {});", "QIN_JS_UNSUPPORTED_BUILTIN_PROTOTYPE_MUTATION");
        expectJvmError(source, "const run = eval; run('1');", "QIN_JS_UNSUPPORTED_EVAL");
        expectJvmError(source, "const Factory = Function; Factory('return 1');", "QIN_JS_UNSUPPORTED_NEW_FUNCTION");
        expectJvmError(source, "const Factory = Proxy; new Factory({}, {});", "QIN_JS_UNSUPPORTED_PROXY");
        expectJvmError(source, "const reflection = Reflect; reflection.get({}, 'x');", "QIN_JS_UNSUPPORTED_REFLECT");
        expectJvmError(source, "const Factory = globalThis[('Fun' + 'ction')]; Factory('return 1');",
                "QIN_JS_UNSUPPORTED_NEW_FUNCTION");
        expectJvmError(source, "const Factory = globalThis.Proxy; new Factory({}, {});",
                "QIN_JS_UNSUPPORTED_PROXY");
        expectJvmError(source, "export const result = globalThis['Pro' + 'mise'];", "QIN_JS_UNSUPPORTED_PROMISE");
        expectJvmError(source, "export const result = globalThis['docu' + 'ment'];",
                "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        expectJvmError(source, "new WeakSet();", "QIN_JS_UNSUPPORTED_WEAK_REF");
        expectJvmError(source, "new WeakRef({});", "QIN_JS_UNSUPPORTED_WEAK_REF");
        expectJvmError(source, "new FinalizationRegistry(x => x);", "QIN_JS_UNSUPPORTED_WEAK_REF");
        expectJvmError(source, "const Factory = globalThis['Finalization' + 'Registry'];",
                "QIN_JS_UNSUPPORTED_WEAK_REF");
        expectJvmError(source, "const localization = Intl;", "QIN_JS_UNSUPPORTED_INTL");
        expectJvmError(source, "globalThis['In' + 'tl'].Collator();", "QIN_JS_UNSUPPORTED_INTL");
        expectJvmError(source, "class Source { *items() {} }", "QIN_JS_UNSUPPORTED_GENERATOR");
        expectJvmError(source, "const source = { *items() { yield 1; } };", "QIN_JS_UNSUPPORTED_GENERATOR");
        expectJvmError(source, "const intern = Symbol; intern('key');", "QIN_JS_UNSUPPORTED_SYMBOL");
        expectJvmError(source, "Symbol['f' + 'or']('key');", "QIN_JS_UNSUPPORTED_SYMBOL");
        expectJvmError(source, "globalThis.Symbol.for('key');", "QIN_JS_UNSUPPORTED_SYMBOL");
        expectJvmError(source, "function read(key) { return globalThis[key]; }",
                "QIN_JS_UNSUPPORTED_DYNAMIC_GLOBAL_KEY");
        expectJvmError(source, "function read(key) { return (globalThis)[key]; }",
                "QIN_JS_UNSUPPORTED_DYNAMIC_GLOBAL_KEY");
        expectJvmError(source, "export const result = (globalThis)['Promise'];", "QIN_JS_UNSUPPORTED_PROMISE");
        expectJvmError(source, "export const result = globalThis['Prom\\u0069se'];",
                "QIN_JS_UNSUPPORTED_PROMISE");
        expectJvmError(source, "const first = globalThis; const second = first; second.Proxy;",
                "QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE");
        expectJvmError(source, "const { Proxy: ProxyCtor } = (globalThis);",
                "QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE");
        expectJvmError(source, "export const globals = globalThis;",
                "QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE");
        expectJvmError(source, "function use(value) { return value; } use(globalThis);",
                "QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE");
        Files.writeString(source, """
                export const result = typeof (globalThis) === 'object' && globalThis['Math'].max(1, 2) === 2;
                """);
        assertJvmResult(project, source, "StaticGlobalMember", true);
        assertAllowedSymbolMembers(project, source);
        assertLocalBindings(project, source);
        System.out.println("QinEsmRuntimeFeatureCompileErrorTestMain passed 51 rejections and local binding checks.");
    }

    private static void assertAllowedSymbolMembers(Path root, Path source) throws Exception {
        Files.writeString(source, """
                const admitted = Symbol['hasInstance'];
                export const result = Symbol.iterator !== null && Symbol.iterator === Symbol['iterator'];
                """);
        assertJvmResult(root, source, "SymbolMembers", true);
    }

    private static void assertLocalBindings(Path root, Path source) throws Exception {
        Files.writeString(source, """
                const eval = (x: number) => x + 1;
                const Function = (x: number) => x + 2;
                const Proxy = { value: 3 };
                const Reflect = { value: 4 };
                const WeakMap = { value: 0 };
                const Intl = { value: 0 };
                const Symbol = { for: value => value };
                const globalThis = { Proxy: 5 };
                const key = 'Proxy';
                export const result = eval(0) + Function(0) + Proxy.value + Reflect.value + globalThis[key]
                  + WeakMap.value + Intl.value === 15 && Symbol.for('local') === 'local';
                """);
        assertJvmResult(root, source, "LocalFeatureNames", true);
    }

    private static void assertJvmResult(Path root, Path source, String entryName, boolean expected) throws Exception {
        QinBuildRequest request = new QinBuildRequest(root, source, QinBuildTarget.JVM, "probe." + entryName,
                root.resolve(entryName + "-classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (!Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output for local bindings");
        }
        try (var loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinEsmRuntimeFeatureCompileErrorTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            if (!Boolean.valueOf(expected).equals(result)) {
                throw new IllegalStateException("Unexpected result for " + entryName + ": " + result);
            }
        }
    }

    private static void expectJvmError(Path sourceFile, String source, String code) throws Exception {
        Files.writeString(sourceFile, source);
        expectJvmError(sourceFile, code);
    }

    private static void expectJvmError(Path sourceFile, String code) throws Exception {
        Path root = sourceFile.getParent().getParent().normalize();
        QinBuildRequest request = new QinBuildRequest(
                root,
                sourceFile,
                QinBuildTarget.JVM,
                "com.qin.runtime.generated.esm.FeatureError",
                root.resolve("build/esm-feature-errors/classes"),
                root.resolve("build/esm-feature-errors/app.js"),
                false);
        try {
            new QinBuildCoordinator().build(request);
        } catch (Exception ex) {
            String message = ex.getMessage() == null ? "" : ex.getMessage();
            if (!message.contains(code)) {
                throw new IllegalStateException("Expected error code " + code + " but got: " + message, ex);
            }
            return;
        }
        throw new IllegalStateException("Expected compilation error " + code + " for " + sourceFile.toAbsolutePath());
    }
}
