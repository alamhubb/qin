package com.qin.runtime.core;

import com.qin.lang.backend.js.QinTsBackend;
import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.slime.java.ast.JavaCstToAst;

import java.util.List;
import java.util.Set;

public final class QinJavaProjectGeneratedReflectMethodTypeSmokeTestMain {
    private QinJavaProjectGeneratedReflectMethodTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerPrograms(List.of(JavaCstToAst.parse("""
                package demo;

                import java.lang.reflect.Method;

                public class UseReflectMethod {
                    private Object parser;

                    public Object read() throws Exception {
                        Method method = findMethod(parser.getClass(), "toString");
                        method.setAccessible(true);
                        return method.invoke(parser);
                    }

                    private Method findMethod(Class<?> clazz, String name, Class<?>... params) {
                        return null;
                    }
                }
                """)));

        QinIrClassDeclaration declaration = classByBinaryName(program, "demo.UseReflectMethod");
        QinIrMethodDeclaration findMethod = methodByName(declaration, "findMethod");
        require("java.lang.reflect.Method".equals(findMethod.returnType().binaryName()),
                "findMethod return type should stay java.lang.reflect.Method, got " + findMethod.returnType());

        QinIrMethodDeclaration read = methodByName(declaration, "read");
        QinIrLocalDeclarationStatement local = (QinIrLocalDeclarationStatement) read.bodyStatements().get(0);
        require("java.lang.reflect.Method".equals(local.declaredType().binaryName()),
                "local Method declaration should stay precise, got " + local.declaredType());

        String generated = new QinTsBackend()
                .compileProgramWithExternalJavaSdk(program, Set.of(), program.classDeclarations());
        require(generated.contains(
                        "findMethod(clazz: __QinJavaLangClass, name: string, ...params: __QinJavaLangClass[]): __QinJavaLangReflectMethod"),
                "generated TS should type findMethod() as __QinJavaLangReflectMethod");
        require(generated.contains("let method: __QinJavaLangReflectMethod ="),
                "generated TS should type local Method declaration");
        require(!generated.contains("findMethod(clazz: __QinJavaLangClass, name: string, ...params: __QinJavaLangClass[]): any"),
                "generated TS must not widen findMethod() return to any");
        require(!generated.contains("let method: any ="),
                "generated TS must not widen Method local to any");

        System.out.println("QinJavaProjectGeneratedReflectMethodTypeSmokeTestMain OK");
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
