package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves an unannotated override parameter inherits the statically known
 * superclass method type before JVM strict dynamic checks reach the body.
 */
public final class QinJvmInheritedOverrideParameterStaticSmokeTestMain {
    private QinJvmInheritedOverrideParameterStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        runSameModuleSourceSmoke();
        runSameModuleReturnSlotSmoke();
        runExternalIndexSmoke();
        System.out.println("QinJvmInheritedOverrideParameterStaticSmokeTestMain OK");
    }

    private static void runSameModuleSourceSmoke() throws Exception {
        String source = """
                class StaticCst {
                  getName(): string {
                    return "ok"
                  }
                }

                class BaseCstToAst {
                  createPrimaryExpressionAst(cst: StaticCst): string {
                    return cst.getName()
                  }
                }

                class CustomCstToAst extends BaseCstToAst {
                  createPrimaryExpressionAst(cst) {
                    return cst.getName()
                  }
                }
                """;

        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> cstClass = loader.loadClass("StaticCst");
            Class<?> customClass = loader.loadClass("CustomCstToAst");
            Object cst = cstClass.getConstructor().newInstance();
            Object custom = customClass.getConstructor().newInstance();
            Object result = customClass.getMethod("createPrimaryExpressionAst", cstClass).invoke(custom, cst);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected inherited override result: " + result);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static void runSameModuleReturnSlotSmoke() throws Exception {
        String source = """
                class StaticCst {
                  getName(): string {
                    return "ok"
                  }
                }

                class BaseBridge {
                  createPrimaryExpressionAst(cst: StaticCst): any {
                    return { name: "base" }
                  }

                  dispatch(cst: StaticCst): any {
                    return this.createPrimaryExpressionAst(cst)
                  }
                }

                class CustomBridge extends BaseBridge {
                  createPrimaryExpressionAst(cst) {
                    return { name: cst.getName() }
                  }
                }
                """;

        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> cstClass = loader.loadClass("StaticCst");
            Class<?> customClass = loader.loadClass("CustomBridge");
            Object cst = cstClass.getConstructor().newInstance();
            Object custom = customClass.getConstructor().newInstance();
            Object result = customClass.getMethod("dispatch", cstClass).invoke(custom, cst);
            if (!(result instanceof Map<?, ?> map) || !"ok".equals(map.get("name"))) {
                throw new IllegalStateException("Unexpected inherited override return-slot result: " + result);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static void runExternalIndexSmoke() {
        QinIrClassDeclaration staticCst = new QinIrClassDeclaration(
                null,
                "StaticCst",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "getName",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrStringLiteral("ok"))));
        QinIrClassDeclaration baseCstToAst = new QinIrClassDeclaration(
                null,
                "BaseCstToAst",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "createPrimaryExpressionAst",
                        QinIrTypeRef.stringType(),
                        List.of(new QinIrParameter("cst", QinIrTypeRef.classType("StaticCst"), List.of())),
                        List.of(),
                        null,
                        List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("cst"),
                                "getName",
                                List.of()))),
                        List.of(),
                        null,
                        false)));
        QinIrClassDeclaration customCstToAst = new QinIrClassDeclaration(
                null,
                "CustomCstToAst",
                QinIrTypeRef.classType("BaseCstToAst"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "createPrimaryExpressionAst",
                        QinIrTypeRef.stringType(),
                        List.of(new QinIrParameter("cst", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                        List.of(),
                        null,
                        List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("cst"),
                                "getName",
                                List.of()))),
                        List.of(),
                        null,
                        false)));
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
                List.of(customCstToAst));
        new QinJvmDeclarationClassEmitter().compileAllClasses(
                program,
                Map.of(
                        "StaticCst", staticCst,
                        "BaseCstToAst", baseCstToAst));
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
