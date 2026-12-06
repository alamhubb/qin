package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrSequenceExpression;
import com.qin.lang.ir.QinIrTypeKind;

import java.lang.reflect.Array;
import java.util.Map;

/**
 * Proves declaration methods with only side-effect expression statements are not
 * lowered to an empty return body.
 */
public final class QinJvmDeclarationVoidSideEffectSequenceSmokeTestMain {
    private QinJvmDeclarationVoidSideEffectSequenceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrayList } from "@qin/java-sdk-js";

                class DeclarationVoidSideEffectSequenceProbe {
                  run() {
                    let body: __QinJavaUtilArrayList<string> = new __QinJavaUtilArrayList();
                    body.add("import");
                    this.collectOne("from", body);
                    return body.toArray([]);
                  }

                  collectOne(child: string, body: __QinJavaUtilArrayList<string>): void {
                    body.add(child);
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "DeclarationVoidSideEffectSequenceProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing declaration side-effect probe class"));
        QinIrMethodDeclaration collectOne = declaration.methods().stream()
                .filter(candidate -> "collectOne".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing collectOne method"));
        if (collectOne.returnType().kind() != QinIrTypeKind.VOID
                || !(collectOne.returnExpression() instanceof QinIrSequenceExpression)) {
            throw new IllegalStateException("Expected collectOne to lower as void side-effect sequence, got: "
                    + collectOne);
        }

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object service = loader.loadClass(declaration.binaryName()).getDeclaredConstructor().newInstance();
        Object result = service.getClass().getDeclaredMethod("run").invoke(service);
        if (result == null
                || !result.getClass().isArray()
                || Array.getLength(result) != 2
                || !"import".equals(Array.get(result, 0))
                || !"from".equals(Array.get(result, 1))) {
            throw new IllegalStateException("Unexpected side-effect sequence result: " + result);
        }

        System.out.println("QinJvmDeclarationVoidSideEffectSequenceSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
