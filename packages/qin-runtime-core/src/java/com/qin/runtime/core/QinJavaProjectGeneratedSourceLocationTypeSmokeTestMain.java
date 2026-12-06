package com.qin.runtime.core;

import com.qin.lang.backend.js.QinTsBackend;
import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.slime.java.ast.JavaCstToAst;

import java.util.List;
import java.util.Set;

public final class QinJavaProjectGeneratedSourceLocationTypeSmokeTestMain {
    private QinJavaProjectGeneratedSourceLocationTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerPrograms(List.of(
                JavaCstToAst.parse("""
                        package demo.ast;

                        public record SourceLocation(String type, String value) {
                        }
                        """),
                JavaCstToAst.parse("""
                        package demo;

                        import demo.ast.*;

                        public class UseLocation {
                            private static SourceLocation helper() {
                                return null;
                            }

                            public static String read(Object input) {
                                if (input == null) {
                                    return null;
                                }
                                SourceLocation location = helper();
                                return location.type();
                            }
                        }
                        """)));

        QinIrClassDeclaration useLocation = classByBinaryName(program, "demo.UseLocation");
        QinIrMethodDeclaration helper = methodByName(useLocation, "helper");
        require("demo.ast.SourceLocation".equals(helper.returnType().binaryName()),
                "helper return type should preserve wildcard-imported SourceLocation, got " + helper.returnType());

        QinIrMethodDeclaration read = methodByName(useLocation, "read");
        QinIrLocalDeclarationStatement local = (QinIrLocalDeclarationStatement) read.bodyStatements().get(1);
        require("demo.ast.SourceLocation".equals(local.declaredType().binaryName()),
                "local SourceLocation declaration should stay precise, got " + local.declaredType());

        QinIrReturnStatement returnStatement = (QinIrReturnStatement) read.bodyStatements().get(2);
        QinIrInstanceMethodCallExpression call = (QinIrInstanceMethodCallExpression) returnStatement.value();
        require("demo.ast.SourceLocation".equals(call.ownerBinaryName()),
                "record accessor owner should be SourceLocation, got " + call.ownerBinaryName());

        String generated = new QinTsBackend()
                .compileProgramWithExternalJavaSdk(program, Set.of(), program.classDeclarations());
        require(generated.contains("static helper(): demo_ast_SourceLocation"),
                "generated TS should type helper() as demo_ast_SourceLocation");
        require(generated.contains("let location: demo_ast_SourceLocation ="),
                "generated TS should type local SourceLocation declaration");
        require(!generated.contains("let location: any ="),
                "generated TS must not widen SourceLocation local to any");

        System.out.println("QinJavaProjectGeneratedSourceLocationTypeSmokeTestMain OK");
    }

    private static QinIrClassDeclaration classByBinaryName(QinIrProgram program, String binaryName) {
        for (QinIrClassDeclaration classDeclaration : program.classDeclarations()) {
            if (binaryName.equals(classDeclaration.binaryName())) {
                return classDeclaration;
            }
        }
        throw new IllegalStateException("Missing class: " + binaryName);
    }

    private static QinIrMethodDeclaration methodByName(QinIrClassDeclaration classDeclaration, String name) {
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if (name.equals(method.name())) {
                return method;
            }
        }
        throw new IllegalStateException("Missing method: " + name);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
