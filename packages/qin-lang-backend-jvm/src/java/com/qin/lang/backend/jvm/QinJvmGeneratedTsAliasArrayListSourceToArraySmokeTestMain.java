package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;

import java.lang.reflect.Array;
import java.util.Map;

/**
 * Proves generated TS-style `any` locals keep Java SDK alias constructor facts
 * through source lowering and JVM declaration emission.
 */
public final class QinJvmGeneratedTsAliasArrayListSourceToArraySmokeTestMain {
    private QinJvmGeneratedTsAliasArrayListSourceToArraySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrayList } from "@qin/java-sdk-js";

                class GeneratedTsAliasArrayListProbe {
                  values() {
                    let params: any = new __QinJavaUtilArrayList();
                    params.add("a");
                    params.add("b");
                    return params.toArray([]);
                  }

                  valuesFromArrayFromNullFactory() {
                    let params: any = new __QinJavaUtilArrayList();
                    params.add("a");
                    params.add("b");
                    return params.toArray(Array.from({ length: 0 }, () => null));
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "GeneratedTsAliasArrayListProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing generated TS alias ArrayList probe class"));
        QinIrMethodDeclaration values = declaration.methods().stream()
                .filter(candidate -> "values".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing values method"));
        QinIrLocalDeclarationStatement params = values.bodyStatements().stream()
                .filter(QinIrLocalDeclarationStatement.class::isInstance)
                .map(QinIrLocalDeclarationStatement.class::cast)
                .filter(candidate -> "params".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing params local"));
        if (!(params.initializer() instanceof QinIrJavaNewExpression javaNewExpression)
                || !"java.util.ArrayList".equals(javaNewExpression.ownerBinaryName())) {
            throw new IllegalStateException("Expected params initializer to lower to java.util.ArrayList, got: "
                    + params.initializer());
        }
        if (!(values.bodyStatements().get(values.bodyStatements().size() - 1) instanceof QinIrReturnStatement returnStatement)
                || !(returnStatement.value() instanceof QinIrInstanceMethodCallExpression methodCall)
                || !"toArray".equals(methodCall.methodName())) {
            throw new IllegalStateException("Expected final return to be params.toArray([]), got: "
                    + values.bodyStatements());
        }

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object service = loader.loadClass(declaration.binaryName()).getDeclaredConstructor().newInstance();
        Object result = service.getClass().getDeclaredMethod("values").invoke(service);
        requireObjectArray(result, "generated TS alias toArray result");
        Object arrayFromResult = service.getClass()
                .getDeclaredMethod("valuesFromArrayFromNullFactory")
                .invoke(service);
        requireObjectArray(arrayFromResult, "generated TS alias Array.from null-factory toArray result");

        System.out.println("QinJvmGeneratedTsAliasArrayListSourceToArraySmokeTestMain passed.");
    }

    private static void requireObjectArray(Object result, String label) {
        if (result == null
                || !result.getClass().isArray()
                || result.getClass().getComponentType() != Object.class
                || Array.getLength(result) != 2
                || !"a".equals(Array.get(result, 0))
                || !"b".equals(Array.get(result, 1))) {
            throw new IllegalStateException("Unexpected " + label + ": "
                    + (result == null ? "null" : result.getClass().getName()));
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
