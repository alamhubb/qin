package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinSlimeFrontendAdapter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMemberAccessExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.util.Map;

public final class QinSlimeFrontendAdapterStaticGetterThisSmokeTestMain {
    private QinSlimeFrontendAdapterStaticGetterThisSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ConfigLookup {
                  static userConfig = "user-config-ok";

                  static get properties() {
                    return this.userConfig;
                  }
                }
                """;

        QinIrProgram program = new QinSlimeFrontendAdapter().parseProgram(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "ConfigLookup".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing ConfigLookup declaration"));
        QinIrMethodDeclaration getter = declaration.methods().stream()
                .filter(method -> "properties".equals(method.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing properties getter"));

        require(getter.staticMethod(), "static getter flag");
        require(getter.bodyStatements().size() == 1, "static getter body size");
        require(getter.bodyStatements().get(0) instanceof QinIrReturnStatement, "static getter return statement");
        QinIrReturnStatement returnStatement = (QinIrReturnStatement) getter.bodyStatements().get(0);
        if (!(returnStatement.value() instanceof QinIrMemberAccessExpression)) {
            throw new IllegalStateException("Unexpected static getter return statement value type: "
                    + returnStatement.value().getClass().getName()
                    + " value=" + returnStatement.value());
        }
        QinIrMemberAccessExpression returnExpression = (QinIrMemberAccessExpression) returnStatement.value();
        require("ConfigLookup".equals(returnExpression.objectName()), "static getter class owner");
        require("userConfig".equals(returnExpression.propertyName()), "static getter property name");

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ClassModel classModel = ClassFile.of().parse(compiled.get("ConfigLookup"));
        require(classModel.methods().stream()
                .map(MethodModel::methodName)
                .map(name -> name.stringValue())
                .toList().contains("<clinit>"), "class has clinit");
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> configLookupClass = loader.define("ConfigLookup", compiled.get("ConfigLookup"));
        Object fieldValue = configLookupClass.getDeclaredField("userConfig").get(null);
        require("user-config-ok".equals(fieldValue), "static field value");
        Object result = configLookupClass.getDeclaredMethod("properties").invoke(null);
        require("user-config-ok".equals(result), "static getter runtime result");

        System.out.println("QinSlimeFrontendAdapterStaticGetterThisSmokeTestMain passed.");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
