package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrForEachStatement;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrSpreadArgumentExpression;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Proves generated TS __qin_java_class_info__(...).getDeclaredFields() lowers
 * to a static Class object path instead of dynamic JavaEsmGlobal method calls.
 */
public final class QinJvmJavaClassInfoStaticReflectionSmokeTestMain {
    private QinJvmJavaClassInfoStaticReflectionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("qin.dynamicSemanticMode", "error");

        QinIrClassDeclaration node = new QinIrClassDeclaration(
                "demo",
                "StaticClassInfoNode",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "__qin_field_callback",
                        QinIrTypeRef.classType("java.lang.Runnable"),
                        List.of(),
                        null)),
                List.of(new QinIrMethodDeclaration(
                        "label",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrStringLiteral("node"))));
        QinIrClassDeclaration probe = new QinIrClassDeclaration(
                "demo",
                "StaticClassInfoProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        fieldsMethod(),
                        assignableMethod(),
                        forEachFieldsMethod(),
                        inferredForEachFieldTypeMethod(),
                        lookupDeclaredMethodWithSpreadMethod(),
                        firstMapValueMethod()));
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
                List.of(node, probe));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass("demo.StaticClassInfoProbe").getDeclaredConstructor().newInstance();
        Object fields = instance.getClass().getDeclaredMethod("fields").invoke(instance);
        if (fields == null || !fields.getClass().isArray() || Array.getLength(fields) != 1) {
            throw new IllegalStateException("Expected one declared field, got " + fields);
        }
        Object assignable = instance.getClass().getDeclaredMethod("runnableAssignable").invoke(instance);
        if (!Boolean.TRUE.equals(assignable)) {
            throw new IllegalStateException("Expected Runnable class info to be assignable to itself: " + assignable);
        }
        Object hasAnyField = instance.getClass().getDeclaredMethod("hasAnyField").invoke(instance);
        if (!Boolean.TRUE.equals(hasAnyField)) {
            throw new IllegalStateException("Expected for-of over Field[] to visit a field: " + hasAnyField);
        }
        Object firstType = instance.getClass().getDeclaredMethod("firstFieldType").invoke(instance);
        if (firstType != Runnable.class) {
            throw new IllegalStateException("Expected inferred for-of field.getType() to return Runnable.class: "
                    + firstType);
        }
        Object reflectedMethod = instance.getClass()
                .getDeclaredMethod("lookupDeclaredLabel", Class[].class)
                .invoke(instance, (Object) new Class<?>[0]);
        if (!(reflectedMethod instanceof Method method) || !"label".equals(method.getName())) {
            throw new IllegalStateException("Expected getDeclaredMethod spread lookup to return label(), got "
                    + reflectedMethod);
        }
        HashMap<String, String> map = new HashMap<>();
        map.put("key", "value");
        Object firstMapValue = instance.getClass()
                .getDeclaredMethod("firstMapValue", HashMap.class)
                .invoke(instance, map);
        if (!"value".equals(firstMapValue)) {
            throw new IllegalStateException("Expected inferred Map.Entry.getValue() to return value: " + firstMapValue);
        }
        System.out.println("QinJvmJavaClassInfoStaticReflectionSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration fieldsMethod() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                classInfo(
                        new QinIrJavaClassLiteralExpression("StaticClassInfoNode", "demo.StaticClassInfoNode"),
                        "demo.StaticClassInfoNode"),
                "getDeclaredFields",
                List.of())));
        return new QinIrMethodDeclaration(
                "fields",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration assignableMethod() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                classInfo(new QinIrNullLiteral(), "java.lang.Runnable"),
                "isAssignableFrom",
                List.of(classInfo(new QinIrNullLiteral(), "java.lang.Runnable")))));
        return new QinIrMethodDeclaration(
                "runnableAssignable",
                QinIrTypeRef.booleanType(),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration forEachFieldsMethod() {
        List<QinIrStatement> body = List.of(
                new QinIrForEachStatement(
                        "field",
                        new QinIrInstanceMethodCallExpression(
                                classInfo(
                                        new QinIrJavaClassLiteralExpression(
                                                "StaticClassInfoNode",
                                                "demo.StaticClassInfoNode"),
                                        "demo.StaticClassInfoNode"),
                                "getDeclaredFields",
                                List.of()),
                        QinIrTypeRef.classType("java.lang.reflect.Field"),
                        List.of(new QinIrReturnStatement(new QinIrBooleanLiteral(true)))),
                new QinIrReturnStatement(new QinIrBooleanLiteral(false)));
        return new QinIrMethodDeclaration(
                "hasAnyField",
                QinIrTypeRef.booleanType(),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration inferredForEachFieldTypeMethod() {
        List<QinIrStatement> body = List.of(
                new QinIrForEachStatement(
                        "field",
                        new QinIrInstanceMethodCallExpression(
                                classInfo(
                                        new QinIrJavaClassLiteralExpression(
                                                "StaticClassInfoNode",
                                                "demo.StaticClassInfoNode"),
                                        "demo.StaticClassInfoNode"),
                                "getDeclaredFields",
                                List.of()),
                        List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("field"),
                                "getType",
                                List.of())))),
                new QinIrReturnStatement(classInfo(new QinIrNullLiteral(), "java.lang.Object")));
        return new QinIrMethodDeclaration(
                "firstFieldType",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration lookupDeclaredMethodWithSpreadMethod() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                classInfo(
                        new QinIrJavaClassLiteralExpression("StaticClassInfoNode", "demo.StaticClassInfoNode"),
                        "demo.StaticClassInfoNode"),
                "getDeclaredMethod",
                List.of(new QinIrStringLiteral("label"), new QinIrSpreadArgumentExpression(
                        new QinIrIdentifierReference("types"))))));
        return new QinIrMethodDeclaration(
                "lookupDeclaredLabel",
                QinIrTypeRef.classType("java.lang.reflect.Method"),
                List.of(new QinIrParameter("types", QinIrTypeRef.classType("[Ljava.lang.Class;"), List.of())),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration firstMapValueMethod() {
        QinIrTypeRef stringType = QinIrTypeRef.stringType();
        QinIrTypeRef mapType = QinIrTypeRef.classType(
                "java.util.HashMap",
                List.of(stringType, stringType));
        List<QinIrStatement> body = List.of(
                new QinIrForEachStatement(
                        "entry",
                        new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("map"),
                                "entrySet",
                                List.of()),
                        List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("entry"),
                                "getValue",
                                List.of())))),
                new QinIrReturnStatement(new QinIrNullLiteral()));
        return new QinIrMethodDeclaration(
                "firstMapValue",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(new QinIrParameter("map", mapType, List.of())),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrBuiltinCallExpression classInfo(
            com.qin.lang.ir.QinIrExpression classArgument,
            String binaryName) {
        return new QinIrBuiltinCallExpression(
                "Global",
                "__qin_java_class_info__",
                List.of(
                        classArgument,
                        new QinIrObjectLiteral(List.of(new QinIrObjectProperty(
                                "name",
                                new QinIrStringLiteral(binaryName))))));
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
