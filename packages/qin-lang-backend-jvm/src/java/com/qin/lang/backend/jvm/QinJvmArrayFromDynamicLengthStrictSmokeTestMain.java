package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.Map;

/**
 * Proves generated Array.from({ length: expr }, () => null) array creation
 * lowers to a JVM array allocation instead of a dynamic Array global.
 */
public final class QinJvmArrayFromDynamicLengthStrictSmokeTestMain {
    private QinJvmArrayFromDynamicLengthStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class ArrayFromDynamicLengthProbe {
                      static make(size: number): number {
                        let names: string[] = Array.from({ length: size }, () => null)
                        return names.length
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
            Class<?> defined = loader.loadClass("ArrayFromDynamicLengthProbe");
            Object result = defined.getDeclaredMethod("make", double.class).invoke(null, 3.0d);
            if (!(result instanceof Number number) || number.intValue() != 3) {
                throw new IllegalStateException("Unexpected Array.from length result: " + result);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
        System.out.println("QinJvmArrayFromDynamicLengthStrictSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
