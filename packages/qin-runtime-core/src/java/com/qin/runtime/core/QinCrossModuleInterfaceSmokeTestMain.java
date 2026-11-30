package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinCrossModuleInterfaceSmokeTestMain {
    private QinCrossModuleInterfaceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-cross-module-interface-");
        Files.writeString(root.resolve("model.qin"), """
                export class User { constructor(public name: string) {} }
                export interface Repository { find(id: string): User | null; }
                export type Person = User;
                export default User;
                """);
        Files.writeString(root.resolve("type-barrel.qin"),
                "export type { Repository as Store } from './model.qin';");
        Files.writeString(root.resolve("value-barrel.qin"),
                "export { Repository as Store, User as Person } from './model.qin';");
        Files.writeString(root.resolve("star-barrel.qin"), "export * from './model.qin';");
        Files.writeString(root.resolve("type-star-barrel.qin"), "export type * from './model.qin';");
        Files.writeString(root.resolve("type-namespace-barrel.qin"),
                "export type * as Model from './model.qin';");
        int cases = 0;
        assertService(root, "inlineType", "import { User, type Repository } from './model.qin';", "Repository");
        cases++;
        assertService(root, "typeOnly", "import { User } from './model.qin'; "
                + "import type { Repository } from './model.qin';", "Repository");
        cases++;
        assertService(root, "regular", "import { User, Repository } from './model.qin';", "Repository");
        cases++;
        assertService(root, "alias", "import { User } from './model.qin'; "
                + "import type { Repository as Store } from './model.qin';", "Store");
        cases++;
        assertService(root, "typeBarrel", "import { User } from './model.qin'; "
                + "import type { Store } from './type-barrel.qin';", "Store");
        cases++;
        assertService(root, "valueBarrel", "import { Person as User, Store } from './value-barrel.qin';", "Store");
        cases++;
        assertService(root, "starBarrel", "import { User, Repository } from './star-barrel.qin';", "Repository");
        cases++;
        assertService(root, "inherit", "import { User } from './model.qin'; "
                + "import type { Repository as Parent } from './model.qin'; "
                + "interface Extended extends Parent {}", "Extended");
        cases++;
        assertService(root, "typeStar", "import { User } from './model.qin'; "
                + "import type { Repository } from './type-star-barrel.qin';", "Repository");
        cases++;
        assertRejected(root, "typeStarValue", "import { User } from './type-star-barrel.qin'; "
                + "export const result = new User('bad');", "ESM2003");
        cases++;
        assertRejected(root, "starDefault", "import User from './star-barrel.qin'; "
                + "export const result = new User('bad');", "ESM2003");
        cases++;
        assertService(root, "typeNamespace", "import { User } from './model.qin'; "
                + "import type * as Model from './model.qin';", "Model.Repository", "Model.Person");
        cases++;
        assertService(root, "typeNamespaceReExport", "import { User } from './model.qin'; "
                + "import type { Model as Types } from './type-namespace-barrel.qin';",
                "Types.Repository", "Types.Person");
        cases++;
        assertRejected(root, "typeNamespaceAsValue", "import { Model } from './type-namespace-barrel.qin'; "
                + "export const result = Model.User;", "ESM2003");
        cases++;
        assertService(root, "classTypeAlias", "import { User } from './model.qin'; "
                + "import type { Repository } from './model.qin'; "
                + "import type { User as Person } from './model.qin';", "Repository", "Person");
        cases++;
        assertRejected(root, "wrongImplementation", "import type { Repository } from './model.qin'; "
                + "class Bad implements Repository { find(id: string): string { return id; } } "
                + "export const result = true;", "QJS2031");
        cases++;
        assertRejected(root, "missingType", "import type { Missing } from './model.qin'; "
                + "class Bad implements Missing {} export const result = true;", "QJS2031");
        cases++;
        String typeSideEffectKey = "qin.typeModule." + root.getFileName();
        Files.writeString(root.resolve("type-only.qin"), "import { System } from 'java:java.lang'; "
                + "System.setProperty('" + typeSideEffectKey + "', 'executed'); "
                + "export interface Named { name: string; }");
        Files.writeString(root.resolve("type-only-side-effect-barrel.qin"),
                "export type * as Model from './type-only.qin';");
        QinBuildRequest typeRequest = request(root, "typeOnlyDependency", """
                import type { Named } from './type-only.qin';
                class Person implements Named { name: string = 'qin'; }
                class Reader { constructor(private person: Named) {} run(): string { return this.person.name; } }
                export const result = new Reader(new Person()).run() === 'qin';
                """);
        new QinBuildCoordinator().build(typeRequest);
        try (URLClassLoader loader = new URLClassLoader(new URL[] {typeRequest.classOutputDir().toUri().toURL()},
                QinCrossModuleInterfaceSmokeTestMain.class.getClassLoader())) {
            require(Boolean.TRUE.equals(Class.forName(typeRequest.className(), true, loader).getMethod("run").invoke(null)),
                    "Type-only dependency emitted-class result");
        }
        require(System.getProperty(typeSideEffectKey) == null, "Type-only dependency executed during class launch");
        QinInMemoryJvmRunner runner = new QinInMemoryJvmRunner();
        require(Boolean.TRUE.equals(runner.compileAndRunModuleClasses(typeRequest.sourceFile(), root,
                "probe.TypeOnlyMemory", "", root.resolve("cache"))), "Type-only dependency in-memory result");
        require(System.getProperty(typeSideEffectKey) == null, "Type-only dependency executed in memory");
        require(Boolean.TRUE.equals(runner.compileAndRunModuleClasses(typeRequest.sourceFile(), root,
                "probe.TypeOnlyMemory", "", root.resolve("cache"))), "Type-only dependency cached result");
        require(System.getProperty(typeSideEffectKey) == null, "Cached type-only dependency executed");
        require(Boolean.TRUE.equals(new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                typeRequest.sourceFile(), root, "probe.TypeOnlyMemory", "", root.resolve("cache"))),
                "Type-only dependency disk-cache result");
        require(System.getProperty(typeSideEffectKey) == null, "Disk-cached type-only dependency executed");
        cases++;
        QinBuildRequest namespaceRequest = request(root, "typeNamespaceOnlyDependency", """
                import type { Model } from './type-only-side-effect-barrel.qin';
                class Person implements Model.Named { name: string = 'qin'; }
                class Reader { constructor(private person: Model.Named) {} run(): string { return this.person.name; } }
                export const result = new Reader(new Person()).run() === 'qin';
                """);
        new QinBuildCoordinator().build(namespaceRequest);
        try (URLClassLoader loader = new URLClassLoader(new URL[] {namespaceRequest.classOutputDir().toUri().toURL()},
                QinCrossModuleInterfaceSmokeTestMain.class.getClassLoader())) {
            require(Boolean.TRUE.equals(Class.forName(namespaceRequest.className(), true, loader)
                    .getMethod("run").invoke(null)), "Type namespace dependency emitted-class result");
        }
        require(System.getProperty(typeSideEffectKey) == null, "Type namespace dependency executed");
        cases++;
        Files.writeString(root.resolve("type-only.qin"), "export interface Named { name: number; }");
        try {
            runner.compileAndRunModuleClasses(typeRequest.sourceFile(), root,
                    "probe.TypeOnlyMemory", "", root.resolve("cache"));
            throw new IllegalStateException("Changed type-only dependency reused stale compilation");
        } catch (IllegalArgumentException expected) {
            if (!hasDiagnostic(expected, "QJS2031")) {
                throw expected;
            }
        }
        cases++;
        System.out.println("QinCrossModuleInterfaceSmokeTestMain passed " + cases + " cases with JVM metadata checks.");
    }

    private static void assertService(Path root, String name, String imports, String contract) throws Exception {
        assertService(root, name, imports, contract, "User");
    }

    private static void assertService(
            Path root, String name, String imports, String contract, String returnType) throws Exception {
        String source = imports + "\n" + """
                class Memory implements %s {
                  find(id: string): %s | null { return id === 'ok' ? new User('qin') : null; }
                }
                class Service {
                  constructor(private repository: %s) {}
                  run(): boolean {
                    return this.repository.find('ok')?.name === 'qin'
                      && this.repository.find('missing') === null;
                  }
                }
                export const result = new Service(new Memory()).run();
                """.formatted(contract, returnType, contract);
        QinBuildRequest request = request(root, name, source);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(build.classFile() != null && Files.isRegularFile(build.classFile()), name + " class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinCrossModuleInterfaceSmokeTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(Boolean.TRUE.equals(result), name + " returned " + result);
            Class<?> repository = Class.forName("Repository", true, loader);
            Class<?> memory = Class.forName("Memory", true, loader);
            Class<?> user = Class.forName("User", true, loader);
            Class<?> service = Class.forName("Service", true, loader);
            require(repository.isInterface() && repository.isAssignableFrom(memory), name + " JVM interface identity");
            require(repository.getMethod("find", String.class).getReturnType() == user, name + " interface return type");
            require(memory.getMethod("find", String.class).getReturnType() == user, name + " implementation return type");
            Class<?> expectedContract = "inherit".equals(name) ? Class.forName("Extended", true, loader) : repository;
            require(service.getDeclaredFields()[0].getType() == expectedContract, name + " typed service field");
        }
    }

    private static void assertRejected(Path root, String name, String source, String code) throws Exception {
        try {
            new QinBuildCoordinator().build(request(root, name, source));
        } catch (RuntimeException failure) {
            if (hasDiagnostic(failure, code)) {
                return;
            }
            throw failure;
        }
        throw new IllegalStateException(name + " expected " + code);
    }

    private static boolean hasDiagnostic(Throwable failure, String code) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (String.valueOf(cause.getMessage()).contains(code)) {
                return true;
            }
        }
        return false;
    }

    private static QinBuildRequest request(Path root, String name, String source) throws Exception {
        Path file = root.resolve(name + ".qin");
        Files.writeString(file, source);
        return new QinBuildRequest(root, file, QinBuildTarget.JVM, "probe.CrossTypes" + name,
                root.resolve("classes-" + name), root.resolve(name + ".js"), false);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
