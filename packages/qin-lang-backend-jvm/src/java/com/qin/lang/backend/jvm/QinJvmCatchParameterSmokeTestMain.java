package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrCatchClause;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThrowStatement;
import com.qin.lang.ir.QinIrTryStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves declaration try/catch emits the catch parameter as a readable JVM
 * local instead of discarding the caught exception.
 */
public final class QinJvmCatchParameterSmokeTestMain {
    private QinJvmCatchParameterSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrMethodDeclaration catchIt = new QinIrMethodDeclaration(
                "catchIt",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                null,
                List.of(new QinIrTryStatement(
                        List.of(new QinIrThrowStatement(new QinIrStringLiteral("boom"))),
                        List.of(new QinIrCatchClause(
                                "e",
                                QinIrTypeRef.classType("java.lang.Throwable"),
                                List.of(new QinIrReturnStatement(new QinIrIdentifierReference("e"))))),
                        List.of())),
                List.of(),
                null,
                false);
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "CatchParameterService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(catchIt));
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

        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("catchIt").invoke(instance);
        if (!(result instanceof RuntimeException exception) || !"boom".equals(exception.getMessage())) {
            throw new IllegalStateException("Unexpected catch parameter result: " + result);
        }

        System.out.println("QinJvmCatchParameterSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
