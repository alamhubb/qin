package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a nested class reference can be used as a value receiver for a static
 * method call.
 */
public final class QinJvmNestedClassReferenceStaticMethodSmokeTestMain {
    private QinJvmNestedClassReferenceStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                null,
                "com_subhuti_parser_OuterStaticOwner",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "validate",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("com_subhuti_parser_OuterStaticOwner$Helper"),
                                "make",
                                List.of()))));
        QinIrClassDeclaration helper = new QinIrClassDeclaration(
                null,
                "com_subhuti_parser_OuterStaticOwner$Helper",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "make",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrStringLiteral("nested-ok"),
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
                List.of(owner, helper));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> ownerClass = loader.define("com_subhuti_parser_OuterStaticOwner", compiled.get("com_subhuti_parser_OuterStaticOwner"));
        loader.define("com_subhuti_parser_OuterStaticOwner$Helper", compiled.get("com_subhuti_parser_OuterStaticOwner$Helper"));
        Object instance = ownerClass.getDeclaredConstructor().newInstance();
        Object result = ownerClass.getDeclaredMethod("validate").invoke(instance);
        if (!"nested-ok".equals(result)) {
            throw new IllegalStateException("Unexpected nested class static method result: " + result);
        }

        System.out.println("QinJvmNestedClassReferenceStaticMethodSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
