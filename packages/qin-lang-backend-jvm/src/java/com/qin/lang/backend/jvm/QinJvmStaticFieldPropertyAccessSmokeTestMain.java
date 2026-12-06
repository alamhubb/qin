package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves ClassName.field property access can infer and emit local static
 * fields, matching the existing member-access static-field path.
 */
public final class QinJvmStaticFieldPropertyAccessSmokeTestMain {
    private QinJvmStaticFieldPropertyAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration holder = new QinIrClassDeclaration(
                null,
                "StaticFieldPropertyAccessHolder",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "separator",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        new QinIrStringLiteral("/"),
                        true)),
                List.of());
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrPropertyAccessExpression(
                new QinIrIdentifierReference(holder.simpleName()),
                "separator")));
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "StaticFieldPropertyAccessService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "separator",
                        QinIrTypeRef.stringType(),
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
                List.of(holder, service));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass(service.binaryName()).getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getDeclaredMethod("separator").invoke(instance);
        if (!"/".equals(result)) {
            throw new IllegalStateException("Unexpected static field property result: " + result);
        }
        System.out.println("QinJvmStaticFieldPropertyAccessSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
