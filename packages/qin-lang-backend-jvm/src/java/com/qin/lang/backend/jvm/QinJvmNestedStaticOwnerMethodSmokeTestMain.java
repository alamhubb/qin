package com.qin.lang.backend.jvm;

import com.qin.lang.runtime.JavaEsmGlobal;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrSequenceExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated nested-class calls such as this.requireName(...) can bind to
 * an enclosing static owner method when the TS class name is flattened with '$'.
 */
public final class QinJvmNestedStaticOwnerMethodSmokeTestMain {
    private QinJvmNestedStaticOwnerMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration outer = new QinIrClassDeclaration(
                null,
                "com.subhuti.parser.OuterStaticOwner",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "requireName",
                        QinIrTypeRef.stringType(),
                        List.of(
                                new QinIrParameter("value", QinIrTypeRef.stringType(), List.of()),
                                new QinIrParameter("fieldName", QinIrTypeRef.stringType(), List.of())),
                        List.of(),
                        new QinIrStringLiteral("checked"),
                        null,
                        true)));
        QinIrClassDeclaration builder = new QinIrClassDeclaration(
                null,
                "com_subhuti_parser_OuterStaticOwner$Builder",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "validate",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrSequenceExpression(
                                List.of(new QinIrInstanceMethodCallExpression(
                                        new QinIrThisExpression(),
                                        "requireName",
                                        List.of(
                                                new QinIrStringLiteral("ok"),
                                                new QinIrStringLiteral("field")))),
                                new QinIrStringLiteral("done")))));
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
                List.of(outer, builder));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("com.subhuti.parser.OuterStaticOwner", compiled.get("com.subhuti.parser.OuterStaticOwner"));
        Class<?> builderClass = loader.define(
                "com_subhuti_parser_OuterStaticOwner$Builder",
                compiled.get("com_subhuti_parser_OuterStaticOwner$Builder"));
        Object instance = builderClass.getDeclaredConstructor().newInstance();
        Object result = builderClass.getDeclaredMethod("validate").invoke(instance);
        if (!"done".equals(result)) {
            throw new IllegalStateException("Unexpected nested static owner result: " + result);
        }

        JavaEsmGlobal.__qin_bind_global__("com_subhuti_parser_OuterDynamic", OuterDynamic.class);
        QinIrClassDeclaration dynamicBuilder = new QinIrClassDeclaration(
                null,
                "com_subhuti_parser_OuterDynamic$Builder",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "validate",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrSequenceExpression(
                                List.of(new QinIrInstanceMethodCallExpression(
                                        new QinIrThisExpression(),
                                        "requireName",
                                        List.of(
                                                new QinIrStringLiteral("ok"),
                                                new QinIrStringLiteral("field")))),
                                new QinIrStringLiteral("done")))));
        QinIrProgram dynamicProgram = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(dynamicBuilder));
        byte[] dynamicBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(dynamicProgram, dynamicBuilder.binaryName());
        Class<?> dynamicBuilderClass = new ByteArrayClassLoader()
                .define("com_subhuti_parser_OuterDynamic$Builder", dynamicBytes);
        Object dynamicInstance = dynamicBuilderClass.getDeclaredConstructor().newInstance();
        Object dynamicResult = dynamicBuilderClass.getDeclaredMethod("validate").invoke(dynamicInstance);
        if (!"done".equals(dynamicResult)) {
            throw new IllegalStateException("Unexpected dynamic nested static owner result: " + dynamicResult);
        }

        System.out.println("QinJvmNestedStaticOwnerMethodSmokeTestMain passed.");
    }

    public static final class OuterDynamic {
        private OuterDynamic() {
        }

        public static String requireName(String value, String fieldName) {
            return value + ":" + fieldName;
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
