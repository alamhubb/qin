package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated static overload wrappers can call their fixed implementation
 * through TS static-context {@code this.__qin_overload_...(...)} without
 * lowering to a dynamic JavaEsmGlobal method helper.
 */
public final class QinJvmStaticThisGeneratedOverloadBridgeSmokeTestMain {
    private QinJvmStaticThisGeneratedOverloadBridgeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrExpressionFactory expr = new QinIrExpressionFactory("__qin_args");
        QinIrClassDeclaration tokenFactory = new QinIrClassDeclaration(
                "probe",
                "TokenFactory",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                                "createRegToken",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter(
                                        "__qin_args",
                                        QinIrTypeRef.classType("java.lang.Object[]"),
                                        List.of(),
                                        true)),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrThisExpression(),
                                        "__qin_overload_createRegToken_2_0",
                                        List.of(expr.element(0), expr.element(1))),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "__qin_overload_createRegToken_2_0",
                                QinIrTypeRef.stringType(),
                                List.of(
                                        new QinIrParameter("name", QinIrTypeRef.stringType(), List.of()),
                                        new QinIrParameter("patternStr", QinIrTypeRef.stringType(), List.of())),
                                List.of(),
                                new QinIrIdentifierReference("name"),
                                null,
                                true)));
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
                List.of(tokenFactory));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmStaticThisGeneratedOverloadBridgeSmokeTestMain.class.getClassLoader());
        Class<?> factoryClass = loader.define("probe.TokenFactory", bytes.get("probe.TokenFactory"));
        Object result = factoryClass
                .getMethod("createRegToken", Object[].class)
                .invoke(null, (Object) new Object[] {"Name", "[a-z]+"});
        if (!"Name".equals(result)) {
            throw new IllegalStateException("Expected static generated overload bridge to return Name, got " + result);
        }

        System.out.println("QinJvmStaticThisGeneratedOverloadBridgeSmokeTestMain OK");
    }

    private record QinIrExpressionFactory(String arrayName) {
        private QinIrElementAccessExpression element(int index) {
            return new QinIrElementAccessExpression(
                    new QinIrIdentifierReference(arrayName),
                    new QinIrNumberLiteral(index));
        }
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
