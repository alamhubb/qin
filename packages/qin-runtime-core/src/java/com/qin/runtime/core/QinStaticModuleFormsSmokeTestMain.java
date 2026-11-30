package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinStaticModuleFormsSmokeTestMain {
    private QinStaticModuleFormsSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-static-module-forms-");
        Files.writeString(root.resolve("data.json"), "{\"n\":42,\"name\":\"Qin\"}");
        Files.writeString(root.resolve("values.qin"),
                "export const first = 20; export const second = 22; export default 42;");
        Files.writeString(root.resolve("aliases.qin"),
                "export { first as left, second as right } from './values.qin';");
        Files.writeString(root.resolve("json-named.qin"),
                "export { default as data } from './data.json' with { type: 'json' };");
        Files.writeString(root.resolve("json-default.qin"),
                "export { default } from './data.json' with { type: 'json' };");
        Files.writeString(root.resolve("json-all.qin"),
                "export * from './data.json' with { type: 'json' };");
        Files.writeString(root.resolve("json-namespace.qin"),
                "export * as data from './data.json' with { type: 'json' };");
        String sideEffectKey = "qin.moduleForms." + root.getFileName();
        Files.writeString(root.resolve("side-effect.qin"),
                "import { System } from 'java:java.lang'; System.setProperty('" + sideEffectKey + "', 'loaded');");

        int checks = 0;
        assertRun(root, "jsonDefault", "import data from './data.json' with { type: 'json' }; "
                + "export const result = data.n === 42;");
        checks++;
        assertRun(root, "jsonNamed", "import { n as value } from './data.json' with { type: 'json' }; "
                + "export const result = value === 42;");
        checks++;
        assertRun(root, "jsonNamespace", "import * as data from './data.json' with { type: 'json' }; "
                + "export const result = data.default.n === 42 && data.n === 42;");
        checks++;
        assertRun(root, "jsonNamedReexport", "import { data } from './json-named.qin'; "
                + "export const result = data.n === 42;");
        checks++;
        assertRun(root, "jsonDefaultReexport", "import data from './json-default.qin'; "
                + "export const result = data.n === 42;");
        checks++;
        assertRun(root, "jsonAll", "import { n } from './json-all.qin'; export const result = n === 42;");
        checks++;
        assertRun(root, "jsonNamespaceReexport", "import { data } from './json-namespace.qin'; "
                + "export const result = data.default.n === 42 && data.n === 42;");
        checks++;
        assertRun(root, "multipleImports", "import value from './values.qin'; "
                + "import { first, second as other } from './values.qin'; "
                + "export const result = first + other === value;");
        checks++;
        assertRun(root, "aliasConsumer", "import { left, right } from './aliases.qin'; "
                + "export const result = left + right === 42;");
        checks++;
        assertRun(root, "sideEffect", "import './side-effect.qin'; import { first } from './values.qin'; "
                + "export const result = first === 20;");
        if (!"loaded".equals(System.clearProperty(sideEffectKey))) {
            throw new IllegalStateException("Side-effect module did not execute");
        }
        checks++;
        Files.writeString(root.resolve("functions.qin"),
                "export function left(): number { return 20; } export function right(): number { return 22; }");
        assertRun(root, "adjacentFunctions", "import { left, right } from './functions.qin'; "
                + "export const result = left() + right() === 42;");
        checks++;
        Files.writeString(root.resolve("default-function.qin"),
                "export default function value(): number { return 42; } export const extra = 20;");
        assertRun(root, "defaultFunction", "import value, { extra } from './default-function.qin'; "
                + "export const result = value() === 42 && extra === 20;");
        checks++;
        assertRun(root, "fakeStatements", """
                const text = `start;
                import absent from './absent.qin';
                export const fake = 99;
                export { fake };
                type Fake = string;
                end`;
                /*
                import absent from './absent.qin';
                export default 99;
                */
                export const result = text.includes("import absent") && text.includes("export const fake")
                    && text.includes("export { fake }") && text.includes("type Fake = string");
                """);
        checks++;
        assertRun(root, "fakeInlineStatements", "const text = 'start; export const fake = 99; end'; "
                + "const pattern = /;export const fake = 99;/; "
                + "export const result = text.includes('export const fake') "
                + "&& pattern.test(';export const fake = 99;');");
        checks++;
        assertMissingExport(root, "missing", "import { missing } from './values.qin'; "
                + "export const result = missing;");
        checks++;
        assertMissingExport(root, "missingReexport", "export { missing } from './values.qin'; "
                + "export const result = true;");
        checks++;
        assertMissingExport(root, "missingJson", "import { missing } from './data.json' with { type: 'json' }; "
                + "export const result = missing;");
        checks++;
        assertMissingExport(root, "missingJsonReexport", "export { missing } from './data.json' "
                + "with { type: 'json' }; export const result = true;");
        checks++;
        System.out.println("QinStaticModuleFormsSmokeTestMain passed " + checks + " checks.");
    }

    private static QinBuildRequest request(Path root, String name, String source) throws Exception {
        Path file = root.resolve(name + ".qin");
        Files.writeString(file, source);
        return new QinBuildRequest(root, file, QinBuildTarget.JVM, "probe.Modules" + name,
                root.resolve("classes-" + name), root.resolve(name + ".js"), false);
    }

    private static void assertRun(Path root, String name, String source) throws Exception {
        QinBuildRequest request = request(root, name, source);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException(name + " did not generate a JVM class");
        }
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinStaticModuleFormsSmokeTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException(name + " returned " + result);
            }
        }
    }

    private static void assertMissingExport(Path root, String name, String source) throws Exception {
        try {
            new QinBuildCoordinator().build(request(root, name, source));
        } catch (Exception failure) {
            if (String.valueOf(failure.getMessage()).contains("ESM2003")) {
                return;
            }
            throw new IllegalStateException(name + " expected ESM2003", failure);
        }
        throw new IllegalStateException(name + " accepted a missing export");
    }
}
