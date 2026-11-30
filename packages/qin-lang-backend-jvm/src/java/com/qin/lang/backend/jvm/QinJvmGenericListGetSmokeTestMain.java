package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

public final class QinJvmGenericListGetSmokeTestMain {
    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                import { ArrayList } from "java:java.util";
                class Item {
                    id: string;
                    constructor() { this.id = "item-id"; }
                }
                class GenericListGet {
                    items: ArrayList<Item>;
                    constructor() {
                        this.items = new ArrayList();
                        this.items.add(new Item());
                    }
                    value(): string { return this.items.get(0).id; }
                    replace(): string { return this.items.set(0, new Item()).id; }
                }
                """);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ClassLoader loader = new ClassLoader(QinJvmGenericListGetSmokeTestMain.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                byte[] bytes = compiled.get(name);
                if (bytes == null) throw new ClassNotFoundException(name);
                return defineClass(name, bytes, 0, bytes.length);
            }
        };
        Object instance = loader.loadClass("GenericListGet").getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getMethod("value").invoke(instance);
        if (!"item-id".equals(result)) throw new AssertionError("Unexpected list element field " + result);
        Object replaced = instance.getClass().getMethod("replace").invoke(instance);
        if (!"item-id".equals(replaced)) throw new AssertionError("Unexpected replaced element field " + replaced);
        System.out.println("QinJvmGenericListGetSmokeTestMain OK");
    }
}
