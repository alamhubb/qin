package com.qin.runtime.core;

import com.qin.lang.sema.esm.QinEsmSemanticException;
import com.slime.generator.SlimeGenerator;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinNullOnlySyntaxSmokeTestMain {
    private QinNullOnlySyntaxSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-null-only-");
        for (String source : new String[] {
                "const value = undefined;", "const value = undef\\u0069ned;", "let undefined = null;",
                "function f(undefined) { return null; }",
                "function f(x: undefined) { return null; }",
                "class X { value: undefined; }",
                "const value = { undefined };", "const value = `empty ${undefined}`;",
                "const value = object[undefined];", "const value: string | undefined = null;" }) {
            Path entry = root.resolve("rejected.qin");
            Files.writeString(entry, source);
            String code = "QIN_UNSUPPORTED_UNDEFINED";
            try {
                new QinBuildCoordinator().build(new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                        "probe.QinNullRejected", root.resolve("classes"), root.resolve("app.js"), false));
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
        Path entry = root.resolve("supported.qin");
        String source = """
                interface Shape { undefined: number; }
                type WithMethod = { undefined(): number };
                // undefined is text here
                const text = "undefined";
                const object = { undefined: 42 };
                class Names { undefined() { return null; } }
                function missing(x) { return x === null; }
                function defaulted(a = 2, b = a + 1) { return a * 10 + b; }
                function noResult() { [1].push(2); }
                function bareReturn() { return; }
                let discarded = 0;
                function incrementDiscarded() { discarded += 1; return 42; }
                function discard(): void { discarded += 1; }
                const voidValue = void incrementDiscarded();
                discard();
                const arrow = (value = 7) => value;
                const list = [1];
                const empty = null;
                const map = new Map();
                const json = JSON.parse('{"n":null}');
                let effects = 0;
                function key() { effects += 1; return "missing"; }
                const moduleIndex = empty?.[key()].value;
                const moduleCall = empty?.method(key()).value;
                const shape = { nested: { count: 2 }, add(n) { return this.nested.count + n; } };
                const modulePresent = shape?.add(3);
                const moduleFunction = empty?.(key()).value;
                const moduleMissingMethod = shape.missing?.(key()).value;
                const moduleBound = shape.add?.(4);
                const moduleIndirect = ((n) => n + 1)?.(6);
                export const result = missing() && defaulted() === 23 && defaulted(null, null) === 23
                    && defaulted(0, null) === 1 && noResult() === null && bareReturn() === null
                    && voidValue === null && discarded === 2 && (void 0) === null
                    && arrow(null) === 7 && arrow(0) === 0 && object.undefined === 42
                    && object.absent === null && list[9] === null
                    && moduleIndex === null && moduleCall === null && effects === 0 && modulePresent === 5
                    && moduleFunction === null && moduleMissingMethod === null && moduleBound === 6 && moduleIndirect === 7
                    && list.find(x => x === 8) === null && map.get('missing') === null
                    && empty?.x === null && (empty?.x ?? 42) === 42
                    && json.n === null && JSON.stringify({ n: null }) === '{"n":null}';
                """;
        Files.writeString(entry, source);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinNullOnly", root.resolve("supported-classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected null-only JVM class output");
        }
        Object result;
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinNullOnlySyntaxSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        if (!Boolean.TRUE.equals(result)) throw new IllegalStateException("Unexpected null semantics: " + result);
        assertJvmTypedDefaults(root);
        Path browser = root.resolve("supported.mjs");
        String browserSource = source + """
                export { noResult, bareReturn, missing };
                const counter = { total: 1, add(value) { this.total += value; return this.total; } };
                let evaluated = 0;
                function browserKey() { evaluated += 1; return "missing"; }
                list[0] += 2;
                const one = { member: { count: 2 } };
                class Ancestor { }
                class Child extends Ancestor { constructor() { super(); return; } }
                const derived = new Child();
                export class PropertyDefaults {
                    constructor(public value: number = 7, public ready: boolean = true) {}
                }
                class DerivedProperties extends PropertyDefaults {
                    constructor(public twice: number = 9) {
                        if (twice === 0) super(0, false); else super(twice * 2);
                    }
                }
                const firstProperty = new DerivedProperties(null);
                const zeroProperty = new DerivedProperties(0);
                export function objectDefault({ a = 5 } = { a: 7 }) { return a; }
                export const arrayDefault = ([a = 5] = [7]) => a;
                function nestedDefault({ values: [first = 5, ...tail] = [] } = {}) {
                    return first + tail.length;
                }
                export function objectRest({ name = 'qin', ...rest } = {}) {
                    return [name, rest.name, rest.other];
                }
                const numberRest = ({ 1: value, ...rest }) => [value, rest[1], rest.other];
                let calls = 0;
                function restKey() { calls++; return 'name'; }
                const computedRest = ({ [restKey()]: name, ...rest }) => [name, rest.name, rest.other];
                function laterDefault({ a } = {}, b = a ?? 6) { return b; }
                const __qinParameter2 = 10;
                const outer = 2;
                function enclosingDefault(value = outer) {
                    const outer = 3;
                    return value + outer;
                }
                export const browserChecks = list[0] === 3 && counter.add(2) === 3 && counter.total === 3
                    && empty?.[browserKey()].value === null && evaluated === 0 && one?.member.count === 2
                    && object[browserKey()] === null && evaluated === 1 && derived instanceof Ancestor && enclosingDefault(null) === 5
                    && firstProperty.twice === 9 && firstProperty.value === 18 && firstProperty.ready
                    && zeroProperty.twice === 0 && zeroProperty.value === 0 && !zeroProperty.ready
                    && objectDefault() === 7 && objectDefault(null) === 7 && objectDefault({}) === 5
                    && objectDefault({a: null}) === 5 && objectDefault({a: 0}) === 0
                    && arrayDefault() === 7 && arrayDefault(null) === 7 && arrayDefault([]) === 5
                    && arrayDefault([null]) === 5 && arrayDefault([0]) === 0
                    && nestedDefault(null) === 5 && nestedDefault({values: [null, 8]}) === 6
                    && laterDefault({a: 0}, null) === 0 && laterDefault(null) === 6 && __qinParameter2 === 10
                    && objectRest({name: 'present', other: 5}).join(':') === 'present::5'
                    && objectRest({name: null, other: 0}).join(':') === 'qin::0'
                    && objectRest(null)[0] === 'qin' && objectRest()[1] === null
                    && numberRest({'1': 'x', other: 2}).join(':') === 'x::2'
                    && computedRest({name: 'x', other: 2}).join(':') === 'x::2' && calls === 1;
                """;
        var generated = QinViteCompiler.compileQinModule(root, entry, browserSource, SlimeGenerator.OutputLanguage.JAVASCRIPT);
        Files.writeString(browser, generated.code().code()
                + "\nif (!result || !browserChecks) throw new Error('Qin browser null check failed');\n");
        Path importFromJs = root.resolve("raw-browser-consumer.mjs");
        Files.writeString(importFromJs, """
                import { noResult, bareReturn, missing, PropertyDefaults, objectDefault, arrayDefault, objectRest } from './supported.mjs';
                if (noResult() !== null || bareReturn() !== null || missing() !== true) throw new Error('Public Qin return lost');
                if (new PropertyDefaults(null, null).value !== 7 || new PropertyDefaults().ready !== true
                    || new PropertyDefaults(0, false).ready !== false) throw new Error('Public Qin constructor defaults lost');
                if (objectDefault({a: null}) !== 5 || arrayDefault(null) !== 7)
                    throw new Error('Public Qin destructuring defaults lost');
                let reads = 0;
                const values = objectRest(Object.create({ inherited: 1 }, {
                    name: { get() { reads++; return 'present'; }, enumerable: true },
                    other: { value: 4, enumerable: true }
                }));
                if (values[0] !== 'present' || values[1] !== null || values[2] !== 4 || reads !== 1)
                    throw new Error('Public Qin object rest lost');
                """);
        int browserExit = new ProcessBuilder(System.getenv().getOrDefault("QIN_NODE", "node"), importFromJs.toString())
                .inheritIO().start().waitFor();
        if (browserExit != 0) throw new IllegalStateException("Browser output exited " + browserExit);
        System.out.println("QinNullOnlySyntaxSmokeTestMain passed.");
    }

    private static void assertJvmTypedDefaults(Path root) throws Exception {
        Path entry = Files.writeString(root.resolve("typed-defaults.qin"), """
                class Box {
                    constructor(public value: number = 7, public ready: boolean = true) {}
                    static defaultNumber(n: number = 18): number { return n; }
                    accept(n: number = 8, enabled: boolean = true): boolean {
                        return n === this.value + 1 && enabled === this.ready;
                    }
                }
                function objectDefault({ a = 5 } = { a: 7 }) { return a; }
                function arrayDefault([a = 5] = [7]) { return a; }
                function objectRest({ name = 'qin', ...rest } = {}) {
                    return [name, rest.name, rest.other];
                }
                const arrowRest = ({ name, ...rest }) => rest;
                const numberRest = ({ 1: value, ...rest }) => [value, rest[1], rest.other];
                let calls = 0;
                function restKey() { calls++; return 'name'; }
                const computedRest = ({ [restKey()]: name, ...rest }) => [name, rest.name, rest.other];
                const { name: label, ...remaining } = { name: 'remaining', other: 2 };
                const box = new Box();
                const explicitNull = new Box(null, null);
                const explicitValues = new Box(0, false);
                export const result = box.value === 7 && box.ready && box.accept() && box.accept(null, null)
                    && Box.defaultNumber() === 18 && Box.defaultNumber(null) === 18 && Box.defaultNumber(0) === 0
                    && explicitNull.value === 7 && explicitNull.ready
                    && explicitValues.value === 0 && !explicitValues.ready && explicitValues.accept(1, false)
                    && objectDefault() === 7 && objectDefault(null) === 7 && objectDefault({}) === 5
                    && objectDefault({a: null}) === 5 && objectDefault({a: 0}) === 0
                    && arrayDefault() === 7 && arrayDefault(null) === 7 && arrayDefault([]) === 5
                    && arrayDefault([null]) === 5 && arrayDefault([0]) === 0
                    && objectRest({name: 'present', other: 5})[0] === 'present'
                    && objectRest({name: 'present', other: 5})[1] === null
                    && objectRest({name: null, other: 0})[2] === 0 && objectRest(null)[0] === 'qin'
                    && objectRest()[1] === null && arrowRest({name: 'x', other: false}).other === false
                    && arrowRest({name: 'x'}).name === null
                    && numberRest({'1': 'x', other: 2}).join(':') === 'x::2'
                    && computedRest({name: 'x', other: 2}).join(':') === 'x::2' && calls === 1
                    && label === 'remaining' && remaining.name === null && remaining.other === 2;
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM, "probe.QinTypedDefaults",
                root.resolve("typed-default-classes"), root.resolve("typed-defaults.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (!Files.isRegularFile(build.classFile())) throw new IllegalStateException("Expected typed default class");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinNullOnlySyntaxSmokeTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            if (!Boolean.TRUE.equals(result)) throw new IllegalStateException("Unexpected typed default result: " + result);
            Class<?> box = Class.forName("Box", true, loader);
            if (box.getField("value").getType() != double.class || box.getField("ready").getType() != boolean.class) {
                throw new IllegalStateException("Constructor parameter fields must retain their declared JVM types");
            }
            box.getConstructor(Double.class, Boolean.class);
        }
    }

    private static void requireCode(QinEsmSemanticException error, String code) {
        if (error.diagnostics().stream().noneMatch(diagnostic -> code.equals(diagnostic.code()))) {
            throw new IllegalStateException("Expected " + code, error);
        }
    }
}
