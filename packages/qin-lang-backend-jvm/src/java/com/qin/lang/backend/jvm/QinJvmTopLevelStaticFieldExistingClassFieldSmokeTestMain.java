package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;

/**
 * Proves a top-level assignment to an already declared static class field does
 * not create a duplicate JVM field.
 */
public final class QinJvmTopLevelStaticFieldExistingClassFieldSmokeTestMain {
    private QinJvmTopLevelStaticFieldExistingClassFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class Token {
                  static __qin_field_EMPTY_VALUE: string | null = null as any;

                  static read(): any {
                    return Token.__qin_field_EMPTY_VALUE;
                  }
                }

                Token.__qin_field_EMPTY_VALUE = "empty"
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Class<?> defined = new ByteArrayClassLoader().define("Token", compiled.get("Token"));
        long count = Arrays.stream(defined.getDeclaredFields())
                .map(Field::getName)
                .filter("__qin_field_EMPTY_VALUE"::equals)
                .count();
        if (count != 1L) {
            throw new IllegalStateException("Expected one EMPTY_VALUE field, got " + count);
        }
        System.out.println("QinJvmTopLevelStaticFieldExistingClassFieldSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
