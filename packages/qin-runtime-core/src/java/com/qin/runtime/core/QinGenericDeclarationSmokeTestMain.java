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
                type Identity<T> = T;
                type T = number;
                interface Container<T> { get(): T; }
                interface ChildContainer<U> extends Container<U> {}
                class Box<T> implements ChildContainer<T> {
                    constructor(public value: Identity<T>) {}
                    get(): T { return this.value; }
                }
                class Bounded<T extends CharSequence> {
                    constructor(public text: T) {}
                    get(): T { return this.text; }
                    length(): number { return this.text.length(); }
                }
                class Consumer {
                    echo(value: Box<string>): Box<string> { return value; }
                }
                const box = new Box<string>('qin');
                export const result = new Consumer().echo(box).get() === 'qin'
                    && new Box<number>(42).get() === 42
                    && new Bounded<string>('qin').length() === 3;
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
            Object actual = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(Boolean.TRUE.equals(actual), "Qin program returned " + actual);
        }
        System.out.println("QinGenericDeclarationSmokeTestMain passed class and interface generic signature checks.");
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
