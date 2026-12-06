package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.Map;

/**
 * Proves a non-void dispatcher can return a void side-effect expression by
 * emitting null after the side effect instead of underflowing the JVM stack.
 */
public final class QinJvmReturnVoidExpressionAsObjectSmokeTestMain {
    private QinJvmReturnVoidExpressionAsObjectSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class ReturnVoidExpressionAsObjectProbe {
                      value: number = 0;

                      dispatch(): any {
                        return this.touch();
                      }

                      touch(): void {
                        this.value = 7;
                        return null;
                      }

                      read(): number {
                        return this.value;
                      }
                    }
                    """;
            QinParsedSource parsed = new QinParserFacade().parseSource(source);
            QinIrProgram program = new QinIrLowerer().lowerParsedSource(parsed);

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
                loader.define(entry.getKey(), entry.getValue());
            }
            Class<?> defined = loader.loadClass("ReturnVoidExpressionAsObjectProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("dispatch").invoke(instance);
            Object value = defined.getDeclaredMethod("read").invoke(instance);
            if (result != null || !Double.valueOf(7.0d).equals(value)) {
                throw new IllegalStateException("Unexpected void-expression return result: " + result + "/" + value);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
        System.out.println("QinJvmReturnVoidExpressionAsObjectSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
