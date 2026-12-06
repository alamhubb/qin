package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a subclass `this.method(arg)` call can statically target an inherited
 * declaration owner even when the caller's local argument type is only `any`.
 */
public final class QinJvmThisInheritedMethodOwnerAscriptionSmokeTestMain {
    private QinJvmThisInheritedMethodOwnerAscriptionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                    class InheritedCallParams {
                      ok(): string {
                        return "ok"
                      }
                    }

                    class InheritedCallBase {
                      ClassExpression(params: InheritedCallParams): string {
                        return params.ok()
                      }
                    }

                    class InheritedCallMiddle extends InheritedCallBase {
                    }

                    class InheritedCallParser extends InheritedCallMiddle {
                      PrimaryExpression(params: any): string {
                        return this.ClassExpression(params)
                      }
                    }
                    """);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> paramsClass = loader.loadClass("InheritedCallParams");
            Object parser = loader.loadClass("InheritedCallParser").getDeclaredConstructor().newInstance();
            Object result = parser.getClass()
                    .getDeclaredMethod("PrimaryExpression", Object.class)
                    .invoke(parser, paramsClass.getDeclaredConstructor().newInstance());
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Expected inherited static call result ok, got " + result);
            }
            System.out.println("QinJvmThisInheritedMethodOwnerAscriptionSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
