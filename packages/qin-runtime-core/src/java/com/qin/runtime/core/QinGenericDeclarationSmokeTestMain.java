package com.qin.runtime.core;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.TypeVariable;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinGenericDeclarationSmokeTestMain {
    private QinGenericDeclarationSmokeTestMain() {}

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-jvm-generic-declaration-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                import { CharSequence } from 'java:java.lang';
                function identity<T>(value: T): T { return value; }
                function boundedIdentity<T extends CharSequence>(value: T): T { return value; }
                function recursive<T extends string>(value: T, n: number): T {
                    return n === 0 ? value : recursive<T>(value, n - 1);
                }
                type Identity<T> = T;
                type T = number;
                interface Container<T> { get(): T; }
                interface ChildContainer<U> extends Container<U> {}
                class Box<T> implements ChildContainer<T> {
                    constructor(public value: Identity<T>) {}
                    get(): T { return this.value; }
                    copy<T>(value: T): T { return value; }
                    text<U extends CharSequence>(value: U): U { return value; }
                }
                class Bounded<T extends CharSequence> {
                    constructor(public text: T) {}
                    get(): T { return this.text; }
                    length(): number { return this.text.length(); }
                }
                class Consumer {
                    echo(value: Box<string>): Box<string> { return value; }
                }
                interface Translator<T> {
                    echo<T>(value: T): T;
                }
                class TextTranslator implements Translator<string> {
                    echo<U>(value: U): U { return value; }
                }
                interface Slot<T> {
                    item: T;
                    echo(value: T): T;
                }
                interface ChildSlot<U> extends Slot<U> {}
                class TextSlot implements ChildSlot<string> {
                    constructor(public item: string) {}
                    echo(value: string): string { return this.item + value; }
                }
                class NumberSlot implements Slot<number> {
                    constructor(public item: number) {}
                    echo(value: number): number { return this.item + value; }
                }
                class SlotConsumer {
                    text(slot: ChildSlot<string>): string { return slot.echo('!'); }
                    number(slot: Slot<number>): number { return slot.echo(2); }
                }
                const box = new Box<string>('qin');
                export const result = new Consumer().echo(box).get() === 'qin'
                    && new Box<number>(42).get() === 42
                    && identity<string>('text') === 'text' && identity(8) === 8
                    && boundedIdentity('bounded') === 'bounded' && recursive('recursive', 2) === 'recursive'
                    && box.copy(7) === 7
                    && box.text<string>('qin') === 'qin'
                    && new TextTranslator().echo<number>(8) === 8
                    && new Bounded<string>('qin').length() === 3
                    && new SlotConsumer().text(new TextSlot('qin')) === 'qin!'
                    && new SlotConsumer().number(new NumberSlot(40)) === 42;
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM, "probe.GenericDeclaration",
                root.resolve("classes"), root.resolve("app.js"), false);
        var result = new QinBuildCoordinator().build(request);
        require(Files.isRegularFile(result.classFile()), "JVM class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinGenericDeclarationSmokeTestMain.class.getClassLoader())) {
            Class<?> container = Class.forName("Container", true, loader);
            Class<?> child = Class.forName("ChildContainer", true, loader);
            Class<?> box = Class.forName("Box", true, loader);
            Class<?> bounded = Class.forName("Bounded", true, loader);
            Class<?> consumer = Class.forName("Consumer", true, loader);
            TypeVariable<?> variable = box.getTypeParameters()[0];
            require(variable.getGenericDeclaration() == box && "T".equals(variable.getName()), "Box<T> identity");
            require(List.of(variable.getBounds()).equals(List.of(Object.class)), "Unbounded erasure");
            require(variable.equals(box.getField("value").getGenericType()), "Generic field");
            require(variable.equals(box.getConstructor(Object.class).getGenericParameterTypes()[0]),
                    "Generic constructor");
            require(variable.equals(box.getMethod("get").getGenericReturnType()), "Generic method");
            var copy = box.getMethod("copy", Object.class);
            TypeVariable<?> copyVariable = copy.getTypeParameters()[0];
            require(copyVariable.getGenericDeclaration().equals(copy) && !copyVariable.equals(variable),
                    "Method parameter shadows class parameter");
            require(copy.getGenericParameterTypes()[0].equals(copyVariable)
                    && copy.getGenericReturnType().equals(copyVariable), "Method-owned generic signature");
            var textMethod = box.getMethod("text", CharSequence.class);
            TypeVariable<?> methodBound = textMethod.getTypeParameters()[0];
            require(List.of(methodBound.getBounds()).equals(List.of(CharSequence.class))
                    && textMethod.getGenericReturnType().equals(methodBound), "Bounded method signature");
            var translator = Class.forName("Translator", true, loader);
            var translation = translator.getMethod("echo", Object.class);
            require(translation.getGenericReturnType().equals(translation.getTypeParameters()[0]),
                    "Generic interface method shadows interface parameter");
            var textTranslator = Class.forName("TextTranslator", true, loader).getConstructor().newInstance();
            require(translation.invoke(textTranslator, "typed").equals("typed"), "Generic JVM interface call");
            require(variable.equals(box.getMethod("getValue").getGenericReturnType()), "Generic getter");
            require(variable.equals(box.getMethod("setValue", Object.class).getGenericParameterTypes()[0]),
                    "Generic setter");
            require(container.getTypeParameters()[0].equals(container.getMethod("get").getGenericReturnType()),
                    "Generic interface method");
            require(parameterized(box.getGenericInterfaces()[0], child, variable), "Generic implements");
            require(parameterized(child.getGenericInterfaces()[0], container, child.getTypeParameters()[0]),
                    "Generic interface inheritance");
            TypeVariable<?> bound = bounded.getTypeParameters()[0];
            require(List.of(bound.getBounds()).equals(List.of(CharSequence.class)), "Reference bound");
            require(bound.equals(bounded.getField("text").getGenericType())
                    && bounded.getField("text").getType() == CharSequence.class, "Bounded field erasure");
            var echo = consumer.getMethod("echo", box);
            require(parameterized(echo.getGenericReturnType(), box, String.class)
                    && parameterized(echo.getGenericParameterTypes()[0], box, String.class), "Applied type");
            Class<?> slot = Class.forName("Slot", true, loader);
            Class<?> text = Class.forName("TextSlot", true, loader);
            Class<?> number = Class.forName("NumberSlot", true, loader);
            assertBridgeInvocation(slot, text, String.class, "qin", "!", "qin!", "new");
            assertBridgeInvocation(slot, number, double.class, 40.0, 2.0, 42.0, 1.0);
            Object actual = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(Boolean.TRUE.equals(actual), "Qin program returned " + actual);
        }
        assertRejected(root, "wrongImplementation", """
                interface Slot<T> { echo(value: T): T; }
                class Wrong implements Slot<string> { echo(value: string): number { return 42; } }
                export const result = true;
                """, "must implement");
        assertRejected(root, "wrongArity", """
                interface Slot<T> { get(): T; }
                class Wrong implements Slot<string, number> { get(): string { return 'qin'; } }
                export const result = true;
                """, "Wrong number of type arguments");
        assertRejected(root, "wrongBound", """
                import { CharSequence } from 'java:java.lang';
                interface Slot<T extends CharSequence> { get(): T; }
                class Wrong implements Slot<number> { get(): number { return 42; } }
                export const result = true;
                """, "does not satisfy bound");
        assertRejected(root, "genericCycle", """
                interface Loop<T> extends Loop<T[]> {}
                class Wrong implements Loop<string> {}
                export const result = true;
                """, "Cyclic interface inheritance");
        assertCallRejected(root, "invalidInferredFunction", """
                function text<T extends string>(value: T): T { return value; }
                export const result = text(7);
                """);
        assertCallRejected(root, "invalidExplicitFunction", """
                function text<T extends string>(value: T): T { return value; }
                export const result = text<number>('value');
                """);
        assertCallRejected(root, "invalidExplicitArgument", """
                function identity<T>(value: T): T { return value; }
                export const result = identity<string>(7);
                """);
        assertCallRejected(root, "invalidMethod", """
                class Tool { text<T extends string>(value: T): T { return value; } }
                const tool = new Tool();
                export const result = tool.text<number>('value');
                """);
        assertCallRejected(root, "invalidConstructor", """
                class Tool<T extends string> { constructor(public value: T) {} }
                export const result = new Tool<number>('value');
                """);
        assertCallRejected(root, "invalidArity", """
                function identity<T>(value: T): T { return value; }
                export const result = identity<string, number>('value');
                """);
        assertCallRejected(root, "invalidAnnotatedConstant", """
                function text<T extends string>(value: T): T { return value; }
                const value: number = 7;
                export const result = text(value);
                """);
        assertCallRejected(root, "invalidInferredConstant", """
                function text<T extends string>(value: T): T { return value; }
                const value = 7;
                export const result = text(value);
                """);
        assertImportedGenericCalls(root);
        System.out.println("QinGenericDeclarationSmokeTestMain passed class, interface, and generic call checks.");
    }

    private static void assertImportedGenericCalls(Path root) throws Exception {
        Files.writeString(root.resolve("generics.qin"), """
                import { CharSequence as Text } from 'java:java.lang';
                export function read<T extends Text>(value: T): T { return value; }
                export default function label<T extends string>(value: T): T { return value; }
                export class TextBox<T extends Text> {
                    constructor(public value: T) {}
                    echo<U extends Text>(value: U): U { return value; }
                }
                """);
        Files.writeString(root.resolve("generic-barrel.qin"), """
                export { read as reader, TextBox, default as label } from './generics.qin';
                """);
        Path entry = Files.writeString(root.resolve("imported-good.qin"), """
                import { reader, TextBox, label } from './generic-barrel.qin';
                const box = new TextBox<string>('box');
                const text: string = 'text';
                const shadowed = 42;
                function readLocal(shadowed: string): string { return reader(shadowed); }
                export const result = reader(text) === 'text' && box.value === 'box'
                    && box.echo<string>('echo') === 'echo' && label('label') === 'label'
                    && readLocal('local') === 'local' && shadowed === 42;
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM, "probe.ImportedGeneric",
                root.resolve("classes-imported-generic"), root.resolve("app-imported-generic.js"), false);
        var build = new QinBuildCoordinator().build(request);
        require(Files.isRegularFile(build.classFile()), "Imported generic class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinGenericDeclarationSmokeTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(Boolean.TRUE.equals(result), "Imported generic call result " + result);
        }
        assertCallRejected(root, "invalidImportedInferred", """
                import { reader } from './generic-barrel.qin';
                export const result = reader(42);
                """);
        assertCallRejected(root, "invalidImportedNamespace", """
                import * as Api from './generic-barrel.qin';
                export const result = Api.reader<number>('text');
                """);
        assertCallRejected(root, "invalidImportedDefault", """
                import label from './generics.qin';
                export const result = label(42);
                """);
        assertCallRejected(root, "invalidImportedConstant", """
                import { reader } from './generic-barrel.qin';
                const value = 42;
                export const result = reader(value);
                """);
        assertCallRejected(root, "invalidImportedConstructor", """
                import { TextBox } from './generic-barrel.qin';
                export const result = new TextBox<number>('text');
                """);
        assertCallRejected(root, "invalidImportedMethod", """
                import { TextBox } from './generic-barrel.qin';
                const box = new TextBox<string>('box');
                export const result = box.echo<number>('text');
                """);
    }

    private static void assertCallRejected(Path root, String name, String source) throws Exception {
        assertRejected(root, name, source, "QIN_GENERIC_BOUND", "");
    }

    private static void assertRejected(Path root, String name, String source, String message) throws Exception {
        assertRejected(root, name, source, "QJS2031", message);
    }

    private static void assertRejected(Path root, String name, String source, String code, String message) throws Exception {
        Path entry = Files.writeString(root.resolve(name + ".qin"), source);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM, "probe." + name,
                root.resolve("classes-" + name), root.resolve(name + ".js"), false);
        try {
            new QinBuildCoordinator().build(request);
        } catch (IllegalArgumentException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                String detail = String.valueOf(cause.getMessage());
                if (detail.contains(code) && detail.contains(message)) {
                    return;
                }
            }
            throw failure;
        }
        throw new IllegalStateException(name + " expected " + message);
    }

    private static void assertBridgeInvocation(Class<?> contract, Class<?> implementation, Class<?> concrete,
            Object initial, Object argument, Object expected, Object updated) throws Exception {
        require(contract.isAssignableFrom(implementation), "JVM interface identity");
        require(implementation.getMethod("echo", Object.class).isBridge(), "Erased echo bridge");
        require(implementation.getMethod("echo", concrete).getReturnType() == concrete, "Concrete echo method");
        require(implementation.getMethod("setItem", Object.class).isBridge(), "Erased setter bridge");
        require(List.of(implementation.getMethods()).stream().anyMatch(method ->
                method.getName().equals("getItem") && method.isBridge()), "Erased getter bridge");
        Object receiver = implementation.getConstructor(concrete).newInstance(initial);
        require(expected.equals(contract.getMethod("echo", Object.class).invoke(receiver, argument)),
                "Erased JVM interface invocation");
        contract.getMethod("setItem", Object.class).invoke(receiver, updated);
        require(updated.equals(contract.getMethod("getItem").invoke(receiver)), "Erased property access");
    }

    private static boolean parameterized(java.lang.reflect.Type type, Class<?> raw, java.lang.reflect.Type argument) {
        return type instanceof ParameterizedType parameterized && parameterized.getRawType() == raw
                && List.of(parameterized.getActualTypeArguments()).equals(List.of(argument));
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
