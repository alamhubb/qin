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
        assertAlias(root, "constrainedString", "type Item<T extends string> = T;", "Item<string>", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertAlias(root, "constrainedNumber", "type Item<T extends number = number> = T;", "Item", double.class,
                "42", "holder.value === 42");
        cases++;
        assertAlias(root, "dependentBound", "type Item<T = string, U extends T = T> = U;", "Item", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertAlias(root, "javaBound", "import { CharSequence } from 'java:java.lang'; type Item<T extends CharSequence> = T;",
                "Item<string>", String.class, "'qin'", "holder.value === 'qin'");
        cases++;
        assertLocalNominalAlias(root);
        cases++;
        assertRejected(root, "wrongNominalBound", "class Base {} class Other {} type Item<T extends Base> = T;",
                "Item<Other>");
        cases++;
        assertRejected(root, "constrainedArgument", "type Item<T extends string> = T;", "Item<number>");
        cases++;
        assertRejected(root, "constrainedDefault", "type Item<T extends string = number> = T;", "Item");
        cases++;
        assertRejected(root, "duplicate", "type Item = string; type Item = number;", "Item");
        cases++;
        QinFrontendLowerer reused = new QinFrontendLowerer();
        require(fieldType(reused, "type Value = string;", "Value").equals(QinIrTypeRef.stringType()),
                "First alias environment");
        require(fieldType(reused, "type Value = number;", "Value").equals(QinIrTypeRef.doubleType()),
                "Alias environment reset");
        cases++;
        cases += assertImportedAliases(root);
        assertAlias(root, "importedBound", "import type { Text } from './types.qin';", "Text", String.class,
                "'qin'", "holder.value === 'qin'");
        cases++;
        assertRejected(root, "badImportedBound", "import type { Text } from './types.qin';", "Text<number>");
        cases++;
        assertJavaGenericSignatures(root);
        cases++;
        System.out.println("QinTypeAliasSmokeTestMain passed " + cases + " cases with JVM signature checks.");
    }

    private static void assertLocalNominalAlias(Path root) throws Exception {
        QinBuildRequest request = request(root, "nominalBound", """
                interface HasName { name: string; }
                class Base implements HasName { name: string = 'qin'; }
                class Child extends Base {}
                type Item<T extends HasName> = T;
                class Holder { constructor(public value: Item<Child>) {} }
                export const result = new Holder(new Child()).value.name === 'qin';
                """);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(Files.isRegularFile(build.classFile()), "Nominal alias class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinTypeAliasSmokeTestMain.class.getClassLoader())) {
            Class<?> holder = Class.forName("Holder", true, loader);
            Class<?> child = Class.forName("Child", true, loader);
            require(holder.getField("value").getType() == child, "Nominal alias field descriptor");
            require(Boolean.TRUE.equals(Class.forName(request.className(), true, loader).getMethod("run").invoke(null)),
                    "Nominal alias execution");
        }
    }

    private static int assertImportedAliases(Path root) throws Exception {
        Files.writeString(root.resolve("types.qin"), """
                import { StringBuilder as Builder } from 'java:java.lang';
                type Internal = string;
                export type Label = Internal;
                export type Nullable<T = Internal> = T | null;
                export type BuilderType = Builder;
                export type Items<T> = T[];
                import { CharSequence } from 'java:java.lang';
                export type Text<T extends CharSequence = Internal> = T;
                """);
        Files.writeString(root.resolve("named.qin"), "export type { Label as Renamed } from './types.qin';");
        Files.writeString(root.resolve("star.qin"), "export * from './types.qin';");
        Files.writeString(root.resolve("import-export.qin"),
                "import type { Label as Renamed } from './types.qin'; export type { Renamed };");
        Files.writeString(root.resolve("value-export.qin"), "export { Label as Renamed } from './types.qin';");
        Files.writeString(root.resolve("nested.qin"),
                "import type { Label } from './types.qin'; export type Nested<T = Label> = T;");
        assertAlias(root, "crossType", "import type { Label as Name } from './types.qin'; type Internal = number;",
                "Name", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossInline", "import { type Label } from './types.qin';",
                "Label", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossOrdinary", "import { Label } from './types.qin';",
                "Label", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossReexport", "import type { Renamed } from './named.qin';",
                "Renamed", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossStar", "import type { Label } from './star.qin';",
                "Label", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossImportExport", "import type { Renamed } from './import-export.qin';",
                "Renamed", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossValueExport", "import { Renamed } from './value-export.qin';",
                "Renamed", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossNested", "import type { Nested } from './nested.qin';",
                "Nested", String.class, "'qin'", "holder.value === 'qin'");
        assertAlias(root, "crossDefault", "import type { Nullable } from './types.qin'; type Internal = number;",
                "Nullable", String.class, "null", "holder.value === null");
        assertAlias(root, "crossArgument", "import type { Nullable } from './types.qin'; type Internal = number;",
                "Nullable<Internal>", Double.class, "42", "holder.echo(holder.value) === 42");
        assertAlias(root, "crossArray", "import type { Items, Label } from './types.qin';",
                "Items<Label>", Object[].class, "['qin']", "holder.value[0] === 'qin'");
        assertAlias(root, "crossJava", "import type { BuilderType } from './types.qin'; "
                        + "import { StringBuilder } from 'java:java.lang';",
                "BuilderType", StringBuilder.class, "new StringBuilder('qin')", "holder.value.toString() === 'qin'");
        assertNominalAlias(root);
        Files.writeString(root.resolve("cycle-left.qin"),
                "import type { Right } from './cycle-right.qin'; export type Left = Right;");
        Files.writeString(root.resolve("cycle-right.qin"),
                "import type { Left } from './cycle-left.qin'; export type Right = Left;");
        assertRejected(root, "crossCycle", "import type { Left } from './cycle-left.qin';", "Left");
        return 14;
    }

    private static void assertNominalAlias(Path root) throws Exception {
        String sideEffectKey = "qin.aliasSideEffect." + root.getFileName();
        Files.writeString(root.resolve("contract.qin"), """
                import { System } from 'java:java.lang';
                System.setProperty('%s', 'ran');
                interface PrivateContract { name: string; }
                export type Contract = PrivateContract;
                """.formatted(sideEffectKey));
        QinBuildRequest request = request(root, "crossNominal", """
                import type { Contract } from './contract.qin';
                interface Inherited extends Contract {}
                class Value implements Inherited { name: string = 'qin'; }
                class Reader { constructor(public value: Contract) {} }
                export const result = new Reader(new Value()).value.name === 'qin';
                """);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(Files.isRegularFile(build.classFile()), "Nominal alias class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinTypeAliasSmokeTestMain.class.getClassLoader())) {
            Class<?> contract = Class.forName("PrivateContract", true, loader);
            Class<?> reader = Class.forName("Reader", true, loader);
            require(contract.isAssignableFrom(Class.forName("Inherited", true, loader)), "Interface alias on extends");
            require(contract.isAssignableFrom(Class.forName("Value", true, loader)), "Interface alias on implements");
            require(reader.getDeclaredField("value").getType() == contract, "Definition owner's private type");
            require(Boolean.TRUE.equals(Class.forName(request.className(), true, loader).getMethod("run").invoke(null)),
                    "Nominal alias execution");
            require(System.getProperty(sideEffectKey) == null, "Type-only alias dependency executed");
        } finally {
            System.clearProperty(sideEffectKey);
        }
    }

    private static void assertJavaGenericSignatures(Path root) throws Exception {
        QinBuildRequest request = request(root, "javaGenericSignature", """
                import { ArrayList, HashMap } from 'java:java.util';
                type Rows = HashMap<string, ArrayList<number>>;
                interface Source {
                    rows: Rows;
                    read(rows: Rows): Rows;
                }
                class Table implements Source {
                    constructor(public rows: Rows) {}
                    read(rows: Rows): Rows { return rows; }
                }
                const table = new Table(new HashMap());
                export const result = table.read(table.rows).size() === 0;
                """);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(Files.isRegularFile(build.classFile()), "Generic signature class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinTypeAliasSmokeTestMain.class.getClassLoader())) {
            Class<?> table = Class.forName("Table", true, loader);
            Class<?> source = Class.forName("Source", true, loader);
            Class<?> raw = java.util.HashMap.class;
            String expected = "java.util.HashMap<java.lang.String, java.util.ArrayList<java.lang.Double>>";
            require(expected.equals(table.getField("rows").getGenericType().getTypeName()), "Generic field signature");
            require(expected.equals(table.getConstructor(raw).getGenericParameterTypes()[0].getTypeName()),
                    "Generic constructor signature");
            for (Class<?> owner : List.of(table, source)) {
                var read = owner.getMethod("read", raw);
                require(expected.equals(read.getGenericReturnType().getTypeName()), "Generic method return " + owner);
                require(expected.equals(read.getGenericParameterTypes()[0].getTypeName()),
                        "Generic method parameter " + owner);
                require(expected.equals(owner.getMethod("getRows").getGenericReturnType().getTypeName()),
                        "Generic property getter " + owner);
                require(expected.equals(owner.getMethod("setRows", raw).getGenericParameterTypes()[0].getTypeName()),
                        "Generic property setter " + owner);
            }
            require(Boolean.TRUE.equals(Class.forName(request.className(), true, loader).getMethod("run").invoke(null)),
                    "Generic signature class execution");
        }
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
