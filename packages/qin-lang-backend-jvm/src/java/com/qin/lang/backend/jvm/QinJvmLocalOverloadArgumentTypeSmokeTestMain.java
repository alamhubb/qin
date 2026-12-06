package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Proves local declaration overload resolution uses argument types before
 * choosing a same-arity method from a nearer owner.
 */
public final class QinJvmLocalOverloadArgumentTypeSmokeTestMain {
    private QinJvmLocalOverloadArgumentTypeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration base = new QinIrClassDeclaration(
                "probe",
                "TokenLookahead",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "lookahead",
                        QinIrTypeRef.booleanType(),
                        List.of(
                                new QinIrParameter("tokenName", QinIrTypeRef.stringType(), List.of()),
                                new QinIrParameter("offset", QinIrTypeRef.doubleType(), List.of())),
                        List.of(),
                        new com.qin.lang.ir.QinIrBooleanLiteral(true))));
        QinIrClassDeclaration middle = new QinIrClassDeclaration(
                "probe",
                "JavaParserBase",
                QinIrTypeRef.classType("probe.TokenLookahead"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "lookahead",
                        QinIrTypeRef.booleanType(),
                        List.of(
                                new QinIrParameter("offset", QinIrTypeRef.doubleType(), List.of()),
                                new QinIrParameter("tokenName", QinIrTypeRef.stringType(), List.of())),
                        List.of(),
                        new com.qin.lang.ir.QinIrBooleanLiteral(false))));
        QinIrClassDeclaration leaf = new QinIrClassDeclaration(
                "probe",
                "JavaParser",
                QinIrTypeRef.classType("probe.JavaParserBase"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "usesStringFirstLookahead",
                        QinIrTypeRef.booleanType(),
                        List.of(),
                        List.of(),
                        new QinIrInstanceMethodCallExpression(
                                new QinIrThisExpression(),
                                "lookahead",
                                List.of(new QinIrStringLiteral("MUL"), new QinIrNumberLiteral(2))))));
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
                List.of(base, middle, leaf));
        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        Loader loader = new Loader(QinJvmLocalOverloadArgumentTypeSmokeTestMain.class.getClassLoader());
        loader.define("probe.TokenLookahead", bytes.get("probe.TokenLookahead"));
        loader.define("probe.JavaParserBase", bytes.get("probe.JavaParserBase"));
        Class<?> parserClass = loader.define("probe.JavaParser", bytes.get("probe.JavaParser"));
        Object parser = parserClass.getConstructor().newInstance();
        Object result = parserClass.getMethod("usesStringFirstLookahead").invoke(parser);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected inherited string-first overload to be selected, got " + result);
        }

        System.out.println("QinJvmLocalOverloadArgumentTypeSmokeTestMain OK");
    }

    private static final class Loader extends ClassLoader {
        private final Map<String, Class<?>> defined = new LinkedHashMap<>();

        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            Class<?> existing = defined.get(binaryName);
            if (existing != null) {
                return existing;
            }
            Class<?> type = defineClass(binaryName, bytes, 0, bytes.length);
            defined.put(binaryName, type);
            return type;
        }
    }
}
