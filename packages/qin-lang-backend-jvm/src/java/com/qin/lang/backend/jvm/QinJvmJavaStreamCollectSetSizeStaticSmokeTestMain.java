package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Proves Stream.collect(Collectors.toUnmodifiableSet()).size() stays static.
 */
public final class QinJvmJavaStreamCollectSetSizeStaticSmokeTestMain {
    private QinJvmJavaStreamCollectSetSizeStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrTypeRef elementType = QinIrTypeRef.classType("java.lang.Object");
            QinIrTypeRef listType = QinIrTypeRef.classType("java.util.List", List.of(elementType));
            QinIrInstanceMethodCallExpression streamCall = new QinIrInstanceMethodCallExpression(
                    new QinIrIdentifierReference("calls"),
                    "stream",
                    List.of());
            QinIrStaticMethodCallExpression collectorCall = new QinIrStaticMethodCallExpression(
                    "__QinJavaUtilStreamCollectors",
                    "java.util.stream.Collectors",
                    "toUnmodifiableSet",
                    List.of());
            QinIrInstanceMethodCallExpression collectCall = new QinIrInstanceMethodCallExpression(
                    streamCall,
                    "collect",
                    List.of(collectorCall));
            QinIrInstanceMethodCallExpression sizeCall = new QinIrInstanceMethodCallExpression(
                    collectCall,
                    "size",
                    List.of());
            QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                    "",
                    "JavaStreamCollectSetSizeProbe",
                    null,
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(new QinIrMethodDeclaration(
                            "call",
                            QinIrTypeRef.doubleType(),
                            List.of(new QinIrParameter("calls", listType, List.of())),
                            List.of(),
                            sizeCall)),
                    List.of(),
                    false,
                    false);
            QinIrProgram program = new QinIrProgram(
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(declaration));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("call", java.util.List.class)
                    .invoke(instance, new ArrayList<>(List.of(1, 1)));
            if (!(result instanceof Number number) || number.intValue() != 1) {
                throw new IllegalStateException("Unexpected collect set size result: " + result);
            }
            System.out.println("QinJvmJavaStreamCollectSetSizeStaticSmokeTestMain OK");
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
