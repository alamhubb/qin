package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java generic collection types survive the IR -> generated TypeScript path.
 */
public final class QinJsBackendJavaGenericListTypeSmokeTestMain {
    private QinJsBackendJavaGenericListTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrTypeRef subhutiCstType = QinIrTypeRef.classType("com.subhuti.struct.SubhutiCst");
        QinIrTypeRef childrenListType = QinIrTypeRef.classType("java.util.List", List.of(subhutiCstType));
        QinIrClassDeclaration cst = new QinIrClassDeclaration(
                "com.subhuti.struct",
                "SubhutiCst",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "children",
                        childrenListType,
                        List.<QinIrAnnotation>of(),
                        null)),
                List.of(
                        new QinIrMethodDeclaration(
                                "getChildren",
                                childrenListType,
                                List.of(),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("children")),
                        new QinIrMethodDeclaration(
                                "getChildren",
                                childrenListType,
                                List.of(new QinIrParameter("name", QinIrTypeRef.stringType(), List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("children")),
                        new QinIrMethodDeclaration(
                                "setChildren",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter("children", childrenListType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("children"))),
                List.of(),
                false,
                false);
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
                List.of(cst));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        String listType = "__QinJavaUtilList<com_subhuti_struct_SubhutiCst>";
        require(ts.contains("__qin_field_children: " + listType + " | null = null as any;"),
                "children field TS type");
        require(ts.contains("__qin_overload_getChildren_0_0(): " + listType + " {"),
                "getChildren() overload TS return type");
        require(ts.contains("__qin_overload_getChildren_1_1(name: string): " + listType + " {"),
                "getChildren(String) overload TS return type");
        require(ts.contains("setChildren(children: " + listType + "): void {"),
                "setChildren TS parameter type");

        System.out.println("QinJsBackendJavaGenericListTypeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
