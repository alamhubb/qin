package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmGlobal;

import java.lang.reflect.Method;
import java.util.function.Supplier;

public final class QinJavaFunctionalProxyCallableSmokeTestMain {
    private QinJavaFunctionalProxyCallableSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Method callable = QinJavaFunctionalProxyCallableSmokeTestMain.class.getMethod("provide");
        Object proxy = JavaEsmGlobal.__qin_java_functional_interface__(callable, Supplier.class);
        Object result = JavaEsmGlobal.__qin_call__(proxy);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected functional proxy callable result ok, got: " + result);
        }
        System.out.println("QinJavaFunctionalProxyCallableSmokeTestMain OK");
    }

    public static Object provide() {
        return "ok";
    }
}
