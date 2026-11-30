package com.qin.lang.sema.esm;

import com.qin.lang.module.resolver.QinModuleGraph;
import com.qin.lang.module.resolver.QinModuleSource;

import java.nio.file.Path;
import java.util.List;

public final class QinEsmRuntimeFeatureParserScanSmokeTestMain {
    private QinEsmRuntimeFeatureParserScanSmokeTestMain() {
    }

    public static void main(String[] args) {
        expectDiagnostic(
                "ESM3001",
                """
                const demo = { age: 1 };
                import("./dep.js");
                """);
        expectDiagnostic(
                "QIN_JS_UNSUPPORTED_IMPORT_META",
                """
                const url = import.meta.url;
                """);
        expectNoDiagnostic("""
                const text = "import('./not-code.js') import.meta.url";
                // import("./comment.js")
                /* import.meta.url */
                export const ok = text;
                """);
        expectNoDiagnostic("""
                class Box {}
                export const supported = Box[Symbol.hasInstance];
                """);
        expectNoDiagnostic("""
                class GeneratedRecordShape {
                    arguments(): any {
                        return [];
                    }
                    await(): any {
                        return false;
                    }
                }
                """);
        expectDiagnostic(
                "QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT",
                """
                function dynamicArgs() {
                    return arguments.length;
                }
                """);
        expectDiagnostic(
                "QIN_JS_UNSUPPORTED_TOP_LEVEL_AWAIT",
                """
                await start();
                """);
        expectNoDiagnostic("""
                function explicit(arguments: string): string { return arguments; }
                function local() { const arguments = 4; return arguments; }
                function arrowCapture(arguments) { return () => arguments; }
                function catchBinding() { try {} catch (arguments) { return arguments; } }
                const arrow = (arguments) => arguments;
                const named = { arguments: 1 };
                class Fields { arguments: string; }
                function destructured({ value: arguments }) { return arguments; }
                function rest(...arguments) { return arguments; }
                const arguments = 1;
                export { arguments as exportedArguments };
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT", """
                function cast() { return (arguments as any).length; }
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT", """
                import { arguments as renamed } from "./dep.js";
                const value = arguments;
                """);
        expectNoDiagnostic("""
                import { value as arguments } from "./dep.js";
                const result = arguments;
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT", """
                function explicit(arguments) { return arguments; }
                function implicit() { return arguments.length; }
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT", """
                function explicit(arguments) {
                    return function nested() { return arguments.length; };
                }
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT", """
                function scoped() {
                    { const arguments = 1; }
                    return arguments.length;
                }
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_ARGUMENTS_OBJECT", """
                function defaults(value = arguments.length) { var arguments = 1; }
                """);
        expectNoDiagnostic("""
                export class PluginCompiler {
                    transform(source) {
                        return /import\\(not-code\\)/.test(source)
                            ? `ignored ${source}`
                            : source;
                    }
                }

                const Worker = class {
                    run() {
                        return "import.meta.url";
                    }
                };

                export const worker = new Worker();
                """);
        expectNoDiagnostic("""
                import { Builder as RegExp } from "./dep.js";
                export const result = new RegExp("(", "d");
                """);
        expectNoDiagnostic("""
                class RegExp {}
                function nested() { return () => new RegExp("(", "d"); }
                """);
        expectNoDiagnostic("""
                function scoped({ value: RegExp }) { return new RegExp("(", "d"); }
                function inside(value) {
                    switch (value) {
                        case 1: { const RegExp = value; return new RegExp("(", "d"); }
                        default: return null;
                    }
                }
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR", """
                import type { RegExp } from "./dep.js";
                export const result = new RegExp("(", "d");
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR", """
                function scoped() {
                    { const RegExp = null; new RegExp("(", "d"); }
                    return new RegExp("(", "d");
                }
                """);
        expectNoDiagnostic("""
                function wrapper(Object, target) {
                    return Object.defineProperty(target, "value", { writable: false });
                }
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_OBJECT_DEFINE_PROPERTY", """
                const object = { value: 1 };
                Object["defineProperties"](object, { value: { enumerable: false } });
                """);
        expectNoDiagnostic("""
                function local(eval, Function, Proxy, Reflect) {
                    return [eval("x"), Function("x"), new Proxy(null), Reflect.get(null)];
                }
                const service = { eval() { return 1; }, Reflect: { get() { return 2; } } };
                export const result = service.eval() + service.Reflect.get();
                const text = /eval\\(.*\\)|new Proxy\\(/;
                """);
        expectDiagnostic("QIN_JS_UNSUPPORTED_EVAL", "const value = (eval)('1');");
        expectDiagnostic("QIN_JS_UNSUPPORTED_NEW_FUNCTION", "const value = Function('return 1');");
        expectDiagnostic("QIN_JS_UNSUPPORTED_PROXY", "const value = Proxy.revocable({}, {});");
        expectDiagnostic("QIN_JS_UNSUPPORTED_REFLECT", "const value = Reflect['get']({}, 'x');");
        expectNoDiagnostic("""
                function local(Array, Object) {
                    Array.prototype.first = 1;
                    Object.setPrototypeOf({}, {});
                }
                const first = Array.prototype.first;
                const text = /Array.prototype.first = 1/;
                """);
        System.out.println("QinEsmRuntimeFeatureParserScanSmokeTestMain passed.");
    }

    private static void expectDiagnostic(String code, String source) {
        try {
            new QinEsmRuntimeFeatureValidator().validate(graph(source));
        } catch (QinEsmSemanticException error) {
            boolean found = error.diagnostics().stream().anyMatch(diagnostic -> code.equals(diagnostic.code()));
            if (!found) {
                throw new IllegalStateException("Expected diagnostic " + code + " but got: "
                        + error.diagnostics(), error);
            }
            return;
        }
        throw new IllegalStateException("Expected diagnostic " + code);
    }

    private static void expectNoDiagnostic(String source) {
        new QinEsmRuntimeFeatureValidator().validate(graph(source));
    }

    private static QinModuleGraph graph(String source) {
        Path file = Path.of("memory-runtime-feature-smoke.js").toAbsolutePath().normalize();
        return new QinModuleGraph(file, List.of(new QinModuleSource(file, source, List.of())));
    }
}
