package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.ir.QinIrUpdateExpression;

import java.util.List;
import java.util.Map;

/**
 * Proves Java-style primitive array element postfix update compiles without
 * dynamic JS binary/member helpers.
 */
public final class QinJvmPrimitiveArrayElementUpdateSmokeTestMain {
    private QinJvmPrimitiveArrayElementUpdateSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrElementAccessExpression target = new QinIrElementAccessExpression(
                new QinIrIdentifierReference("nextIndex"),
                new QinIrNumberLiteral(0));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(
                new QinIrUpdateExpression(target, "++", false)));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "PrimitiveArrayElementUpdateService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "bump",
                        QinIrTypeRef.intType(),
                        List.of(new QinIrParameter(
                                "nextIndex",
                                QinIrTypeRef.classType("int[]"),
                                List.of())),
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
        Class<?> defined = new ByteArrayClassLoader().define(
                declaration.binaryName(),
                compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        int[] nextIndex = {3};
        Object result = defined.getDeclaredMethod("bump", int[].class).invoke(instance, (Object) nextIndex);
        if (!Integer.valueOf(3).equals(result) || nextIndex[0] != 4) {
            throw new IllegalStateException(
                    "Unexpected primitive array postfix update result=" + result + " next=" + nextIndex[0]);
        }

        QinIrClassDeclaration boxedDeclaration = boxedNumberArrayDeclaration();
        Map<String, byte[]> boxedCompiled = new QinJvmDeclarationClassEmitter().compileAllClasses(new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(boxedDeclaration)));
        Class<?> boxedDefined = new ByteArrayClassLoader().define(
                boxedDeclaration.binaryName(),
                boxedCompiled.get(boxedDeclaration.binaryName()));
        Object boxedInstance = boxedDefined.getDeclaredConstructor().newInstance();
        Object[] numbers = {3};
        Object boxedResult = boxedDefined.getDeclaredMethod("bump", Object[].class)
                .invoke(boxedInstance, (Object) numbers);
        if (!Integer.valueOf(3).equals(boxedResult) || !Integer.valueOf(4).equals(numbers[0])) {
            throw new IllegalStateException(
                    "Unexpected boxed array postfix update result=" + boxedResult + " next=" + numbers[0]);
        }
        QinIrClassDeclaration comparisonDeclaration = primitiveArrayPredecrementComparisonDeclaration();
        Map<String, byte[]> comparisonCompiled = new QinJvmDeclarationClassEmitter().compileAllClasses(new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(comparisonDeclaration)));
        Class<?> comparisonDefined = new ByteArrayClassLoader().define(
                comparisonDeclaration.binaryName(),
                comparisonCompiled.get(comparisonDeclaration.binaryName()));
        Object comparisonInstance = comparisonDefined.getDeclaredConstructor().newInstance();
        int[] indegrees = {1};
        Object comparisonResult = comparisonDefined.getDeclaredMethod("dropsToZero", int[].class)
                .invoke(comparisonInstance, (Object) indegrees);
        if (!Boolean.TRUE.equals(comparisonResult) || indegrees[0] != 0) {
            throw new IllegalStateException(
                    "Unexpected primitive array predecrement comparison result="
                            + comparisonResult
                            + " next="
                            + indegrees[0]);
        }
        System.out.println("QinJvmPrimitiveArrayElementUpdateSmokeTestMain OK");
    }

    private static QinIrClassDeclaration boxedNumberArrayDeclaration() {
        QinIrElementAccessExpression target = new QinIrElementAccessExpression(
                new QinIrIdentifierReference("numbers"),
                new QinIrNumberLiteral(0));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(
                new QinIrUpdateExpression(target, "++", false)));
        return new QinIrClassDeclaration(
                null,
                "BoxedNumberArrayElementUpdateService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "bump",
                        QinIrTypeRef.intType(),
                        List.of(new QinIrParameter(
                                "numbers",
                                QinIrTypeRef.classType("java.lang.Object[]", List.of(QinIrTypeRef.intType())),
                                List.of())),
                        List.of(),
                        null,
                        body,
                        List.of(),
                        null,
                        false)));
    }

    private static QinIrClassDeclaration primitiveArrayPredecrementComparisonDeclaration() {
        QinIrElementAccessExpression target = new QinIrElementAccessExpression(
                new QinIrIdentifierReference("indegrees"),
                new QinIrNumberLiteral(0));
        QinIrBuiltinCallExpression comparison = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_binary__",
                List.of(
                        new QinIrStringLiteral("=="),
                        new QinIrUpdateExpression(target, "--", true),
                        new QinIrNumberLiteral(0)));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(comparison));
        return new QinIrClassDeclaration(
                null,
                "PrimitiveArrayPredecrementComparisonService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "dropsToZero",
                        QinIrTypeRef.booleanType(),
                        List.of(new QinIrParameter(
                                "indegrees",
                                QinIrTypeRef.classType("int[]"),
                                List.of())),
                        List.of(),
                        null,
                        body,
                        List.of(),
                        null,
                        false)));
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
