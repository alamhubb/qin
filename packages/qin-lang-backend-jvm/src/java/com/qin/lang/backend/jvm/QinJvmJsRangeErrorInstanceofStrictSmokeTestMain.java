package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Proves JS error constructors such as RangeError are statically admitted as
 * __qin_instanceof__ targets on the strict JVM backend.
 */
public final class QinJvmJsRangeErrorInstanceofStrictSmokeTestMain {
    private QinJvmJsRangeErrorInstanceofStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JsRangeErrorInstanceofProbe {
                  static check(error: any): boolean {
                    return __qin_instanceof__(error, RangeError)
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            byte[] classBytes = new QinJvmDeclarationClassEmitter()
                    .compileSingleClass(program, "JsRangeErrorInstanceofProbe");
            Class<?> defined = new ByteArrayClassLoader().define("JsRangeErrorInstanceofProbe", classBytes);
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("name", "RangeError");
            error.put("message", "overflow");
            Object result = defined.getMethod("check", Object.class).invoke(null, error);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected RangeError instanceof result: " + result);
            }
            System.out.println("QinJvmJsRangeErrorInstanceofStrictSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
