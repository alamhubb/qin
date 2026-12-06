package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves typed default parameters keep their pattern type annotation even when
 * an inherited generated-style rest wrapper has the same method name. The
 * concrete parameter must not be refined to Object[] and then lose inherited
 * calls such as BlockStatement(StatementParams).
 */
public final class QinJvmParameterPatternTypeAnnotationInheritedCallSmokeTestMain {
    private QinJvmParameterPatternTypeAnnotationInheritedCallSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                    class StatementParams {
                      ok(): string {
                        return "ok"
                      }
                    }

                    class ParserBase {
                      Statement(...args: any[]): any {
                        return null
                      }

                      BlockStatement(params: StatementParams): string {
                        return params.ok()
                      }
                    }

                    class OvsParser extends ParserBase {
                      Statement(params: StatementParams = new StatementParams()): string {
                        return this.BlockStatement(params)
                      }
                    }
                    """);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Object parser = loader.loadClass("OvsParser").getDeclaredConstructor().newInstance();
            Object result = parser.getClass()
                    .getDeclaredMethod("Statement", loader.loadClass("StatementParams"))
                    .invoke(parser, loader.loadClass("StatementParams").getDeclaredConstructor().newInstance());
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected inherited BlockStatement result: " + result);
            }
            System.out.println("QinJvmParameterPatternTypeAnnotationInheritedCallSmokeTestMain OK");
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
