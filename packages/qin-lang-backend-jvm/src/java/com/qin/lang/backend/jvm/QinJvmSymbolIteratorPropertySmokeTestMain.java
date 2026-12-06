package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMemberAccessExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.runtime.JavaEsmSymbol;

import java.util.List;
import java.util.Map;

/**
 * Proves the JVM declaration backend lowers the JavaScript well-known symbol
 * access Symbol.iterator to the Qin Java ESM runtime symbol object.
 */
public final class QinJvmSymbolIteratorPropertySmokeTestMain {
    private QinJvmSymbolIteratorPropertySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "SymbolIteratorPropertyProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "symbol",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrMemberAccessExpression("Symbol", "iterator"))));
        QinIrProgram program = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(declaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> defined = loader.define("SymbolIteratorPropertyProbe", compiled.get("SymbolIteratorPropertyProbe"));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("symbol").invoke(instance);
        if (result != JavaEsmSymbol.iterator()) {
            throw new IllegalStateException("Unexpected Symbol.iterator value: " + result);
        }

        System.out.println("QinJvmSymbolIteratorPropertySmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
