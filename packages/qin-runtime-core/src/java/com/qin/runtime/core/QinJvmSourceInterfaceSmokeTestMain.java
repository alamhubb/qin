package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Source interfaces must retain their JVM type and declared contracts. */
public final class QinJvmSourceInterfaceSmokeTestMain {
    private QinJvmSourceInterfaceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-jvm-source-interface-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                interface Named { name: string; active: boolean; }
                interface Repository { findById(id: string): User | null; }
                interface Extended extends Repository, Named { count(): number; }
                class User {
                  constructor(public name: string = 'qin') {}
                }
                class Base {
                  name: string = 'store';
                  active: boolean = false;
                  findById(id: string): User | null { return id === 'ok' ? new User('qin') : null; }
                }
                class Memory extends Base implements Extended { count(): number { return 3; } }
                class Service {
                  constructor(private repository: Extended) {}
                  run(): boolean {
                    this.repository.name = 'updated';
                    return this.repository.findById('ok')?.name === 'qin'
                      && this.repository.findById('missing')?.name === null
                      && this.repository.name === 'updated'
                      && this.repository.active === false && this.repository.count() === 3;
                  }
                }
                class PrimitiveFields {
                  static base: number = 3;
                  static total: number = PrimitiveFields.base + 5;
                  static ready: boolean = PrimitiveFields.total === 8;
                  value: number = PrimitiveFields.total;
                  active: boolean = PrimitiveFields.ready;
                  run(): boolean { return this.value === 8 && this.active; }
                }
                export const result = new Service(new Memory()).run() && new User().name === 'qin'
                  && new PrimitiveFields().run();
                """);
        QinBuildRequest request = request(root, entry);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(build.classFile() != null && Files.isRegularFile(build.classFile()), "Expected emitted class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinJvmSourceInterfaceSmokeTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(Boolean.TRUE.equals(result), "Unexpected service result " + result);
            Class<?> repository = Class.forName("Repository", true, loader);
            Class<?> named = Class.forName("Named", true, loader);
            Class<?> extended = Class.forName("Extended", true, loader);
            Class<?> memory = Class.forName("Memory", true, loader);
            Class<?> service = Class.forName("Service", true, loader);
            require(repository.isInterface() && extended.isInterface() && named.isInterface(), "Expected JVM interfaces");
            require(repository.isAssignableFrom(memory) && named.isAssignableFrom(memory), "Expected interface implementation");
            require(named.getDeclaredFields().length == 0, "Interface properties must have no storage fields");
            require(named.getMethod("getName").getReturnType() == String.class, "Expected typed property getter");
            require(named.getMethod("isActive").getReturnType() == boolean.class, "Expected typed boolean getter");
            require(repository.getMethod("findById", String.class).getReturnType().getName().equals("User"),
                    "Expected nullable User return type");
            require(Arrays.stream(service.getDeclaredFields()).anyMatch(field -> field.getType() == extended),
                    "Expected the interface-typed service field");
        }
        for (String source : new String[] {
                "interface R { run(): string; }\nclass Bad implements R {}",
                "interface R { run(): string; }\nclass Bad implements R { run(): number { return 1; } }",
                "interface R { run(id: string): string; }\nclass Bad implements R { run(id: number): string { return 'x'; } }",
                "interface R { name: string; }\nclass Bad implements R {}",
                "class R {}\nclass Bad implements R {}",
                "class R {}\ninterface Bad extends R {}",
                "interface A extends B {}\ninterface B extends A {}",
                "interface R { run?(): string; }" }) {
            Files.writeString(entry, source + "\nexport const result = true;\n");
            try {
                new QinBuildCoordinator().build(request(root, entry));
            } catch (RuntimeException error) {
                if (hasInterfaceDiagnostic(error)) {
                    continue;
                }
                throw error;
            }
            throw new IllegalStateException("Expected interface compile rejection " + source);
        }
        System.out.println("QinJvmSourceInterfaceSmokeTestMain passed JVM structure, execution and 8 rejection cases.");
    }

    private static boolean hasInterfaceDiagnostic(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause.getMessage() != null && cause.getMessage().contains("QJS2031")) {
                return true;
            }
        }
        return false;
    }

    private static QinBuildRequest request(Path root, Path entry) {
        return new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinSourceInterface", root.resolve("classes"), root.resolve("app.js"), false);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
