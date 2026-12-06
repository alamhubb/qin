package com.qin.lang.backend.js;

import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrJavaMethodReferenceExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrSpreadArgumentExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;

import java.util.Set;

/**
 * Proves Java array constructor method references preserve their static array owner
 * through the Java source -> IR -> generated TypeScript path.
 */
public final class QinJsBackendJavaArrayConstructorMethodReferenceSourceSmokeTestMain {
    private QinJsBackendJavaArrayConstructorMethodReferenceSourceSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource("""
                import java.util.function.IntFunction;

                class ArrayConstructorMethodReferenceSourceProbe {
                    IntFunction<int[][]> factory() {
                        return int[][]::new;
                    }
                }
                """);
        QinIrMethodDeclaration factory = program.classDeclarations().get(0).methods().get(0);
        require(factory.returnExpression() instanceof QinIrJavaMethodReferenceExpression,
                "factory return expression is a Java method reference: " + factory.returnExpression());
        QinIrJavaMethodReferenceExpression methodReference =
                (QinIrJavaMethodReferenceExpression) factory.returnExpression();
        require(methodReference.ownerBinaryName().startsWith("[") || methodReference.ownerBinaryName().endsWith("[]"),
                "method reference owner is a static array type: classLocalName="
                        + methodReference.classLocalName()
                        + ", ownerBinaryName="
                        + methodReference.ownerBinaryName());

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(ts.contains("__qin_java_new_array__(\"[[I\"")
                        || ts.contains("__qin_java_new_array__(\"int[][]\""),
                "int[][]::new lowers to the static Java array factory:\n" + ts);
        require(!ts.contains("new null"),
                "array constructor method reference must not lose owner and emit new null");

        QinIrProgram calls = new QinJavaAstIrLowerer().lowerSource("""
                package probe;
                import java.util.ArrayList;
                import java.util.List;
                import java.util.function.IntFunction;
                import static probe.Sequence.sequence;
                class Sequence {
                    static int sequence(String... values) { return values.length; }
                    static int ordinary(String[] values) { return values.length; }
                }
                class ArrayCalls {
                    int spread(List<String> values) {
                        var copy = new ArrayList<String>(values);
                        return sequence(copy.toArray(String[]::new));
                    }
                    int array(List<String> values) { return Sequence.ordinary(values.toArray(String[]::new)); }
                    int single(Custom values) { return sequence(values.toArray(String[]::new)); }
                    List<String> list(String[] values) { return List.of(values); }
                    List<int[]> primitiveArray(int[] values) { return List.of(values); }
                    List<String[]> nested(String[] values) { return List.<String[]>of(values); }
                    List<CharSequence> covariant(String[] values) { return List.<CharSequence>of(values); }
                }
                class Custom {
                    String toArray(IntFunction<String[]> factory) { return "single"; }
                }
                """);
        var arrayCalls = calls.classDeclarations().stream().filter(c -> c.simpleName().equals("ArrayCalls"))
                .findFirst().orElseThrow();
        var spread = (QinIrStaticMethodCallExpression) arrayCalls.methods().get(0).returnExpression();
        var array = (QinIrStaticMethodCallExpression) arrayCalls.methods().get(1).returnExpression();
        var single = (QinIrStaticMethodCallExpression) arrayCalls.methods().get(2).returnExpression();
        require(spread.arguments().getFirst() instanceof QinIrSpreadArgumentExpression,
                "the array produced by the constructor reference supplies all varargs elements");
        require(!(array.arguments().getFirst() instanceof QinIrSpreadArgumentExpression),
                "an ordinary array parameter receives the array as one argument");
        require(!(single.arguments().getFirst() instanceof QinIrSpreadArgumentExpression),
                "a custom toArray method can return a single varargs element");
        for (var method : arrayCalls.methods().subList(3, 7)) {
            var factoryCall = (QinIrStaticMethodCallExpression) method.returnExpression();
            boolean spreads = factoryCall.arguments().getFirst() instanceof QinIrSpreadArgumentExpression;
            require(spreads == Set.of("list", "covariant").contains(method.name()),
                    "List.of array overload is selected from the Java argument and type argument: " + method.name());
        }

        System.out.println("QinJsBackendJavaArrayConstructorMethodReferenceSourceSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
