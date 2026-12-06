package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;
import java.util.List;

/**
 * Proves generated TS class-info metadata such as "com.slime.ast.AstNode"
 * resolves to the generated local JVM interface when that interface is present.
 */
public final class QinJvmJavaClassInfoGeneratedLocalInterfaceSmokeTestMain {
    private QinJvmJavaClassInfoGeneratedLocalInterfaceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrClassDeclaration astNode = new QinIrClassDeclaration(
                    null,
                    "com_slime_ast_AstNode",
                    QinIrTypeRef.classType("java.lang.Object"),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    false,
                    true);
            QinIrClassDeclaration probeDeclaration = new QinIrClassDeclaration(
                    null,
                    "GeneratedClassInfoLocalInterfaceProbe",
                    QinIrTypeRef.classType("java.lang.Object"),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(new QinIrMethodDeclaration(
                            "astNodeClass",
                            QinIrTypeRef.classType("java.lang.Object"),
                            List.of(),
                            List.of(),
                            null,
                            List.of(new QinIrReturnStatement(classInfo())),
                            List.of(),
                            null,
                            true)),
                    List.of(),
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
                    List.of(astNode, probeDeclaration));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            Class<?> astNodeInterface = loader.define("com_slime_ast_AstNode", compiled.get("com_slime_ast_AstNode"));
            Class<?> probeClass = loader.define(
                    "GeneratedClassInfoLocalInterfaceProbe",
                    compiled.get("GeneratedClassInfoLocalInterfaceProbe"));
            Object result = probeClass.getDeclaredMethod("astNodeClass").invoke(null);
            if (result != astNodeInterface) {
                throw new IllegalStateException(
                        "Expected generated local AstNode class-info target, got: " + result);
            }
            System.out.println("QinJvmJavaClassInfoGeneratedLocalInterfaceSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static QinIrBuiltinCallExpression classInfo() {
        return new QinIrBuiltinCallExpression(
                "Global",
                "__qin_java_class_info__",
                List.of(
                        new QinIrNullLiteral(),
                        new QinIrObjectLiteral(List.of(
                                new QinIrObjectProperty(
                                        "name",
                                        new QinIrStringLiteral("com.slime.ast.AstNode")),
                                new QinIrObjectProperty(
                                        "interfaceName",
                                        new QinIrStringLiteral("com.slime.ast.AstNode"))))));
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
