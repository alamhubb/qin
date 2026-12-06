package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrJsImport;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.List;

/**
 * Proves generated Deque<Integer> facade types preserve their element type so
 * peek/pop results participate in static numeric JVM expressions.
 */
public final class QinJvmJavaSdkDequeGenericNumericStrictSmokeTestMain {
    private QinJvmJavaSdkDequeGenericNumericStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrayDeque } from "@qin/java-sdk-js"

                class JavaSdkDequeGenericNumericProbe {
                  static ok(): boolean {
                    let stack: __QinJavaUtilArrayDeque<number> = new __QinJavaUtilArrayDeque()
                    stack.push(0.0)
                    return stack.peek() === 0.0 && stack.pop() + 1.0 === 1.0
                  }
                }
                """;

        QinParsedSource parsed = new QinParserFacade().parseSource(source);
        QinIrProgram program = new QinIrLowerer().lowerParsedSource(new QinParsedSource(
                parsed.originalSource(),
                parsed.effectiveSource(),
                parsed.cst(),
                parsed.programAst(),
                parsed.javaImports(),
                List.of(new QinIrJsImport(
                        "@qin/java-sdk-js",
                        "__QinJavaUtilArrayDeque",
                        "__QinJavaUtilArrayDeque"))));
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "JavaSdkDequeGenericNumericProbe");
        Class<?> defined = new ByteArrayClassLoader().define("JavaSdkDequeGenericNumericProbe", classBytes);
        Object result = defined.getDeclaredMethod("ok").invoke(null);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected Deque numeric result: " + result);
        }

        System.out.println("QinJvmJavaSdkDequeGenericNumericStrictSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
