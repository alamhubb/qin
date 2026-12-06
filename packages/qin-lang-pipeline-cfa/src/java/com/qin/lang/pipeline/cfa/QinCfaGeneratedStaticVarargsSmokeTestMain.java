package com.qin.lang.pipeline.cfa;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;

import java.util.List;
import java.util.Map;

public final class QinCfaGeneratedStaticVarargsSmokeTestMain {
    private QinCfaGeneratedStaticVarargsSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                "demo",
                "GeneratedVarargsOwner",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "accept",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "values",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.<QinIrAnnotation>of(),
                                true)),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        true)),
                List.of(),
                false);
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "GeneratedVarargsOwner",
                        owner.binaryName(),
                        "accept",
                        List.of(new QinCfaProgram.StringLiteral("qin"), new QinCfaProgram.NumberLiteral(5.0))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        new QinCfaJvmClassFileBackend().compileProgram(
                program,
                "com.qin.lang.pipeline.cfa.QinCfaGeneratedStaticVarargsSmokeGenerated",
                Map.of(owner.binaryName(), owner));
        System.out.println("QinCfaGeneratedStaticVarargsSmokeTestMain OK");
    }
}
