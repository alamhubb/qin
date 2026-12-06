package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves local declaration method resolution accepts a primitive boolean Qin
 * argument for a boxed Java Boolean target.
 */
public final class QinJvmLocalBoxedBooleanArgumentSmokeTestMain {
    private QinJvmLocalBoxedBooleanArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration builder = new QinIrClassDeclaration(
                "probe",
                "Token$Builder",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "hasLineBreakBefore",
                        QinIrTypeRef.stringType(),
                        List.of(new QinIrParameter(
                                "hasLineBreakBefore",
                                QinIrTypeRef.classType("java.lang.Boolean"),
                                List.of())),
                        List.of(),
                        new QinIrStringLiteral("ok"))));
        QinIrClassDeclaration lexer = new QinIrClassDeclaration(
                "probe",
                "Lexer",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "create",
                        QinIrTypeRef.stringType(),
                        List.of(new QinIrParameter("hasLineBreakBefore", QinIrTypeRef.booleanType(), List.of())),
                        List.of(),
                        new QinIrInstanceMethodCallExpression(
                                new QinIrJavaNewExpression(
                                        "Token$Builder",
                                        "probe.Token$Builder",
                                        List.of()),
                                "hasLineBreakBefore",
                                List.of(new QinIrIdentifierReference("hasLineBreakBefore"))))));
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
                List.of(builder, lexer));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmLocalBoxedBooleanArgumentSmokeTestMain.class.getClassLoader());
        loader.define("probe.Token$Builder", bytes.get("probe.Token$Builder"));
        Class<?> lexerClass = loader.define("probe.Lexer", bytes.get("probe.Lexer"));
        Object lexerInstance = lexerClass.getConstructor().newInstance();
        Object result = lexerClass.getMethod("create", boolean.class).invoke(lexerInstance, true);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected boxed boolean local argument call to return ok, got " + result);
        }

        System.out.println("QinJvmLocalBoxedBooleanArgumentSmokeTestMain OK");
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
