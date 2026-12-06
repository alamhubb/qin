package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a child parser can call an inherited static match(String) method with
 * a generated token-type object property without falling to dynamic dispatch.
 */
public final class QinJvmInheritedStaticTokenTypeMatchSmokeTestMain {
    private QinJvmInheritedStaticTokenTypeMatchSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                    export const SlimeTokenType = {
                      RBrace: "RBrace",
                    } as const

                    class SubhutiTokenLookahead {
                      match(tokenName: string): boolean {
                        return tokenName === "RBrace"
                      }
                    }

                    class QinParser extends SubhutiTokenLookahead {
                    }

                    export default class OvsParser extends QinParser {
                      isRenderBodyDone(): boolean {
                        return this.match(SlimeTokenType.RBrace)
                      }
                    }
                    """);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Object parser = loader.loadClass("OvsParser").getDeclaredConstructor().newInstance();
            Object result = parser.getClass().getDeclaredMethod("isRenderBodyDone").invoke(parser);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected inherited match result: " + result);
            }
            System.out.println("QinJvmInheritedStaticTokenTypeMatchSmokeTestMain OK");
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
