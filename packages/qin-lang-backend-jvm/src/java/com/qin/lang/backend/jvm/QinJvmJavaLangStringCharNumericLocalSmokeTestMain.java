package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Java char locals lowered through __QinJavaLangString.charAt keep a numeric JVM target.
 */
public final class QinJvmJavaLangStringCharNumericLocalSmokeTestMain {
    private QinJvmJavaLangStringCharNumericLocalSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrInstanceMethodCallExpression charAt = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("__QinJavaLangString"),
                "charAt",
                List.of(new QinIrIdentifierReference("text"), new QinIrNumberLiteral(1)));
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "CharNumericLocalService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "matches",
                        QinIrTypeRef.booleanType(),
                        List.of(new QinIrParameter("text", QinIrTypeRef.stringType(), List.of())),
                        List.of(),
                        null,
                        List.of(new QinIrLocalDeclarationStatement(
                                "ch",
                                charAt,
                                QinIrTypeRef.doubleType()),
                                new QinIrReturnStatement(new QinIrBuiltinCallExpression(
                                        "Global",
                                        "__qin_binary__",
                                        List.of(
                                                new QinIrStringLiteral("=="),
                                                new QinIrIdentifierReference("ch"),
                                                new QinIrNumberLiteral('b'))))),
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
                List.of(service));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> serviceClass = loader.define("CharNumericLocalService", compiled.get("CharNumericLocalService"));
        Object instance = serviceClass.getDeclaredConstructor().newInstance();

        Object match = serviceClass.getDeclaredMethod("matches", String.class).invoke(instance, "abc");
        Object miss = serviceClass.getDeclaredMethod("matches", String.class).invoke(instance, "axc");
        if (!Boolean.TRUE.equals(match) || !Boolean.FALSE.equals(miss)) {
            throw new IllegalStateException("Unexpected char numeric local results: " + match + ", " + miss);
        }

        System.out.println("QinJvmJavaLangStringCharNumericLocalSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
