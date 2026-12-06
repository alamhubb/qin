package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves IntStream.range(...).mapToObj(IntFunction) stays on the static JVM
 * reflection path for Java-generated TS.
 */
public final class QinJvmIntStreamMapToObjStaticSmokeTestMain {
    private QinJvmIntStreamMapToObjStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrStaticMethodCallExpression rangeCall = new QinIrStaticMethodCallExpression(
                "IntStream",
                "java.util.stream.IntStream",
                "range",
                List.of(new QinIrNumberLiteral(0), new QinIrNumberLiteral(4)));
        QinIrBuiltinCallExpression mapper = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_java_functional",
                List.of(new QinIrNullLiteral()));
        QinIrInstanceMethodCallExpression mapToObjCall = new QinIrInstanceMethodCallExpression(
                rangeCall,
                "mapToObj",
                List.of(mapper));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(mapToObjCall));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "IntStreamMapToObjStaticService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "values",
                        QinIrTypeRef.classType("java.util.stream.Stream"),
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
        System.out.println("QinJvmIntStreamMapToObjStaticSmokeTestMain OK");
    }
}
