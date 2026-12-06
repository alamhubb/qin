package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves a locally declared Java SDK facade keeps its own static helper methods
 * instead of being canonicalized to the real JDK owner inside its source file.
 */
public final class QinJvmLocalJavaSdkFacadeStaticHelperSmokeTestMain {
    private QinJvmLocalJavaSdkFacadeStaticHelperSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaTimeLocalDateTime {
                  constructor() {
                    this.date = new Date()
                  }

                  format(): any {
                    return __QinJavaTimeLocalDateTime.__formatDate("x")
                  }

                  static __formatDate(value): any {
                    const tokenText = __QinJavaTimeLocalDateTime.__pad(value, 2)
                    return ("fmt:" + tokenText)
                  }

                  static __pad(value, width): any {
                    return value
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "__QinJavaTimeLocalDateTime");
        Class<?> defined = new ByteArrayClassLoader().define(
                "__QinJavaTimeLocalDateTime",
                classBytes);
        Object result = defined.getDeclaredMethod("__formatDate", Object.class).invoke(null, "x");
        if (!"fmt:x".equals(result)) {
            throw new IllegalStateException("Unexpected local facade helper result: " + result);
        }

        System.out.println("QinJvmLocalJavaSdkFacadeStaticHelperSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
