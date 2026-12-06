package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.lang.reflect.Array;
import java.util.Map;

/**
 * Proves Object[].sort(...) lowers to a Qin-owned static helper instead of the
 * dynamic JavaScript array method path.
 */
public final class QinJvmObjectArraySortStaticSmokeTestMain {
    private QinJvmObjectArraySortStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class ObjectArraySortStaticProbe {
                      values: any[];

                      first(items: any[]): any {
                        this.values = items;
                        this.values.sort(null);
                        return this.values[0];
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
            Class<?> defined = loader.loadClass("ObjectArraySortStaticProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object[] values = new Object[] {3, 1, 2};
            Object result = defined.getDeclaredMethod("first", Object[].class)
                    .invoke(instance, (Object) values);
            if (!Integer.valueOf(1).equals(result)
                    || !Integer.valueOf(1).equals(Array.get(values, 0))
                    || !Integer.valueOf(2).equals(Array.get(values, 1))
                    || !Integer.valueOf(3).equals(Array.get(values, 2))) {
                throw new IllegalStateException("Unexpected sorted values: " + java.util.List.of(values));
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
        System.out.println("QinJvmObjectArraySortStaticSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
