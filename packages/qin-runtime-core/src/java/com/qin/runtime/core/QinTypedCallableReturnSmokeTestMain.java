package com.qin.runtime.core;

import com.google.gson.Gson;
import com.qin.lang.ir.QinIrTypeRef;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Callback return annotations must survive nullable calls and subsequent fixed member access. */
public final class QinTypedCallableReturnSmokeTestMain {
    private QinTypedCallableReturnSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Gson gson = new Gson();
        QinIrTypeRef callable = QinIrTypeRef.callableType(QinIrTypeRef.stringType());
        require(callable.equals(gson.fromJson(gson.toJson(callable), QinIrTypeRef.class)),
                "Callable return metadata must survive IR serialization");
        QinIrTypeRef legacy = gson.fromJson(
                "{\"kind\":\"CLASS\",\"binaryName\":\"java.lang.Object\",\"typeArguments\":[]}", QinIrTypeRef.class);
        require(legacy.equals(QinIrTypeRef.classType("java.lang.Object")),
                "Legacy IR types must retain their erased type");
        Path root = Files.createTempDirectory("qin-typed-callable-return-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                class User {
                  name: string = 'qin';
                  greet(): string { return this.name + '!'; }
                }
                class Service {
                  effects: number = 0;
                  label: string = 'bound';
                  greet(): string { return this.label; }
                  bound() { return this.greet?.().length; }
                  self(found: boolean): Service | null { return found ? this : null; }
                  boundChain(found: boolean) { return this.self(found)?.greet?.().length; }
                  argument(): string { this.effects++; return '!'; }
                  direct(callback: () => User) { return callback().name.length; }
                  optional(callback: (() => User) | null) { return callback?.().name.length; }
                  method(callback: (() => User) | null) { return callback?.().greet().length; }
                  string(callback: (() => string) | null) { return callback?.().length; }
                  argumentCall(callback: ((text: string) => string) | null) {
                    return callback?.(this.argument()).length;
                  }
                  number(callback: (() => number) | null) { return callback?.(); }
                  boolean(callback: (() => boolean) | null) { return callback?.(); }
                  voidCall(callback: (() => void) | null) { return callback?.(); }
                  directVoid(callback: () => void): number { callback(); return 7; }
                  alias(callback: (() => User) | null) { const copied = callback; return copied?.().name; }
                  typedLocal(callback: (() => User) | null) {
                    const copied: (() => User) | null = callback;
                    return copied?.().name;
                  }
                  factory(callback: () => (() => User)) { return callback()().name; }
                  localResult(callback: () => User) { const user = callback(); return user.name; }
                  optionalLocalResult(callback: (() => User) | null) {
                    const user = callback?.(); return user?.name;
                  }
                  returnCallback(callback: () => User): () => User { return callback; }
                  returnedCallback(callback: () => User) { return this.returnCallback(callback)().name; }
                }
                class Holder {
                  constructor(public callback: (() => User) | null) {}
                  name() { return this.callback?.().name; }
                }
                const service = new Service();
                export const result = [
                  service.direct(() => new User()) === 3,
                  service.optional(null) === null, service.optional(() => new User()) === 3,
                  service.method(null) === null, service.method(() => new User()) === 4,
                  service.string(null) === null, service.string(() => 'qin') === 3,
                  service.argumentCall(null) === null, service.effects === 0,
                  service.argumentCall(text => text + 'qin') === 4, service.effects === 1,
                  service.number(null) === null, service.number(() => 0) === 0,
                  service.boolean(null) === null, service.boolean(() => false) === false,
                  service.voidCall(null) === null, service.voidCall(() => {}) === null,
                  service.directVoid(() => {}) === 7,
                  service.alias(null) === null, service.alias(() => new User()) === 'qin',
                  service.typedLocal(null) === null, service.typedLocal(() => new User()) === 'qin',
                  new Holder(null).name() === null, new Holder(() => new User()).name() === 'qin',
                  service.factory(() => () => new User()) === 'qin',
                  service.localResult(() => new User()) === 'qin',
                  service.optionalLocalResult(null) === null,
                  service.optionalLocalResult(() => new User()) === 'qin',
                  service.returnedCallback(() => new User()) === 'qin',
                  service.bound() === 5, service.boundChain(true) === 5,
                  service.boundChain(false) === null
                ];
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinTypedCallableReturn", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(build.classFile() != null && Files.isRegularFile(build.classFile()), "Expected JVM class output");
        Object result;
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinTypedCallableReturnSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        require(result instanceof List<?> && ((List<?>) result).size() == 32, "Unexpected result " + result);
        List<?> values = (List<?>) result;
        for (int index = 0; index < values.size(); index++) {
            require(Boolean.TRUE.equals(values.get(index)), "Typed callback case " + index + " failed " + values);
        }
        System.out.println("QinTypedCallableReturnSmokeTestMain passed 32 JVM cases.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
