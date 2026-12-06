package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.Map;

/**
 * Proves a return-descriptor bridge can adapt Object-returning overrides to an
 * inherited void descriptor by discarding the returned object.
 */
public final class QinJvmReturnDescriptorVoidBridgeSmokeTestMain {
    private QinJvmReturnDescriptorVoidBridgeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class ReturnDescriptorVoidBridgeBase {
                      ping(): void {
                        return null;
                      }
                    }

                    class ReturnDescriptorVoidBridgeChild extends ReturnDescriptorVoidBridgeBase {
                      ping(): any {
                        return "ok";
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
            Class<?> defined = loader.loadClass("ReturnDescriptorVoidBridgeChild");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("ping").invoke(instance);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected child ping result: " + result);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
        System.out.println("QinJvmReturnDescriptorVoidBridgeSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
