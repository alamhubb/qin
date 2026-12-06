package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Java Object.getClass() lowers as a fixed JVM intrinsic on generated
 * declaration classes instead of a dynamic JavaEsmGlobal method call.
 */
public final class QinJvmJavaObjectGetClassIntrinsicSmokeTestMain {
    private QinJvmJavaObjectGetClassIntrinsicSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("qin.dynamicSemanticMode", "error");

        QinIrTypeRef nodeType = QinIrTypeRef.classType("demo.GetClassNode");
        QinIrTypeRef classType = QinIrTypeRef.classType("java.lang.Class");

        QinIrClassDeclaration node = new QinIrClassDeclaration(
                "demo",
                "GetClassNode",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration probe = new QinIrClassDeclaration(
                "demo",
                "GetClassProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "node",
                        nodeType,
                        List.of(),
                        null)),
                List.of(
                        new QinIrMethodDeclaration(
                                "classFromParameter",
                                classType,
                                List.of(new QinIrParameter("node", nodeType, List.of())),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("node"),
                                        "getClass",
                                        List.of())),
                        new QinIrMethodDeclaration(
                                "classFromField",
                                classType,
                                List.of(),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrPropertyAccessExpression(
                                                new QinIrThisExpression(),
                                                "node"),
                                        "getClass",
                                        List.of()))));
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
                List.of(node, probe));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> nodeClass = loader.define("demo.GetClassNode", compiled.get("demo.GetClassNode"));
        Class<?> probeClass = loader.define("demo.GetClassProbe", compiled.get("demo.GetClassProbe"));

        Object nodeInstance = nodeClass.getDeclaredConstructor().newInstance();
        Object probeInstance = probeClass.getDeclaredConstructor().newInstance();
        Object parameterClass = probeClass
                .getDeclaredMethod("classFromParameter", nodeClass)
                .invoke(probeInstance, nodeInstance);
        if (parameterClass != nodeClass) {
            throw new IllegalStateException("Expected parameter getClass() to return GetClassNode.class: "
                    + parameterClass);
        }
        probeClass.getDeclaredMethod("setNode", nodeClass).invoke(probeInstance, nodeInstance);
        Object fieldClass = probeClass.getDeclaredMethod("classFromField").invoke(probeInstance);
        if (fieldClass != nodeClass) {
            throw new IllegalStateException("Expected field getClass() to return GetClassNode.class: "
                    + fieldClass);
        }

        System.out.println("QinJvmJavaObjectGetClassIntrinsicSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
