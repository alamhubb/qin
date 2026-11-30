package com.qin.lang.pipeline.cfa;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;

import java.util.List;
import java.util.Map;

/** Generated class instances can be passed to erased JDK collection parameters. */
public final class QinCfaGeneratedCollectionArgumentSmokeTestMain {
    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration item = new QinIrClassDeclaration(null, "CollectionItem",
                QinIrTypeRef.classType("java.lang.Object"), List.of(), List.of(), List.of());
        Map<String, QinIrClassDeclaration> index = Map.of(item.binaryName(), item);
        QinIrProgram declarations = new QinIrProgram(List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(item));
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(declarations, index);
        QinCfaProgram.JavaNewExpression newItem = new QinCfaProgram.JavaNewExpression(
                "CollectionItem", item.binaryName(), List.of());
        QinCfaProgram program = new QinCfaProgram(
                List.of(new QinCfaProgram.ConstDeclaration("items", new QinCfaProgram.JavaNewExpression(
                        "ArrayList", "java.util.ArrayList", List.of()))),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.JavaInstanceMethodCallExpression(
                        new QinCfaProgram.IdentifierReference("items"), "java.util.ArrayList", "size", List.of()))),
                List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(new QinCfaProgram.JavaInstanceMethodCall("items", "java.util.ArrayList", "add", List.of(newItem))),
                List.of(),
                List.of(new QinCfaProgram.TopLevelExecutionStep(QinCfaProgram.TopLevelStatementKind.DECLARATION, 0),
                        new QinCfaProgram.TopLevelExecutionStep(QinCfaProgram.TopLevelStatementKind.JAVA_INSTANCE_CALL, 0),
                        new QinCfaProgram.TopLevelExecutionStep(QinCfaProgram.TopLevelStatementKind.EXPRESSION_STATEMENT, 0)));
        String name = "com.qin.lang.pipeline.cfa.GeneratedCollectionArgument";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, name, index);
        ClassLoader loader = new ClassLoader(QinCfaGeneratedCollectionArgumentSmokeTestMain.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
                byte[] content = name.equals(binaryName) ? bytes : classes.get(binaryName);
                if (content == null) throw new ClassNotFoundException(binaryName);
                return defineClass(binaryName, content, 0, content.length);
            }
        };
        Object value = loader.loadClass(name).getMethod("run").invoke(null);
        if (!(value instanceof Number count) || count.intValue() != 1) {
            throw new AssertionError("Expected one generated collection item, got " + value);
        }
        System.out.println("QinCfaGeneratedCollectionArgumentSmokeTestMain OK");
    }
}
