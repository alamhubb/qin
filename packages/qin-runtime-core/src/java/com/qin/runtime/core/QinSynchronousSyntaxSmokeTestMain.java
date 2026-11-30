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
        reject(root, "async function f() { return 1; }", "QIN_UNSUPPORTED_ASYNC");
        reject(root, "const f = async x => x;", "QIN_UNSUPPORTED_ASYNC");
        reject(root, "const f = async function() { return 1; };", "QIN_UNSUPPORTED_ASYNC");
        reject(root, "class X { async f() { return 1; } }", "QIN_UNSUPPORTED_ASYNC");
        reject(root, "const x = { async f() { return 1; } };", "QIN_UNSUPPORTED_ASYNC");
        reject(root, "async function f() { return await g(); }", "QIN_UNSUPPORTED_AWAIT");
        reject(root, "async function f() { return `value ${await g()}`; }", "QIN_UNSUPPORTED_AWAIT");
        String supported = """
                // async function ignored() {}
                const text = "async await";
                const pattern = /async|await/;
                const object = { async: 1, await: 2 };
                class Names { async() { return 1; } await() { return 2; } }
                function value() { return object.async + object.await; }
                export const result = value() === 3;
                """;
        Path entry = root.resolve("supported.qin");
        Files.writeString(entry, supported);
        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry, root, "probe.QinSynchronousNames");
        if (!Boolean.TRUE.equals(result)) throw new IllegalStateException("Unexpected result: " + result);
        QinViteCompiler.compileQinModule(root, entry, supported, SlimeGenerator.OutputLanguage.JAVASCRIPT);
        System.out.println("QinSynchronousSyntaxSmokeTestMain passed.");
    }

    private static void reject(Path root, String source, String code) throws Exception {
        Path entry = root.resolve("rejected.qin");
        Files.writeString(entry, source);
        try {
            new QinBuildCoordinator().build(new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                    "probe.QinRejected", root.resolve("classes"), root.resolve("app.js"), false));
            throw new IllegalStateException("Expected JVM rejection: " + source);
        } catch (QinEsmSemanticException error) {
            requireCode(error, code);
        }
        try {
            QinViteCompiler.compileQinModule(root, entry, source, SlimeGenerator.OutputLanguage.JAVASCRIPT);
            throw new IllegalStateException("Expected frontend rejection: " + source);
        } catch (QinEsmSemanticException error) {
            requireCode(error, code);
        }
    }

    private static void requireCode(QinEsmSemanticException error, String code) {
        for (QinEsmDiagnostic diagnostic : error.diagnostics()) {
            if (code.equals(diagnostic.code()) && diagnostic.line() >= 1 && diagnostic.column() >= 1) return;
        }
        throw new IllegalStateException("Expected " + code, error);
    }
}
