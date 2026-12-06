package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrJsImport;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.List;
import java.util.Map;

/**
 * Proves generated-style static Java SDK map fields keep a typed receiver under
 * strict dynamic-semantic mode.
 */
public final class QinJvmJavaSdkStaticMapFieldStrictSmokeTestMain {
    private QinJvmJavaSdkStaticMapFieldStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class JavaSdkStaticMapFieldProbe {
                      static __qin_field_CACHE: __QinJavaUtilHashMap<string, string> | null = null as any
                      static compile(key: string): string {
                        if (JavaSdkStaticMapFieldProbe.__qin_field_CACHE == null) {
                          JavaSdkStaticMapFieldProbe.__qin_field_CACHE = new __QinJavaUtilHashMap()
                        }
                        let cached: string = JavaSdkStaticMapFieldProbe.__qin_field_CACHE.get(key)
                        if (cached != null) {
                          return cached
                        }
                        JavaSdkStaticMapFieldProbe.__qin_field_CACHE.put(key, "created")
                        return JavaSdkStaticMapFieldProbe.__qin_field_CACHE.get(key)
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
                            "__QinJavaUtilHashMap",
                            "__QinJavaUtilHashMap"))));

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
                loader.define(entry.getKey(), entry.getValue());
            }
            Class<?> defined = loader.loadClass("JavaSdkStaticMapFieldProbe");
            Object result = defined.getDeclaredMethod("compile", String.class).invoke(null, "k");
            if (!"created".equals(result)) {
                throw new IllegalStateException("Unexpected static map result: " + result);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
        System.out.println("QinJvmJavaSdkStaticMapFieldStrictSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
