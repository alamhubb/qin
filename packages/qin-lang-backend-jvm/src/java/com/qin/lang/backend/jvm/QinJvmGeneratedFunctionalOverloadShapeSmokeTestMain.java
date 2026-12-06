package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrFunctionLiteral;
import com.qin.lang.ir.QinIrFunctionModelArtifact;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.runtime.QinFunctionModelRegistry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Proves generated overload dispatch uses function body shape to distinguish
 * void and value functional-interface targets.
 */
public final class QinJvmGeneratedFunctionalOverloadShapeSmokeTestMain {
    private QinJvmGeneratedFunctionalOverloadShapeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedFunctionalOverloadShapeProbe {
                  picked: string = "none"

                  executeStaticSourceBody(...__qin_args: any[]): any {
                    throw new Error("dispatcher must be resolved statically")
                  }

                  __qin_overload_executeStaticSourceBody_3_0(ruleId: number, variantId: number, sourceBody: QinJavaRunnable): void {
                    sourceBody.run()
                    return null
                  }

                  __qin_overload_executeStaticSourceBody_3_1(ruleId: number, variantId: number, sourceBody: QinJavaSupplier): any {
                    return sourceBody.get()
                  }

                  runVoid(): string {
                    this.executeStaticSourceBody(1, 0, __qin_java_functional(() => {
                      this.picked = "runnable"
                    }))
                    return this.picked
                  }

                  runValue(): any {
                    return this.executeStaticSourceBody(1, 0, __qin_java_functional(() => {
                      return "supplier"
                    }))
                  }
                }
                """
                + "/*" + "x".repeat(60_000) + "*/";
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinFunctionModelRegistry.clear();
        registerFunctionModelArtifacts(program);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define(
                "GeneratedFunctionalOverloadShapeProbe",
                compiled.get("GeneratedFunctionalOverloadShapeProbe"));
        Object probe = probeClass.getDeclaredConstructor().newInstance();
        Object voidResult = probeClass.getMethod("runVoid").invoke(probe);
        Object valueResult = probeClass.getMethod("runValue").invoke(probe);
        if (!"runnable".equals(voidResult)) {
            throw new IllegalStateException("Expected Runnable overload, got " + voidResult);
        }
        if (!"supplier".equals(valueResult)) {
            throw new IllegalStateException("Expected Supplier overload, got " + valueResult);
        }

        System.out.println("QinJvmGeneratedFunctionalOverloadShapeSmokeTestMain OK");
        QinFunctionModelRegistry.clear();
    }

    private static void registerFunctionModelArtifacts(QinIrProgram program) {
        if (program == null || program.functionModelArtifacts().isEmpty()) {
            return;
        }
        for (QinIrFunctionModelArtifact artifact : program.functionModelArtifacts()) {
            QinFunctionModelRegistry.register(artifact.id(), () -> toRuntimeMap(artifact.ast()));
        }
    }

    private static Map<String, Object> toRuntimeMap(QinIrObjectLiteral objectLiteral) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (QinIrObjectProperty property : objectLiteral.properties()) {
            map.put(property.key(), toRuntimeValue(property.value()));
        }
        return map;
    }

    private static Object toRuntimeValue(QinIrExpression expression) {
        if (expression instanceof QinIrNullLiteral) {
            return null;
        }
        if (expression instanceof QinIrStringLiteral stringLiteral) {
            return stringLiteral.value();
        }
        if (expression instanceof QinIrNumberLiteral numberLiteral) {
            return numberLiteral.value();
        }
        if (expression instanceof QinIrBooleanLiteral booleanLiteral) {
            return booleanLiteral.value();
        }
        if (expression instanceof QinIrObjectLiteral objectLiteral) {
            return toRuntimeMap(objectLiteral);
        }
        if (expression instanceof QinIrArrayLiteral arrayLiteral) {
            List<Object> values = new ArrayList<>();
            for (QinIrExpression element : arrayLiteral.elements()) {
                values.add(toRuntimeValue(element));
            }
            return values;
        }
        if (expression instanceof QinIrFunctionLiteral) {
            throw new IllegalArgumentException("Function model artifact cannot contain nested QinIrFunctionLiteral");
        }
        throw new IllegalArgumentException(
                "Unsupported function model artifact expression: " + expression.getClass().getName());
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        Class<?> define(String name, byte[] bytecode) {
            return defineClass(name, bytecode, 0, bytecode.length);
        }
    }
}
