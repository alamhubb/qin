package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrJsImport;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.List;
import java.util.Map;

/**
 * Proves generated __qin_java_functional arrow callbacks become real
 * java.util.Comparator proxies before invoking ArrayList.sort on JVM.
 */
public final class QinJvmArrayListSortComparatorRuntimeSmokeTestMain {
    private QinJvmArrayListSortComparatorRuntimeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class ArrayListSortComparatorRuntimeProbe {
                      first(): string {
                        const items = new __QinJavaUtilArrayList()
                        const closureSentinel = "static-capture"
                        items.add("b")
                        items.add("a")
                        items.sort(__qin_java_functional((left, right) => {
                          return left.compareTo(right)
                        }))
                        return items.get(0)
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
                    List.of(
                            new QinIrJsImport(
                                    "@qin/java-sdk-js",
                                    "__QinJavaUtilArrayList",
                                    "__QinJavaUtilArrayList"),
                            new QinIrJsImport(
                                    "@qin/java-sdk-js",
                                    "__qin_java_functional",
                                    "__qin_java_functional"))));

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
                loader.define(entry.getKey(), entry.getValue());
            }
            Class<?> defined = loader.loadClass("ArrayListSortComparatorRuntimeProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("first").invoke(instance);
            if (!"a".equals(result)) {
                throw new IllegalStateException("Unexpected sorted first item: " + result);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
        System.out.println("QinJvmArrayListSortComparatorRuntimeSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
