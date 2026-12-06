package com.qin.lang.pipeline.cfa;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;

import java.util.List;
import java.util.Map;

public final class QinCfaGeneratedConstructorResolutionSmokeTestMain {
    private QinCfaGeneratedConstructorResolutionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                "probe",
                "LocalThing",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "__qin_constructor_probe_LocalThing_1_0",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "description",
                                QinIrTypeRef.stringType(),
                                List.of())),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of());
        QinIrClassDeclaration arrayDeclaration = new QinIrClassDeclaration(
                "probe",
                "LocalIntArrayThing",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "__qin_field_EMPTY",
                        QinIrTypeRef.classType("probe.LocalIntArrayThing"),
                        List.of(),
                        null,
                        true)),
                List.of(new QinIrMethodDeclaration(
                        "__qin_constructor_probe_LocalIntArrayThing_1_0",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "values",
                                QinIrTypeRef.classType("int[]"),
                                List.of())),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of());
        QinIrClassDeclaration objectArrayDeclaration = new QinIrClassDeclaration(
                "probe",
                "LocalObjectArrayThing",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "__qin_constructor_probe_LocalObjectArrayThing_1_0",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "values",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                true)),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of());
        QinIrClassDeclaration nestedArrayDeclaration = new QinIrClassDeclaration(
                "probe",
                "LocalNestedIntArrayThing",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "__qin_constructor_probe_LocalNestedIntArrayThing_1_0",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "values",
                                QinIrTypeRef.classType("int[][]"),
                                List.of())),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of());
        QinIrProgram declarationProgram = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(declaration, arrayDeclaration, objectArrayDeclaration, nestedArrayDeclaration));
        Map<String, QinIrClassDeclaration> declarationIndex = Map.of(
                declaration.binaryName(),
                declaration,
                declaration.simpleName(),
                declaration,
                arrayDeclaration.binaryName(),
                arrayDeclaration,
                arrayDeclaration.simpleName(),
                arrayDeclaration,
                objectArrayDeclaration.binaryName(),
                objectArrayDeclaration,
                objectArrayDeclaration.simpleName(),
                objectArrayDeclaration,
                nestedArrayDeclaration.binaryName(),
                nestedArrayDeclaration,
                nestedArrayDeclaration.simpleName(),
                nestedArrayDeclaration);

        Map<String, byte[]> declarationBytes = new QinJvmDeclarationClassEmitter()
                .compileAllClasses(declarationProgram, declarationIndex);
        QinCfaProgram.Expression intStreamRangeToArray = new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_call_method__",
                List.of(
                        new QinCfaProgram.StaticMethodCallExpression(
                                "IntStream",
                                "java.util.stream.IntStream",
                                "range",
                                List.of(
                                        new QinCfaProgram.NumberLiteral(0),
                                        new QinCfaProgram.NumberLiteral(3))),
                        new QinCfaProgram.StringLiteral("toArray")));
        QinCfaProgram.Expression javaArraysStreamMapToIntToArray = new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_call_method__",
                List.of(
                        new QinCfaProgram.BuiltinCallExpression(
                                "Global",
                                "__qin_call_method__",
                                List.of(
                                        new QinCfaProgram.BuiltinCallExpression(
                                                "__QinJavaUtilArrays",
                                                "stream",
                                                List.of(new QinCfaProgram.ArrayLiteral(List.of(
                                                        new QinCfaProgram.NumberLiteral(1),
                                                        new QinCfaProgram.NumberLiteral(2),
                                                        new QinCfaProgram.NumberLiteral(3))))),
                                        new QinCfaProgram.StringLiteral("mapToInt"),
                                        new QinCfaProgram.FunctionLiteral(new QinCfaProgram.NumberLiteral(1)))),
                        new QinCfaProgram.StringLiteral("toArray")));
        QinCfaProgram.Expression zeroIntArrayFactory = new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_call_method__",
                List.of(
                        new QinCfaProgram.IdentifierReference("Array"),
                        new QinCfaProgram.StringLiteral("from"),
                        new QinCfaProgram.ObjectLiteral(List.of(new QinCfaProgram.ObjectProperty(
                                "length",
                                new QinCfaProgram.NumberLiteral(0)))),
                        staticZeroFactoryModel()));
        QinCfaProgram.Expression zeroIntArrayFactoryFromStaticGlobal = new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_call_method__",
                List.of(
                        new QinCfaProgram.BuiltinCallExpression(
                                "Global",
                                "__qin_global__",
                                List.of(new QinCfaProgram.StringLiteral("Array"))),
                        new QinCfaProgram.StringLiteral("from"),
                        new QinCfaProgram.ObjectLiteral(List.of(new QinCfaProgram.ObjectProperty(
                                "length",
                                new QinCfaProgram.NumberLiteral(0)))),
                        staticZeroFactoryModel()));
        QinCfaProgram.Expression dynamicLengthIntArrayFactoryFromStaticGlobal = new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_call_method__",
                List.of(
                        new QinCfaProgram.BuiltinCallExpression(
                                "Global",
                                "__qin_global__",
                                List.of(new QinCfaProgram.StringLiteral("Array"))),
                        new QinCfaProgram.StringLiteral("from"),
                        new QinCfaProgram.ObjectLiteral(List.of(new QinCfaProgram.ObjectProperty(
                                "length",
                                new QinCfaProgram.StaticMethodCallExpression(
                                        "Integer",
                                        "java.lang.Integer",
                                        "valueOf",
                                        List.of(new QinCfaProgram.NumberLiteral(2)))))),
                        staticZeroFactoryModel()));
        QinCfaProgram.Expression copiedLocalArrayConstructor = new QinCfaProgram.LetExpression(
                List.of(new QinCfaProgram.LocalVariableDeclaration(
                        "merged",
                        new QinCfaProgram.BuiltinCallExpression(
                                "Global",
                                "__qin_call_method__",
                                List.of(
                                        new QinCfaProgram.IdentifierReference("Array"),
                                        new QinCfaProgram.StringLiteral("from"),
                                        new QinCfaProgram.ObjectLiteral(List.of(new QinCfaProgram.ObjectProperty(
                                                "length",
                                                new QinCfaProgram.NumberLiteral(3)))),
                                        new QinCfaProgram.FunctionLiteral(new QinCfaProgram.NumberLiteral(0)))))),
                List.of(new QinCfaProgram.BuiltinCallExpression(
                        "Global",
                        "__qin_assign__",
                        List.of(
                                new QinCfaProgram.StringLiteral("merged"),
                                new QinCfaProgram.BuiltinCallExpression(
                                        "__QinJavaUtilArrays",
                                        "copyOf",
                                        List.of(
                                                new QinCfaProgram.IdentifierReference("merged"),
                                                new QinCfaProgram.NumberLiteral(2)))))),
                new QinCfaProgram.JavaNewExpression(
                        arrayDeclaration.simpleName(),
                        arrayDeclaration.binaryName(),
                        List.of(new QinCfaProgram.BuiltinCallExpression(
                                "__QinJavaUtilArrays",
                                "copyOf",
                                List.of(
                                        new QinCfaProgram.IdentifierReference("merged"),
                                        new QinCfaProgram.NumberLiteral(1))))));
        QinCfaProgram.Expression nestedStreamToArray = new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_call_method__",
                List.of(
                        new QinCfaProgram.BuiltinCallExpression(
                                "Global",
                                "__qin_call_method__",
                                List.of(
                                        new QinCfaProgram.BuiltinCallExpression(
                                                "__QinJavaUtilArrays",
                                                "stream",
                                                List.of(new QinCfaProgram.ArrayLiteral(List.of(
                                                        new QinCfaProgram.StringLiteral("left"),
                                                        new QinCfaProgram.StringLiteral("right"))))),
                                        new QinCfaProgram.StringLiteral("map"),
                                        new QinCfaProgram.FunctionLiteral(
                                                List.of("ignored"),
                                                new QinCfaProgram.BuiltinCallExpression(
                                                        "Global",
                                                        "__qin_call_method__",
                                                        List.of(
                                                                new QinCfaProgram.StaticMethodCallExpression(
                                                                        "IntStream",
                                                                        "java.util.stream.IntStream",
                                                                        "range",
                                                                        List.of(
                                                                                new QinCfaProgram.NumberLiteral(0),
                                                                                new QinCfaProgram.NumberLiteral(2))),
                                                                new QinCfaProgram.StringLiteral("toArray")))))),
                        new QinCfaProgram.StringLiteral("toArray"),
                        new QinCfaProgram.FunctionLiteral(
                                List.of("length"),
                                new QinCfaProgram.BuiltinCallExpression(
                                        "Global",
                                        "__qin_java_new_array__",
                                        List.of(
                                                new QinCfaProgram.StringLiteral("[[I"),
                                                new QinCfaProgram.IdentifierReference("length"))))));
        QinCfaProgram moduleProgram = new QinCfaProgram(
                List.of(new QinCfaProgram.ConstDeclaration(
                        "value",
                        new QinCfaProgram.JavaNewExpression(
                                declaration.simpleName(),
                                declaration.binaryName(),
                                List.of(new QinCfaProgram.StringLiteral("ok")))),
                        new QinCfaProgram.ConstDeclaration(
                                "arrayValue",
                                new QinCfaProgram.JavaNewExpression(
                                        arrayDeclaration.simpleName(),
                                        arrayDeclaration.binaryName(),
                                        List.of(intStreamRangeToArray))),
                        new QinCfaProgram.ConstDeclaration(
                                "arrayValueFromJavaArraysStream",
                                new QinCfaProgram.JavaNewExpression(
                                        arrayDeclaration.simpleName(),
                                        arrayDeclaration.binaryName(),
                                        List.of(javaArraysStreamMapToIntToArray))),
                        new QinCfaProgram.ConstDeclaration(
                                "arrayValueFromCopiedLocal",
                                copiedLocalArrayConstructor),
                        new QinCfaProgram.ConstDeclaration(
                                "objectArrayValueFromMemberArrayFrom",
                                new QinCfaProgram.JavaNewExpression(
                                        objectArrayDeclaration.simpleName(),
                                        objectArrayDeclaration.binaryName(),
                                        List.of(zeroIntArrayFactoryFromStaticGlobal))),
                        new QinCfaProgram.ConstDeclaration(
                                "objectArrayValueFromDynamicLengthMemberArrayFrom",
                                new QinCfaProgram.JavaNewExpression(
                                        objectArrayDeclaration.simpleName(),
                                        objectArrayDeclaration.binaryName(),
                                        List.of(dynamicLengthIntArrayFactoryFromStaticGlobal))),
                        new QinCfaProgram.ConstDeclaration(
                                "objectArrayValueFromExpandedVarArgs",
                                new QinCfaProgram.JavaNewExpression(
                                        objectArrayDeclaration.simpleName(),
                                        objectArrayDeclaration.binaryName(),
                                        List.of(
                                                new QinCfaProgram.StringLiteral("left"),
                                                new QinCfaProgram.StringLiteral("right")))),
                        new QinCfaProgram.ConstDeclaration(
                                "nestedIntArrayValueFromStreamToArray",
                                new QinCfaProgram.JavaNewExpression(
                                        nestedArrayDeclaration.simpleName(),
                                        nestedArrayDeclaration.binaryName(),
                                        List.of(nestedStreamToArray)))),
                List.of(
                        new QinCfaProgram.ExpressionStatement(new QinCfaProgram.IdentifierReference("arrayValue")),
                        new QinCfaProgram.ExpressionStatement(new QinCfaProgram.BuiltinCallExpression(
                                "Global",
                                "__qin_member_set__",
                                List.of(
                                        new QinCfaProgram.JavaClassLiteralExpression(
                                                arrayDeclaration.simpleName(),
                                                arrayDeclaration.binaryName()),
                                        new QinCfaProgram.StringLiteral("EMPTY"),
                                        new QinCfaProgram.JavaNewExpression(
                                                arrayDeclaration.simpleName(),
                                                arrayDeclaration.binaryName(),
                                                List.of(zeroIntArrayFactory)))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "probe.QinCfaGeneratedConstructorResolutionSmokeGenerated";
        byte[] moduleBytes = new QinCfaJvmClassFileBackend()
                .compileProgram(moduleProgram, generatedName, declarationIndex);

        Loader loader = new Loader(QinCfaGeneratedConstructorResolutionSmokeTestMain.class.getClassLoader());
        loader.define(declaration.binaryName(), declarationBytes.get(declaration.binaryName()));
        loader.define(arrayDeclaration.binaryName(), declarationBytes.get(arrayDeclaration.binaryName()));
        loader.define(objectArrayDeclaration.binaryName(), declarationBytes.get(objectArrayDeclaration.binaryName()));
        loader.define(nestedArrayDeclaration.binaryName(), declarationBytes.get(nestedArrayDeclaration.binaryName()));
        Class<?> moduleClass = loader.define(generatedName, moduleBytes);
        Object result = moduleClass.getMethod("run").invoke(null);
        if (result == null) {
            throw new AssertionError("Expected generated declaration instance");
        }
        if (!arrayDeclaration.binaryName().equals(result.getClass().getName())) {
            throw new AssertionError("Expected " + arrayDeclaration.binaryName() + ", got " + result.getClass().getName());
        }
        System.out.println("QinCfaGeneratedConstructorResolutionSmokeTestMain OK");
    }

    private static QinCfaProgram.Expression staticZeroFactoryModel() {
        QinCfaProgram.ObjectLiteral literalBody = new QinCfaProgram.ObjectLiteral(List.of(
                new QinCfaProgram.ObjectProperty(
                        "type",
                        new QinCfaProgram.StringLiteral("Literal")),
                new QinCfaProgram.ObjectProperty(
                        "value",
                        new QinCfaProgram.NumberLiteral(0))));
        QinCfaProgram.ObjectLiteral arrowAst = new QinCfaProgram.ObjectLiteral(List.of(
                new QinCfaProgram.ObjectProperty(
                        "type",
                        new QinCfaProgram.StringLiteral("ArrowFunctionExpression")),
                new QinCfaProgram.ObjectProperty(
                        "expression",
                        new QinCfaProgram.BooleanLiteral(true)),
                new QinCfaProgram.ObjectProperty(
                        "body",
                        literalBody)));
        return new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_make_function__",
                List.of(new QinCfaProgram.ObjectLiteral(List.of(
                        new QinCfaProgram.ObjectProperty(
                                "__qin_function_model",
                                new QinCfaProgram.StringLiteral("slime-ast-v1")),
                        new QinCfaProgram.ObjectProperty(
                                "debugNode",
                                new QinCfaProgram.StringLiteral("ArrowFunctionExpression")),
                        new QinCfaProgram.ObjectProperty(
                                "__qin_arrow_lexical_this",
                                new QinCfaProgram.BooleanLiteral(true)),
                        new QinCfaProgram.ObjectProperty(
                                "__qin_function_value_shape",
                                new QinCfaProgram.StringLiteral("value")),
                        new QinCfaProgram.ObjectProperty(
                                "__qin_function_constant_return",
                                new QinCfaProgram.NumberLiteral(0)),
                        new QinCfaProgram.ObjectProperty(
                                "astRef",
                                new QinCfaProgram.StringLiteral("externalized-arrow-model")),
                        new QinCfaProgram.ObjectProperty(
                                "closure",
                                new QinCfaProgram.ObjectLiteral(List.of())),
                        new QinCfaProgram.ObjectProperty(
                                "javaImportCount",
                                new QinCfaProgram.NumberLiteral(0))))));
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
