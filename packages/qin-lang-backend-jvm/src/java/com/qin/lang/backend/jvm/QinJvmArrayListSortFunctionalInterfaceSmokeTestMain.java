package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a dynamically represented Qin function can select a Java functional
 * interface overload such as ArrayList.sort(Comparator) during reflected
 * instance-method resolution.
 */
public final class QinJvmArrayListSortFunctionalInterfaceSmokeTestMain {
    private QinJvmArrayListSortFunctionalInterfaceSmokeTestMain() {
    }

    public static void main(String[] args) {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "items",
                        new QinIrJavaNewExpression(
                                "ArrayList",
                                "java.util.ArrayList",
                                List.of())),
                new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("items"),
                        "sort",
                        List.of(new QinIrBuiltinCallExpression(
                                "Global",
                                "__qin_java_functional",
                                List.of(new QinIrNullLiteral()))))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ArrayListSortFunctionalInterfaceService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "run",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(),
                        null,
                        body,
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
                List.of(declaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (!compiled.containsKey(declaration.binaryName())) {
            throw new IllegalStateException("Missing compiled service class");
        }
        System.out.println("QinJvmArrayListSortFunctionalInterfaceSmokeTestMain OK");
    }
}
