package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves external declaration indexes expose flattened Java-generated TS aliases
 * such as com_subhuti_struct_SubhutiCst for ordinary instance method calls.
 */
public final class QinJvmExternalDeclarationAliasSmokeTestMain {
    private QinJvmExternalDeclarationAliasSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration cstDeclaration = new QinIrClassDeclaration(
                "com.subhuti.struct",
                "SubhutiCst",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "getName",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrIdentifierReference("name"))));
        QinIrClassDeclaration userDeclaration = new QinIrClassDeclaration(
                null,
                "UsesFlattenedExternal",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "readName",
                        QinIrTypeRef.stringType(),
                        List.of(new QinIrParameter(
                                "node",
                                QinIrTypeRef.classType("com_subhuti_struct_SubhutiCst"),
                                List.of())),
                        List.of(),
                        new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("node"),
                                "com_subhuti_struct_SubhutiCst",
                                "getName",
                                List.of()))));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(
                new QinIrProgram(
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(userDeclaration)),
                Map.of(cstDeclaration.binaryName(), cstDeclaration));
        if (!compiled.containsKey("UsesFlattenedExternal")) {
            throw new IllegalStateException("Missing UsesFlattenedExternal class bytes");
        }
        System.out.println("QinJvmExternalDeclarationAliasSmokeTestMain passed.");
    }
}
