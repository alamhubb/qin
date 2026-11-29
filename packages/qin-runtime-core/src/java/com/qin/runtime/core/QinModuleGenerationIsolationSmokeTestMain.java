package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmGlobal;
import com.qin.lang.runtime.QinFunctionModelRegistry;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinModuleGenerationIsolationSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-generation-");
        Path entry = root.resolve("main.qin");
        String source = "const padding = '" + "x".repeat(51_000) + "';\n" + """
                let state = INITIAL;
                function read() { return state; }
                function write(value) { state = value; return state; }
                function nested() { return () => { state += 1; return state; }; }
                const api = { read, write, nested };
                api;
                """;
        QinInMemoryJvmRunner runner = new QinInMemoryJvmRunner();
        Files.writeString(entry, source.replace("INITIAL", "1"), StandardCharsets.UTF_8);
        Object first = runner.compileAndRunModuleClasses(entry, root, "com.qin.runtime.generated.Generation");
        Object firstRead = JavaEsmGlobal.__qin_member_get__(first, "read");
        var definitionField = firstRead.getClass().getDeclaredField("definition");
        definitionField.setAccessible(true);
        Map<?, ?> definition = (Map<?, ?>) definitionField.get(firstRead);
        Object modelId = definition.get("astRef");
        if (modelId == null) {
            throw new AssertionError("Fixture did not externalize its function models");
        }
        QinFunctionModelRegistry.register(String.valueOf(modelId), () -> {
            throw new AssertionError("A global function model replaced a generation-owned model");
        });
        Object firstNested = invoke(first, "nested");
        Files.writeString(entry, source.replace("INITIAL", "2"), StandardCharsets.UTF_8);
        Object second = runner.compileAndRunModuleClasses(entry, root, "com.qin.runtime.generated.Generation");
        check(invoke(first, "read"), 1);
        check(invoke(second, "read"), 2);
        check(invoke(first, "write", 10), 10);
        check(invoke(second, "write", 20), 20);
        check(invoke(first, "read"), 10);
        check(JavaEsmGlobal.__qin_call__(firstNested), 11);
        check(invoke(second, "read"), 20);
        // Late-created closures must keep the owning generation too.
        check(JavaEsmGlobal.__qin_call__(invoke(first, "nested")), 12);
        check(invoke(second, "read"), 20);
        System.out.println("QinModuleGenerationIsolationSmokeTestMain passed");
    }

    private static Object invoke(Object api, String method, Object... args) {
        Object callable = JavaEsmGlobal.__qin_member_get__(api, method);
        return args.length == 0 ? JavaEsmGlobal.__qin_call__(callable)
                : JavaEsmGlobal.__qin_call__(callable, args[0]);
    }

    private static void check(Object value, int expected) {
        if (!(value instanceof Number number) || number.intValue() != expected) {
            throw new AssertionError("Expected " + expected + ", got " + value);
        }
    }
}
