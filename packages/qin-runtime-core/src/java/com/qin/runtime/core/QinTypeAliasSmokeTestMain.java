package com.qin.runtime.core;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrTypeRef;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinTypeAliasSmokeTestMain {
    private QinTypeAliasSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-type-alias-");
        int cases = 0;
        assertAlias(root, "string", "type Name = string;", "Name", String.class,
                "'qin'", "holder.echo(holder.value).length === 3");
        cases++;
        assertAlias(root, "exported", "export type Name = string;", "Name", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        Files.writeString(root.resolve("dependency.qin"), "type Name = number; export const marker = 7;");
        assertAlias(root, "moduleLocal", "import { marker } from './dependency.qin'; type Name = string;",
                "Name", String.class, "'qin'", "marker === 7 && holder.value === 'qin'");
        cases++;
        assertAlias(root, "forward", "type Name = Later; type Later = string;", "Name", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertAlias(root, "number", "type Amount = number;", "Amount", double.class,
                "42", "holder.echo(holder.value) === 42");
        cases++;
        assertAlias(root, "boolean", "type Flag = boolean;", "Flag", boolean.class,
                "false", "holder.echo(holder.value) === false");
        cases++;
        assertAlias(root, "nullableNumber", "type Amount = number | null;", "Amount", Double.class,
                "null", "holder.echo(holder.value) === null");
        cases++;
        assertAlias(root, "nullableBoolean", "type Flag = boolean | null;", "Flag", Boolean.class,
                "false", "holder.echo(holder.value) === false");
        cases++;
        assertAlias(root, "nullableString", "type Name = string | null;", "Name", String.class,
                "null", "(holder.value?.length ?? 0) === 0");
        cases++;
        assertAlias(root, "array", "type Names = string[];", "Names", Object[].class,
                "['qin']", "holder.echo(holder.value)[0] === 'qin'");
        cases++;
        assertAlias(root, "genericArray", "type Items<T> = Array<T>;", "Items<string>", Object[].class,
                "['qin']", "holder.value[0] === 'qin'");
        cases++;
        assertAlias(root, "genericNullable", "type Maybe<T> = T | null;", "Maybe<number>", Double.class,
                "42", "holder.echo(holder.value) === 42");
        cases++;
        assertAlias(root, "genericDefault", "type Value<T = string> = T;", "Value", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertAlias(root, "dependentDefault", "type Value<T = string, U = T> = U;", "Value", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertAlias(root, "nestedIdentity", "type Value<T> = T;", "Value<Value<string>>", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertAlias(root, "parameterShadow", "type T = number; type Value<T> = T;", "Value<string>", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertAlias(root, "javaType", "import { StringBuilder } from 'java:java.lang'; type Builder = StringBuilder;",
                "Builder", StringBuilder.class, "new StringBuilder('qin')", "holder.value.toString() === 'qin'");
        cases++;
        assertAlias(root, "javaGeneric", "import { ArrayList } from 'java:java.util'; type Items<T> = ArrayList<T>;",
                "Items<string>", java.util.ArrayList.class, "new ArrayList()", "holder.value.size() === 0");
        cases++;
        assertAlias(root, "callback", "type Name = string; type Reader = () => Name;", "Reader", Object.class,
                "() => 'qin'", "holder.invoke().length === 3", "invoke(): string { return this.value(); }");
        cases++;
        assertTypeArguments("type Name = string; type Items<T> = Array<T>;", "Items<Name>",
                "java.lang.Object[]", List.of(QinIrTypeRef.stringType()));
        cases++;
        assertTypeArguments("type Dict<T> = Map<string, T>;", "Dict<number>",
                "com.qin.lang.runtime.JavaEsmMapObject", List.of(QinIrTypeRef.stringType(), QinIrTypeRef.doubleType()));
        cases++;
        assertRejected(root, "cycle", "type First = Second; type Second = First;", "First");
        cases++;
        assertRejected(root, "genericCycle", "type Item<T> = Array<Item<T>>;", "Item<string>");
        cases++;
        assertRejected(root, "defaultCycle", "type Item<T = Item> = T;", "Item");
        cases++;
        assertRejected(root, "missingArgument", "type Item<T> = T;", "Item");
        cases++;
        assertRejected(root, "extraArgument", "type Item = string;", "Item<number>");
        cases++;
        assertRejected(root, "constrainedArgument", "type Item<T extends string> = T;", "Item<number>");
        cases++;
        assertRejected(root, "duplicate", "type Item = string; type Item = number;", "Item");
        cases++;
        QinFrontendLowerer reused = new QinFrontendLowerer();
        require(fieldType(reused, "type Value = string;", "Value").equals(QinIrTypeRef.stringType()),
                "First alias environment");
        require(fieldType(reused, "type Value = number;", "Value").equals(QinIrTypeRef.doubleType()),
                "Alias environment reset");
        cases++;
        System.out.println("QinTypeAliasSmokeTestMain passed " + cases + " cases with JVM signature checks.");
    }

    private static void assertAlias(Path root, String name, String aliases, String type, Class<?> expectedType,
            String initialValue, String expression) throws Exception {
        assertAlias(root, name, aliases, type, expectedType, initialValue, expression, "");
    }

    private static void assertAlias(Path root, String name, String aliases, String type, Class<?> expectedType,
            String initialValue, String expression, String extraMethod) throws Exception {
        String source = aliases + "\nclass Holder { constructor(public value: " + type + ") {} "
                + "echo(value: " + type + "): " + type + " { return value; } " + extraMethod + " }\n"
                + "const holder = new Holder(" + initialValue + ");\nexport const result = " + expression + ";";
        QinBuildRequest request = request(root, name, source);
        QinBuildResult result = new QinBuildCoordinator().build(request);
        require(result.classFile() != null && Files.isRegularFile(result.classFile()), name + " class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinTypeAliasSmokeTestMain.class.getClassLoader())) {
            Class<?> holder = Class.forName("Holder", true, loader);
            require(holder.getDeclaredField("value").getType() == expectedType, name + " field type");
            require(holder.getConstructor(expectedType) != null, name + " constructor type");
            require(holder.getMethod("echo", expectedType).getReturnType() == expectedType, name + " method type");
            Object actual = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(Boolean.TRUE.equals(actual), name + " execution returned " + actual);
        }
    }

    private static void assertTypeArguments(String aliases, String type, String binaryName,
            List<QinIrTypeRef> typeArguments) {
        QinIrTypeRef actual = fieldType(new QinFrontendLowerer(), aliases, type);
        require(binaryName.equals(actual.binaryName()), type + " IR owner " + actual);
        require(typeArguments.equals(actual.typeArguments()), type + " IR arguments " + actual);
    }

    private static QinIrTypeRef fieldType(QinFrontendLowerer lowerer, String aliases, String type) {
        QinIrClassDeclaration holder = lowerer.lowerSource(aliases + "\nclass Holder { value: " + type + "; }")
                .classDeclarations().stream().filter(declaration -> "Holder".equals(declaration.simpleName()))
                .findFirst().orElseThrow();
        return holder.fields().getFirst().type();
    }

    private static void assertRejected(Path root, String name, String aliases, String type) throws Exception {
        try {
            new QinBuildCoordinator().build(request(root, name,
                    aliases + "\nclass Holder { value: " + type + "; } export const result = true;"));
        } catch (RuntimeException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (String.valueOf(cause.getMessage()).contains("QJS2032")) {
                    return;
                }
            }
            throw failure;
        }
        throw new IllegalStateException(name + " expected QJS2032");
    }

    private static QinBuildRequest request(Path root, String name, String source) throws Exception {
        Path file = root.resolve(name + ".qin");
        Files.writeString(file, source);
        return new QinBuildRequest(root, file, QinBuildTarget.JVM, "probe.Alias" + name,
                root.resolve("classes-" + name), root.resolve(name + ".js"), false);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
