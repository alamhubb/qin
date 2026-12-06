package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeKind;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.Map;

/**
 * Proves generated Java overload dispatch does not confuse a typed string
 * varargs overload with the fixed List overload it delegates to.
 */
public final class QinJvmGeneratedOverloadVarargsListStrictSmokeTestMain {
    private QinJvmGeneratedOverloadVarargsListStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class GeneratedOverloadVarargsListProbe {
                      __qin_field_count: number = 0

                      putAlternation(...__qin_args: any[]): void {
                        return null
                      }

                      __qin_overload_putAlternation_2_0(ruleScope: string, ...ruleNames: string[]): void {
                        this.putAlternation(ruleScope, __QinJavaUtilList.of(...ruleNames))
                        return null
                      }

                      __qin_overload_putAlternation_2_1(ruleScope: string, ruleNames: __QinJavaUtilList<string>): void {
                        this.__qin_field_count = ruleNames.size()
                        return null
                      }

                      run(): number {
                        this.__qin_overload_putAlternation_2_0("scope", "IdentifierName", "StringLiteral")
                        return this.__qin_field_count
                      }
                    }
                    """;

            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            assertTypedRestParameter(program);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("GeneratedOverloadVarargsListProbe");
            Object instance = defined.getConstructor().newInstance();
            Object result = defined.getMethod("run").invoke(instance);
            if (!(result instanceof Number number) || number.intValue() != 2) {
                throw new IllegalStateException("Unexpected overload varargs/list result: " + result);
            }
            System.out.println("QinJvmGeneratedOverloadVarargsListStrictSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static void assertTypedRestParameter(QinIrProgram program) {
        QinIrClassDeclaration declaration = program.classDeclarations().get(0);
        QinIrMethodDeclaration overload = declaration.methods().stream()
                .filter(method -> "__qin_overload_putAlternation_2_0".equals(method.name()))
                .findFirst()
                .orElseThrow();
        QinIrParameter restParameter = overload.parameters().get(1);
        QinIrTypeRef restType = restParameter.type();
        if (!restParameter.varargs()
                || restType.kind() != QinIrTypeKind.CLASS
                || !"java.lang.Object[]".equals(restType.binaryName())
                || restType.typeArguments().size() != 1
                || !QinIrTypeRef.stringType().equals(restType.typeArguments().get(0))) {
            throw new IllegalStateException("Expected typed string rest parameter, got " + restParameter);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
