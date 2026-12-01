package com.qin.runtime.core;

import com.qin.lang.sema.esm.QinEsmDiagnostic;
import com.qin.lang.sema.esm.QinEsmSemanticException;
import com.slime.generator.SlimeGenerator;

import java.nio.file.Files;
import java.nio.file.Path;

public final class QinSynchronousSyntaxSmokeTestMain {
    private QinSynchronousSyntaxSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-synchronous-syntax-");
        rejectJvmOnly(root, "async function f() { return 1; }", "QIN_UNSUPPORTED_ASYNC");
        rejectJvmOnly(root, "const f = async x => x;", "QIN_UNSUPPORTED_ASYNC");
        rejectJvmOnly(root, "const f = async function() { return 1; };", "QIN_UNSUPPORTED_ASYNC");
        rejectJvmOnly(root, "class X { async f() { return 1; } }", "QIN_UNSUPPORTED_ASYNC");
        rejectJvmOnly(root, "const x = { async f() { return 1; } };", "QIN_UNSUPPORTED_ASYNC");
        rejectJvmOnly(root, "async function f() { return await g(); }", "QIN_UNSUPPORTED_AWAIT");
        rejectJvmOnly(root, "async function f() { return `value ${await g()}`; }", "QIN_UNSUPPORTED_AWAIT");
        String browserAsync = QinViteCompiler.compileQinModule(root, root.resolve("async.qin"),
                "export async function read() { return await fetch('/value'); }",
                SlimeGenerator.OutputLanguage.JAVASCRIPT).code().code();
        if (!browserAsync.contains("async function read()") || !browserAsync.contains("await fetch('/value')")) {
            throw new IllegalStateException("Browser compilation must preserve async/await: " + browserAsync);
        }
        rejectJvmOnly(root, "export const result = Promise.resolve(1);", "QIN_JS_UNSUPPORTED_PROMISE");
        rejectJvmOnly(root, "export const result = Promise.try(() => 1);", "QIN_JS_UNSUPPORTED_PROMISE");
        rejectJvmOnly(root, "export const result = new Promise(resolve => resolve(1));", "QIN_JS_UNSUPPORTED_PROMISE");
        rejectJvmOnly(root, "export const result = globalThis['Promise'];", "QIN_JS_UNSUPPORTED_PROMISE");
        rejectJvmOnly(root, "export const result = window;", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        rejectJvmOnly(root, "export const result = document.querySelector('main');", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        rejectJvmOnly(root, "export const result = globalThis.localStorage;", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        rejectJvmOnly(root, "export const result = fetch('/users');", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        rejectJvmOnly(root, "export const result = new Worker('./worker.js');", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        rejectJvmOnly(root, "export const result = new OffscreenCanvas(10, 10);", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        rejectJvmOnly(root, "setTimeout(() => null, 5);", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        rejectJvmOnly(root, "queueMicrotask(() => null);", "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL");
        String supported = """
                // async function ignored() {}
                const text = "async await";
                const pattern = /async|await/;
                const object = { async: 1, await: 2 };
                class Names { async() { return 1; } await() { return 2; } }
                function value(Promise, document, globalThis) {
                    return Promise.resolve(document.value) + globalThis.window;
                }
                const adapter = { resolve(value) { return value; } };
                const data = { value: 1, document: 2 };
                export const result = value(adapter, data, { window: 2 }) === 3
                    && object.async + object.await === 3 && data.document === 2
                    && /Promise|window/.test("window");
                """;
        Path entry = root.resolve("supported.qin");
        Files.writeString(entry, supported);
        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry, root, "probe.QinSynchronousNames");
        if (!Boolean.TRUE.equals(result)) throw new IllegalStateException("Unexpected result: " + result);
        QinViteCompiler.compileQinModule(root, entry, supported, SlimeGenerator.OutputLanguage.JAVASCRIPT);
        System.out.println("QinSynchronousSyntaxSmokeTestMain passed.");
    }

    private static void rejectJvmOnly(Path root, String source, String code) throws Exception {
        Path entry = expectJvmRejection(root, source, code);
        var output = QinViteCompiler.compileQinModule(root, entry, source, SlimeGenerator.OutputLanguage.JAVASCRIPT);
        if (output.code().code().isBlank()) {
            throw new IllegalStateException("Expected browser output: " + source);
        }
    }

    private static Path expectJvmRejection(Path root, String source, String code) throws Exception {
        Path entry = root.resolve("rejected.qin");
        Files.writeString(entry, source);
        try {
            new QinBuildCoordinator().build(new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                    "probe.QinRejected", root.resolve("classes"), root.resolve("app.js"), false));
            throw new IllegalStateException("Expected JVM rejection: " + source);
        } catch (QinEsmSemanticException error) {
            requireCode(error, code);
        }
        return entry;
    }

    private static void requireCode(QinEsmSemanticException error, String code) {
        for (QinEsmDiagnostic diagnostic : error.diagnostics()) {
            if (code.equals(diagnostic.code()) && diagnostic.line() >= 1 && diagnostic.column() >= 1) return;
        }
        throw new IllegalStateException("Expected " + code, error);
    }
}
