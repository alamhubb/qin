package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a field whose annotation lowers to Object can still keep the fixed
 * constructor type from its initializer for inherited method dispatch.
 */
public final class QinJvmFieldInitializerConstructorTypeRefinesInheritedCallSmokeTestMain {
    private QinJvmFieldInitializerConstructorTypeRefinesInheritedCallSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                    class ExpressionParams {
                      value(): string {
                        return "ok"
                      }
                    }

                    class ParserBase {
                      PropertyName(params: ExpressionParams): string {
                        return params.value()
                      }
                    }

                    class OvsParser extends ParserBase {
                      private ovsAwaitInExpressionParams: UnknownParamAlias = new ExpressionParams()

                      parseProperty(): string {
                        return this.PropertyName(this.ovsAwaitInExpressionParams)
                      }
                    }
                    """);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Object parser = loader.loadClass("OvsParser").getDeclaredConstructor().newInstance();
            Object result = parser.getClass().getDeclaredMethod("parseProperty").invoke(parser);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected inherited property result: " + result);
            }
            System.out.println("QinJvmFieldInitializerConstructorTypeRefinesInheritedCallSmokeTestMain OK");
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
