package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAssignmentExpression;
import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrArrayCreationExpression;
import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrBreakStatement;
import com.qin.lang.ir.QinIrBoundMethodReferenceExpression;
import com.qin.lang.ir.QinIrCastExpression;
import com.qin.lang.ir.QinIrCatchClause;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrContinueStatement;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrConsoleLogJavaInstanceCall;
import com.qin.lang.ir.QinIrConsoleLogJavaStaticCall;
import com.qin.lang.ir.QinIrConsoleLogStatement;
import com.qin.lang.ir.QinIrConsoleLogValue;
import com.qin.lang.ir.QinIrDoWhileExpression;
import com.qin.lang.ir.QinIrDoWhileStatementNode;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrExpressionStatement;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrForEachExpression;
import com.qin.lang.ir.QinIrForEachStatement;
import com.qin.lang.ir.QinIrForExpression;
import com.qin.lang.ir.QinIrForStatement;
import com.qin.lang.ir.QinIrFunctionLiteral;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrIfExpression;
import com.qin.lang.ir.QinIrIfStatement;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrJavaInstanceofExpression;
import com.qin.lang.ir.QinIrJavaInstanceofPatternExpression;
import com.qin.lang.ir.QinIrJavaMethodReferenceExpression;
import com.qin.lang.ir.QinIrJavaImport;
import com.qin.lang.ir.QinIrJavaInstanceMethodCall;
import com.qin.lang.ir.QinIrJsImport;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLetExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrLocalDeclarationExpression;
import com.qin.lang.ir.QinIrLocalVariableDeclaration;
import com.qin.lang.ir.QinIrMemberAccessExpression;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrOptionalCallExpression;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrSequenceExpression;
import com.qin.lang.ir.QinIrShortCircuitExpression;
import com.qin.lang.ir.QinIrSpreadArgumentExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrSwitchCase;
import com.qin.lang.ir.QinIrSwitchExpression;
import com.qin.lang.ir.QinIrSwitchStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrThrowExpression;
import com.qin.lang.ir.QinIrThrowStatement;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTryStatement;
import com.qin.lang.ir.QinIrTryResource;
import com.qin.lang.ir.QinIrTypeKind;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.ir.QinIrUnaryExpression;
import com.qin.lang.ir.QinIrUpdateExpression;
import com.qin.lang.ir.QinIrWhileExpression;
import com.qin.lang.ir.QinIrWhileStatementNode;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Minimal JavaScript backend for Qin IR.
 */
public class QinJsBackend implements QinIrCodeBackend {
    private static final String JAVA_SDK_JS_PACKAGE = "@qin/java-sdk-js";
    private static final String JAVA_SDK_TOOLING_JS_PACKAGE = "@qin/java-sdk-js/tooling";
    private static final List<String> JAVA_SDK_RUNTIME_EXPORTS = List.of(
            "__qin_builtin_constructor__",
            "__qin_java_pattern_regexp__",
            "__QinJavaLangString",
            "__QinJavaLangBoolean",
            "__QinJavaLangCharacter",
            "__QinSlf4jLogger",
            "__QinSlf4jLoggerFactory",
            "__QinJavaLangInteger",
            "__QinJavaLangNumber",
            "__QinJavaLangDouble",
            "__QinJavaLangLong",
            "__QinJavaMathBigInteger",
            "__QinJavaLangEnum",
            "__QinJavaLangThrowable",
            "__QinJavaLangException",
            "__QinJavaLangRuntimeException",
            "__QinJavaLangReflectiveOperationException",
            "__QinJavaLangClassNotFoundException",
            "__QinJavaLangClassCastException",
            "__QinJavaLangNoSuchMethodException",
            "__QinJavaLangReflectMethod",
            "__QinJavaLangReflectInvocationTargetException",
            "__QinJavaLangError",
            "__QinJavaLangStackOverflowError",
            "__QinJavaLangIllegalArgumentException",
            "__QinJavaLangNumberFormatException",
            "__QinJavaLangIllegalStateException",
            "__QinJavaLangUnsupportedOperationException",
            "__QinJavaIoIOException",
            "__QinJavaLangSystem",
            "__QinJavaLangStringBuilder",
            "__QinJavaIoFile",
            "__QinJavaIoByteArrayOutputStream",
            "__QinJavaIoByteArrayInputStream",
            "__QinJavaIoDataOutputStream",
            "__QinJavaIoDataInputStream",
            "__QinJavaNioFilePath",
            "__QinJavaNioFilePaths",
            "__QinJavaNioFileFiles",
            "__QinJavaIoFileWriter",
            "__QinJavaIoBufferedWriter",
            "__QinJavaUtilZipGZIPOutputStream",
            "__QinJavaUtilZipGZIPInputStream",
            "__QinJavaUtilBase64",
            "__QinJavaSecurityMessageDigest",
            "__QinJavaUtilHexFormat",
            "__QinJavaTimeFormatDateTimeFormatter",
            "__QinJavaTimeLocalDateTime",
            "__QinJavaUtilArrayList",
            "__QinJavaUtilArrayDeque",
            "__QinJavaUtilUnmodifiableList",
            "__QinJavaUtilList",
            "__QinJavaUtilHashSet",
            "__QinJavaUtilTreeSet",
            "__QinJavaUtilUnmodifiableSet",
            "__QinJavaUtilSet",
            "__qin_java_string_hash_code__",
            "__qin_java_identity_hash_code__",
            "__qin_java_value_hash_code__",
            "__qin_java_values_equal__",
            "__qin_java_hash_key__",
            "__qin_java_hash_key_equals__",
            "__QinJavaUtilArrays",
            "__QinJavaUtilUnmodifiableMap",
            "__QinJavaUtilCollections",
            "__QinJavaUtilHashMap",
            "__QinJavaUtilIdentityHashMap",
            "__QinJavaUtilMapBackedSet",
            "__QinJavaUtilObjects",
            "__QinJavaUtilOptionalValue",
            "__QinJavaUtilOptional",
            "__QinJavaUtilStream",
            "__QinJavaUtilComparator",
            "__QinJavaUtilStreamCollectors",
            "__QinJavaUtilConcurrentAtomicLong",
            "__QinCaffeineRemovalCause",
            "__QinCaffeineCache",
            "__QinCaffeineBuilder",
            "__QinCaffeine",
            "__QinJavaUtilRegexPattern",
            "__QinJavaUtilRegexMatcher",
            "__qin_java_functional",
            "__qin_java_class_info__",
            "__qin_java_implements",
            "__qin_instanceof__",
            "__qin_binary__",
            "__qin_logical__",
            "__qin_collection_size__",
            "__qin_collection_is_empty__",
            "__qin_collection_get__",
            "__qin_collection_add__",
            "__qin_collection_contains__",
            "__qin_collection_to_array__",
            "__qin_java_new_array__",
            "__qin_java_utf8_decode__",
            "__qin_java_time_now__",
            "__qin_java_time_from__",
            "__qin_java_time_format__",
            "__qin_subhuti_rule_cache_key",
            "__qin_init_enum_value");
    private Set<String> generatedClassBinaryNames = Set.of();
    private Map<String, QinIrClassDeclaration> generatedClassesByBinaryName = Map.of();
    private Map<String, String> generatedClassReferencesBySimpleName = Map.of();
    private Map<String, String> generatedJavaFieldAliases = Map.of();
    private Set<String> externallyBoundJavaBinaryNames = Set.of();
    private boolean externalJavaSdkRuntime;
    private Set<String> externalJavaSdkRuntimeImports = new LinkedHashSet<>();
    private boolean javaHashRuntimeHelpersRequired;
    private Map<String, String> bindingAliases = new LinkedHashMap<>();
    private Map<String, String> currentJavaFieldAliases = Map.of();
    private QinIrClassDeclaration currentJavaClassDeclaration;
    private int generatedOwnerReceiverCounter;
    private final QinIrCodegenOptions options;

    public QinJsBackend() {
        this(QinIrCodegenOptions.javaScript());
    }

    public QinJsBackend(QinIrCodegenOptions options) {
        this.options = Objects.requireNonNull(options, "options cannot be null");
    }

    @Override
    public QinIrCodegenOptions options() {
        return options;
    }

    @Override
    public String compileProgram(QinIrProgram program) {
        return compileProgram(program, Set.of());
    }

    @Override
    public String compileProgram(QinIrProgram program, Set<String> externallyBoundJavaBinaryNames) {
        return compileProgram(program, externallyBoundJavaBinaryNames, false);
    }

    @Override
    public String compileProgramWithExternalJavaSdk(
            QinIrProgram program,
            Set<String> externallyBoundJavaBinaryNames) {
        return compileProgram(program, externallyBoundJavaBinaryNames, true, program.classDeclarations());
    }

    @Override
    public String compileProgramWithExternalJavaSdk(
            QinIrProgram program,
            Set<String> externallyBoundJavaBinaryNames,
            List<QinIrClassDeclaration> contextClassDeclarations) {
        return compileProgram(program, externallyBoundJavaBinaryNames, true, contextClassDeclarations);
    }

    private String compileProgram(
            QinIrProgram program,
            Set<String> externallyBoundJavaBinaryNames,
            boolean externalJavaSdkRuntime) {
        return compileProgram(program, externallyBoundJavaBinaryNames, externalJavaSdkRuntime, program.classDeclarations());
    }

    private String compileProgram(
            QinIrProgram program,
            Set<String> externallyBoundJavaBinaryNames,
            boolean externalJavaSdkRuntime,
            List<QinIrClassDeclaration> contextClassDeclarations) {
        Objects.requireNonNull(program, "program cannot be null");
        Objects.requireNonNull(externallyBoundJavaBinaryNames, "externallyBoundJavaBinaryNames cannot be null");
        generatedClassBinaryNames = generatedClassBinaryNames(program.classDeclarations());
        generatedClassesByBinaryName = generatedClassesByBinaryName(contextClassDeclarations);
        generatedClassReferencesBySimpleName = generatedClassReferencesBySimpleName(contextClassDeclarations);
        generatedJavaFieldAliases = javaFieldAliases(contextClassDeclarations);
        this.externallyBoundJavaBinaryNames = Set.copyOf(externallyBoundJavaBinaryNames);
        this.externalJavaSdkRuntime = externalJavaSdkRuntime;
        externalJavaSdkRuntimeImports = new LinkedHashSet<>();
        javaHashRuntimeHelpersRequired = false;
        bindingAliases = new LinkedHashMap<>();

        StringBuilder js = new StringBuilder();
        js.append(options.target() == QinIrCodegenTarget.TYPESCRIPT
                ? "// Generated by Qin TypeScript backend\n"
                : "// Generated by Qin JS backend\n");
        int externalJavaSdkImportOffset = js.length();
        Map<String, String> javaAliases = new LinkedHashMap<>();
        emitBuiltinRuntimeHelpers(js, program);
        emitJavaAliases(js, program.javaImports(), javaAliases);
        emitJavaRuntimeAliasesForProgram(js, program, javaAliases);
        emitSubhutiRuleRuntimeHelpers(js, program);
        emitJsImports(js, program.jsImports());
        if (hasJavaRecordClass(program.classDeclarations())) {
            emitJavaHashRuntimeHelpers(js);
        }
        emitClassDeclarations(js, program.classDeclarations());

        Map<String, QinIrExpression> declarationMap = new LinkedHashMap<>();
        for (QinIrConstDeclaration declaration : program.declarations()) {
            js.append("const ").append(declareBindingName(declaration.name()));
            emitAnyTypeAnnotation(js);
            js.append(" = ");
            emitExpression(js, declaration.initializer());
            js.append(";\n");
            declarationMap.put(declaration.name(), declaration.initializer());
        }
        if (!declarationMap.isEmpty()) {
            js.append("\n");
        }

        js.append("function run() {\n");
        emitRuntimeStatements(js, program, declarationMap);
        String returnName = lastDeclarationName(program.declarations());
        if (returnName != null) {
            js.append("  return ").append(jsBindingName(returnName)).append(";\n");
        } else {
            js.append("  return null;\n");
        }
        js.append("}\n\n");
        js.append("const __qinResult = run();\n");
        if (emitTypeAnnotations()) {
            js.append("if (typeof globalThis !== 'undefined') {\n");
            js.append("  const __qinGlobal = globalThis as any;\n");
            js.append("  __qinGlobal.__qinResult = __qinResult;\n");
            js.append("}\n");
        } else {
            js.append("if (typeof globalThis !== 'undefined') {\n");
            js.append("  globalThis.__qinResult = __qinResult;\n");
            js.append("}\n");
        }

        if (!externalJavaSdkRuntime) {
            if (javaHashRuntimeHelpersRequired
                    && js.indexOf("function __qin_java_value_hash_code__") < 0) {
                StringBuilder helpers = new StringBuilder();
                emitJavaHashRuntimeHelpers(helpers);
                js.insert(externalJavaSdkImportOffset, helpers);
            }
            return js.toString();
        }

        String body = js.toString();
        String importStatement = externalJavaSdkImportStatement();
        return body.substring(0, externalJavaSdkImportOffset)
                + importStatement
                + body.substring(externalJavaSdkImportOffset);
    }

    public static String javaSdkJsPackageName() {
        return JAVA_SDK_JS_PACKAGE;
    }

    public static String javaSdkJsModule() {
        QinJsBackend backend = new QinJsBackend();
        StringBuilder js = new StringBuilder();
        js.append("// Qin Java SDK for generated JavaScript\n");
        backend.emitBuiltinRuntimeHelpers(js, null);
        backend.emitJavaLangBooleanRuntime(js);
        backend.emitJavaLangCharacterRuntime(js);
        backend.emitSlf4jRuntime(js);
        backend.emitJavaLangIntegerRuntime(js);
        backend.emitJavaLangNumberRuntime(js);
        backend.emitJavaLangDoubleRuntime(js);
        backend.emitJavaLangLongRuntime(js);
        backend.emitJavaMathBigIntegerRuntime(js);
        backend.emitJavaLangEnumRuntime(js);
        backend.emitJavaLangExceptionRuntime(js);
        backend.emitJavaLangSystemRuntime(js);
        backend.emitJavaLangStringBuilderRuntime(js);
        backend.emitJavaIoFileRuntime(js);
        backend.emitJavaIoStreamRuntime(js);
        backend.emitJavaSecurityDigestRuntime(js);
        backend.emitJavaNioFileRuntime(js);
        backend.emitJavaIoWriterRuntime(js);
        backend.emitJavaTimeRuntime(js);
        backend.emitJavaUtilArrayListRuntime(js);
        backend.emitJavaUtilArrayDequeRuntime(js);
        backend.emitJavaUtilListRuntime(js);
        backend.emitJavaUtilHashSetRuntime(js);
        backend.emitJavaUtilTreeSetRuntime(js);
        backend.emitJavaUtilSetRuntime(js);
        backend.emitJavaHashRuntimeHelpers(js);
        backend.emitJavaUtilArraysRuntime(js);
        backend.emitJavaUtilCollectionsRuntime(js);
        backend.emitJavaUtilHashMapRuntime(js);
        backend.emitJavaUtilObjectsRuntime(js);
        backend.emitJavaUtilOptionalRuntime(js);
        backend.emitJavaUtilStreamRuntime(js);
        backend.emitJavaUtilConcurrentAtomicLongRuntime(js);
        backend.emitCaffeineRuntime(js);
        backend.emitJavaUtilRegexRuntime(js);
        backend.emitSubhutiRuleRuntimeHelpers(js, null);
        backend.emitJavaEnumValueRuntimeHelper(js);
        js.append("\nexport {\n");
        for (int i = 0; i < JAVA_SDK_RUNTIME_EXPORTS.size(); i++) {
            js.append("  ").append(JAVA_SDK_RUNTIME_EXPORTS.get(i));
            js.append(i == JAVA_SDK_RUNTIME_EXPORTS.size() - 1 ? "\n" : ",\n");
        }
        js.append("};\n");
        return js.toString();
    }

    private void emitJavaAliases(
            StringBuilder js,
            List<QinIrJavaImport> javaImports,
            Map<String, String> javaAliases) {
        for (QinIrJavaImport javaImport : javaImports) {
            if (!javaImport.moduleName().startsWith("java:")) {
                continue;
            }
            emitJavaRuntimeAlias(js, javaImport.localName(), javaImport.ownerBinaryName(), javaAliases);
        }
        if (javaImports.stream().anyMatch(javaImport -> javaImport.moduleName().startsWith("java:"))) {
            js.append("\n");
        }
    }

    private void emitJavaRuntimeAliasesForProgram(
            StringBuilder js,
            QinIrProgram program,
            Map<String, String> javaAliases) {
        for (QinIrConstDeclaration declaration : program.declarations()) {
            emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
        }
        for (QinIrExpressionStatement expressionStatement : program.expressionStatements()) {
            emitJavaRuntimeAliasesForExpression(js, expressionStatement.expression(), javaAliases);
        }
        for (QinIrConsoleLogValue consoleValueLog : program.consoleValueLogs()) {
            emitJavaRuntimeAliasesForExpression(js, consoleValueLog.value(), javaAliases);
        }
        for (QinIrConsoleLogJavaStaticCall call : program.javaStaticConsoleLogs()) {
            emitJavaRuntimeAlias(js, call.receiverName(), call.ownerBinaryName(), javaAliases);
            for (QinIrExpression argument : call.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
        }
        for (QinIrJavaInstanceMethodCall call : program.javaInstanceMethodCalls()) {
            for (QinIrExpression argument : call.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
        }
        for (QinIrConsoleLogJavaInstanceCall call : program.javaInstanceConsoleLogs()) {
            for (QinIrExpression argument : call.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
        }
        for (QinIrClassDeclaration classDeclaration : program.classDeclarations()) {
            if (classDeclaration.superType() != null) {
                emitJavaRuntimeAlias(
                        js,
                        jsClassReference(classDeclaration.superType().binaryName()),
                        classDeclaration.superType().binaryName(),
                        javaAliases);
            }
            for (QinIrTypeRef interfaceType : classDeclaration.implementsTypes()) {
                emitJavaRuntimeAliasForType(js, interfaceType, javaAliases);
            }
            for (QinIrFieldDeclaration field : classDeclaration.fields()) {
                emitJavaRuntimeAliasesForExpression(js, field.initializer(), javaAliases);
            }
            for (QinIrMethodDeclaration method : classDeclaration.methods()) {
                emitJavaRuntimeAliasesForExpression(js, method.returnExpression(), javaAliases);
                emitJavaRuntimeAliasesForStatements(js, method.bodyStatements(), javaAliases);
                for (QinIrExpression argument : method.superArguments()) {
                    emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
                }
            }
        }
    }

    private void emitJavaRuntimeAliasesForStatements(
            StringBuilder js,
            List<QinIrStatement> statements,
            Map<String, String> javaAliases) {
        for (QinIrStatement statement : statements) {
            emitJavaRuntimeAliasesForStatement(js, statement, javaAliases);
        }
    }

    private void emitJavaRuntimeAliasesForStatement(
            StringBuilder js,
            QinIrStatement statement,
            Map<String, String> javaAliases) {
        if (statement instanceof QinIrLocalDeclarationStatement localDeclarationStatement) {
            emitJavaRuntimeAliasesForExpression(js, localDeclarationStatement.initializer(), javaAliases);
            return;
        }
        if (statement instanceof QinIrStatementExpression statementExpression) {
            emitJavaRuntimeAliasesForExpression(js, statementExpression.expression(), javaAliases);
            return;
        }
        if (statement instanceof QinIrReturnStatement returnStatement) {
            emitJavaRuntimeAliasesForExpression(js, returnStatement.value(), javaAliases);
            return;
        }
        if (statement instanceof QinIrThrowStatement throwStatement) {
            emitJavaRuntimeAliasesForExpression(js, throwStatement.value(), javaAliases);
            return;
        }
        if (statement instanceof QinIrIfStatement ifStatement) {
            emitJavaRuntimeAliasesForExpression(js, ifStatement.test(), javaAliases);
            emitJavaRuntimeAliasesForStatements(js, ifStatement.consequent(), javaAliases);
            emitJavaRuntimeAliasesForStatements(js, ifStatement.alternate(), javaAliases);
            return;
        }
        if (statement instanceof QinIrWhileStatementNode whileStatement) {
            emitJavaRuntimeAliasesForExpression(js, whileStatement.test(), javaAliases);
            emitJavaRuntimeAliasesForStatements(js, whileStatement.body(), javaAliases);
            return;
        }
        if (statement instanceof QinIrDoWhileStatementNode doWhileStatement) {
            emitJavaRuntimeAliasesForStatements(js, doWhileStatement.body(), javaAliases);
            emitJavaRuntimeAliasesForExpression(js, doWhileStatement.test(), javaAliases);
            return;
        }
        if (statement instanceof QinIrForStatement forStatement) {
            for (QinIrLocalVariableDeclaration declaration : forStatement.initializerDeclarations()) {
                emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
            }
            for (QinIrExpression expression : forStatement.initializerExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, expression, javaAliases);
            }
            emitJavaRuntimeAliasesForExpression(js, forStatement.test(), javaAliases);
            for (QinIrExpression expression : forStatement.updateExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, expression, javaAliases);
            }
            emitJavaRuntimeAliasesForStatements(js, forStatement.body(), javaAliases);
            return;
        }
        if (statement instanceof QinIrForEachStatement forEachStatement) {
            emitJavaRuntimeAliasesForExpression(js, forEachStatement.iterable(), javaAliases);
            emitJavaRuntimeAliasesForStatements(js, forEachStatement.body(), javaAliases);
            return;
        }
        if (statement instanceof QinIrTryStatement tryStatement) {
            for (QinIrTryResource resource : tryStatement.resources()) {
                if (resource.initializer() != null) {
                    emitJavaRuntimeAliasesForExpression(js, resource.initializer(), javaAliases);
                }
                if (resource.reference() != null) {
                    emitJavaRuntimeAliasesForExpression(js, resource.reference(), javaAliases);
                }
            }
            emitJavaRuntimeAliasesForStatements(js, tryStatement.tryBody(), javaAliases);
            for (QinIrCatchClause catchClause : tryStatement.catchClauses()) {
                emitJavaRuntimeAliasForType(js, catchClause.parameterType(), javaAliases);
                emitJavaRuntimeAliasesForStatements(js, catchClause.body(), javaAliases);
            }
            emitJavaRuntimeAliasesForStatements(js, tryStatement.finallyBody(), javaAliases);
            return;
        }
        if (statement instanceof QinIrSwitchStatement switchStatement) {
            emitJavaRuntimeAliasesForExpression(js, switchStatement.discriminant(), javaAliases);
            for (QinIrSwitchCase switchCase : switchStatement.cases()) {
                emitJavaRuntimeAliasesForExpression(js, switchCase.test(), javaAliases);
                emitJavaRuntimeAliasesForStatements(js, switchCase.consequent(), javaAliases);
            }
        }
    }

    private void emitJavaRuntimeAliasForType(
            StringBuilder js,
            QinIrTypeRef type,
            Map<String, String> javaAliases) {
        if (type == null
                || type.binaryName() == null
                || isArrayBinaryName(type.binaryName())
                || isGeneratedClassOwner(type.binaryName())) {
            return;
        }
        emitJavaRuntimeAlias(js, simpleClassName(type.binaryName()), type.binaryName(), javaAliases);
    }

    private void emitJavaRuntimeAliasesForExpression(
            StringBuilder js,
            QinIrExpression expression,
            Map<String, String> javaAliases) {
        if (expression == null) {
            return;
        }
        if (expression instanceof QinIrOptionalCallExpression call) {
            emitJavaRuntimeAliasesForExpression(js, call.callee(), javaAliases);
            for (QinIrExpression argument : call.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrAssignmentExpression assignmentExpression) {
            emitJavaRuntimeAliasesForExpression(js, assignmentExpression.target(), javaAliases);
            emitJavaRuntimeAliasesForExpression(js, assignmentExpression.value(), javaAliases);
            return;
        }
        if (expression instanceof QinIrLocalDeclarationExpression localDeclarationExpression) {
            emitJavaRuntimeAliasesForExpression(js, localDeclarationExpression.initializer(), javaAliases);
            return;
        }
        if (expression instanceof QinIrThrowExpression throwExpression) {
            emitJavaRuntimeAliasesForExpression(js, throwExpression.value(), javaAliases);
            return;
        }
        if (expression instanceof QinIrCastExpression castExpression) {
            emitJavaRuntimeAliasesForExpression(js, castExpression.expression(), javaAliases);
            return;
        }
        if (expression instanceof QinIrArrayLiteral arrayLiteral) {
            for (QinIrExpression element : arrayLiteral.elements()) {
                emitJavaRuntimeAliasesForExpression(js, element, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrArrayCreationExpression arrayCreationExpression) {
            for (QinIrExpression dimension : arrayCreationExpression.dimensions()) {
                emitJavaRuntimeAliasesForExpression(js, dimension, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrUnaryExpression unaryExpression) {
            emitJavaRuntimeAliasesForExpression(js, unaryExpression.operand(), javaAliases);
            return;
        }
        if (expression instanceof QinIrIfExpression ifExpression) {
            emitJavaRuntimeAliasesForExpression(js, ifExpression.test(), javaAliases);
            emitJavaRuntimeAliasesForExpression(js, ifExpression.consequent(), javaAliases);
            emitJavaRuntimeAliasesForExpression(js, ifExpression.alternate(), javaAliases);
            return;
        }
        if (expression instanceof QinIrShortCircuitExpression shortCircuitExpression) {
            emitJavaRuntimeAliasesForExpression(js, shortCircuitExpression.left(), javaAliases);
            emitJavaRuntimeAliasesForExpression(js, shortCircuitExpression.right(), javaAliases);
            return;
        }
        if (expression instanceof QinIrFunctionLiteral functionLiteral) {
            if (functionLiteral.returnExpression() != null) {
                emitJavaRuntimeAliasesForExpression(js, functionLiteral.returnExpression(), javaAliases);
            }
            emitJavaRuntimeAliasesForStatements(js, functionLiteral.bodyStatements(), javaAliases);
            return;
        }
        if (expression instanceof QinIrForExpression forExpression) {
            for (QinIrLocalVariableDeclaration declaration : forExpression.initializerDeclarations()) {
                emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
            }
            for (QinIrExpression initializerExpression : forExpression.initializerExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, initializerExpression, javaAliases);
            }
            emitJavaRuntimeAliasesForExpression(js, forExpression.test(), javaAliases);
            for (QinIrExpression updateExpression : forExpression.updateExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, updateExpression, javaAliases);
            }
            for (QinIrLocalVariableDeclaration declaration : forExpression.bodyLocalDeclarations()) {
                emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
            }
            for (QinIrExpression bodyExpression : forExpression.bodyExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, bodyExpression, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrForEachExpression forEachExpression) {
            emitJavaRuntimeAliasesForExpression(js, forEachExpression.iterable(), javaAliases);
            for (QinIrLocalVariableDeclaration declaration : forEachExpression.bodyLocalDeclarations()) {
                emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
            }
            for (QinIrExpression bodyExpression : forEachExpression.bodyExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, bodyExpression, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrDoWhileExpression doWhileExpression) {
            for (QinIrLocalVariableDeclaration declaration : doWhileExpression.localDeclarations()) {
                emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
            }
            for (QinIrExpression bodyExpression : doWhileExpression.bodyExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, bodyExpression, javaAliases);
            }
            emitJavaRuntimeAliasesForExpression(js, doWhileExpression.test(), javaAliases);
            return;
        }
        if (expression instanceof QinIrWhileExpression whileExpression) {
            emitJavaRuntimeAliasesForExpression(js, whileExpression.test(), javaAliases);
            for (QinIrLocalVariableDeclaration declaration : whileExpression.localDeclarations()) {
                emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
            }
            for (QinIrExpression bodyExpression : whileExpression.bodyExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, bodyExpression, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrSwitchExpression switchExpression) {
            emitJavaRuntimeAliasesForExpression(js, switchExpression.discriminant(), javaAliases);
            for (QinIrSwitchCase switchCase : switchExpression.cases()) {
                emitJavaRuntimeAliasesForExpression(js, switchCase.test(), javaAliases);
                emitJavaRuntimeAliasesForStatements(js, switchCase.consequent(), javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrJavaClassLiteralExpression classLiteralExpression) {
            if (classLiteralExpression.binaryName() != null) {
                emitJavaRuntimeAlias(
                        js,
                        simpleClassName(classLiteralExpression.binaryName()),
                        classLiteralExpression.binaryName(),
                        javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrJavaNewExpression javaNewExpression) {
            if (!"java.lang.Object".equals(javaNewExpression.ownerBinaryName())) {
                emitJavaRuntimeAlias(
                        js,
                        javaNewExpression.classLocalName(),
                        javaNewExpression.ownerBinaryName(),
                        javaAliases);
            }
            for (QinIrExpression argument : javaNewExpression.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrJavaMethodReferenceExpression methodReferenceExpression) {
            if ("new".equals(methodReferenceExpression.methodName())
                    && javaArrayDimensions(methodReferenceExpression.ownerBinaryName()) > 0) {
                return;
            }
            emitJavaRuntimeAlias(
                    js,
                    methodReferenceExpression.classLocalName(),
                    methodReferenceExpression.ownerBinaryName(),
                    javaAliases);
            return;
        }
        if (expression instanceof QinIrBoundMethodReferenceExpression boundMethodReferenceExpression) {
            emitJavaRuntimeAliasesForExpression(js, boundMethodReferenceExpression.receiver(), javaAliases);
            return;
        }
        if (expression instanceof QinIrJavaInstanceofPatternExpression instanceofPatternExpression) {
            if (isJavaInterfaceInstanceofOwner(instanceofPatternExpression.ownerBinaryName())) {
                requireExternalJavaSdkRuntime("__qin_java_implements");
            }
            emitJavaRuntimeAlias(
                    js,
                    instanceofPatternExpression.classLocalName(),
                    instanceofPatternExpression.ownerBinaryName(),
                    javaAliases);
            emitJavaRuntimeAliasesForExpression(js, instanceofPatternExpression.value(), javaAliases);
            return;
        }
        if (expression instanceof QinIrJavaInstanceofExpression instanceofExpression) {
            if (isJavaInterfaceInstanceofOwner(instanceofExpression.ownerBinaryName())) {
                requireExternalJavaSdkRuntime("__qin_java_implements");
            }
            emitJavaRuntimeAlias(
                    js,
                    instanceofExpression.classLocalName(),
                    instanceofExpression.ownerBinaryName(),
                    javaAliases);
            emitJavaRuntimeAliasesForExpression(js, instanceofExpression.value(), javaAliases);
            return;
        }
        if (expression instanceof QinIrStaticMethodCallExpression staticMethodCallExpression) {
            emitJavaRuntimeAlias(
                    js,
                    staticMethodCallExpression.classLocalName(),
                    staticMethodCallExpression.ownerBinaryName(),
                    javaAliases);
            for (QinIrExpression argument : staticMethodCallExpression.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrInstanceMethodCallExpression instanceMethodCallExpression) {
            emitJavaRuntimeAliasesForExpression(js, instanceMethodCallExpression.receiver(), javaAliases);
            for (QinIrExpression argument : instanceMethodCallExpression.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrLetExpression letExpression) {
            for (QinIrLocalVariableDeclaration declaration : letExpression.localDeclarations()) {
                emitJavaRuntimeAliasesForExpression(js, declaration.initializer(), javaAliases);
            }
            for (QinIrExpression leadingExpression : letExpression.leadingExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, leadingExpression, javaAliases);
            }
            emitJavaRuntimeAliasesForExpression(js, letExpression.resultExpression(), javaAliases);
            return;
        }
        if (expression instanceof QinIrSequenceExpression sequenceExpression) {
            for (QinIrExpression leadingExpression : sequenceExpression.leadingExpressions()) {
                emitJavaRuntimeAliasesForExpression(js, leadingExpression, javaAliases);
            }
            emitJavaRuntimeAliasesForExpression(js, sequenceExpression.resultExpression(), javaAliases);
            return;
        }
        if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression) {
            for (QinIrExpression argument : builtinCallExpression.arguments()) {
                emitJavaRuntimeAliasesForExpression(js, argument, javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrObjectLiteral objectLiteral) {
            for (QinIrObjectProperty property : objectLiteral.properties()) {
                emitJavaRuntimeAliasesForExpression(js, property.value(), javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrMemberAccessExpression memberAccessExpression) {
            if ("System".equals(memberAccessExpression.objectName())
                    || "java.lang.System".equals(memberAccessExpression.objectName())) {
                emitJavaRuntimeAlias(js, "System", "java.lang.System", javaAliases);
            }
            if ("Boolean".equals(memberAccessExpression.objectName())
                    || "java.lang.Boolean".equals(memberAccessExpression.objectName())) {
                emitJavaRuntimeAlias(js, "Boolean", "java.lang.Boolean", javaAliases);
            }
            return;
        }
        if (expression instanceof QinIrPropertyAccessExpression propertyAccessExpression) {
            emitJavaRuntimeAliasesForExpression(js, propertyAccessExpression.receiver(), javaAliases);
            return;
        }
        if (expression instanceof QinIrElementAccessExpression elementAccessExpression) {
            emitJavaRuntimeAliasesForExpression(js, elementAccessExpression.receiver(), javaAliases);
            emitJavaRuntimeAliasesForExpression(js, elementAccessExpression.index(), javaAliases);
        }
    }

    private void emitJavaRuntimeAlias(
            StringBuilder js,
            String localName,
            String ownerBinaryName,
            Map<String, String> javaAliases) {
        if (isArrayBinaryName(ownerBinaryName)) {
            return;
        }
        if (isGeneratedClassOwner(ownerBinaryName)) {
            return;
        }
        if (externallyBoundJavaBinaryNames.contains(ownerBinaryName)) {
            return;
        }
        if (isExternalJavaInterfaceOwner(ownerBinaryName)) {
            return;
        }
        String aliasKey = localName + "\u0000" + ownerBinaryName;
        if (javaAliases.containsKey(aliasKey)) {
            return;
        }
        String aliasName = isJsIdentifier(localName) ? localName : null;
        switch (ownerBinaryName) {
            case "java.lang.Math" -> {
                if (aliasName != null && !"Math".equals(aliasName)) {
                    js.append("const ").append(aliasName).append(" = Math;\n");
                }
            }
            case "java.lang.StringBuilder" -> {
                emitJavaLangStringBuilderRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangStringBuilder");
            }
            case "java.lang.String" -> {
                emitJavaLangStringRuntime(js);
                if (!"String".equals(aliasName)) {
                    emitJavaAliasBinding(js, aliasName, "__QinJavaLangString");
                }
            }
            case "java.lang.Class" -> {
                requireExternalJavaSdkRuntime("__qin_java_class_info__");
                if (aliasName != null) {
                    js.append("const ")
                            .append(aliasName)
                            .append(" = __qin_java_class_info__(Object, { name: \"java.lang.Class\" });\n");
                }
            }
            case "java.lang.Boolean" -> {
                emitJavaLangBooleanRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangBoolean");
            }
            case "java.lang.Integer" -> {
                emitJavaLangIntegerRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangInteger");
            }
            case "java.lang.Number" -> {
                emitJavaLangNumberRuntime(js);
                if (!"Number".equals(aliasName)) {
                    emitJavaAliasBinding(js, aliasName, "__QinJavaLangNumber");
                }
            }
            case "java.lang.Double" -> {
                emitJavaLangDoubleRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangDouble");
            }
            case "java.lang.Long" -> {
                emitJavaLangLongRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangLong");
            }
            case "java.math.BigInteger" -> {
                emitJavaMathBigIntegerRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaMathBigInteger");
            }
            case "java.lang.Enum" -> {
                emitJavaLangEnumRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangEnum");
            }
            case "java.lang.Throwable" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangThrowable");
            }
            case "java.lang.Exception" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangException");
            }
            case "java.lang.RuntimeException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangRuntimeException");
            }
            case "java.lang.ReflectiveOperationException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangReflectiveOperationException");
            }
            case "java.lang.ClassNotFoundException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangClassNotFoundException");
            }
            case "java.lang.ClassCastException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangClassCastException");
            }
            case "java.lang.NoSuchMethodException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangNoSuchMethodException");
            }
            case "java.lang.reflect.Method" -> {
                requireExternalJavaSdkRuntime("__QinJavaLangReflectMethod");
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangReflectMethod");
            }
            case "java.lang.reflect.InvocationTargetException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangReflectInvocationTargetException");
            }
            case "java.lang.NumberFormatException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangNumberFormatException");
            }
            case "java.lang.UnsupportedOperationException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangUnsupportedOperationException");
            }
            case "java.lang.Error" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangError");
            }
            case "java.lang.StackOverflowError" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangStackOverflowError");
            }
            case "java.lang.IllegalArgumentException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangIllegalArgumentException");
            }
            case "java.lang.IllegalStateException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangIllegalStateException");
            }
            case "java.io.IOException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoIOException");
            }
            case "java.lang.System" -> {
                emitJavaLangSystemRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangSystem");
            }
            case "java.lang.Character" -> {
                emitJavaLangCharacterRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangCharacter");
            }
            case "java.io.File" -> {
                emitJavaIoFileRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoFile");
            }
            case "java.io.ByteArrayOutputStream" -> {
                emitJavaIoStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoByteArrayOutputStream");
            }
            case "java.io.ByteArrayInputStream" -> {
                emitJavaIoStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoByteArrayInputStream");
            }
            case "java.io.DataOutputStream" -> {
                emitJavaIoStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoDataOutputStream");
            }
            case "java.io.DataInputStream" -> {
                emitJavaIoStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoDataInputStream");
            }
            case "java.io.FileWriter" -> {
                emitJavaIoWriterRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoFileWriter");
            }
            case "java.io.BufferedWriter" -> {
                emitJavaIoWriterRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaIoBufferedWriter");
            }
            case "java.nio.file.Path" -> {
                emitJavaNioFileRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaNioFilePath");
            }
            case "java.nio.file.Paths" -> {
                emitJavaNioFileRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaNioFilePaths");
            }
            case "java.nio.file.Files" -> {
                emitJavaNioFileRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaNioFileFiles");
            }
            case "java.nio.charset.StandardCharsets" -> {
                emitJavaNioCharsetRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaNioCharsetStandardCharsets");
            }
            case "java.time.LocalDateTime" -> {
                emitJavaTimeRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaTimeLocalDateTime");
            }
            case "java.time.format.DateTimeFormatter" -> {
                emitJavaTimeRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaTimeFormatDateTimeFormatter");
            }
            case "java.util.List" -> {
                emitJavaUtilListRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilList");
            }
            case "java.util.Set" -> {
                emitJavaUtilSetRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilSet");
            }
            case "java.util.Arrays" -> {
                emitJavaUtilArraysRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilArrays");
            }
            case "java.util.Collections" -> {
                emitJavaUtilCollectionsRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilCollections");
            }
            case "java.util.ArrayList" -> {
                emitJavaUtilArrayListRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilArrayList");
            }
            case "java.util.ArrayDeque" -> {
                emitJavaUtilArrayDequeRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilArrayDeque");
            }
            case "java.util.HashSet", "java.util.LinkedHashSet" -> {
                emitJavaUtilHashSetRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilHashSet");
            }
            case "java.util.TreeSet", "java.util.SortedSet", "java.util.NavigableSet" -> {
                emitJavaUtilTreeSetRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilTreeSet");
            }
            case "java.util.Map",
                    "java.util.HashMap", "java.util.LinkedHashMap",
                    "java.util.TreeMap", "java.util.SortedMap", "java.util.NavigableMap",
                    "java.util.concurrent.ConcurrentHashMap", "java.util.concurrent.ConcurrentMap" -> {
                emitJavaUtilHashMapRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilHashMap");
            }
            case "java.util.IdentityHashMap" -> {
                emitJavaUtilIdentityHashMapRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilIdentityHashMap");
            }
            case "java.util.Objects" -> {
                emitJavaUtilObjectsRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilObjects");
            }
            case "java.util.Optional" -> {
                emitJavaUtilOptionalRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilOptional");
            }
            case "java.util.Comparator" -> {
                emitJavaUtilStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilComparator");
            }
            case "java.util.stream.Stream" -> {
                emitJavaUtilStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilStream");
            }
            case "java.util.stream.Collectors" -> {
                emitJavaUtilStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilStreamCollectors");
            }
            case "java.util.regex.Pattern" -> {
                emitJavaUtilRegexRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilRegexPattern");
            }
            case "java.util.regex.Matcher" -> {
                emitJavaUtilRegexRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilRegexMatcher");
            }
            case "java.util.concurrent.atomic.AtomicLong" -> {
                emitJavaUtilConcurrentAtomicLongRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilConcurrentAtomicLong");
            }
            case "com.subhuti.parser.SubhutiCompileOnlyDsl" -> {
                emitSubhutiCompileOnlyDslRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinSubhutiCompileOnlyDsl");
            }
            case "java.util.zip.GZIPOutputStream" -> {
                emitJavaIoStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilZipGZIPOutputStream");
            }
            case "java.util.zip.GZIPInputStream" -> {
                emitJavaIoStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilZipGZIPInputStream");
            }
            case "java.util.Base64" -> {
                emitJavaIoStreamRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilBase64");
            }
            case "java.security.MessageDigest" -> {
                emitJavaSecurityDigestRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaSecurityMessageDigest");
            }
            case "java.util.HexFormat" -> {
                emitJavaSecurityDigestRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaUtilHexFormat");
            }
            case "java.security.NoSuchAlgorithmException" -> {
                emitJavaLangExceptionRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinJavaLangException");
            }
            case "com.github.benmanes.caffeine.cache.Caffeine" -> {
                emitCaffeineRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinCaffeine");
            }
            case "com.github.benmanes.caffeine.cache.Cache" -> {
                emitCaffeineRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinCaffeineCache");
            }
            case "com.github.benmanes.caffeine.cache.RemovalCause" -> {
                emitCaffeineRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinCaffeineRemovalCause");
            }
            case "org.slf4j.LoggerFactory" -> {
                emitSlf4jRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinSlf4jLoggerFactory");
            }
            case "org.slf4j.Logger" -> {
                emitSlf4jRuntime(js);
                emitJavaAliasBinding(js, aliasName, "__QinSlf4jLogger");
            }
            default -> {
                Class<?> ownerClass = loadJavaOwner(ownerBinaryName);
                if (!ownerClass.isRecord()) {
                    throw new IllegalArgumentException(
                            "JS backend does not support Java interop owner yet: " + ownerBinaryName);
                }
                String recordReference = jsClassReference(ownerClass.getName());
                emitJavaRecordRuntime(js, recordReference, ownerClass);
                emitJavaAliasBinding(js, aliasName, recordReference);
            }
        }
        javaAliases.put(aliasKey, ownerBinaryName);
    }

    private void emitJavaAliasBinding(StringBuilder js, String aliasName, String runtimeReference) {
        if (aliasName != null && !aliasName.equals(runtimeReference)) {
            js.append("const ").append(aliasName).append(" = ").append(runtimeReference).append(";\n");
        }
    }

    private void requireExternalJavaSdkRuntime(String name) {
        if ("Math".equals(name)) {
            return;
        }
        if (externalJavaSdkRuntime) {
            externalJavaSdkRuntimeImports.add(name);
            if ("__QinJavaUtilArrayList".equals(name) || "__QinJavaUtilList".equals(name)) {
                externalJavaSdkRuntimeImports.add("__QinJavaUtilUnmodifiableList");
            }
            if ("__QinJavaUtilArrayDeque".equals(name)) {
                externalJavaSdkRuntimeImports.add("__QinJavaUtilArrayList");
                externalJavaSdkRuntimeImports.add("__QinJavaUtilStream");
                externalJavaSdkRuntimeImports.add("__qin_java_hash_key_equals__");
            }
            if ("__QinJavaUtilHashSet".equals(name) || "__QinJavaUtilSet".equals(name)) {
                externalJavaSdkRuntimeImports.add("__QinJavaUtilUnmodifiableSet");
            }
            if ("__QinJavaUtilTreeSet".equals(name)) {
                externalJavaSdkRuntimeImports.add("__QinJavaUtilUnmodifiableSet");
            }
            if ("__QinJavaUtilHashMap".equals(name)
                    || "__QinJavaUtilIdentityHashMap".equals(name)
                    || "__QinJavaUtilCollections".equals(name)) {
                externalJavaSdkRuntimeImports.add("__QinJavaUtilUnmodifiableMap");
            }
        }
    }

    private void requireExternalJavaSdkRuntime(String... names) {
        if (!externalJavaSdkRuntime) {
            return;
        }
        for (String name : names) {
            externalJavaSdkRuntimeImports.add(name);
        }
    }

    private String externalJavaSdkImportStatement() {
        Set<String> sdkImports = new LinkedHashSet<>();
        Set<String> toolingImports = new LinkedHashSet<>();
        for (String runtimeImport : externalJavaSdkRuntimeImports) {
            if (isJavaSdkToolingRuntimeImport(runtimeImport)) {
                toolingImports.add(runtimeImport);
            } else {
                sdkImports.add(runtimeImport);
            }
        }
        StringBuilder imports = new StringBuilder();
        if (!sdkImports.isEmpty()) {
            imports.append("import { ").append(String.join(", ", sdkImports))
                    .append(" } from \"").append(JAVA_SDK_JS_PACKAGE).append("\";\n");
        }
        if (!toolingImports.isEmpty()) {
            imports.append("import { ").append(String.join(", ", toolingImports))
                    .append(" } from \"").append(JAVA_SDK_TOOLING_JS_PACKAGE).append("\";\n");
        }
        if (imports.length() > 0) {
            imports.append('\n');
        }
        return imports.toString();
    }

    private boolean isJavaSdkToolingRuntimeImport(String name) {
        return "__qin_subhuti_rule_cache_key".equals(name)
                || "__QinJavaIoFile".equals(name)
                || "__QinJavaNioFilePath".equals(name)
                || "__QinJavaNioFilePaths".equals(name)
                || "__QinJavaNioFileFiles".equals(name)
                || "__QinJavaIoFileWriter".equals(name)
                || "__QinJavaIoBufferedWriter".equals(name);
    }

    private boolean isJsIdentifier(String value) {
        return value != null && value.matches("[A-Za-z_$][A-Za-z0-9_$]*");
    }

    private boolean emitTypeAnnotations() {
        return options.emitTypeAnnotations();
    }

    private void emitAnyTypeAnnotation(StringBuilder js) {
        if (emitTypeAnnotations()) {
            js.append(": any");
        }
    }

    private void emitLocalTypeAnnotation(StringBuilder js, QinIrTypeRef type) {
        if (type == null) {
            emitAnyTypeAnnotation(js);
        } else {
            emitTypeAnnotation(js, type);
        }
    }

    private void emitTypeAnnotation(StringBuilder js, QinIrTypeRef type) {
        if (emitTypeAnnotations()) {
            js.append(": ").append(tsTypeName(type));
        }
    }

    private void emitMethodReturnTypeAnnotation(StringBuilder js, QinIrTypeRef type) {
        if (!emitTypeAnnotations()) {
            return;
        }
        if (type != null && type.kind() == QinIrTypeKind.VOID) {
            js.append(": void");
            return;
        }
        emitTypeAnnotation(js, type);
    }

    private void emitNullableTypeAnnotation(StringBuilder js, QinIrTypeRef type) {
        if (!emitTypeAnnotations()) {
            return;
        }
        String typeName = tsTypeName(type);
        js.append(": ");
        if ("any".equals(typeName) || typeName.contains("null")) {
            js.append(typeName);
        } else {
            js.append(typeName).append(" | null");
        }
    }

    private String tsTypeName(QinIrTypeRef type) {
        if (type == null) {
            return "any";
        }
        return switch (type.kind()) {
            case VOID -> "any";
            case BOOLEAN -> "boolean";
            case INT, DOUBLE -> "number";
            case STRING -> "string";
            case CLASS -> tsClassTypeName(type);
        };
    }

    private String tsClassTypeName(QinIrTypeRef type) {
        String binaryName = type.binaryName();
        if (binaryName == null || binaryName.isBlank()) {
            return "any";
        }
        if (binaryName.startsWith("[")) {
            return tsArrayTypeName(binaryName);
        }
        if (String.class.getName().equals(binaryName)) {
            return "string";
        }
        if (Class.class.getName().equals(binaryName)) {
            return "__QinJavaLangClass";
        }
        if (Object.class.getName().equals(binaryName)) {
            return "any";
        }
        if (Boolean.class.getName().equals(binaryName)) {
            return "boolean | null";
        }
        if (Integer.class.getName().equals(binaryName)
                || Long.class.getName().equals(binaryName)
                || Double.class.getName().equals(binaryName)
                || Number.class.getName().equals(binaryName)) {
            return "number | null";
        }
        String javaIterableType = javaSdkIterableTypeName(type);
        if (javaIterableType != null) {
            return javaIterableType;
        }
        String javaListType = javaSdkListTypeName(type);
        if (javaListType != null) {
            return javaListType;
        }
        String javaDequeType = javaSdkDequeTypeName(type);
        if (javaDequeType != null) {
            return javaDequeType;
        }
        String javaSetType = javaSdkSetTypeName(type);
        if (javaSetType != null) {
            return javaSetType;
        }
        String javaMapType = javaSdkMapTypeName(type);
        if (javaMapType != null) {
            return javaMapType;
        }
        String javaMapEntryType = javaSdkMapEntryTypeName(type);
        if (javaMapEntryType != null) {
            return javaMapEntryType;
        }
        String javaFunctionalInterfaceType = javaFunctionalInterfaceTypeName(binaryName);
        if (javaFunctionalInterfaceType != null) {
            return javaFunctionalInterfaceType;
        }
        String javaStreamType = javaSdkStreamTypeName(type);
        if (javaStreamType != null) {
            return javaStreamType;
        }
        String javaSdkObjectType = javaSdkObjectTypeName(binaryName);
        if (javaSdkObjectType != null) {
            return javaSdkObjectType;
        }
        if (Number.class.isAssignableFrom(loadClassOrObject(binaryName))) {
            return "number";
        }
        if (isGeneratedClassOwner(binaryName) || generatedClassesByBinaryName.containsKey(binaryName)) {
            return jsClassReference(binaryName);
        }
        return "any";
    }

    private String javaSdkIterableTypeName(QinIrTypeRef type) {
        if (!"java.lang.Iterable".equals(type.binaryName())) {
            return null;
        }
        if (type.typeArguments() == null || type.typeArguments().isEmpty()) {
            return "Iterable<any>";
        }
        String elementTypeName = tsTypeName(type.typeArguments().get(0));
        return "any".equals(elementTypeName)
                ? "Iterable<any>"
                : "Iterable<" + elementTypeName + ">";
    }

    private String javaSdkListTypeName(QinIrTypeRef type) {
        String binaryName = type.binaryName();
        if (!"java.util.List".equals(binaryName)
                && !"java.util.ArrayList".equals(binaryName)
                && !"java.util.Collection".equals(binaryName)) {
            return null;
        }
        String runtimeTypeName = "__QinJavaUtilList";
        if (type.typeArguments() == null || type.typeArguments().isEmpty()) {
            return runtimeTypeName;
        }
        String elementTypeName = tsTypeName(type.typeArguments().get(0));
        return "any".equals(elementTypeName)
                ? runtimeTypeName
                : runtimeTypeName + "<" + elementTypeName + ">";
    }

    private String javaSdkDequeTypeName(QinIrTypeRef type) {
        String binaryName = type.binaryName();
        if (!"java.util.Deque".equals(binaryName)
                && !"java.util.ArrayDeque".equals(binaryName)) {
            return null;
        }
        String runtimeTypeName = "__QinJavaUtilArrayDeque";
        if (type.typeArguments() == null || type.typeArguments().isEmpty()) {
            return runtimeTypeName;
        }
        String elementTypeName = tsTypeName(type.typeArguments().get(0));
        return "any".equals(elementTypeName)
                ? runtimeTypeName
                : runtimeTypeName + "<" + elementTypeName + ">";
    }

    private String javaSdkSetTypeName(QinIrTypeRef type) {
        String binaryName = type.binaryName();
        if (!"java.util.Set".equals(binaryName)
                && !"java.util.HashSet".equals(binaryName)
                && !"java.util.LinkedHashSet".equals(binaryName)) {
            return null;
        }
        String runtimeTypeName = "java.util.Set".equals(binaryName)
                ? "__QinJavaUtilSet"
                : "__QinJavaUtilHashSet";
        if (type.typeArguments() == null || type.typeArguments().isEmpty()) {
            return runtimeTypeName;
        }
        String elementTypeName = tsTypeName(type.typeArguments().get(0));
        return "any".equals(elementTypeName)
                ? runtimeTypeName
                : runtimeTypeName + "<" + elementTypeName + ">";
    }

    private String javaSdkMapTypeName(QinIrTypeRef type) {
        String binaryName = type.binaryName();
        if (!"java.util.Map".equals(binaryName)
                && !"java.util.HashMap".equals(binaryName)
                && !"java.util.LinkedHashMap".equals(binaryName)
                && !"java.util.IdentityHashMap".equals(binaryName)
                && !"java.util.concurrent.ConcurrentHashMap".equals(binaryName)
                && !"java.util.concurrent.ConcurrentMap".equals(binaryName)) {
            return null;
        }
        String runtimeTypeName = "__QinJavaUtilHashMap";
        if (type.typeArguments() == null || type.typeArguments().isEmpty()) {
            return runtimeTypeName;
        }
        String keyTypeName = tsTypeName(type.typeArguments().get(0));
        if (type.typeArguments().size() < 2) {
            return "any".equals(keyTypeName)
                    ? runtimeTypeName
                    : runtimeTypeName + "<" + keyTypeName + ", any>";
        }
        String valueTypeName = tsTypeName(type.typeArguments().get(1));
        return "any".equals(keyTypeName) && "any".equals(valueTypeName)
                ? runtimeTypeName
                : runtimeTypeName + "<" + keyTypeName + ", " + valueTypeName + ">";
    }

    private String javaSdkMapEntryTypeName(QinIrTypeRef type) {
        String binaryName = type.binaryName();
        if (!"java.util.Map$Entry".equals(binaryName)
                && !"java.util.Map.Entry".equals(binaryName)) {
            return null;
        }
        String runtimeTypeName = "__QinJavaUtilMapEntry";
        if (type.typeArguments() == null || type.typeArguments().isEmpty()) {
            return runtimeTypeName;
        }
        String keyTypeName = tsTypeName(type.typeArguments().get(0));
        if (type.typeArguments().size() < 2) {
            return "any".equals(keyTypeName)
                    ? runtimeTypeName
                    : runtimeTypeName + "<" + keyTypeName + ", any>";
        }
        String valueTypeName = tsTypeName(type.typeArguments().get(1));
        return "any".equals(keyTypeName) && "any".equals(valueTypeName)
                ? runtimeTypeName
                : runtimeTypeName + "<" + keyTypeName + ", " + valueTypeName + ">";
    }

    private String javaSdkStreamTypeName(QinIrTypeRef type) {
        String binaryName = type.binaryName();
        if (!"java.util.stream.Stream".equals(binaryName)) {
            return null;
        }
        String runtimeTypeName = "__QinJavaUtilStream";
        if (type.typeArguments() == null || type.typeArguments().isEmpty()) {
            return runtimeTypeName;
        }
        String elementTypeName = tsTypeName(type.typeArguments().get(0));
        return "any".equals(elementTypeName)
                ? runtimeTypeName
                : runtimeTypeName + "<" + elementTypeName + ">";
    }

    private String javaFunctionalInterfaceTypeName(String binaryName) {
        return switch (binaryName) {
            case "java.lang.Runnable" -> "QinJavaRunnable";
            case "java.util.Comparator" -> "QinJavaComparator";
            case "java.util.concurrent.Callable" -> "QinJavaCallable";
            case "java.util.function.BiConsumer" -> "QinJavaBiConsumer";
            case "java.util.function.BiFunction" -> "QinJavaBiFunction";
            case "java.util.function.BiPredicate" -> "QinJavaBiPredicate";
            case "java.util.function.Predicate" -> "QinJavaPredicate";
            case "java.util.function.Function" -> "QinJavaFunction";
            case "java.util.function.Consumer" -> "QinJavaConsumer";
            case "java.util.function.Supplier" -> "QinJavaSupplier";
            case "java.util.function.UnaryOperator" -> "QinJavaFunction";
            default -> null;
        };
    }

    private String javaSdkObjectTypeName(String binaryName) {
        String runtimeOwner = switch (binaryName) {
            case "java.lang.Throwable" -> "__QinJavaLangThrowable";
            case "java.lang.Exception" -> "__QinJavaLangException";
            case "java.lang.RuntimeException" -> "__QinJavaLangRuntimeException";
            case "java.lang.ReflectiveOperationException" -> "__QinJavaLangReflectiveOperationException";
            case "java.lang.ClassNotFoundException" -> "__QinJavaLangClassNotFoundException";
            case "java.lang.ClassCastException" -> "__QinJavaLangClassCastException";
            case "java.lang.NoSuchMethodException" -> "__QinJavaLangNoSuchMethodException";
            case "java.lang.reflect.Method" -> "__QinJavaLangReflectMethod";
            case "java.lang.reflect.InvocationTargetException" -> "__QinJavaLangReflectInvocationTargetException";
            case "java.lang.NumberFormatException" -> "__QinJavaLangNumberFormatException";
            case "java.lang.UnsupportedOperationException" -> "__QinJavaLangUnsupportedOperationException";
            case "java.lang.Error" -> "__QinJavaLangError";
            case "java.lang.StackOverflowError" -> "__QinJavaLangStackOverflowError";
            case "java.lang.IllegalArgumentException" -> "__QinJavaLangIllegalArgumentException";
            case "java.lang.IllegalStateException" -> "__QinJavaLangIllegalStateException";
            case "java.io.IOException" -> "__QinJavaIoIOException";
            case "java.lang.StringBuilder" -> "__QinJavaLangStringBuilder";
            case "java.io.File" -> "__QinJavaIoFile";
            case "java.io.ByteArrayOutputStream" -> "__QinJavaIoByteArrayOutputStream";
            case "java.io.ByteArrayInputStream" -> "__QinJavaIoByteArrayInputStream";
            case "java.io.DataOutputStream" -> "__QinJavaIoDataOutputStream";
            case "java.io.DataInputStream" -> "__QinJavaIoDataInputStream";
            case "java.io.FileWriter" -> "__QinJavaIoFileWriter";
            case "java.io.BufferedWriter" -> "__QinJavaIoBufferedWriter";
            case "java.nio.file.Path" -> "__QinJavaNioFilePath";
            case "java.time.LocalDateTime" -> "__QinJavaTimeLocalDateTime";
            case "java.time.format.DateTimeFormatter" -> "__QinJavaTimeFormatDateTimeFormatter";
            case "java.util.regex.Pattern" -> "__QinJavaUtilRegexPattern";
            case "java.util.regex.Matcher" -> "__QinJavaUtilRegexMatcher";
            case "java.util.concurrent.atomic.AtomicLong" -> "__QinJavaUtilConcurrentAtomicLong";
            default -> null;
        };
        if (runtimeOwner != null) {
            requireExternalJavaSdkRuntime(runtimeOwner);
        }
        return runtimeOwner;
    }

    private Class<?> loadClassOrObject(String binaryName) {
        try {
            return Class.forName(binaryName);
        } catch (Throwable ignored) {
            return Object.class;
        }
    }

    private String tsArrayTypeName(String binaryName) {
        QinIrTypeRef element = varargsElementType(QinIrTypeRef.classType(binaryName));
        String elementType = tsTypeName(element);
        return "any".equals(elementType) ? "any[]" : elementType + "[]";
    }

    private String declareBindingName(String sourceName) {
        String alias = jsIdentifier(sourceName);
        bindingAliases.put(sourceName, alias);
        return alias;
    }

    private String jsBindingName(String sourceName) {
        return bindingAliases.getOrDefault(sourceName, jsIdentifier(sourceName));
    }

    private String jsJavaFieldName(String sourceName) {
        return "__qin_field_" + jsIdentifier(sourceName);
    }

    private String jsCurrentJavaFieldName(String sourceName) {
        return currentJavaFieldAliases.getOrDefault(sourceName, sourceName);
    }

    private String jsJavaMethodName(String sourceName) {
        return jsMemberIdentifier(sourceName);
    }

    private String jsIdentifier(String sourceName) {
        return jsIdentifier(sourceName, true);
    }

    private String jsMemberIdentifier(String sourceName) {
        return jsIdentifier(sourceName, false);
    }

    private String jsIdentifier(String sourceName, boolean escapeReservedWord) {
        String value = sourceName == null || sourceName.isBlank() ? "__qin_empty" : sourceName;
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            boolean valid = i == 0
                    ? (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || ch == '_' || ch == '$'
                    : (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')
                    || (ch >= '0' && ch <= '9') || ch == '_' || ch == '$';
            result.append(valid ? ch : '_');
        }
        String candidate = result.toString();
        if (candidate.isBlank()
                || Character.isDigit(candidate.charAt(0))
                || (escapeReservedWord && isJsReservedWord(candidate))) {
            candidate = "__qin_" + candidate;
        }
        return candidate;
    }

    private boolean isJsReservedWord(String value) {
        return Set.of(
                "arguments",
                "await", "break", "case", "catch", "class", "const", "continue", "debugger", "default", "delete",
                "do", "else", "export", "extends", "finally", "for", "function", "if", "import", "in",
                "instanceof", "let", "new", "return", "super", "switch", "this", "throw", "try", "typeof",
                "var", "void", "while", "with", "yield")
                .contains(value);
    }

    private void emitJavaRecordRuntime(StringBuilder js, String localName, Class<?> ownerClass) {
        if (js.indexOf("class " + localName + " ") >= 0) {
            return;
        }
        RecordComponent[] components = ownerClass.getRecordComponents();
        js.append("class ").append(localName).append(" {\n");
        js.append("  constructor(");
        for (int i = 0; i < components.length; i++) {
            js.append("__recordValue").append(i);
            if (i < components.length - 1) {
                js.append(", ");
            }
        }
        js.append(") {\n");
        for (int i = 0; i < components.length; i++) {
            js.append("    this.__").append(components[i].getName()).append(" = __recordValue").append(i).append(";\n");
        }
        js.append("  }\n");
        for (RecordComponent component : components) {
            js.append("  [\"").append(escapeJs(component.getName())).append("\"]() { return this.__")
                    .append(component.getName())
                    .append("; }\n");
        }
        js.append("}\n");
        js.append(localName)
                .append(".__qinJavaRecordClass = \"")
                .append(escapeJs(ownerClass.getName()))
                .append("\";\n");
        js.append(localName).append(".prototype.__qinJavaRecordClass = ")
                .append(localName)
                .append(".__qinJavaRecordClass;\n");
        emitJavaRecordInterfaceMetadata(js, localName, ownerClass);
        emitJavaRecordStaticFields(js, localName, ownerClass, components);
    }

    private boolean ensureJavaRecordRuntime(StringBuilder js, String ownerBinaryName) {
        if (ownerBinaryName == null
                || isGeneratedClassOwner(ownerBinaryName)
                || externallyBoundJavaBinaryNames.contains(ownerBinaryName)) {
            return false;
        }
        Class<?> ownerClass = loadJavaOwnerIfAvailable(ownerBinaryName);
        if (ownerClass == null || !ownerClass.isRecord()) {
            return false;
        }
        emitJavaRecordRuntime(js, jsClassReference(ownerBinaryName), ownerClass);
        return true;
    }

    private void emitJavaRecordInterfaceMetadata(StringBuilder js, String localName, Class<?> ownerClass) {
        Set<String> interfaceNames = new LinkedHashSet<>();
        collectJavaInterfaceNames(ownerClass, interfaceNames);
        if (interfaceNames.isEmpty()) {
            return;
        }
        js.append(localName).append(".__qin_java_interfaces = [");
        int index = 0;
        for (String interfaceName : interfaceNames) {
            if (index++ > 0) {
                js.append(", ");
            }
            js.append("\"").append(escapeJs(interfaceName)).append("\"");
        }
        js.append("];\n");
    }

    private void collectJavaInterfaceNames(Class<?> ownerClass, Set<String> interfaceNames) {
        if (ownerClass == null || ownerClass == Object.class) {
            return;
        }
        for (Class<?> interfaceClass : ownerClass.getInterfaces()) {
            collectJavaInterfaceName(interfaceClass, interfaceNames);
        }
        collectJavaInterfaceNames(ownerClass.getSuperclass(), interfaceNames);
    }

    private void collectJavaInterfaceName(Class<?> interfaceClass, Set<String> interfaceNames) {
        if (interfaceClass == null) {
            return;
        }
        interfaceNames.add(interfaceClass.getName());
        for (Class<?> parentInterface : interfaceClass.getInterfaces()) {
            collectJavaInterfaceName(parentInterface, interfaceNames);
        }
    }

    private void emitJavaRecordStaticFields(
            StringBuilder js,
            String localName,
            Class<?> ownerClass,
            RecordComponent[] components) {
        for (Field field : ownerClass.getFields()) {
            int modifiers = field.getModifiers();
            if (!Modifier.isStatic(modifiers) || field.getType() != ownerClass) {
                continue;
            }
            try {
                Object value = field.get(null);
                js.append(localName).append(".").append(field.getName()).append(" = new ")
                        .append(localName)
                        .append("(");
                for (int i = 0; i < components.length; i++) {
                    Object componentValue = components[i].getAccessor().invoke(value);
                    emitJavaRecordLiteralValue(js, componentValue);
                    if (i < components.length - 1) {
                        js.append(", ");
                    }
                }
                js.append(");\n");
            } catch (ReflectiveOperationException e) {
                throw new IllegalArgumentException(
                        "Could not emit Java record static field: " + ownerClass.getName() + "." + field.getName(), e);
            }
        }
    }

    private void emitJavaRecordLiteralValue(StringBuilder js, Object value) {
        if (value == null) {
            js.append("null");
            return;
        }
        if (value instanceof Boolean || value instanceof Number) {
            js.append(value);
            return;
        }
        if (value instanceof String text) {
            js.append("\"").append(escapeJs(text)).append("\"");
            return;
        }
        throw new IllegalArgumentException("Unsupported Java record static literal value: " + value.getClass().getName());
    }

    private void emitSubhutiCompileOnlyDslRuntime(StringBuilder js) {
        if (js.indexOf("const __QinSubhutiCompileOnlyDsl") >= 0) {
            return;
        }
        js.append("""
                const __QinSubhutiCompileOnlyDsl = {
                  __fail(name) {
                    throw new Error("SubhutiCompileOnlyDsl." + name + " is compile-time-only and cannot execute at runtime");
                  },
                  Or(..._args) { return this.__fail("Or"); },
                  Option(..._args) { return this.__fail("Option"); },
                  Many(..._args) { return this.__fail("Many"); },
                  AtLeastOne(..._args) { return this.__fail("AtLeastOne"); },
                  gate(..._args) { return this.__fail("gate"); }
                };
                """);
    }

    private void emitJavaLangStringRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangString");
            return;
        }
        if (js.indexOf("const __QinJavaLangString") >= 0) {
            return;
        }
        js.append("""
                const __QinJavaLangString = {
                  __hashCode(value) {
                    const text = String(value);
                    let hash = 0;
                    for (let index = 0; index < text.length; index++) {
                      hash = ((hash * 31) + text.charCodeAt(index)) | 0;
                    }
                    return hash;
                  },
                  __objectMethod(value, methodName) {
                    if (value == null) {
                      throw new Error("NullPointerException: " + methodName + "()");
                    }
                    if (typeof value !== "object" && typeof value !== "function") {
                      return null;
                    }
                    const method = value[methodName];
                    if (typeof method === "function") {
                      return method.bind(value);
                    }
                    return null;
                  },
                  length(value) {
                    if (value == null) {
                      throw new Error("NullPointerException: length()");
                    }
                    if (typeof value.length === "function") {
                      return value.length();
                    }
                    if (typeof value.length === "number") {
                      return value.length;
                    }
                    return String(value).length;
                  },
                  equals(left, right) {
                    const method = this.__objectMethod(left, "equals");
                    if (method != null) {
                      return method(right) === true;
                    }
                    return String(left) === String(right);
                  },
                  contains(value, part) {
                    const method = this.__objectMethod(value, "contains");
                    if (method != null) {
                      return method(part) === true;
                    }
                    return String(value).includes(String(part));
                  },
                  isEmpty(value) {
                    const method = this.__objectMethod(value, "isEmpty");
                    if (method != null) {
                      return method() === true;
                    }
                    return String(value).length === 0;
                  },
                  isBlank(value) {
                    const method = this.__objectMethod(value, "isBlank");
                    if (method != null) {
                      return method() === true;
                    }
                    return String(value).trim().length === 0;
                  },
                  hashCode(value) {
                    const method = this.__objectMethod(value, "hashCode");
                    if (method != null) {
                      return method();
                    }
                    return this.__hashCode(value);
                  },
                  regionMatches(value, ...args) {
                    const ignoreCase = args.length === 5 ? args[0] === true : false;
                    const offsetBase = args.length === 5 ? 1 : 0;
                    const toffset = Number(args[offsetBase]);
                    const other = String(args[offsetBase + 1]);
                    const ooffset = Number(args[offsetBase + 2]);
                    const length = Number(args[offsetBase + 3]);
                    const text = String(value);
                    if (args.length !== 4 && args.length !== 5) {
                      return false;
                    }
                    if (toffset < 0 || ooffset < 0 || length < 0) {
                      return false;
                    }
                    if (toffset + length > text.length || ooffset + length > other.length) {
                      return false;
                    }
                    let left = text.slice(toffset, toffset + length);
                    let right = other.slice(ooffset, ooffset + length);
                    if (ignoreCase) {
                      left = left.toLowerCase();
                      right = right.toLowerCase();
                    }
                    return left === right;
                  },
                  startsWith(value, prefix) {
                    return String(value).startsWith(String(prefix));
                  },
                  endsWith(value, suffix) {
                    return String(value).endsWith(String(suffix));
                  },
                  charAt(value, index) {
                    return String(value).charAt(Number(index));
                  },
                  substring(value, start, end) {
                    return String(value).substring(Number(start), end == null ? String(value).length : Number(end));
                  },
                  getBytes(value, _charset) {
                    const text = String(value);
                    if (typeof TextEncoder !== "undefined") {
                      return Array.from(new TextEncoder().encode(text));
                    }
                    const bufferCtor = globalThis.Buffer;
                    if (typeof bufferCtor !== "undefined" && typeof bufferCtor.from === "function") {
                      return Array.from(bufferCtor.from(text, "utf8"));
                    }
                    return Array.from(text).map((ch) => ch.charCodeAt(0) & 0xff);
                  },
                  format(formatText, ...values) {
                    let valueIndex = 0;
                    return ("" + formatText).replace(new RegExp("%([csd])", "g"), (_match, kind) => {
                      const value = values[valueIndex++];
                      if (kind === "c") {
                        if (typeof value === "number") {
                          return String.fromCharCode(value);
                        }
                        return ("" + value).charAt(0);
                      }
                      if (kind === "d") {
                        return "" + Math.trunc(value - 0);
                      }
                      return "" + value;
                    });
                  }
                };
                """);
    }

    private void emitJavaLangBooleanRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangBoolean");
            return;
        }
        if (js.indexOf("const __QinJavaLangBoolean") >= 0) {
            return;
        }
        js.append("""
                const __QinJavaLangBoolean = {
                  TRUE: Object.freeze({
                    equals(value) { return value === true || (value != null && typeof value.valueOf === "function" && value.valueOf() === true); },
                    valueOf() { return true; },
                    toString() { return "true"; }
                  }),
                  FALSE: Object.freeze({
                    equals(value) { return value === false || (value != null && typeof value.valueOf === "function" && value.valueOf() === false); },
                    valueOf() { return false; },
                    toString() { return "false"; }
                  }),
                  valueOf(value) {
                    return value === true || String(value).toLowerCase() === "true";
                  },
                  parseBoolean(value) {
                    return String(value).toLowerCase() === "true";
                  },
                  getBoolean(name) {
                    const key = String(name);
                    const properties = globalThis.__qinJavaSystemProperties;
                    const value = properties == null
                      ? null
                      : (typeof properties.get === "function" ? properties.get(key) : properties[key]);
                    return __QinJavaLangBoolean.parseBoolean(value);
                  }
                };
                """);
    }

    private void emitSlf4jRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinSlf4jLogger", "__QinSlf4jLoggerFactory");
            return;
        }
        if (js.indexOf("const __QinSlf4jLoggerFactory") >= 0) {
            return;
        }
        js.append("""
                const __QinSlf4jLogger = {
                  warn(_message, ..._args) { return null; },
                  info(_message, ..._args) { return null; },
                  debug(_message, ..._args) { return null; },
                  error(_message, ..._args) { return null; },
                  trace(_message, ..._args) { return null; }
                };
                const __QinSlf4jLoggerFactory = {
                  getLogger(_owner) { return __QinSlf4jLogger; }
                };
                """);
    }

    private void emitJavaLangCharacterRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangCharacter");
            return;
        }
        if (js.indexOf("const __QinJavaLangCharacter") >= 0) {
            return;
        }
        js.append("""
                const __QinJavaLangCharacter = {
                  charCount(value) { const codePoint = Number(value); return codePoint >= 0x10000 && codePoint <= 0x10FFFF ? 2 : 1; },
                  isWhitespace(value) { return /\\s/u.test(__QinJavaLangCharacter.__char(value)); },
                  isLetter(value) { return /\\p{L}/u.test(__QinJavaLangCharacter.__char(value)); },
                  isLetterOrDigit(value) { return /[\\p{L}\\p{N}]/u.test(__QinJavaLangCharacter.__char(value)); },
                  isJavaIdentifierStart(value) { return /[$_\\p{L}]/u.test(__QinJavaLangCharacter.__char(value)); },
                  toUpperCase(value) { return __QinJavaLangCharacter.__char(value).toUpperCase(); },
                  toLowerCase(value) { return __QinJavaLangCharacter.__char(value).toLowerCase(); },
                  __char(value) {
                    return typeof value === "number" ? String.fromCodePoint(value) : String(value).charAt(0);
                  }
                };
                """);
    }

    private void emitJavaLangIntegerRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangInteger");
            return;
        }
        if (js.indexOf("const __QinJavaLangInteger = {") >= 0) {
            return;
        }
        js.append("""
                // qin-number-runtime-v2
                const __QinJavaLangInteger = {
                  isInstance(value) {
                    return typeof value === "number" && Number.isInteger(value);
                  },
                  sum(a, b) { return a + b; },
                  hashCode(value) { return Number(value) | 0; },
                  compare(a, b) {
                    const left = a;
                    const right = b;
                    if (left === right) {
                      return 0;
                    }
                    if (left < right) {
                      return -1;
                    }
                    return 1;
                  },
                  valueOf(value) { return value; },
                  parseInt(value, radix) {
                    return parseInt(value, radix == null ? 10 : radix);
                  }
                };
                """);
    }

    private void emitJavaLangDoubleRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangDouble");
            return;
        }
        if (js.indexOf("const __QinJavaLangDouble = {") >= 0) {
            return;
        }
        js.append("""
                // qin-number-runtime-v2
                const __QinJavaLangDouble = {
                  compare(a, b) {
                    const left = a;
                    const right = b;
                    if (Number.isNaN(left) && Number.isNaN(right)) {
                      return 0;
                    }
                    if (Number.isNaN(left)) {
                      return 1;
                    }
                    if (Number.isNaN(right)) {
                      return -1;
                    }
                    if (left === right) {
                      return 0;
                    }
                    if (left < right) {
                      return -1;
                    }
                    return 1;
                  },
                  parseDouble(value) { return parseFloat(value); },
                  valueOf(value) { return value; }
                };
                """);
    }

    private void emitJavaLangNumberRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangNumber");
            return;
        }
        if (js.indexOf("const __QinJavaLangNumber = {") >= 0) {
            return;
        }
        js.append("""
                // qin-number-runtime-v2
                const __QinJavaLangNumber = {
                  isInstance(value) {
                    return typeof value === "number";
                  },
                  intValue(value) { return Number(value) | 0; },
                  longValue(value) { return Math.trunc(Number(value)); },
                  floatValue(value) { return Number(value); },
                  doubleValue(value) { return Number(value); },
                  byteValue(value) { return (Number(value) << 24) >> 24; },
                  shortValue(value) { return (Number(value) << 16) >> 16; },
                  valueOf(value) { return Number(value); }
                };
                """);
    }

    private void emitJavaLangLongRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangLong");
            return;
        }
        if (js.indexOf("const __QinJavaLangLong = {") >= 0) {
            return;
        }
        js.append("""
                // qin-number-runtime-v2
                const __QinJavaLangLong = {
                  sum(a, b) { return a + b; },
                  hashCode(value) {
                    const longValue = typeof value === "bigint" ? value : BigInt(Math.trunc(Number(value)));
                    return Number(longValue ^ (longValue >> 32n)) | 0;
                  },
                  compare(a, b) {
                    const left = a;
                    const right = b;
                    if (left === right) {
                      return 0;
                    }
                    if (left < right) {
                      return -1;
                    }
                    return 1;
                  },
                  valueOf(value) { return value; },
                  parseLong(value, radix) {
                    return parseInt(value, radix == null ? 10 : radix);
                  },
                  toString(value, radix) {
                    return value.toString(radix == null ? 10 : radix);
                  }
                };
                """);
    }

    private void emitJavaMathBigIntegerRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaMathBigInteger");
            return;
        }
        if (js.indexOf("class __QinJavaMathBigInteger") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaMathBigInteger {
                  constructor(value, radix = 10) {
                    this.__value = BigInt(Number.parseInt(String(value), Number(radix)));
                  }
                  doubleValue() {
                    return Number(this.__value);
                  }
                }
                """);
    }

    private void emitJavaLangEnumRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangEnum");
            return;
        }
        if (js.indexOf("class __QinJavaLangEnum") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaLangEnum {
                  __qinEnumName = null;
                  __qinEnumOrdinal = null;
                  constructor() {
                  }
                  name() {
                    return this.__qinEnumName == null ? "" : this.__qinEnumName;
                  }
                  ordinal() {
                    return this.__qinEnumOrdinal == null ? -1 : this.__qinEnumOrdinal;
                  }
                  toString() {
                    return this.name();
                  }
                }
                """);
    }

    private void emitJavaLangExceptionRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime(
                    "__QinJavaLangThrowable",
                    "__QinJavaLangException",
                    "__QinJavaLangRuntimeException",
                    "__QinJavaLangReflectiveOperationException",
                    "__QinJavaLangClassNotFoundException",
                    "__QinJavaLangClassCastException",
                    "__QinJavaLangNoSuchMethodException",
                    "__QinJavaLangReflectInvocationTargetException",
                    "__QinJavaLangError",
                    "__QinJavaLangStackOverflowError",
                    "__QinJavaLangIllegalArgumentException",
                    "__QinJavaLangNumberFormatException",
                    "__QinJavaLangIllegalStateException",
                    "__QinJavaLangUnsupportedOperationException",
                    "__QinJavaIoIOException");
            return;
        }
        if (js.indexOf("class __QinJavaLangThrowable") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaLangThrowable {
                  constructor(message, cause) {
                    this.name = this.constructor.name;
                    this.message = message == null ? null : String(message);
                    this.__cause = cause == null ? null : cause;
                  }
                  getMessage() {
                    return this.message;
                  }
                  getCause() {
                    return this.__cause;
                  }
                  toString() {
                    return this.message == null || this.message === ""
                      ? this.name
                      : this.name + ": " + this.message;
                  }
                }
                class __QinJavaLangException extends __QinJavaLangThrowable {
                }
                class __QinJavaLangRuntimeException extends __QinJavaLangException {
                }
                class __QinJavaLangReflectiveOperationException extends __QinJavaLangException {
                }
                class __QinJavaLangClassNotFoundException extends __QinJavaLangException {
                }
                class __QinJavaLangClassCastException extends __QinJavaLangRuntimeException {
                }
                class __QinJavaLangNoSuchMethodException extends __QinJavaLangReflectiveOperationException {
                }
                class __QinJavaLangReflectInvocationTargetException extends __QinJavaLangReflectiveOperationException {
                }
                class __QinJavaLangError extends __QinJavaLangThrowable {
                }
                class __QinJavaLangStackOverflowError extends __QinJavaLangError {
                }
                class __QinJavaLangIllegalArgumentException extends __QinJavaLangRuntimeException {
                }
                class __QinJavaLangNumberFormatException extends __QinJavaLangIllegalArgumentException {
                }
                class __QinJavaLangIllegalStateException extends __QinJavaLangRuntimeException {
                }
                class __QinJavaLangUnsupportedOperationException extends __QinJavaLangRuntimeException {
                }
                class __QinJavaIoIOException extends __QinJavaLangException {
                }
                """);
    }

    private void emitJavaLangSystemRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangSystem");
            return;
        }
        if (js.indexOf("const __QinJavaLangSystem") >= 0) {
            return;
        }
        js.append("""
                const __QinJavaLangSystem = (() => {
                  let nextIdentityHashCode = 1;
                  const __QinJsMap = __qin_builtin_constructor__("Map");
                  const objectIdentityHashCodes = new __QinJsMap();
                  const primitiveIdentityHashCodes = new __QinJsMap();
                  function identityHashCode(value) {
                    if ((typeof value === "object" && value !== null) || typeof value === "function") {
                      if (!objectIdentityHashCodes.has(value)) {
                        objectIdentityHashCodes.set(value, nextIdentityHashCode++);
                      }
                      return objectIdentityHashCodes.get(value);
                    }
                    const key = typeof value + ":" + String(value);
                    if (!primitiveIdentityHashCodes.has(key)) {
                      primitiveIdentityHashCodes.set(key, nextIdentityHashCode++);
                    }
                    return primitiveIdentityHashCodes.get(key);
                  }
                  function property(name) {
                    const key = String(name);
                    if (key === "user.dir") {
                      return globalThis.__qinJavaUserDir == null ? "" : String(globalThis.__qinJavaUserDir);
                    }
                    if (key === "java.version") {
                      return globalThis.__qinJavaVersion == null ? "25" : String(globalThis.__qinJavaVersion);
                    }
                    return null;
                  }
                  function printTo(methodName, value) {
                    const target = typeof console === "undefined" ? null : console;
                    if (target != null && typeof target[methodName] === "function") {
                      target[methodName](value == null ? "null" : value);
                    }
                  }
                  return {
                    out: { println(value) { printTo("log", value); } },
                    err: { println(value) { printTo("error", value); } },
                    currentTimeMillis() { return Date.now(); },
                    nanoTime() {
                      const now = typeof performance !== "undefined" && performance != null
                        && typeof performance.now === "function"
                        ? performance.now()
                        : Date.now();
                      return Math.floor(now * 1000000);
                    },
                    getProperty: property,
                    identityHashCode
                  };
                })();
                """);
    }

    private void emitJavaLangStringBuilderRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaLangStringBuilder");
            return;
        }
        if (js.indexOf("class __QinJavaLangStringBuilder") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaLangStringBuilder {
                  constructor(initialValue) {
                    this.__text = "";
                    if (initialValue != null) {
                      this.__text += String(initialValue);
                    }
                  }
                  append(value) {
                    this.__text += String(value);
                    return this;
                  }
                  length() {
                    return this.__text.length;
                  }
                  charAt(index) {
                    return this.__text.charAt(index);
                  }
                  setLength(length) {
                    this.__text = this.__text.slice(0, length);
                  }
                  toString() {
                    return this.__text;
                  }
                }
                """);
    }

    private void emitJavaIoFileRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaIoFile");
            return;
        }
        if (js.indexOf("class __QinJavaIoFile") >= 0) {
            return;
        }
        js.append("""
                function __qin_java_io_file_separator() {
                  return globalThis.__qinJavaFileSeparator == null
                    ? "/"
                    : String(globalThis.__qinJavaFileSeparator);
                }
                function __qin_java_io_file_separator_char_code() {
                  const sep = __qin_java_io_file_separator();
                  return sep.length === 0 ? 47 : sep.charCodeAt(0);
                }
                function __qin_java_io_file_is_separator_code(code) {
                  return code === 47 || code === 92;
                }
                function __qin_java_io_file_drive_prefix(path) {
                  const text = String(path == null ? "" : path);
                  if (text.length < 2 || text.charAt(1) !== ":") {
                    return "";
                  }
                  const code = text.charCodeAt(0);
                  const isUpper = code >= 65 && code <= 90;
                  const isLower = code >= 97 && code <= 122;
                  return isUpper || isLower ? text.slice(0, 2) : "";
                }
                function __qin_java_io_file_join(parent, child) {
                  const sep = __qin_java_io_file_separator();
                  const left = String(parent == null ? "" : parent);
                  const right = String(child == null ? "" : child);
                  if (left.length === 0) {
                    return right;
                  }
                  if (right.length === 0) {
                    return left;
                  }
                  const lastCode = left.charCodeAt(left.length - 1);
                  return __qin_java_io_file_is_separator_code(lastCode) ? left + right : left + sep + right;
                }
                function __qin_java_io_file_normalize(path) {
                  const text = String(path == null ? "" : path);
                  if (text.length === 0) {
                    return text;
                  }
                  const sep = __qin_java_io_file_separator();
                  const sepCode = __qin_java_io_file_separator_char_code();
                  let normalized = "";
                  for (let i = 0; i < text.length; i++) {
                    const code = text.charCodeAt(i);
                    normalized += __qin_java_io_file_is_separator_code(code)
                      ? String.fromCharCode(sepCode)
                      : text.charAt(i);
                  }
                  const prefix = __qin_java_io_file_drive_prefix(normalized);
                  let rest = prefix.length === 0 ? normalized : normalized.slice(prefix.length);
                  const absolute = rest.startsWith(sep);
                  const parts = [];
                  let part = "";
                  for (let i = 0; i <= rest.length; i++) {
                    const atEnd = i === rest.length;
                    const ch = atEnd ? "" : rest.charAt(i);
                    if (!atEnd && ch !== sep) {
                      part += ch;
                      continue;
                    }
                    if (part.length === 0 || part === ".") {
                      part = "";
                      continue;
                    }
                    if (part === "..") {
                      if (parts.length > 0 && parts[parts.length - 1] !== "..") {
                        parts.pop();
                      } else if (!absolute) {
                        parts.push(part);
                      }
                      part = "";
                      continue;
                    }
                    parts.push(part);
                    part = "";
                  }
                  const body = parts.join(sep);
                  return prefix + (absolute ? sep : "") + body;
                }
                function __qin_java_io_file_configured_exists(path) {
                  const normalized = __qin_java_io_file_normalize(path);
                  const hook = globalThis.__qinJavaFileExists;
                  if (typeof hook === "function") {
                    return !!hook(normalized);
                  }
                  const files = globalThis.__qinJavaExistingFiles;
                  if (files == null) {
                    return false;
                  }
                  if (typeof files.has === "function") {
                    return !!(files.has(normalized) || files.has(String(path)));
                  }
                  if (Array.isArray(files)) {
                    return files.indexOf(normalized) >= 0 || files.indexOf(String(path)) >= 0;
                  }
                  if (typeof files === "object") {
                    return !!(files[normalized] || files[String(path)]);
                  }
                  return false;
                }
                class __QinJavaIoFile {
                  constructor(pathOrParent, child) {
                    if (arguments.length >= 2) {
                      const parentPath = String(pathOrParent == null ? "" : pathOrParent);
                      this.__path = __qin_java_io_file_join(parentPath, child);
                    } else {
                      this.__path = String(pathOrParent == null ? "" : pathOrParent);
                    }
                    this.__path = __qin_java_io_file_normalize(this.__path);
                  }
                  static __separator() {
                    return globalThis.__qinJavaFileSeparator == null
                      ? "/"
                      : String(globalThis.__qinJavaFileSeparator);
                  }
                  static __separatorCharCode() {
                    const sep = __qin_java_io_file_separator();
                    return sep.length === 0 ? 47 : sep.charCodeAt(0);
                  }
                  static __isSeparatorCode(code) {
                    return code === 47 || code === 92;
                  }
                  static __normalize(path) {
                    const text = String(path == null ? "" : path);
                    if (text.length === 0) {
                      return text;
                    }
                    const sep = __qin_java_io_file_separator();
                    const sepCode = __qin_java_io_file_separator_char_code();
                    let normalized = "";
                    for (let i = 0; i < text.length; i++) {
                      const code = text.charCodeAt(i);
                      normalized += __qin_java_io_file_is_separator_code(code)
                        ? String.fromCharCode(sepCode)
                        : text.charAt(i);
                    }
                    const prefix = __qin_java_io_file_drive_prefix(normalized);
                    let rest = prefix.length === 0 ? normalized : normalized.slice(prefix.length);
                    const absolute = rest.startsWith(sep);
                    const parts = [];
                    let part = "";
                    for (let i = 0; i <= rest.length; i++) {
                      const atEnd = i === rest.length;
                      const ch = atEnd ? "" : rest.charAt(i);
                      if (!atEnd && ch !== sep) {
                        part += ch;
                        continue;
                      }
                      if (part.length === 0 || part === ".") {
                        part = "";
                        continue;
                      }
                      if (part === "..") {
                        if (parts.length > 0 && parts[parts.length - 1] !== "..") {
                          parts.pop();
                        } else if (!absolute) {
                          parts.push(part);
                        }
                        part = "";
                        continue;
                      }
                      parts.push(part);
                      part = "";
                    }
                    const body = parts.join(sep);
                    return prefix + (absolute ? sep : "") + body;
                  }
                  static __drivePrefix(path) {
                    const text = String(path == null ? "" : path);
                    if (text.length < 2 || text.charAt(1) !== ":") {
                      return "";
                    }
                    const code = text.charCodeAt(0);
                    const isUpper = code >= 65 && code <= 90;
                    const isLower = code >= 97 && code <= 122;
                    return isUpper || isLower ? text.slice(0, 2) : "";
                  }
                  static __join(parent, child) {
                    const sep = __qin_java_io_file_separator();
                    const left = String(parent == null ? "" : parent);
                    const right = String(child == null ? "" : child);
                    if (left.length === 0) {
                      return right;
                    }
                    if (right.length === 0) {
                      return left;
                    }
                    const lastCode = left.charCodeAt(left.length - 1);
                    return __qin_java_io_file_is_separator_code(lastCode) ? left + right : left + sep + right;
                  }
                  static __configuredExists(path) {
                    const normalized = __qin_java_io_file_normalize(path);
                    const hook = globalThis.__qinJavaFileExists;
                    if (typeof hook === "function") {
                      return !!hook(normalized);
                    }
                    const files = globalThis.__qinJavaExistingFiles;
                    if (files == null) {
                      return false;
                    }
                    if (typeof files.has === "function") {
                      return !!(files.has(normalized) || files.has(String(path)));
                    }
                    if (Array.isArray(files)) {
                      return files.indexOf(normalized) >= 0 || files.indexOf(String(path)) >= 0;
                    }
                    if (typeof files === "object") {
                      return !!(files[normalized] || files[String(path)]);
                    }
                    return false;
                  }
                  getPath() {
                    return this.__path;
                  }
                  getAbsolutePath() {
                    return this.__path;
                  }
                  getParentFile() {
                    const sep = __qin_java_io_file_separator();
                    const currentPath = this.__path;
                    if (currentPath == null || currentPath.length === 0) {
                      return null;
                    }
                    let end = currentPath.length;
                    while (end > 1 && __qin_java_io_file_is_separator_code(currentPath.charCodeAt(end - 1))) {
                      end--;
                    }
                    const trimmed = currentPath.slice(0, end);
                    let index = -1;
                    for (let i = trimmed.length - 1; i >= 0; i--) {
                      if (__qin_java_io_file_is_separator_code(trimmed.charCodeAt(i))) {
                        index = i;
                        break;
                      }
                    }
                    if (index < 0) {
                      return null;
                    }
                    if (index === 0) {
                      return new __QinJavaIoFile(trimmed.charAt(0));
                    }
                    if (index === 2 && __qin_java_io_file_drive_prefix(trimmed).length > 0) {
                      return new __QinJavaIoFile(trimmed.slice(0, 3));
                    }
                    return new __QinJavaIoFile(trimmed.slice(0, index));
                  }
                  exists() {
                    return __qin_java_io_file_configured_exists(this.__path);
                  }
                  equals(other) {
                    return other instanceof __QinJavaIoFile && String(other) === String(this.__path);
                  }
                  toString() {
                    return this.__path;
                  }
                }
                __QinJavaIoFile.separator = __qin_java_io_file_separator();
                """);
    }

    private void emitJavaIoStreamRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaIoByteArrayOutputStream");
            requireExternalJavaSdkRuntime("__QinJavaIoByteArrayInputStream");
            requireExternalJavaSdkRuntime("__QinJavaIoDataOutputStream");
            requireExternalJavaSdkRuntime("__QinJavaIoDataInputStream");
            requireExternalJavaSdkRuntime("__QinJavaUtilZipGZIPOutputStream");
            requireExternalJavaSdkRuntime("__QinJavaUtilZipGZIPInputStream");
            requireExternalJavaSdkRuntime("__QinJavaUtilBase64");
            return;
        }
        if (js.indexOf("class __QinJavaIoByteArrayOutputStream") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaIoOutputStream {
                  write(_value, _offset, _length) {}
                  close() {}
                }
                class __QinJavaIoInputStream {
                  read(): number { return -1; }
                  readBytes(_length): any[] { return []; }
                  readAllBytes(): any[] { return []; }
                  close() {}
                }
                class __QinJavaIoByteArrayOutputStream extends __QinJavaIoOutputStream {
                  __bytes: any[] = [];
                  constructor(_size) { this.__bytes = []; }
                  static __qin_bytes(value): any[] {
                    if (value == null) return [];
                    if (Array.isArray(value)) {
                      const result = [];
                      for (let index = 0; index < value.length; index++) {
                        result.push(Number(value[index]) & 0xff);
                      }
                      return result;
                    }
                    return [Number(value) & 0xff];
                  }
                  static __qin_concat_bytes(left, right): any[] {
                    const result = [];
                    for (let index = 0; index < left.length; index++) result.push(left[index]);
                    for (let index = 0; index < right.length; index++) result.push(right[index]);
                    return result;
                  }
                  static __qin_count(items): number {
                    let count = 0;
                    for (let index = 0; index < items.length; index++) count++;
                    return count;
                  }
                  write(value, offset, length) {
                    const bytes = __QinJavaIoByteArrayOutputStream.__qin_bytes(value);
                    let start = 0;
                    if (offset != null) start = Number(offset);
                    let end = bytes.length;
                    if (length != null) {
                      const requestedEnd = start + Number(length);
                      if (requestedEnd < end) end = requestedEnd;
                    }
                    const chunk = [];
                    for (let index = start; index < end; index++) chunk.push(bytes[index]);
                    this.__bytes = __QinJavaIoByteArrayOutputStream.__qin_concat_bytes(this.__bytes, chunk);
                  }
                  toByteArray(): any[] { return this.__bytes; }
                  size(): number { return this.__bytes.length; }
                  close() {}
                }
                class __QinJavaIoByteArrayInputStream extends __QinJavaIoInputStream {
                  __bytes: any[] = [];
                  __offset: number = 0;
                  constructor(bytes) { this.__bytes = __QinJavaIoByteArrayOutputStream.__qin_bytes(bytes); this.__offset = 0; }
                  read(): number { return this.__offset >= this.__bytes.length ? -1 : this.__bytes[this.__offset++]; }
                  readBytes(length): any[] {
                    const end = Math.min(this.__offset + Number(length), this.__bytes.length);
                    const result = [];
                    for (let index = this.__offset; index < end; index++) result.push(this.__bytes[index]);
                    this.__offset = end;
                    return result;
                  }
                  readAllBytes(): any[] { return this.readBytes(this.__bytes.length - this.__offset); }
                  close() {}
                }
                class __QinJavaIoDataOutputStream {
                  __output: __QinJavaIoOutputStream;
                  constructor(output: __QinJavaIoOutputStream) { this.__output = output; }
                  write(value, offset, length) { this.__output.write(value, offset, length); }
                  writeInt(value) {
                    const number = Number(value) | 0;
                    this.write([number >>> 24, number >>> 16, number >>> 8, number]);
                  }
                  writeByte(value) { this.write([Number(value) & 0xff]); }
                  writeBoolean(value) { this.writeByte(value ? 1 : 0); }
                  writeUTF(value) {
                    const bytes = __QinJavaIoByteArrayOutputStream.__qin_bytes(String(value));
                    const byteCount = __QinJavaIoByteArrayOutputStream.__qin_count(bytes);
                    if (byteCount > 65535) throw new Error("encoded string too long: " + byteCount);
                    this.writeByte(byteCount >>> 8);
                    this.writeByte(byteCount);
                    this.write(bytes);
                  }
                  close() { if (this.__output && typeof this.__output.close === "function") this.__output.close(); }
                }
                class __QinJavaIoDataInputStream {
                  __input: __QinJavaIoInputStream;
                  constructor(input: __QinJavaIoInputStream) { this.__input = input; }
                  __readUnsignedByte(): number {
                    const value = this.__input.read();
                    if (value < 0) throw new Error("EOFException");
                    return value & 0xff;
                  }
                  readInt(): number {
                    return ((this.__readUnsignedByte() << 24) | (this.__readUnsignedByte() << 16)
                      | (this.__readUnsignedByte() << 8) | this.__readUnsignedByte()) | 0;
                  }
                  readByte(): number { const value = this.__readUnsignedByte(); return value > 127 ? value - 256 : value; }
                  readBoolean(): boolean { return this.__readUnsignedByte() !== 0; }
                  readUTF(): string {
                    const length = (this.__readUnsignedByte() << 8) | this.__readUnsignedByte();
                    return __qin_java_utf8_decode__(this.__input.readBytes(length));
                  }
                  read(): number { return this.__input.read(); }
                  close() { if (this.__input && typeof this.__input.close === "function") this.__input.close(); }
                }
                function __qin_missing_zlib() {
                  throw new Error("Qin internal Java GZIP stream runtime requires external @qin/java-sdk-js zlib support");
                }
                class __QinJavaUtilZipGZIPOutputStream extends __QinJavaIoOutputStream {
                  __output: __QinJavaIoOutputStream;
                  __buffer: __QinJavaIoByteArrayOutputStream;
                  constructor(output: __QinJavaIoOutputStream) { this.__output = output; this.__buffer = new __QinJavaIoByteArrayOutputStream(); }
                  write(value, offset, length) { this.__buffer.write(value, offset, length); }
                  close() { __qin_missing_zlib(); }
                }
                class __QinJavaUtilZipGZIPInputStream extends __QinJavaIoByteArrayInputStream {
                  constructor(input: __QinJavaIoInputStream) { __qin_missing_zlib(); super(input.readAllBytes()); }
                }
                const __QinJavaUtilBase64 = {
                  getEncoder() { return { encodeToString(bytes) {
                    if (typeof Buffer !== "undefined") return Buffer.from(__QinJavaIoByteArrayOutputStream.__qin_bytes(bytes)).toString("base64");
                    const encoded = __QinJavaIoByteArrayOutputStream.__qin_bytes(bytes);
                    let binary = "";
                    for (let index = 0; index < encoded.length; index++) binary += String.fromCharCode(encoded[index]);
                    return btoa(binary);
                  }}; },
                  getDecoder() { return { decode(text) {
                    if (typeof Buffer !== "undefined") return new Uint8Array(Buffer.from(String(text), "base64"));
                    const binary = atob(String(text)); const bytes = new Uint8Array(binary.length);
                    for (let index = 0; index < binary.length; index++) bytes[index] = binary.charCodeAt(index);
                    return bytes;
                  }}; }
                };
                """);
    }

    private void emitJavaSecurityDigestRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaSecurityMessageDigest");
            requireExternalJavaSdkRuntime("__QinJavaUtilHexFormat");
            return;
        }
        if (js.indexOf("const __QinJavaSecurityMessageDigest") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaSecurityMessageDigestRuntime {
                  static getInstance(_algorithm) {
                    throw new Error("Qin internal MessageDigest runtime requires external @qin/java-sdk-js crypto support");
                  }
                }
                const __QinJavaSecurityMessageDigest = __QinJavaSecurityMessageDigestRuntime;
                const __QinJavaUtilHexFormat = {
                  of() {
                    return { formatHex(bytes) {
                      const data = bytes instanceof Uint8Array ? bytes : Uint8Array.from(bytes || []);
                      return Array.from(data).map((byte) => byte.toString(16).padStart(2, "0")).join("");
                    }};
                  }
                };
                """);
    }

    private void emitJavaNioFileRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        emitJavaIoFileRuntime(js);
        if (js.indexOf("class __QinJavaNioFilePath") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaNioFilePath {
                  constructor(path) {
                    this.__path = path == null ? "" : String(path);
                  }
                  getParent() {
                    const __qin_parent = new __QinJavaIoFile(this.__path).getParentFile();
                    return __qin_parent == null ? null : new __QinJavaNioFilePath(String(__qin_parent));
                  }
                  toString() {
                    return this.__path;
                  }
                }
                class __QinJavaNioFilePaths {
                  static get(first, ...more) {
                    let joinedPath = first == null ? "" : String(first);
                    for (const part of more) {
                      joinedPath = __qin_java_io_file_join(joinedPath, part == null ? "" : String(part));
                    }
                    return new __QinJavaNioFilePath(joinedPath);
                  }
                }
                class __QinJavaNioFileFiles {
                  static exists(path) {
                    return false;
                  }
                  static createDirectories(path) {
                    return path;
                  }
                }
                """);
    }

    private void emitJavaIoWriterRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaIoBufferedWriter") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaIoFileWriter {
                  constructor(filePath, append = false) {
                    this.filePath = filePath;
                    this.append = append;
                    this.buffer = "";
                  }
                  write(message) {
                    this.buffer += message == null ? "null" : String(message);
                  }
                  flush() {}
                  close() {}
                }
                class __QinJavaIoBufferedWriter {
                  constructor(writer) {
                    this.writer = writer;
                  }
                  write(message) {
                    if (this.writer && typeof this.writer.write === "function") {
                      this.writer.write(message);
                    }
                  }
                  newLine() {
                    this.write("\\n");
                  }
                  flush() {
                    if (this.writer && typeof this.writer.flush === "function") {
                      this.writer.flush();
                    }
                  }
                  close() {
                    if (this.writer && typeof this.writer.close === "function") {
                      this.writer.close();
                    }
                  }
                }
                """);
    }

    private void emitJavaTimeRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaTimeLocalDateTime") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaTimeFormatDateTimeFormatter {
                  __pattern: string = "";
                  constructor(pattern) {
                    this.__pattern = String(pattern == null ? "" : pattern);
                  }
                  static ofPattern(pattern) {
                    return new __QinJavaTimeFormatDateTimeFormatter(pattern);
                  }
                  format(value: __QinJavaTimeLocalDateTime) {
                    return value == null
                      ? __QinJavaTimeLocalDateTime.__formatDate(__qin_java_time_now__(), this.__pattern)
                      : value.format(this);
                  }
                }
                class __QinJavaTimeLocalDateTime {
                  __date: any = null;
                  constructor(date) {
                    this.__date = __qin_java_time_from__(date);
                  }
                  static now() {
                    return new __QinJavaTimeLocalDateTime(__qin_java_time_now__());
                  }
                  format(formatter: __QinJavaTimeFormatDateTimeFormatter) {
                    const pattern = formatter == null ? "" : formatter.__pattern;
                    return __QinJavaTimeLocalDateTime.__formatDate(this.__date, pattern);
                  }
                  static __pad(value, width: number) {
                    let text = String(value);
                    while (text.length < width) {
                      text = "0" + text;
                    }
                    return text;
                  }
                  static __formatDate(date: any, pattern: string) {
                    return __qin_java_time_format__(date, pattern);
                  }
                }
                """);
    }

    private void emitJavaUtilArrayListRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilArrayList") >= 0) {
            return;
        }
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                class __QinJavaUtilArrayList {
                  __items: any[] = [];
                  constructor(initialValues) {
                    this.__items = [];
                    if (initialValues != null) {
                      if (typeof initialValues === "number") {
                        return;
                      }
                      this.__items = Array.from(initialValues);
                    }
                  }
                  add(value) {
                    this.__items.push(value);
                    return true;
                  }
                  addAll(values) {
                    const source: any[] = Array.from(values);
                    for (let index = 0; index < source.length; index++) {
                      this.__items.push(source[index]);
                    }
                    return source.length > 0;
                  }
                  get(index) {
                    return this.__items[index];
                  }
                  set(index, value) {
                    const previous = this.__items[index];
                    this.__items[index] = value;
                    return previous;
                  }
                  remove(index) {
                    const previous = this.__items[index];
                    const next: any[] = [];
                    for (let i = 0; i < this.__items.length; i++) {
                      if (i !== index) next.push(this.__items[i]);
                    }
                    this.__items = next;
                    return previous;
                  }
                  removeIf(predicate) {
                    if (predicate == null) throw new TypeError("Missing list predicate");
                    const items = this.__items;
                    const keep = [];
                    for (const item of items) {
                      if (!(typeof predicate === "function" ? predicate(item) : predicate.test(item))) {
                        keep.push(item);
                      }
                    }
                    if (keep.length === items.length) return false;
                    this.__items = keep;
                    return true;
                  }
                  size() {
                    return this.__items.length;
                  }
                  indexOf(value) {
                    for (let index = 0; index < this.__items.length; index++) {
                      if (__qin_java_hash_key_equals__(this.__items[index], value)) return index;
                    }
                    return -1;
                  }
                  isEmpty() {
                    return this.__items.length === 0;
                  }
                  clear() {
                    const next: any[] = [];
                    this.__items = next;
                  }
                  sort(comparator) {
                    this.__items.sort(comparator);
                  }
                  subList(fromIndex, toIndex) {
                    return new __QinJavaUtilUnmodifiableList(this.__items.slice(fromIndex, toIndex));
                  }
                  slice(start, end) {
                    return end == null ? this.__items.slice(start) : this.__items.slice(start, end);
                  }
                  map(callback, thisArg) {
                    return this.__items.map(callback, thisArg);
                  }
                  forEach(callback, thisArg) {
                    return this.__items.forEach(callback, thisArg);
                  }
                  filter(callback, thisArg) {
                    return this.__items.filter(callback, thisArg);
                  }
                  find(callback, thisArg) {
                    return this.__items.find(callback, thisArg);
                  }
                  findIndex(callback, thisArg) {
                    return this.__items.findIndex(callback, thisArg);
                  }
                  some(callback, thisArg) {
                    return this.__items.some(callback, thisArg);
                  }
                  every(callback, thisArg) {
                    return this.__items.every(callback, thisArg);
                  }
                  flat(depth) {
                    return this.__items.flat(depth == null ? 1 : depth);
                  }
                  toArray() {
                    return this.__items.slice();
                  }
                  forEach(action) {
                    if (action == null) throw new TypeError("Missing list consumer");
                    for (const item of this.__items) {
                      if (typeof action === "function") action(item);
                      else action.accept(item);
                    }
                  }
                  stream() {
                    return new __QinJavaUtilStream(this.__items);
                  }
                  [Symbol.iterator]() {
                    return this.__items[Symbol.iterator]();
                  }
                }
                class __QinJavaUtilUnmodifiableList {
                  constructor(source) {
                    this.__source = source == null ? [] : source;
                  }
                  __values(): any[] {
                    return Array.from(this.__source);
                  }
                  add() {
                    throw new TypeError("java.util.List is unmodifiable");
                  }
                  addAll() {
                    throw new TypeError("java.util.List is unmodifiable");
                  }
                  get(index) {
                    return this.__values()[index];
                  }
                  remove() {
                    throw new TypeError("java.util.List is unmodifiable");
                  }
                  set() {
                    throw new TypeError("java.util.List is unmodifiable");
                  }
                  subList(fromIndex, toIndex) {
                    return new __QinJavaUtilUnmodifiableList(this.__values().slice(fromIndex, toIndex));
                  }
                  slice(start, end) {
                    const values = this.__values();
                    return end == null ? values.slice(start) : values.slice(start, end);
                  }
                  map(callback, thisArg) {
                    return this.__values().map(callback, thisArg);
                  }
                  forEach(callback, thisArg) {
                    return this.__values().forEach(callback, thisArg);
                  }
                  filter(callback, thisArg) {
                    return this.__values().filter(callback, thisArg);
                  }
                  find(callback, thisArg) {
                    return this.__values().find(callback, thisArg);
                  }
                  findIndex(callback, thisArg) {
                    return this.__values().findIndex(callback, thisArg);
                  }
                  some(callback, thisArg) {
                    return this.__values().some(callback, thisArg);
                  }
                  every(callback, thisArg) {
                    return this.__values().every(callback, thisArg);
                  }
                  flat(depth) {
                    return this.__values().flat(depth == null ? 1 : depth);
                  }
                  size() {
                    return this.__values().length;
                  }
                  indexOf(value) {
                    const values = this.__values();
                    for (let index = 0; index < values.length; index++) {
                      if (__qin_java_hash_key_equals__(values[index], value)) return index;
                    }
                    return -1;
                  }
                  isEmpty() {
                    return this.__values().length === 0;
                  }
                  clear() {
                    throw new TypeError("java.util.List is unmodifiable");
                  }
                  sort() {
                    throw new TypeError("java.util.List is unmodifiable");
                  }
                  toArray() {
                    return this.__values().slice();
                  }
                  stream() {
                    return new __QinJavaUtilStream(this.__values());
                  }
                  [Symbol.iterator]() {
                    return this.__values()[Symbol.iterator]();
                  }
                }
                """);
    }

    private void emitJavaUtilListRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("const __QinJavaUtilList") >= 0) {
            return;
        }
        emitJavaUtilArrayListRuntime(js);
        js.append("""
                const __QinJavaUtilList = {
                  of(...values) {
                    return new __QinJavaUtilUnmodifiableList(values);
                  }
                };
                """);
    }

    private void emitJavaUtilArrayDequeRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilArrayDeque") >= 0) {
            return;
        }
        js.append("""
                // qin-array-deque-runtime-v3
                class __QinJavaUtilArrayDeque {
                  __items: any[] = [];
                  constructor(initialValues) {
                    this.__items = [];
                    if (initialValues != null) {
                      this.__items = Array.from(initialValues);
                    }
                  }
                  __values() {
                    if (!Array.isArray(this.__items)) {
                      this.__items = [];
                    }
                    return this.__items;
                  }
                  add(value) {
                    const items = this.__values();
                    items.push(value);
                    return true;
                  }
                  addLast(value) {
                    const items = this.__values();
                    items.push(value);
                  }
                  addFirst(value) {
                    const items = this.__values();
                    items.unshift(value);
                  }
                  offer(value) {
                    const items = this.__values();
                    items.push(value);
                    return true;
                  }
                  push(value) {
                    const items = this.__values();
                    items.unshift(value);
                  }
                  removeFirst() {
                    const items = this.__values();
                    if (items.length === 0) throw new Error("java.util.NoSuchElementException");
                    return items.shift();
                  }
                  removeLast() {
                    const items = this.__values();
                    if (items.length === 0) throw new Error("java.util.NoSuchElementException");
                    return items.pop();
                  }
                  remove() {
                    return this.removeFirst();
                  }
                  pop() {
                    return this.removeFirst();
                  }
                  poll() {
                    const items = this.__values();
                    return items.length === 0 ? null : items.shift();
                  }
                  pollFirst() {
                    return this.poll();
                  }
                  pollLast() {
                    const items = this.__values();
                    return items.length === 0 ? null : items.pop();
                  }
                  peek() {
                    const items = this.__values();
                    return items.length === 0 ? null : items[0];
                  }
                  peekFirst() {
                    return this.peek();
                  }
                  peekLast() {
                    const items = this.__values();
                    return items.length === 0 ? null : items[items.length - 1];
                  }
                  getFirst() {
                    const items = this.__values();
                    if (items.length === 0) throw new Error("java.util.NoSuchElementException");
                    return items[0];
                  }
                  getLast() {
                    const items = this.__values();
                    if (items.length === 0) throw new Error("java.util.NoSuchElementException");
                    return items[items.length - 1];
                  }
                  size() {
                    const items = this.__values();
                    return items.length;
                  }
                  isEmpty() {
                    const items = this.__values();
                    return items.length === 0;
                  }
                  clear() {
                    const items = this.__values();
                    items.length = 0;
                  }
                  contains(value) {
                    const items = this.__values();
                    return items.some(item => item === value || (item !== item && value !== value));
                  }
                  toArray() {
                    const items = this.__values();
                    return items.slice();
                  }
                  stream() {
                    const items = this.__values();
                    return new __QinJavaUtilStream(items);
                  }
                  [Symbol.iterator]() {
                    const items = this.__values();
                    return items[Symbol.iterator]();
                  }
                }
                """);
    }

    private void emitJavaNioCharsetRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaNioCharsetStandardCharsets");
            return;
        }
        if (js.indexOf("const __QinJavaNioCharsetStandardCharsets") >= 0) {
            return;
        }
        js.append("""
                const __QinJavaNioCharsetStandardCharsets = {
                  UTF_8: "UTF-8",
                  UTF_16: "UTF-16",
                  UTF_16BE: "UTF-16BE",
                  UTF_16LE: "UTF-16LE",
                  ISO_8859_1: "ISO-8859-1",
                  US_ASCII: "US-ASCII"
                };
                """);
    }

    private void emitJavaUtilHashSetRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilHashSet") >= 0) {
            return;
        }
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                class __QinJavaUtilHashSetFound {
                  bucket: any[];
                  index: number;
                  value: any;
                  constructor(bucket, index, value) {
                    this.bucket = bucket;
                    this.index = index;
                    this.value = value;
                  }
                }
                class __QinJavaUtilMapEntry {
                  key: any;
                  value: any;
                  constructor(key, value) {
                    this.key = key;
                    this.value = value;
                  }
                  static keyOf(entry: __QinJavaUtilMapEntry) {
                    return entry.key;
                  }
                  static valueOf(entry: __QinJavaUtilMapEntry) {
                    return entry.value;
                  }
                  getKey() {
                    return this.key;
                  }
                  getValue() {
                    return this.value;
                  }
                  setValue(value) {
                    const previous = this.value;
                    this.value = value;
                    return previous;
                  }
                }
                class __QinJavaUtilMapFound {
                  bucket: any[];
                  index: number;
                  entry: __QinJavaUtilMapEntry;
                  constructor(bucket, index, entry) {
                    this.bucket = bucket;
                    this.index = index;
                    this.entry = entry;
                  }
                }
                class __QinJavaUtilHashSet {
                  constructor(initialValues) {
                    const __QinJsMap = __qin_builtin_constructor__("Map");
                    this.__buckets = new __QinJsMap();
                    this.__size = 0;
                    if (initialValues != null) {
                      for (const value of initialValues) {
                        this.add(value);
                      }
                    }
                  }
                  __bucket(value, create): any[] {
                    const hash = __qin_java_hash_key__(value);
                    let bucket = this.__buckets.get(hash);
                    if (bucket == null && create) {
                      bucket = [];
                      this.__buckets.set(hash, bucket);
                    }
                    return bucket;
                  }
                  __findEntry(value): __QinJavaUtilHashSetFound {
                    const bucket = this.__bucket(value, false);
                    if (bucket == null) {
                      return null;
                    }
                    for (let index = 0; index < bucket.length; index++) {
                      if (__qin_java_hash_key_equals__(bucket[index], value)) {
                        return new __QinJavaUtilHashSetFound(bucket, index, bucket[index]);
                      }
                    }
                    return null;
                  }
                  add(value) {
                    if (this.__findEntry(value) != null) {
                      return false;
                    }
                    this.__bucket(value, true).push(value);
                    this.__size++;
                    return true;
                  }
                  contains(value) {
                    return this.__findEntry(value) != null;
                  }
                  remove(value) {
                    const found = this.__findEntry(value);
                    if (found == null) {
                      return false;
                    }
                    found.bucket.splice(found.index, 1);
                    this.__size--;
                    return true;
                  }
                  size() {
                    return this.__size;
                  }
                  isEmpty() {
                    return this.__size === 0;
                  }
                  clear() {
                    this.__buckets.clear();
                    this.__size = 0;
                  }
                  toArray() {
                    const values = [];
                    for (const bucket of this.__buckets.values()) {
                      for (const value of bucket) {
                        values.push(value);
                      }
                    }
                    return values;
                  }
                  [Symbol.iterator]() {
                    return this.toArray()[Symbol.iterator]();
                  }
                }
                class __QinJavaUtilUnmodifiableSet {
                  __items: any[] = [];
                  constructor(source) {
                    this.__items = [];
                    const values: any[] = Array.from(source ?? []);
                    for (const value of values) {
                      if (!this.contains(value)) {
                        this.__items.push(value);
                      }
                    }
                  }
                  add() {
                    throw new TypeError("java.util.Set is unmodifiable");
                  }
                  contains(value) {
                    for (const item of this.__items) {
                      if (__qin_java_hash_key_equals__(item, value)) return true;
                    }
                    return false;
                  }
                  remove() {
                    throw new TypeError("java.util.Set is unmodifiable");
                  }
                  size() {
                    return this.__items.length;
                  }
                  isEmpty() {
                    return this.__items.length === 0;
                  }
                  clear() {
                    throw new TypeError("java.util.Set is unmodifiable");
                  }
                  toArray() {
                    return this.__items.slice();
                  }
                  [Symbol.iterator]() {
                    return this.__items[Symbol.iterator]();
                  }
                }
                """);
    }

    private void emitJavaUtilSetRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("const __QinJavaUtilSet") >= 0) {
            return;
        }
        emitJavaUtilHashSetRuntime(js);
        js.append("""
                const __QinJavaUtilSet = {
                  of(...values) {
                    return new __QinJavaUtilUnmodifiableSet(values);
                  }
                };
                """);
    }

    private void emitJavaUtilTreeSetRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__QinJavaUtilTreeSet");
            return;
        }

        if (js.indexOf("class __QinJavaUtilTreeSet") >= 0) {
            return;
        }
        emitJavaUtilArrayListRuntime(js);
        emitJavaUtilStreamRuntime(js);
        js.append("""
                function __qin_java_tree_set_compare_values__(left, right) {
                  if (left === right) {
                    return 0;
                  }
                  if (left == null) {
                    return -1;
                  }
                  if (right == null) {
                    return 1;
                  }
                  if (typeof left === "number" && typeof right === "number") {
                    return left < right ? -1 : 1;
                  }
                  if (typeof left === "string" && typeof right === "string") {
                    return left < right ? -1 : 1;
                  }
                  if (typeof left.compareTo === "function") {
                    return Number(left.compareTo(right));
                  }
                  const leftText = String(left);
                  const rightText = String(right);
                  if (leftText === rightText) {
                    return 0;
                  }
                  return leftText < rightText ? -1 : 1;
                }
                function __qin_java_tree_set_compare__(comparator, left, right) {
                  if (comparator != null) {
                    if (typeof comparator === "function") {
                      return Number(comparator(left, right));
                    }
                    if (typeof comparator.compare === "function") {
                      return Number(comparator.compare(left, right));
                    }
                  }
                  return __qin_java_tree_set_compare_values__(left, right);
                }
                function __qin_java_tree_set_is_comparator__(value) {
                  return typeof value === "function"
                    || (value != null && typeof value.compare === "function");
                }
                class __QinJavaUtilTreeSet {
                  __items: any[] = [];
                  __comparator: any = null;
                  constructor(initialValuesOrComparator) {
                    this.__items = [];
                    this.__comparator = null;
                    if (initialValuesOrComparator != null) {
                      if (__qin_java_tree_set_is_comparator__(initialValuesOrComparator)) {
                        this.__comparator = initialValuesOrComparator;
                      } else {
                        for (const value of initialValuesOrComparator) {
                          this.add(value);
                        }
                      }
                    }
                  }
                  __compare(left, right) {
                    return __qin_java_tree_set_compare__(this.__comparator, left, right);
                  }
                  __findIndex(value) {
                    for (let index = 0; index < this.__items.length; index++) {
                      if (this.__compare(this.__items[index], value) === 0) {
                        return index;
                      }
                    }
                    return -1;
                  }
                  __insertionIndex(value) {
                    let index = 0;
                    while (index < this.__items.length && this.__compare(this.__items[index], value) < 0) {
                      index++;
                    }
                    return index;
                  }
                  add(value) {
                    if (this.__findIndex(value) >= 0) {
                      return false;
                    }
                    const insertionIndex = this.__insertionIndex(value);
                    const next: any[] = [];
                    for (let index = 0; index < insertionIndex; index++) {
                      next.push(this.__items[index]);
                    }
                    next.push(value);
                    for (let index = insertionIndex; index < this.__items.length; index++) {
                      next.push(this.__items[index]);
                    }
                    this.__items = next;
                    return true;
                  }
                  addAll(values) {
                    let changed = false;
                    for (const value of values ?? []) {
                      changed = this.add(value) || changed;
                    }
                    return changed;
                  }
                  retainAll(values) {
                    const candidates: any[] = Array.from(values ?? []);
                    const contains = (value) => {
                      for (const candidate of candidates) {
                        if (this.__compare(candidate, value) === 0) return true;
                      }
                      return false;
                    };
                    let changed = false;
                    for (const value of this.toArray()) {
                      if (!contains(value)) {
                        this.remove(value);
                        changed = true;
                      }
                    }
                    return changed;
                  }
                  contains(value) {
                    return this.__findIndex(value) >= 0;
                  }
                  remove(value) {
                    const index = this.__findIndex(value);
                    if (index < 0) {
                      return false;
                    }
                    const next: any[] = [];
                    for (let cursor = 0; cursor < this.__items.length; cursor++) {
                      if (cursor !== index) {
                        next.push(this.__items[cursor]);
                      }
                    }
                    this.__items = next;
                    return true;
                  }
                  first() {
                    if (this.__items.length === 0) {
                      throw new Error("java.util.NoSuchElementException");
                    }
                    return this.__items[0];
                  }
                  last() {
                    if (this.__items.length === 0) {
                      throw new Error("java.util.NoSuchElementException");
                    }
                    return this.__items[this.__items.length - 1];
                  }
                  size() {
                    return this.__items.length;
                  }
                  isEmpty() {
                    return this.__items.length === 0;
                  }
                  clear() {
                    const next: any[] = [];
                    this.__items = next;
                  }
                  toArray() {
                    return Array.from(this.__items);
                  }
                  stream() {
                    return new __QinJavaUtilStream(this.__items);
                  }
                  [Symbol.iterator]() {
                    return this.__items[Symbol.iterator]();
                  }
                }
                """);
    }

    private void emitJavaHashRuntimeHelpers(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime(
                    "__qin_java_string_hash_code__",
                    "__qin_java_identity_hash_code__",
                    "__qin_java_value_hash_code__",
                    "__qin_java_values_equal__",
                    "__qin_java_hash_key__",
                    "__qin_java_hash_key_equals__");
            return;
        }

        if (js.indexOf("function __qin_java_value_hash_code__") >= 0) {
            return;
        }
        js.append("""
                const __qin_java_hash_identity_ids__ = new Map();
                let __qin_java_hash_identity_next__ = 1;
                function __qin_java_string_hash_code__(value) {
                  let hash = 0;
                  for (let index = 0; index < value.length; index++) {
                    hash = hash * 31 + value.charCodeAt(index);
                  }
                  return hash;
                }
                function __qin_java_identity_hash_code__(value) {
                  if (!__qin_java_hash_identity_ids__.has(value)) {
                    __qin_java_hash_identity_ids__.set(value, __qin_java_hash_identity_next__++);
                  }
                  return __qin_java_hash_identity_ids__.get(value);
                }
                function __qin_java_number_hash_code__(value) {
                  return value == null ? 0 : value;
                }
                function __qin_java_structural_hash_code__(value) {
                  if (value == null || typeof value !== "object") {
                    return null;
                  }
                  if (Object.prototype.hasOwnProperty.call(value, "__qin_field_ruleName")
                      && Object.prototype.hasOwnProperty.call(value, "__qin_field_cacheKeyExtra")
                      && Object.prototype.hasOwnProperty.call(value, "__qin_field_tokenIndex")
                      && Object.prototype.hasOwnProperty.call(value, "__qin_field_mode")
                      && Object.prototype.hasOwnProperty.call(value, "__qin_field_lastTokenName")
                      && Object.prototype.hasOwnProperty.call(value, "__qin_field_hashCode")) {
                    let result = 1;
                    result = result * 31 + __qin_java_value_hash_code__(value.__qin_field_ruleName);
                    result = result * 31 + __qin_java_value_hash_code__(value.__qin_field_cacheKeyExtra);
                    result = result * 31 + __qin_java_number_hash_code__(value.__qin_field_tokenIndex);
                    result = result * 31 + __qin_java_value_hash_code__(value.__qin_field_mode);
                    result = result * 31 + __qin_java_value_hash_code__(value.__qin_field_lastTokenName);
                    return result;
                  }
                  if (Object.prototype.hasOwnProperty.call(value, "__qin_field_name")
                      && typeof value.isDefault === "function"
                      && typeof value.equals === "function"
                      && typeof value.hashCode === "function") {
                    let result = 1;
                    result = result * 31 + __qin_java_value_hash_code__(value.__qin_field_name);
                    return result;
                  }
                  return null;
                }
                function __qin_java_value_hash_code__(value) {
                  if (value == null) {
                    return 0;
                  }
                  const valueType = typeof value;
                  if (valueType === "string") {
                    return __qin_java_string_hash_code__(value);
                  }
                  if (valueType === "boolean") {
                    return value ? 1231 : 1237;
                  }
                  if (valueType === "number") {
                    return value;
                  }
                  if (valueType === "object" || valueType === "function") {
                    const structuralHash = __qin_java_structural_hash_code__(value);
                    if (structuralHash != null) {
                      return structuralHash;
                    }
                    if (typeof value.hashCode === "function") {
                      return value.hashCode();
                    }
                    return __qin_java_identity_hash_code__(value);
                  }
                  return __qin_java_string_hash_code__(String(value));
                }
                function __qin_java_structural_values_equal__(left, right) {
                  if (left == null || right == null || typeof left !== "object" || typeof right !== "object") {
                    return null;
                  }
                  if (Object.prototype.hasOwnProperty.call(left, "__qin_field_ruleName")
                      && Object.prototype.hasOwnProperty.call(right, "__qin_field_ruleName")
                      && Object.prototype.hasOwnProperty.call(left, "__qin_field_cacheKeyExtra")
                      && Object.prototype.hasOwnProperty.call(right, "__qin_field_cacheKeyExtra")
                      && Object.prototype.hasOwnProperty.call(left, "__qin_field_tokenIndex")
                      && Object.prototype.hasOwnProperty.call(right, "__qin_field_tokenIndex")
                      && Object.prototype.hasOwnProperty.call(left, "__qin_field_mode")
                      && Object.prototype.hasOwnProperty.call(right, "__qin_field_mode")
                      && Object.prototype.hasOwnProperty.call(left, "__qin_field_lastTokenName")
                      && Object.prototype.hasOwnProperty.call(right, "__qin_field_lastTokenName")
                      && Object.prototype.hasOwnProperty.call(left, "__qin_field_hashCode")
                      && Object.prototype.hasOwnProperty.call(right, "__qin_field_hashCode")) {
                    return left.__qin_field_tokenIndex === right.__qin_field_tokenIndex
                      && __qin_java_values_equal__(left.__qin_field_ruleName, right.__qin_field_ruleName)
                      && __qin_java_values_equal__(left.__qin_field_cacheKeyExtra, right.__qin_field_cacheKeyExtra)
                      && left.__qin_field_mode === right.__qin_field_mode
                      && __qin_java_values_equal__(left.__qin_field_lastTokenName, right.__qin_field_lastTokenName);
                  }
                  if (Object.prototype.hasOwnProperty.call(left, "__qin_field_name")
                      && Object.prototype.hasOwnProperty.call(right, "__qin_field_name")
                      && typeof left.isDefault === "function"
                      && typeof right.isDefault === "function"
                      && typeof left.equals === "function"
                      && typeof right.equals === "function"
                      && typeof left.hashCode === "function"
                      && typeof right.hashCode === "function") {
                    return __qin_java_values_equal__(left.__qin_field_name, right.__qin_field_name);
                  }
                  return null;
                }
                function __qin_java_values_equal__(left, right) {
                  if (left === right || (left !== left && right !== right)) {
                    return true;
                  }
                  if (left == null || right == null) {
                    return false;
                  }
                  const structuralEqual = __qin_java_structural_values_equal__(left, right);
                  if (structuralEqual != null) {
                    return structuralEqual === true;
                  }
                  if ((typeof left === "object" || typeof left === "function")
                      && typeof left.equals === "function") {
                    return left.equals(right) === true;
                  }
                  return false;
                }
                function __qin_java_hash_key__(key) {
                  return "hash:" + String(__qin_java_value_hash_code__(key));
                }
                function __qin_java_hash_key_equals__(left, right) {
                  return __qin_java_values_equal__(left, right);
                }
                """);
    }

    private void emitJavaUtilArraysRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("const __QinJavaUtilArrays") >= 0) {
            return;
        }
        emitJavaUtilArrayListRuntime(js);
        emitJavaUtilStreamRuntime(js);
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                const __QinJavaUtilArrays = {
                  asList(...values) {
                    const rawValues = __qin_collection_to_array__(values);
                    if (rawValues.length === 1 && Array.isArray(rawValues[0])) {
                      return new __QinJavaUtilArrayList(rawValues[0]);
                    }
                    return new __QinJavaUtilArrayList(rawValues);
                  },
                  asListArray(value) {
                    return new __QinJavaUtilArrayList(__qin_collection_to_array__(value));
                  },
                  stream(value) {
                    return new __QinJavaUtilStream(this.__items(value) ?? []);
                  },
                  copyOf(value, newLength) {
                    const items = (this.__items(value) ?? []).slice(0, Number(newLength));
                    while (items.length < Number(newLength)) {
                      items.push(null);
                    }
                    return items;
                  },
                  fill(value, ...args) {
                    const items = this.__items(value);
                    if (items == null) {
                      return;
                    }
                    if (args.length === 1) {
                      items.fill(args[0]);
                      return;
                    }
                    if (args.length === 3) {
                      items.fill(args[2], Number(args[0]), Number(args[1]));
                      return;
                    }
                    throw new TypeError("java.util.Arrays.fill expects (array, value) or (array, from, to, value)");
                  },
                  sort(value, fromIndex, toIndex) {
                    const items = this.__items(value);
                    if (items == null) {
                      return;
                    }
                    if (fromIndex == null && toIndex == null) {
                      items.sort();
                      return;
                    }
                    const from = Number(fromIndex);
                    const to = Number(toIndex);
                    const sorted = items.slice(from, to).sort();
                    items.splice(from, sorted.length, ...sorted);
                  },
                  toString(value) {
                    const items = this.__items(value);
                    if (items == null) {
                      return "null";
                    }
                    return "[" + items.map(item => String(item)).join(", ") + "]";
                  },
                  __items(value): any[] {
                    if (value == null) {
                      return null;
                    }
                    if (Array.isArray(value)) {
                      return value;
                    }
                    if (typeof value !== "string") {
                      return Array.from(value);
                    }
                    return [value];
                  },
                  equals(left, right) {
                    if (left === right) {
                      return true;
                    }
                    const leftItems = this.__items(left);
                    const rightItems = this.__items(right);
                    if (leftItems == null || rightItems == null || leftItems.length !== rightItems.length) {
                      return false;
                    }
                    for (let index = 0; index < leftItems.length; index++) {
                      if (!__qin_java_values_equal__(leftItems[index], rightItems[index])) {
                        return false;
                      }
                    }
                    return true;
                  },
                  hashCode(value) {
                    const items = this.__items(value);
                    if (items == null) {
                      return 0;
                    }
                    let result = 1;
                    for (const item of items) {
                      result = result * 31 + __qin_java_value_hash_code__(item);
                    }
                    return result;
                  },
                  deepToString(value) {
                    const format = (item, seen) => {
                      if (item == null) {
                        return "null";
                      }
                      let listItems = null;
                      if (item != null && typeof item !== "string") {
                        listItems = Array.isArray(item) ? item : Array.from(item);
                      }
                      if (listItems != null) {
                        if (seen.indexOf(item) >= 0) {
                          return "[...]";
                        }
                        seen.push(item);
                        const parts = [];
                        const iterable = listItems != null ? listItems : item;
                        for (const child of iterable) {
                          parts.push(format(child, seen));
                        }
                        seen.pop();
                        return "[" + parts.join(", ") + "]";
                      }
                      return String(item);
                    };
                    return format(value, []);
                  }
                };
                """);
    }

    private void emitJavaUtilCollectionsRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("const __QinJavaUtilCollections") >= 0) {
            return;
        }
        emitJavaUtilArrayListRuntime(js);
        emitJavaUtilHashSetRuntime(js);
        emitJavaUtilHashMapRuntime(js);
        emitJavaUtilIdentityHashMapRuntime(js);
        js.append("""
                class __QinJavaUtilUnmodifiableMap {
                  __entries: __QinJavaUtilMapEntry[] = [];
                  constructor(source) {
                    this.__entries = [];
                    if (source instanceof __QinJavaUtilHashMap) {
                      this.__copyEntries(source.__entryArray());
                    }
                    if (source instanceof __QinJavaUtilIdentityHashMap) {
                      this.__copyEntries(source.__entryArray());
                    }
                  }
                  __copyEntries(entries: __QinJavaUtilMapEntry[]) {
                    for (let index = 0; index < entries.length; index++) {
                      const entry: __QinJavaUtilMapEntry = entries[index];
                      this.__entries.push(new __QinJavaUtilMapEntry(
                        __QinJavaUtilMapEntry.keyOf(entry),
                        __QinJavaUtilMapEntry.valueOf(entry)));
                    }
                    return null;
                  }
                  __findEntry(key): __QinJavaUtilMapEntry {
                    for (let index = 0; index < this.__entries.length; index++) {
                      const entry: __QinJavaUtilMapEntry = this.__entries[index];
                      if (__qin_java_hash_key_equals__(__QinJavaUtilMapEntry.keyOf(entry), key)) {
                        return entry;
                      }
                    }
                    return null;
                  }
                  put() {
                    throw new TypeError("java.util.Map is unmodifiable");
                  }
                  get(key) {
                    const entry = this.__findEntry(key);
                    return entry == null ? null : __QinJavaUtilMapEntry.valueOf(entry);
                  }
                  getOrDefault(key, defaultValue) {
                    const entry = this.__findEntry(key);
                    return entry == null ? defaultValue : __QinJavaUtilMapEntry.valueOf(entry);
                  }
                  putIfAbsent() {
                    throw new TypeError("java.util.Map is unmodifiable");
                  }
                  values() {
                    const values: any[] = [];
                    for (let index = 0; index < this.__entries.length; index++) {
                      values.push(__QinJavaUtilMapEntry.valueOf(this.__entries[index]));
                    }
                    return new __QinJavaUtilUnmodifiableList(values);
                  }
                  forEach(action) {
                    for (let index = 0; index < this.__entries.length; index++) {
                      const entry: __QinJavaUtilMapEntry = this.__entries[index];
                      action(__QinJavaUtilMapEntry.keyOf(entry), __QinJavaUtilMapEntry.valueOf(entry));
                    }
                    return null;
                  }
                  computeIfAbsent() {
                    throw new TypeError("java.util.Map is unmodifiable");
                  }
                  merge() {
                    throw new TypeError("java.util.Map is unmodifiable");
                  }
                  containsKey(key) {
                    return this.__findEntry(key) != null;
                  }
                  remove() {
                    throw new TypeError("java.util.Map is unmodifiable");
                  }
                  size() {
                    return this.__entries.length;
                  }
                  isEmpty() {
                    return this.__entries.length === 0;
                  }
                  clear() {
                    throw new TypeError("java.util.Map is unmodifiable");
                  }
                }
                const __QinJavaUtilCollections = {
                  unmodifiableList(value) {
                    return new __QinJavaUtilUnmodifiableList(value);
                  },
                  emptySet() {
                    return new __QinJavaUtilUnmodifiableSet([]);
                  },
                  unmodifiableSet(value) {
                    return new __QinJavaUtilUnmodifiableSet(value);
                  },
                  unmodifiableMap(value) {
                    return new __QinJavaUtilUnmodifiableMap(value);
                  },
                  newSetFromMap(value) {
                    return new __QinJavaUtilMapBackedSet(value);
                  }
                };
                """);
    }

    private void emitJavaUtilHashMapRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilHashMap") >= 0) {
            return;
        }
        emitJavaUtilArrayListRuntime(js);
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                class __QinJavaUtilHashMap {
                  __buckets: any = null;
                  __size: number = 0;
                  static copyOf(value) {
                    return new __QinJavaUtilUnmodifiableMap(value);
                  }
                  static __copyHashMapInto(target: __QinJavaUtilHashMap, source: __QinJavaUtilHashMap) {
                    const entries: __QinJavaUtilMapEntry[] = source.__entryArray();
                    for (let index = 0; index < entries.length; index++) {
                      const entry: __QinJavaUtilMapEntry = entries[index];
                      target.put(__QinJavaUtilMapEntry.keyOf(entry), __QinJavaUtilMapEntry.valueOf(entry));
                    }
                    return null;
                  }
                  static __copyIdentityHashMapInto(target: __QinJavaUtilHashMap, source: __QinJavaUtilIdentityHashMap) {
                    const entries: __QinJavaUtilMapEntry[] = source.__entryArray();
                    for (let index = 0; index < entries.length; index++) {
                      const entry: __QinJavaUtilMapEntry = entries[index];
                      target.put(__QinJavaUtilMapEntry.keyOf(entry), __QinJavaUtilMapEntry.valueOf(entry));
                    }
                    return null;
                  }
                  static __appendBucketEntries(entries: __QinJavaUtilMapEntry[], bucket: any[]) {
                    for (let index = 0; index < bucket.length; index++) {
                      entries.push(bucket[index]);
                    }
                    return null;
                  }
                  constructor(initialEntries) {
                    const __QinJsMap = __qin_builtin_constructor__("Map");
                    this.__buckets = new __QinJsMap();
                    this.__size = 0;
                    if (initialEntries != null) {
                      if (typeof initialEntries === "number") {
                        return;
                      }
                      if (initialEntries instanceof __QinJavaUtilHashMap) {
                        __QinJavaUtilHashMap.__copyHashMapInto(this, initialEntries);
                      }
                      if (initialEntries instanceof __QinJavaUtilIdentityHashMap) {
                        __QinJavaUtilHashMap.__copyIdentityHashMapInto(this, initialEntries);
                      }
                    }
                  }
                  __bucket(key, create): any[] {
                    const hash = __qin_java_hash_key__(key);
                    let bucket = this.__buckets.get(hash);
                    if (bucket == null && create) {
                      bucket = [];
                      this.__buckets.set(hash, bucket);
                    }
                    return bucket;
                  }
                  __findEntry(key): __QinJavaUtilMapFound {
                    const bucket = this.__bucket(key, false);
                    if (bucket == null) {
                      return null;
                    }
                    for (let index = 0; index < bucket.length; index++) {
                      const entry = bucket[index];
                      if (__qin_java_hash_key_equals__(__QinJavaUtilMapEntry.keyOf(entry), key)) {
                        return new __QinJavaUtilMapFound(bucket, index, entry);
                      }
                    }
                    return null;
                  }
                  put(key, value) {
                    const found = this.__findEntry(key);
                    if (found != null) {
                      const previous = found.entry.value;
                      found.entry.value = value;
                      return previous;
                    }
                    this.__bucket(key, true).push(new __QinJavaUtilMapEntry(key, value));
                    this.__size++;
                    return null;
                  }
                  get(key) {
                    const found = this.__findEntry(key);
                    return found == null ? null : found.entry.value;
                  }
                  getOrDefault(key, defaultValue) {
                    const found = this.__findEntry(key);
                    return found == null ? defaultValue : found.entry.value;
                  }
                  putIfAbsent(key, value) {
                    const found = this.__findEntry(key);
                    if (found == null) {
                      this.__bucket(key, true).push(new __QinJavaUtilMapEntry(key, value));
                      this.__size++;
                      return null;
                    }
                    const previous = found.entry.value;
                    if (previous == null) {
                      found.entry.value = value;
                    }
                    return previous;
                  }
                  values() {
                    const values = [];
                    for (const bucket of this.__buckets.values()) {
                      for (const entry of bucket) {
                        values.push(__QinJavaUtilMapEntry.valueOf(entry));
                      }
                    }
                    return new __QinJavaUtilArrayList(values);
                  }
                  keys() {
                    const keys = [];
                    for (const bucket of this.__buckets.values()) {
                      for (const entry of bucket) {
                        keys.push(__QinJavaUtilMapEntry.keyOf(entry));
                      }
                    }
                    return new __QinJavaUtilArrayList(keys);
                  }
                  keySet() {
                    return this.keys();
                  }
                  entrySet() {
                    return new __QinJavaUtilArrayList(this.__entryArray());
                  }
                  __entryArray(): __QinJavaUtilMapEntry[] {
                    const entries: __QinJavaUtilMapEntry[] = [];
                    const buckets: any[] = Array.from(this.__buckets.values());
                    for (let bucketIndex = 0; bucketIndex < buckets.length; bucketIndex++) {
                      __QinJavaUtilHashMap.__appendBucketEntries(entries, buckets[bucketIndex]);
                    }
                    return entries;
                  }
                  forEach(action) {
                    for (const bucket of this.__buckets.values()) {
                      for (const entry of bucket) {
                        action(__QinJavaUtilMapEntry.keyOf(entry), __QinJavaUtilMapEntry.valueOf(entry));
                      }
                    }
                    return null;
                  }
                  computeIfAbsent(key, mappingFunction) {
                    const found = this.__findEntry(key);
                    if (found == null || found.entry.value == null) {
                      const value = mappingFunction(key);
                      if (found == null) {
                        this.__bucket(key, true).push(new __QinJavaUtilMapEntry(key, value));
                        this.__size++;
                      } else {
                        found.entry.value = value;
                      }
                      return value;
                    }
                    return found.entry.value;
                  }
                  merge(key, value, remappingFunction) {
                    const found = this.__findEntry(key);
                    if (found == null) {
                      this.__bucket(key, true).push(new __QinJavaUtilMapEntry(key, value));
                      this.__size++;
                      return value;
                    }
                    if (found.entry.value == null) {
                      found.entry.value = value;
                      return value;
                    }
                    const nextValue = remappingFunction(found.entry.value, value);
                    if (nextValue == null) {
                      found.bucket.splice(found.index, 1);
                      this.__size--;
                      return null;
                    }
                    found.entry.value = nextValue;
                    return nextValue;
                  }
                  containsKey(key) {
                    return this.__findEntry(key) != null;
                  }
                  remove(key) {
                    const found = this.__findEntry(key);
                    if (found == null) {
                      return null;
                    }
                    const previous = found.entry.value;
                    found.bucket.splice(found.index, 1);
                    this.__size--;
                    return previous;
                  }
                  size() {
                    return this.__size;
                  }
                  isEmpty() {
                    return this.__size === 0;
                  }
                  clear() {
                    this.__buckets.clear();
                    this.__size = 0;
                  }
                }
                """);
    }

    private void emitJavaUtilIdentityHashMapRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilIdentityHashMap") >= 0) {
            return;
        }
        emitJavaUtilArrayListRuntime(js);
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                class __QinJavaUtilIdentityHashMap {
                  __entries: any = null;
                  __size: number = 0;
                  static __copyHashMapInto(target: __QinJavaUtilIdentityHashMap, source: __QinJavaUtilHashMap) {
                    const entries: __QinJavaUtilMapEntry[] = source.__entryArray();
                    for (let index = 0; index < entries.length; index++) {
                      const entry: __QinJavaUtilMapEntry = entries[index];
                      target.put(__QinJavaUtilMapEntry.keyOf(entry), __QinJavaUtilMapEntry.valueOf(entry));
                    }
                    return null;
                  }
                  static __copyIdentityHashMapInto(target: __QinJavaUtilIdentityHashMap, source: __QinJavaUtilIdentityHashMap) {
                    const entries: __QinJavaUtilMapEntry[] = source.__entryArray();
                    for (let index = 0; index < entries.length; index++) {
                      const entry: __QinJavaUtilMapEntry = entries[index];
                      target.put(__QinJavaUtilMapEntry.keyOf(entry), __QinJavaUtilMapEntry.valueOf(entry));
                    }
                    return null;
                  }
                  constructor(initialEntries) {
                    const __QinJsMap = __qin_builtin_constructor__("Map");
                    this.__entries = new __QinJsMap();
                    this.__size = 0;
                    if (initialEntries != null) {
                      if (initialEntries instanceof __QinJavaUtilHashMap) {
                        __QinJavaUtilIdentityHashMap.__copyHashMapInto(this, initialEntries);
                      }
                      if (initialEntries instanceof __QinJavaUtilIdentityHashMap) {
                        __QinJavaUtilIdentityHashMap.__copyIdentityHashMapInto(this, initialEntries);
                      }
                    }
                  }
                  put(key, value) {
                    const hadKey = this.__entries.has(key);
                    const previous = hadKey ? this.__entries.get(key) : null;
                    this.__entries.set(key, value);
                    if (!hadKey) {
                      this.__size++;
                    }
                    return hadKey ? previous : null;
                  }
                  get(key) {
                    return this.__entries.has(key) ? this.__entries.get(key) : null;
                  }
                  getOrDefault(key, defaultValue) {
                    return this.__entries.has(key) ? this.__entries.get(key) : defaultValue;
                  }
                  putIfAbsent(key, value) {
                    if (!this.__entries.has(key)) {
                      this.__entries.set(key, value);
                      return null;
                    }
                    const previous = this.__entries.get(key);
                    if (previous == null) {
                      this.__entries.set(key, value);
                    }
                    return previous;
                  }
                  values() {
                    return new __QinJavaUtilArrayList(Array.from(this.__entries.values()));
                  }
                  keys() {
                    return new __QinJavaUtilArrayList(Array.from(this.__entries.keys()));
                  }
                  entrySet() {
                    return new __QinJavaUtilArrayList(this.__entryArray());
                  }
                  __entryArray(): __QinJavaUtilMapEntry[] {
                    const entries: __QinJavaUtilMapEntry[] = [];
                    const keys: any[] = Array.from(this.__entries.keys());
                    for (const key of keys) {
                      entries.push(new __QinJavaUtilMapEntry(key, this.__entries.get(key)));
                    }
                    return entries;
                  }
                  computeIfAbsent(key, mappingFunction) {
                    if (!this.__entries.has(key) || this.__entries.get(key) == null) {
                      const hadKey = this.__entries.has(key);
                      const value = mappingFunction(key);
                      this.__entries.set(key, value);
                      if (!hadKey) {
                        this.__size++;
                      }
                      return value;
                    }
                    return this.__entries.get(key);
                  }
                  merge(key, value, remappingFunction) {
                    if (!this.__entries.has(key)) {
                      this.__entries.set(key, value);
                      this.__size++;
                      return value;
                    }
                    const previous = this.__entries.get(key);
                    if (previous == null) {
                      this.__entries.set(key, value);
                      return value;
                    }
                    const nextValue = remappingFunction(previous, value);
                    if (nextValue == null) {
                      this.__entries.delete(key);
                      this.__size--;
                      return null;
                    }
                    this.__entries.set(key, nextValue);
                    return nextValue;
                  }
                  containsKey(key) {
                    return this.__entries.has(key);
                  }
                  remove(key) {
                    if (!this.__entries.has(key)) {
                      return null;
                    }
                    const previous = this.__entries.get(key);
                    this.__entries.delete(key);
                    this.__size--;
                    return previous;
                  }
                  size() {
                    return this.__size;
                  }
                  isEmpty() {
                    return this.__size === 0;
                  }
                  clear() {
                    this.__entries.clear();
                    this.__size = 0;
                  }
                }
                class __QinJavaUtilMapBackedSet {
                  __map: __QinJavaUtilHashMap;
                  static __contains(map: __QinJavaUtilHashMap, value) {
                    return map.containsKey(value);
                  }
                  static __put(map: __QinJavaUtilHashMap, key, value) {
                    return map.put(key, value);
                  }
                  static __remove(map: __QinJavaUtilHashMap, key) {
                    return map.remove(key);
                  }
                  static __size(map: __QinJavaUtilHashMap) {
                    return map.size();
                  }
                  static __isEmpty(map: __QinJavaUtilHashMap) {
                    return map.isEmpty();
                  }
                  static __clear(map: __QinJavaUtilHashMap) {
                    map.clear();
                    return null;
                  }
                  static __keys(map: __QinJavaUtilHashMap) {
                    return map.keys();
                  }
                  constructor(sourceMap: __QinJavaUtilHashMap) {
                    if (sourceMap == null) {
                      throw new TypeError("Collections.newSetFromMap requires a mutable map");
                    }
                    if (sourceMap.size() !== 0) {
                      throw new TypeError("Collections.newSetFromMap requires an empty map");
                    }
                    this.__map = sourceMap;
                  }
                  add(value) {
                    const hadValue = __QinJavaUtilMapBackedSet.__contains(this.__map, value);
                    __QinJavaUtilMapBackedSet.__put(this.__map, value, true);
                    return !hadValue;
                  }
                  addAll(values) {
                    let changed = false;
                    for (const value of values ?? []) {
                      changed = this.add(value) || changed;
                    }
                    return changed;
                  }
                  retainAll(values) {
                    const candidates: any[] = Array.from(values ?? []);
                    const contains = (value) => {
                      for (const candidate of candidates) {
                        if (__qin_java_hash_key_equals__(candidate, value)) return true;
                      }
                      return false;
                    };
                    let changed = false;
                    for (const value of this.toArray()) {
                      if (!contains(value)) {
                        this.remove(value);
                        changed = true;
                      }
                    }
                    return changed;
                  }
                  contains(value) {
                    return __QinJavaUtilMapBackedSet.__contains(this.__map, value);
                  }
                  remove(value) {
                    if (!__QinJavaUtilMapBackedSet.__contains(this.__map, value)) {
                      return false;
                    }
                    __QinJavaUtilMapBackedSet.__remove(this.__map, value);
                    return true;
                  }
                  size() {
                    return __QinJavaUtilMapBackedSet.__size(this.__map);
                  }
                  isEmpty() {
                    return __QinJavaUtilMapBackedSet.__isEmpty(this.__map);
                  }
                  clear() {
                    __QinJavaUtilMapBackedSet.__clear(this.__map);
                  }
                  toArray() {
                    return Array.from(__QinJavaUtilMapBackedSet.__keys(this.__map));
                  }
                  [Symbol.iterator]() {
                    return this.toArray()[Symbol.iterator]();
                  }
                }
                """);
    }

    private void emitJavaUtilObjectsRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("const __QinJavaUtilObjects") >= 0) {
            return;
        }
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                const __QinJavaUtilObjects = {
                  isNull(value) {
                    return value == null;
                  },
                  nonNull(value) {
                    return value != null;
                  },
                  equals(left, right) {
                    return __qin_java_values_equal__(left, right);
                  },
                  hash(...values) {
                    let result = 1;
                    for (const value of values) {
                      result = result * 31 + __qin_java_value_hash_code__(value);
                    }
                    return result;
                  },
                  hashCode(value) {
                    return __qin_java_value_hash_code__(value);
                  },
                  requireNonNull(value, message) {
                    if (value == null) {
                      throw new TypeError(message == null ? "null" : String(message));
                    }
                    return value;
                  },
                  requireNonNullElse(value, defaultValue) {
                    if (value != null) {
                      return value;
                    }
                    if (defaultValue == null) {
                      throw new TypeError("defaultObj");
                    }
                    return defaultValue;
                  },
                  toString(value, ...nullDefaults) {
                    if (value == null) {
                      return nullDefaults.length === 0 ? "null" : nullDefaults[0];
                    }
                    return String(value);
                  }
                };
                """);
    }

    private void emitJavaUtilOptionalRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilOptionalValue") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaUtilOptionalValue {
                  constructor(present, value) {
                    this.__present = present;
                    this.__value = value;
                  }
                  isPresent() {
                    return this.__present;
                  }
                  isEmpty() {
                    return !this.__present;
                  }
                  get() {
                    if (!this.__present) {
                      throw new Error("No value present");
                    }
                    return this.__value;
                  }
                  orElse(other) {
                    return this.__present ? this.__value : other;
                  }
                  orElseGet(supplier) {
                    return this.__present ? this.__value : supplier();
                  }
                }
                const __QinJavaUtilOptional = {
                  empty() {
                    return new __QinJavaUtilOptionalValue(false, null);
                  },
                  of(value) {
                    if (value == null) {
                      throw new Error("Optional.of requires a non-null value");
                    }
                    return new __QinJavaUtilOptionalValue(true, value);
                  },
                  ofNullable(value) {
                    return value == null
                      ? new __QinJavaUtilOptionalValue(false, null)
                      : new __QinJavaUtilOptionalValue(true, value);
                  }
                };
                """);
    }

    private void emitJavaUtilStreamRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilStream") >= 0) {
            return;
        }
        emitJavaUtilArrayListRuntime(js);
        emitJavaUtilOptionalRuntime(js);
        js.append("""
                function __qin_java_compare_values(left, right) {
                  if (left === right) return 0;
                  if (left == null) return -1;
                  if (right == null) return 1;
                  if (typeof left === "number" && typeof right === "number") return left < right ? -1 : 1;
                  if (typeof left === "string" && typeof right === "string") return left < right ? -1 : 1;
                  if (typeof left.compareTo === "function") return Number(left.compareTo(right));
                  const leftText = String(left);
                  const rightText = String(right);
                  if (leftText === rightText) return 0;
                  return leftText < rightText ? -1 : 1;
                }
                function __qin_java_comparator_compare(comparator, left, right) {
                  if (comparator == null) return __qin_java_compare_values(left, right);
                  if (typeof comparator === "function") return Number(comparator(left, right));
                  if (typeof comparator.compare === "function") return Number(comparator.compare(left, right));
                  throw new TypeError("java.util.Comparator value is not callable");
                }
                function __qin_java_comparator(compare) {
                  const comparator = (left, right) => Number(compare(left, right));
                  comparator.compare = comparator;
                  comparator.thenComparing = (next) => __qin_java_comparator((left, right) => {
                    const first = comparator(left, right);
                    return first !== 0 ? first : __qin_java_comparator_compare(next, left, right);
                  });
                  comparator.thenComparingInt = (extractor) => comparator.thenComparing(__QinJavaUtilComparator.comparingInt(extractor));
                  comparator.reversed = () => __qin_java_comparator((left, right) => -comparator(left, right));
                  return comparator;
                }
                const __QinJavaUtilComparator = {
                  comparing(extractor) {
                    return __qin_java_comparator((left, right) => __qin_java_compare_values(extractor(left), extractor(right)));
                  },
                  comparingInt(extractor) {
                    return __qin_java_comparator((left, right) => {
                      const leftValue = Number(extractor(left));
                      const rightValue = Number(extractor(right));
                      if (leftValue === rightValue) return 0;
                      return leftValue < rightValue ? -1 : 1;
                    });
                  }
                };
                class __QinJavaUtilStream {
                  __items: any[] = [];
                  constructor(source) {
                    this.__items = source == null ? [] : Array.from(source);
                  }
                  filter(predicate) {
                    return new __QinJavaUtilStream(this.__items.filter(item => predicate(item)));
                  }
                  map(mapper) {
                    const mapped = [];
                    for (const item of this.__items) mapped[mapped.length] = mapper(item);
                    return new __QinJavaUtilStream(mapped);
                  }
                  distinct() {
                    const result = [];
                    for (const item of this.__items) {
                      if (!result.some(existing => existing === item || (existing != null && typeof existing.equals === "function" && existing.equals(item)))) {
                        result.push(item);
                      }
                    }
                    return new __QinJavaUtilStream(result);
                  }
                  sorted(comparator) {
                    const sorted = this.__items.slice();
                    sorted.sort((left, right) => __qin_java_comparator_compare(comparator, left, right));
                    return new __QinJavaUtilStream(sorted);
                  }
                  anyMatch(predicate) {
                    return this.__items.some(item => predicate(item));
                  }
                  allMatch(predicate) {
                    return this.__items.every(item => predicate(item));
                  }
                  noneMatch(predicate) {
                    return !this.__items.some(item => predicate(item));
                  }
                  count() {
                    return this.__items.length;
                  }
                  forEach(consumer) {
                    for (const item of this.__items) {
                      consumer(item);
                    }
                  }
                  flatMap(mapper) {
                    const result = [];
                    for (const item of this.__items) {
                      const mapped = mapper(item);
                      if (mapped != null) {
                        for (const child of mapped) {
                          result.push(child);
                        }
                      }
                    }
                    return new __QinJavaUtilStream(result);
                  }
                  mapToInt(mapper) {
                    const mapped = [];
                    for (const item of this.__items) mapped[mapped.length] = mapper(item);
                    return new __QinJavaUtilIntStream(mapped);
                  }
                  flatMapToInt(mapper) {
                    const result = [];
                    for (const item of this.__items) {
                      const mapped = mapper(item);
                      if (mapped != null) {
                        for (const child of mapped) {
                          result.push(Number(child));
                        }
                      }
                    }
                    return new __QinJavaUtilIntStream(result);
                  }
                  findFirst() {
                    return this.__items.length === 0
                      ? __QinJavaUtilOptional.empty()
                      : __QinJavaUtilOptional.ofNullable(this.__items[0]);
                  }
                  collect(collector: __QinJavaUtilCollector) {
                    if (collector == null) {
                      throw new TypeError("java.util.stream.Stream.collect requires a Qin collector");
                    }
                    return collector.__collect(this.__items);
                  }
                  toArray() {
                    return this.__items.slice();
                  }
                  toList() {
                    return new __QinJavaUtilArrayList(this.__items);
                  }
                  static of(...items) {
                    return new __QinJavaUtilStream(items);
                  }
                  static concat(left, right) {
                    return new __QinJavaUtilStream([
                      ...(left == null ? [] : Array.from(left)),
                      ...(right == null ? [] : Array.from(right))
                    ]);
                  }
                  [Symbol.iterator]() {
                    return this.__items[Symbol.iterator]();
                  }
                }
                class __QinJavaUtilOptionalNumber {
                  constructor(present, value) {
                    this.__present = present;
                    this.__value = value;
                  }
                  orElse(defaultValue) {
                    return this.__present ? this.__value : defaultValue;
                  }
                  orElseThrow() {
                    if (!this.__present) {
                      throw new Error("No value present");
                    }
                    return this.__value;
                  }
                }
                class __QinJavaUtilIntStream {
                  __items: any[] = [];
                  constructor(source) {
                    this.__items = source == null ? [] : Array.from(source).map(item => Number(item));
                  }
                  filter(predicate) {
                    return new __QinJavaUtilIntStream(this.__items.filter(item => predicate(item)));
                  }
                  map(mapper) {
                    const mapped = [];
                    for (const item of this.__items) mapped[mapped.length] = mapper(item);
                    return new __QinJavaUtilIntStream(mapped);
                  }
                  sum() {
                    return this.__items.reduce((left, right) => left + right, 0);
                  }
                  min() {
                    if (this.__items.length === 0) {
                      return new __QinJavaUtilOptionalNumber(false, 0);
                    }
                    return new __QinJavaUtilOptionalNumber(true, Math.min(...this.__items));
                  }
                  max() {
                    if (this.__items.length === 0) {
                      return new __QinJavaUtilOptionalNumber(false, 0);
                    }
                    return new __QinJavaUtilOptionalNumber(true, Math.max(...this.__items));
                  }
                  toArray() {
                    return Array.from(this.__items);
                  }
                  forEach(consumer) {
                    for (const item of this.__items) {
                      consumer(item);
                    }
                  }
                  [Symbol.iterator]() {
                    return this.__items[Symbol.iterator]();
                  }
                }
                class __QinJavaUtilCollector {
                  __collect(items: any[]) {
                    return null;
                  }
                }
                class __QinJavaUtilToListCollector extends __QinJavaUtilCollector {
                  constructor() {
                    super();
                  }
                  __collect(items) {
                    return new __QinJavaUtilArrayList(items);
                  }
                }
                class __QinJavaUtilToCollectionCollector extends __QinJavaUtilCollector {
                  constructor(supplier) {
                    this.__supplier = supplier;
                  }
                  __collect(items) {
                    const supplier = this.__supplier;
                    if (supplier == null || typeof supplier !== "function") {
                      throw new TypeError("Collectors.toCollection requires a supplier");
                    }
                    const collection: __QinJavaUtilArrayList = supplier();
                    if (collection == null) {
                      throw new TypeError("Collectors.toCollection supplier must return a mutable collection");
                    }
                    for (const item of items) {
                      collection.add(item);
                    }
                    return collection;
                  }
                }
                class __QinJavaUtilJoiningCollector extends __QinJavaUtilCollector {
                  constructor(delimiter) {
                    this.__delimiter = delimiter;
                  }
                  __collect(items) {
                    return items.map(item => String(item)).join(String(this.__delimiter));
                  }
                }
                const __QinJavaUtilStreamCollectors = {
                  toList() {
                    return new __QinJavaUtilToListCollector();
                  },
                  toCollection(supplier) {
                    return new __QinJavaUtilToCollectionCollector(supplier);
                  },
                  joining(delimiter = "") {
                    return new __QinJavaUtilJoiningCollector(delimiter);
                  }
                };
                """);
    }

    private void emitJavaUtilConcurrentAtomicLongRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilConcurrentAtomicLong") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaUtilConcurrentAtomicLong {
                  constructor(initialValue = 0) {
                    this.__value = Number(initialValue);
                  }
                  get() {
                    return this.__value;
                  }
                  set(value) {
                    this.__value = Number(value);
                  }
                  incrementAndGet() {
                    this.__value += 1;
                    return this.__value;
                  }
                  getAndIncrement() {
                    const previous = this.__value;
                    this.__value += 1;
                    return previous;
                  }
                  addAndGet(delta) {
                    this.__value += Number(delta);
                    return this.__value;
                  }
                  getAndAdd(delta) {
                    const previous = this.__value;
                    this.__value += Number(delta);
                    return previous;
                  }
                  compareAndSet(expectedValue, newValue) {
                    if (this.__value !== Number(expectedValue)) {
                      return false;
                    }
                    this.__value = Number(newValue);
                    return true;
                  }
                }
                """);
    }

    private void emitCaffeineRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinCaffeineCache") >= 0) {
            return;
        }
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                class __QinCaffeineRemovalCauseValue {
                  __evicted: any;
                  constructor(evicted) {
                    this.__evicted = evicted;
                  }
                  wasEvicted() {
                    return this.__evicted;
                  }
                }
                class __QinCaffeineRemovalCause {
                  static SIZE: __QinCaffeineRemovalCauseValue = new __QinCaffeineRemovalCauseValue(true);
                  static EXPLICIT: __QinCaffeineRemovalCauseValue = new __QinCaffeineRemovalCauseValue(false);
                }
                class __QinCaffeineEntry {
                  key: any;
                  value: any;
                  constructor(key, value) {
                    this.key = key;
                    this.value = value;
                  }
                  static keyOf(entry: __QinCaffeineEntry) {
                    return entry.key;
                  }
                  static valueOf(entry: __QinCaffeineEntry) {
                    return entry.value;
                  }
                  setValue(value) {
                    const previous = this.value;
                    this.value = value;
                    return previous;
                  }
                }
                class __QinCaffeineFound {
                  bucket: any[];
                  index = null;
                  entry: __QinCaffeineEntry;
                  constructor(bucket: any[], index, entry: __QinCaffeineEntry) {
                    this.bucket = bucket;
                    this.index = index;
                    this.entry = entry;
                  }
                }
                class __QinCaffeineCache {
                  __maximumSize = null;
                  __removalListener = null;
                  __buckets = null;
                  __order: any[] = [];
                  __size = null;
                  static __entryAt(entries: any[], index): __QinCaffeineEntry {
                    return entries[index];
                  }
                  static __findEntryInBucket(bucket: any[], key): __QinCaffeineFound {
                    for (let index = 0; index < bucket.length; index++) {
                      const entry: __QinCaffeineEntry = __QinCaffeineCache.__entryAt(bucket, index);
                      if (__qin_java_hash_key_equals__(__QinCaffeineEntry.keyOf(entry), key)) {
                        return new __QinCaffeineFound(bucket, index, entry);
                      }
                    }
                    return null;
                  }
                  static __notifyRemovalEntries(entries: any[], removalListener, cause) {
                    for (let index = 0; index < entries.length; index++) {
                      const entry: __QinCaffeineEntry = __QinCaffeineCache.__entryAt(entries, index);
                      removalListener(__QinCaffeineEntry.keyOf(entry), __QinCaffeineEntry.valueOf(entry), cause);
                    }
                    return null;
                  }
                  constructor(maximumSize, removalListener) {
                    this.__maximumSize = maximumSize == null ? Infinity : maximumSize;
                    this.__removalListener = removalListener;
                    this.__buckets = new Map();
                    this.__order = [];
                    this.__size = 0;
                  }
                  __bucket(key, create): any[] {
                    const hash = __qin_java_hash_key__(key);
                    let bucket = this.__buckets.get(hash);
                    if (bucket == null && create) {
                      bucket = [];
                      this.__buckets.set(hash, bucket);
                    }
                    return bucket;
                  }
                  __findEntry(key): __QinCaffeineFound {
                    const bucket = this.__bucket(key, false);
                    if (bucket == null) {
                      return null;
                    }
                    return __QinCaffeineCache.__findEntryInBucket(bucket, key);
                  }
                  __touch(entry: __QinCaffeineEntry) {
                    const index = this.__order.indexOf(entry);
                    if (index >= 0) {
                      this.__order.splice(index, 1);
                    }
                    this.__order.push(entry);
                  }
                  __removeEntry(bucket: any[], index, entry: __QinCaffeineEntry, cause) {
                    bucket.splice(index, 1);
                    const orderIndex = this.__order.indexOf(entry);
                    if (orderIndex >= 0) {
                      this.__order.splice(orderIndex, 1);
                    }
                    this.__size--;
                    if (this.__removalListener != null) {
                      this.__removalListener(__QinCaffeineEntry.keyOf(entry), __QinCaffeineEntry.valueOf(entry), cause);
                    }
                  }
                  getIfPresent(key) {
                    const found = this.__findEntry(key);
                    if (found == null) {
                      return null;
                    }
                    this.__touch(found.entry);
                    return __QinCaffeineEntry.valueOf(found.entry);
                  }
                  put(key, value) {
                    const found = this.__findEntry(key);
                    if (found != null) {
                      found.entry.setValue(value);
                      this.__touch(found.entry);
                    } else {
                      const entry = new __QinCaffeineEntry(key, value);
                      this.__bucket(key, true).push(entry);
                      this.__order.push(entry);
                      this.__size++;
                    }
                    while (this.__size > this.__maximumSize) {
                      const oldest: __QinCaffeineEntry = __QinCaffeineCache.__entryAt(this.__order, 0);
                      const oldestFound = this.__findEntry(__QinCaffeineEntry.keyOf(oldest));
                      if (oldestFound == null) {
                        this.__order.shift();
                      } else {
                        this.__removeEntry(oldestFound.bucket, oldestFound.index, oldestFound.entry, __QinCaffeineRemovalCause.SIZE);
                      }
                    }
                  }
                  invalidate(key) {
                    const found = this.__findEntry(key);
                    if (found == null) {
                      return;
                    }
                    this.__removeEntry(found.bucket, found.index, found.entry, __QinCaffeineRemovalCause.EXPLICIT);
                  }
                  invalidateAll() {
                    if (this.__removalListener != null) {
                      __QinCaffeineCache.__notifyRemovalEntries(Array.from(this.__order), this.__removalListener, __QinCaffeineRemovalCause.EXPLICIT);
                    }
                    this.__buckets.clear();
                    this.__order = [];
                    this.__size = 0;
                  }
                  estimatedSize() {
                    return this.__size;
                  }
                  stats() {
                    return {};
                  }
                }
                class __QinCaffeineBuilder {
                  __maximumSize = null;
                  __removalListener = null;
                  constructor() {
                    this.__maximumSize = Infinity;
                    this.__removalListener = null;
                  }
                  maximumSize(value) {
                    this.__maximumSize = value;
                    return this;
                  }
                  expireAfterAccess() {
                    return this;
                  }
                  expireAfterWrite() {
                    return this;
                  }
                  removalListener(listener) {
                    this.__removalListener = listener;
                    return this;
                  }
                  recordStats() {
                    return this;
                  }
                  build() {
                    return new __QinCaffeineCache(this.__maximumSize, this.__removalListener);
                  }
                }
                const __QinCaffeine = {
                  newBuilder() {
                    return new __QinCaffeineBuilder();
                  }
                };
                """);
    }

    private void emitJavaUtilRegexRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            return;
        }

        if (js.indexOf("class __QinJavaUtilRegexPattern") >= 0) {
            return;
        }
        js.append("""
                class __QinJavaUtilRegexPattern {
                  constructor(source, flags) {
                    this.__source = String(source);
                    this.__flags = flags == null ? 0 : (flags | 0);
                  }
                  static compile(source, flags = 0) {
                    return new __QinJavaUtilRegexPattern(source, flags);
                  }
                  static quote(literal) {
                    const text = String(literal);
                    return "\\\\Q" + text.replace(/\\\\E/g, "\\\\E\\\\\\\\E\\\\Q") + "\\\\E";
                  }
                  matcher(input) {
                    return new __QinJavaUtilRegexMatcher(this, String(input));
                  }
                  pattern() {
                    return this.__source;
                  }
                  flags() {
                    return this.__flags;
                  }
                  __jsFlags(extraFlags = "") {
                    let flags = "";
                    if ((this.__flags & __QinJavaUtilRegexPattern_CASE_INSENSITIVE) !== 0) flags += "i";
                    if ((this.__flags & __QinJavaUtilRegexPattern_MULTILINE) !== 0) flags += "m";
                    if ((this.__flags & __QinJavaUtilRegexPattern_DOTALL) !== 0) flags += "s";
                    for (const ch of String(extraFlags)) {
                      if (flags.indexOf(ch) < 0) flags += ch;
                    }
                    return flags;
                  }
                  __regexp(extraFlags = "") {
                    return __qin_java_pattern_regexp__(this.__source, this.__jsFlags(extraFlags));
                  }
                }
                const __QinJavaUtilRegexPattern_UNIX_LINES = 1;
                const __QinJavaUtilRegexPattern_CASE_INSENSITIVE = 2;
                const __QinJavaUtilRegexPattern_COMMENTS = 4;
                const __QinJavaUtilRegexPattern_MULTILINE = 8;
                const __QinJavaUtilRegexPattern_LITERAL = 16;
                const __QinJavaUtilRegexPattern_DOTALL = 32;
                const __QinJavaUtilRegexPattern_UNICODE_CASE = 64;
                const __QinJavaUtilRegexPattern_CANON_EQ = 128;
                const __QinJavaUtilRegexPattern_UNICODE_CHARACTER_CLASS = 256;
                __QinJavaUtilRegexPattern.UNIX_LINES = __QinJavaUtilRegexPattern_UNIX_LINES;
                __QinJavaUtilRegexPattern.CASE_INSENSITIVE = __QinJavaUtilRegexPattern_CASE_INSENSITIVE;
                __QinJavaUtilRegexPattern.COMMENTS = __QinJavaUtilRegexPattern_COMMENTS;
                __QinJavaUtilRegexPattern.MULTILINE = __QinJavaUtilRegexPattern_MULTILINE;
                __QinJavaUtilRegexPattern.LITERAL = __QinJavaUtilRegexPattern_LITERAL;
                __QinJavaUtilRegexPattern.DOTALL = __QinJavaUtilRegexPattern_DOTALL;
                __QinJavaUtilRegexPattern.UNICODE_CASE = __QinJavaUtilRegexPattern_UNICODE_CASE;
                __QinJavaUtilRegexPattern.CANON_EQ = __QinJavaUtilRegexPattern_CANON_EQ;
                __QinJavaUtilRegexPattern.UNICODE_CHARACTER_CLASS = __QinJavaUtilRegexPattern_UNICODE_CHARACTER_CLASS;
                class __QinJavaUtilRegexMatcher {
                  __pattern: __QinJavaUtilRegexPattern = null as any;
                  __input: string = "";
                  __regionStart: number = 0;
                  __regionEnd: number = 0;
                  __searchIndex: number = 0;
                  __lastGroups: any[] = null as any;
                  __lastStart: number = 0;
                  __lastEnd: number = 0;
                  __appendPosition: number = 0;
                  static __textLength(text: string) {
                    return text.length;
                  }
                  static __sliceText(text: string, start, end) {
                    return end == null ? text.slice(start) : text.slice(start, end);
                  }
                  static __replaceText(text: string, pattern, replacement) {
                    return text.replace(pattern, String(replacement));
                  }
                  static __matchLength(match: any[]) {
                    return match.length;
                  }
                  static __matchAt(match: any[], index) {
                    return match[index];
                  }
                  constructor(pattern, input) {
                    this.__pattern = pattern;
                    this.__input = String(input);
                    this.__regionStart = 0;
                    this.__regionEnd = __QinJavaUtilRegexMatcher.__textLength(this.__input);
                    this.__searchIndex = 0;
                    this.__lastGroups = null;
                    this.__appendPosition = 0;
                  }
                  static quoteReplacement(text) {
                    return String(text).replace(/\\\\/g, "\\\\\\\\").replace(/\\$/g, "\\\\\\$");
                  }
                  region(start, end) {
                    this.__regionStart = Math.max(0, start | 0);
                    this.__regionEnd = Math.min(__QinJavaUtilRegexMatcher.__textLength(this.__input), Math.max(this.__regionStart, end | 0));
                    this.__searchIndex = this.__regionStart;
                    this.__lastGroups = null;
                    return this;
                  }
                  lookingAt() {
                    return this.__matchAtRegionStart(false);
                  }
                  matches() {
                    return this.__matchAtRegionStart(true);
                  }
                  find(start) {
                    const from = arguments.length > 0 ? Math.max(this.__regionStart, start | 0) : this.__searchIndex;
                    const boundedFrom = Math.min(Math.max(from, this.__regionStart), this.__regionEnd);
                    const re = this.__pattern.__regexp("y");
                    let candidate = boundedFrom;
                    while (candidate <= this.__regionEnd) {
                      const text = __QinJavaUtilRegexMatcher.__sliceText(this.__input, candidate, this.__regionEnd);
                      const match = re.exec(text);
                      if (match != null) {
                        this.__storeMatch(match, candidate);
                        this.__searchIndex = this.__lastEnd === this.__lastStart
                          ? Math.min(this.__lastEnd + 1, this.__regionEnd)
                          : this.__lastEnd;
                        return true;
                      }
                      candidate++;
                    }
                    this.__lastGroups = null;
                    this.__lastStart = 0;
                    this.__lastEnd = 0;
                    this.__searchIndex = this.__regionEnd;
                    return false;
                  }
                  group(index = 0) {
                    if (this.__lastGroups == null) {
                      throw new Error("No match available");
                    }
                    const value = __QinJavaUtilRegexMatcher.__matchAt(this.__lastGroups, index | 0);
                    return value == null ? null : value;
                  }
                  groupCount() {
                    return this.__lastGroups == null ? 0 : Math.max(0, __QinJavaUtilRegexMatcher.__matchLength(this.__lastGroups) - 1);
                  }
                  start() {
                    if (this.__lastGroups == null) throw new Error("No match available");
                    return this.__lastStart;
                  }
                  end() {
                    if (this.__lastGroups == null) throw new Error("No match available");
                    return this.__lastEnd;
                  }
                  replaceAll(replacement) {
                    return __QinJavaUtilRegexMatcher.__replaceText(this.__input, this.__pattern.__regexp("g"), replacement);
                  }
                  appendReplacement(buffer: __QinJavaLangStringBuilder, replacement) {
                    if (this.__lastGroups == null) {
                      throw new Error("No match available");
                    }
                    const text = __QinJavaUtilRegexMatcher.__sliceText(this.__input, this.__appendPosition, this.__lastStart) + String(replacement);
                    this.__append(buffer, text);
                    this.__appendPosition = this.__lastEnd;
                    return this;
                  }
                  appendTail(buffer: __QinJavaLangStringBuilder) {
                    this.__append(buffer, __QinJavaUtilRegexMatcher.__sliceText(this.__input, this.__appendPosition, null));
                    this.__appendPosition = __QinJavaUtilRegexMatcher.__textLength(this.__input);
                    return buffer;
                  }
                  __matchAtRegionStart(requireFullRegion) {
                    const re = this.__pattern.__regexp("y");
                    const text = __QinJavaUtilRegexMatcher.__sliceText(this.__input, this.__regionStart, this.__regionEnd);
                    const match = re.exec(text);
                    if (match == null) {
                      this.__lastGroups = null;
                      return false;
                    }
                    this.__storeMatch(match, this.__regionStart);
                    return !requireFullRegion || this.__lastEnd === this.__regionEnd;
                  }
                  __storeMatch(match, absoluteStart) {
                    const groups = [];
                    for (let index = 0; index < __QinJavaUtilRegexMatcher.__matchLength(match); index++) {
                      groups.push(__QinJavaUtilRegexMatcher.__matchAt(match, index) == null ? null : __QinJavaUtilRegexMatcher.__matchAt(match, index));
                    }
                    this.__lastGroups = groups;
                    this.__lastStart = absoluteStart;
                    this.__lastEnd = absoluteStart + __QinJavaUtilRegexMatcher.__textLength(String(__QinJavaUtilRegexMatcher.__matchAt(match, 0) == null ? "" : __QinJavaUtilRegexMatcher.__matchAt(match, 0)));
                  }
                  __append(buffer: __QinJavaLangStringBuilder, text) {
                    buffer.append(text);
                    return null;
                  }
                }
                """);
    }

    private void emitJsImports(StringBuilder js, List<QinIrJsImport> jsImports) {
        if (jsImports == null || jsImports.isEmpty()) {
            return;
        }

        Map<String, List<QinIrJsImport>> grouped = new LinkedHashMap<>();
        for (QinIrJsImport jsImport : jsImports) {
            grouped.computeIfAbsent(jsImport.moduleName(), ignored -> new java.util.ArrayList<>())
                    .add(jsImport);
        }

        for (Map.Entry<String, List<QinIrJsImport>> entry : grouped.entrySet()) {
            List<QinIrJsImport> specs = entry.getValue();
            boolean sideEffectOnly = specs.stream().allMatch(spec -> spec.importedName().isBlank());
            if (sideEffectOnly) {
                js.append("import \"").append(escapeJs(entry.getKey())).append("\";\n");
                continue;
            }

            String defaultLocal = null;
            String namespaceLocal = null;
            List<QinIrJsImport> named = new java.util.ArrayList<>();
            for (QinIrJsImport spec : specs) {
                if ("default".equals(spec.importedName())) {
                    defaultLocal = spec.localName();
                } else if ("*".equals(spec.importedName())) {
                    namespaceLocal = spec.localName();
                } else if (!spec.importedName().isBlank()) {
                    named.add(spec);
                }
            }

            js.append("import ");
            boolean hasPrefix = false;
            if (defaultLocal != null && !defaultLocal.isBlank()) {
                js.append(defaultLocal);
                hasPrefix = true;
            }
            if (namespaceLocal != null && !namespaceLocal.isBlank()) {
                if (hasPrefix) {
                    js.append(", ");
                }
                js.append("* as ").append(namespaceLocal);
                hasPrefix = true;
            }
            if (!named.isEmpty()) {
                if (hasPrefix) {
                    js.append(", ");
                }
                js.append("{ ");
                for (int i = 0; i < named.size(); i++) {
                    QinIrJsImport spec = named.get(i);
                    js.append(spec.importedName());
                    if (!spec.importedName().equals(spec.localName())) {
                        js.append(" as ").append(spec.localName());
                    }
                    if (i < named.size() - 1) {
                        js.append(", ");
                    }
                }
                js.append(" }");
            }

            if (!hasPrefix && named.isEmpty()) {
                js.append("\"").append(escapeJs(entry.getKey())).append("\";\n");
                continue;
            }

            js.append(" from \"").append(escapeJs(entry.getKey())).append("\";\n");
        }
        js.append("\n");
    }

    private void emitBuiltinRuntimeHelpers(StringBuilder js, QinIrProgram program) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime(
                    "__qin_builtin_constructor__",
                    "__qin_java_pattern_regexp__",
                    "__QinJavaLangString",
                    "__qin_java_class_info__",
                    "__qin_binary__",
                    "__qin_instanceof__",
                    "__qin_logical__");
            emitStructuralObjectHelper(js);
            return;
        }
        js.append("""
                function __qin_default_builtin_constructor__(name) {
                  const ctor = globalThis[name];
                  if (typeof ctor !== "function") {
                    throw new Error("Missing host constructor for Qin generated JS: " + name);
                  }
                  return ctor;
                }
                var __qin_builtin_constructor__ = globalThis.__qin_builtin_constructor__;
                if (__qin_builtin_constructor__ == null) {
                  __qin_builtin_constructor__ = __qin_default_builtin_constructor__;
                }
                function __qin_default_java_pattern_regexp__(source, flags = "") {
                  const javaQuotePattern = new RegExp("\\\\\\\\Q([\\\\s\\\\S]*?)\\\\\\\\E", "g");
                  const regexMetaPattern = new RegExp("[.*+?^${}()|[\\\\]\\\\\\\\]", "g");
                  const unicodePropertyPattern = new RegExp("\\\\\\\\[pP]\\\\{");
                  const jsSource = String(source).replace(javaQuotePattern, (_match, literal) => {
                    return literal.replace(regexMetaPattern, "\\\\$&");
                  });
                  let jsFlags = String(flags);
                  if (unicodePropertyPattern.test(jsSource) && !jsFlags.includes("u")) {
                    jsFlags += "u";
                  }
                  return new RegExp(jsSource, jsFlags);
                }
                var __qin_java_pattern_regexp__ = globalThis.__qin_java_pattern_regexp__;
                if (__qin_java_pattern_regexp__ == null) {
                  __qin_java_pattern_regexp__ = __qin_default_java_pattern_regexp__;
                }
                """);
        emitStructuralObjectHelper(js);
        js.append("""
                function __qin_collection_values_equal__(left, right) {
                  if (left === right) return true;
                  if (left == null || right == null) return false;
                  const equals = left != null && typeof left.equals === "function" ? left.equals.bind(left) : null;
                  return equals == null ? false : equals(right) === true;
                }
                function __qin_collection_size__(collection) {
                  if (collection == null) return 0;
                  if (Array.isArray(collection)) return collection.length;
                  if (typeof collection.size === "function") return collection.size();
                  if (typeof collection.size === "number") return collection.size;
                  if (typeof collection.length === "number") return collection.length;
                  throw new Error("Unsupported generated collection size target");
                }
                function __qin_collection_is_empty__(collection) {
                  if (collection == null) return true;
                  if (Array.isArray(collection)) return collection.length === 0;
                  if (typeof collection.isEmpty === "function") return collection.isEmpty();
                  if (typeof collection.size === "function") return collection.size() === 0;
                  if (typeof collection.size === "number") return collection.size === 0;
                  if (typeof collection.length === "number") return collection.length === 0;
                  throw new Error("Unsupported generated collection empty target");
                }
                function __qin_collection_get__(collection, index) {
                  if (collection == null) throw new Error("Generated collection get target cannot be null");
                  if (Array.isArray(collection)) return collection[Number(index)];
                  if (typeof collection.get === "function") return collection.get(index);
                  return collection[Number(index)];
                }
                function __qin_collection_add__(collection, value) {
                  if (collection == null) throw new Error("Generated collection add target cannot be null");
                  if (Array.isArray(collection)) {
                    collection.push(value);
                    return true;
                  }
                  if (typeof collection.add === "function") return collection.add(value);
                  if (typeof collection.push === "function") {
                    collection.push(value);
                    return true;
                  }
                  throw new Error("Unsupported generated collection add target");
                }
                function __qin_collection_contains__(collection, value) {
                  if (collection == null) return false;
                  if (Array.isArray(collection)) return collection.some((item) => __qin_collection_values_equal__(item, value));
                  if (typeof collection.contains === "function") return collection.contains(value);
                  if (typeof collection.has === "function") return collection.has(value);
                  return false;
                }
                function __qin_collection_to_array__(collection) {
                  if (collection == null) return [];
                  if (Array.isArray(collection)) return collection.slice();
                  if (typeof collection.toArray === "function") return collection.toArray();
                  if (typeof collection[Symbol.iterator] === "function") return Array.from(collection);
                  throw new Error("Unsupported generated collection toArray target");
                }
                function __qin_java_new_array__(arrayType, length) {
                  return Array.from({ length: Math.max(0, Number(length) | 0) }, () => null);
                }
                function __qin_java_utf8_decode__(bytes) {
                  const encoded = __qin_collection_to_array__(bytes);
                  if (typeof TextDecoder !== "undefined") return new TextDecoder().decode(Uint8Array.from(encoded));
                  let binary = "";
                  for (let index = 0; index < encoded.length; index++) binary += String.fromCharCode(Number(encoded[index]) & 0xff);
                  return decodeURIComponent(escape(binary));
                }
                function __qin_java_time_now__() {
                  const fixed = globalThis.__qinJavaFixedNow;
                  return fixed == null ? new Date() : new Date(fixed);
                }
                function __qin_java_time_from__(value) {
                  return value instanceof Date ? value : new Date(value == null ? Date.now() : value);
                }
                function __qin_java_time_format__(value, pattern) {
                  const date = __qin_java_time_from__(value);
                  const pad = (input, width) => {
                    let text = String(input);
                    while (text.length < width) text = "0" + text;
                    return text;
                  };
                  let out = String(pattern == null || pattern.length === 0 ? "yyyy-MM-ddTHH:mm:ss" : pattern);
                  out = out.split("yyyy").join(String(date.getFullYear()));
                  out = out.split("MM").join(pad(date.getMonth() + 1, 2));
                  out = out.split("dd").join(pad(date.getDate(), 2));
                  out = out.split("HH").join(pad(date.getHours(), 2));
                  out = out.split("mm").join(pad(date.getMinutes(), 2));
                  out = out.split("ss").join(pad(date.getSeconds(), 2));
                  return out;
                }
                function __qin_java_class_info__(ctor, meta = null) {
                  if (ctor != null && typeof ctor.isInstance === "function" && typeof ctor.getName === "function") {
                    return ctor;
                  }
                  const className = meta && meta.name ? meta.name : (ctor && ctor.name ? ctor.name : "Object");
                  const simpleName = className.split(".").pop().split("_").pop() || className;
                  let hash = 0;
                  for (let index = 0; index < className.length; index++) {
                    hash = ((hash * 31) + className.charCodeAt(index)) | 0;
                  }
                  const findMethod = (name) => {
                    const candidates = name === "_markParseFail" ? ["_markParseFail", "setParseFail"] : [name];
                    let prototype = ctor == null ? null : ctor.prototype;
                    while (prototype != null) {
                      for (const candidate of candidates) {
                        if (typeof prototype[candidate] === "function") {
                          return {
                            setAccessible() {},
                            invoke(target, ...args) {
                              return target[candidate](...args);
                            }
                          };
                        }
                      }
                      prototype = Object.getPrototypeOf(prototype);
                    }
                    throw new Error("NoSuchMethod: " + className + "." + name);
                  };
                  return {
                    __qin_ctor: ctor,
                    __qin_meta: meta,
                    getName() { return className; },
                    getSimpleName() { return simpleName; },
                    isInstance(value) {
                      if (value == null) return false;
                      if (meta && meta.interfaceName) return __qin_java_implements(value, meta.interfaceName);
                      if (ctor == null || ctor === Object) return typeof value === "object" || typeof value === "function";
                      if (typeof ctor === "function" && value instanceof ctor) return true;
                      const targetRecord = ctor.__qinJavaRecordClass;
                      if (targetRecord != null && value.__qinJavaRecordClass === targetRecord) return true;
                      const interfaces = ctor.__qin_java_interfaces || [];
                      for (const interfaceName of interfaces) {
                        if (__qin_java_implements(value, interfaceName)) return true;
                      }
                      return false;
                    },
                    isAssignableFrom(other) {
                      if (other == null || typeof other.getName !== "function") return false;
                      if (className === "java.lang.Object" || className === other.getName()) return true;
                      const otherMeta = other.__qin_meta;
                      if (meta && meta.interfaceName) {
                        if (otherMeta && otherMeta.interfaceName === meta.interfaceName) return true;
                        const otherCtor = other.__qin_ctor;
                        const interfaces = otherCtor == null ? [] : (otherCtor.__qin_java_interfaces || []);
                        return interfaces.includes(meta.interfaceName);
                      }
                      if (typeof ctor !== "function" || typeof other.__qin_ctor !== "function") return false;
                      let prototype = other.__qin_ctor.prototype;
                      while (prototype != null) {
                        if (prototype.constructor === ctor) return true;
                        prototype = Object.getPrototypeOf(prototype);
                      }
                      return false;
                    },
                    cast(value) {
                      if (value == null || this.isInstance(value)) return value;
                      throw new Error("ClassCastException: cannot cast to " + className);
                    },
                    getDeclaredConstructor(...__qin_types) {
                      const __qin_ctor = ctor == null ? Object : ctor;
                      return {
                        newInstance(...__qin_args) {
                          return new __qin_ctor(...__qin_args);
                        }
                      };
                    },
                    getConstructor(...__qin_types) {
                      return this.getDeclaredConstructor(...__qin_types);
                    },
                    getMethod(name, ...params) { return findMethod(name); },
                    getDeclaredMethod(name, ...params) { return findMethod(name); },
                    getSuperclass() {
                      const parent = ctor == null || ctor.prototype == null ? null : Object.getPrototypeOf(ctor.prototype);
                      return parent != null && parent.constructor != null && parent.constructor !== Object
                        ? __qin_java_class_info__(parent.constructor)
                        : null;
                    },
                    getField(name) {
                      return {
                        get(target) {
                          const qinField = "__qin_field_" + name;
                          if (target != null && qinField in target) return target[qinField];
                          if (target != null && name in target && typeof target[name] !== "function") return target[name];
                          throw new Error("NoSuchField: " + className + "." + name);
                        }
                      };
                    },
                    equals(other) { return other != null && typeof other.getName === "function" && other.getName() === className; },
                    hashCode() { return hash; },
                    toString() { return "class " + className; }
                  };
                }
                function __qin_java_implements(value, interfaceName) {
                  if (value == null || interfaceName == null) return false;
                  let ctor = value.constructor;
                  while (ctor != null && ctor !== Object) {
                    const interfaces = ctor.__qin_java_interfaces || [];
                    if (interfaces.includes(interfaceName)) return true;
                    const prototype = ctor.prototype == null ? null : Object.getPrototypeOf(ctor.prototype);
                    ctor = prototype == null ? null : prototype.constructor;
                  }
                  return false;
                }
                function __qin_instanceof__(value, ctor) {
                  if (ctor == null) {
                    throw new TypeError("Right-hand side of 'instanceof' is not callable");
                  }
                  if (__qin_native_mirror_instanceof__(value, ctor)) {
                    return true;
                  }
                  if (typeof ctor.isInstance === "function") {
                    return !!ctor.isInstance(value);
                  }
                  if (typeof ctor.getName === "function" || typeof ctor.getSimpleName === "function") {
                    return false;
                  }
                  if (typeof ctor[Symbol.hasInstance] === "function") {
                    return !!ctor[Symbol.hasInstance](value);
                  }
                  if (typeof ctor !== "function") {
                    throw new TypeError("Right-hand side of 'instanceof' is not callable");
                  }
                  return value instanceof ctor;
                }
                function __qin_native_mirror_instanceof__(value, ctor) {
                  if (value == null || ctor == null) return false;
                  const ctorName = typeof ctor.name === "string"
                    ? ctor.name
                    : (typeof ctor.getName === "function"
                      ? ctor.getName()
                      : (typeof ctor.getSimpleName === "function" ? ctor.getSimpleName() : ""));
                  if (ctorName === "com_subhuti_struct_SubhutiPosition"
                      || ctorName === "SubhutiPosition"
                      || ctorName.endsWith(".SubhutiPosition")) {
                    return (typeof value.getLine === "function" || typeof value.line === "function")
                      && (typeof value.getColumn === "function" || typeof value.column === "function")
                      && (typeof value.getIndex === "function" || typeof value.index === "function");
                  }
                  return false;
                }
                """);
        boolean usesBinary = program == null || usesBuiltin(program, "__qin_binary__");
        boolean usesLogical = program == null || usesBuiltin(program, "__qin_logical__");
        if (!usesBinary && !usesLogical) {
            return;
        }
        if (usesBinary) {
            js.append("""
                    function __qin_binary__(operator, left, right) {
                      switch (operator) {
                        case "+": return left + right;
                        case "-": return left - right;
                        case "*": return left * right;
                        case "/": return left / right;
                        case "%": return left % right;
                        case "|": return left | right;
                        case "&": return left & right;
                        case "^": return left ^ right;
                        case "<<": return left << right;
                        case ">>": return left >> right;
                        case ">>>": return left >>> right;
                        case "==": return left == right;
                        case "!=": return left != right;
                        case "===": return left === right;
                        case "!==": return left !== right;
                        case "<": return left < right;
                        case "<=": return left <= right;
                        case ">": return left > right;
                        case ">=": return left >= right;
                        case "instanceof": return __qin_instanceof__(left, right);
                        case "&&": return left && right;
                        case "||": return left || right;
                        default: throw new Error("Unsupported Qin binary operator: " + operator);
                      }
                    }
                    """);
        }
        if (usesLogical) {
            js.append("""
                    function __qin_logical__(operator, left, right) {
                      switch (operator) {
                        case "&&": return left && right;
                        case "||": return left || right;
                        default: throw new Error("Unsupported Qin logical operator: " + operator);
                      }
                    }
                    """);
        }
    }

    private void emitStructuralObjectHelper(StringBuilder js) {
        js.append("""
                function __qin_structural_object__(value) {
                  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
                  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
                }
                """);
    }

    private void emitJavaFunctionalRuntime(StringBuilder js) {
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__qin_java_functional");
            return;
        }
        if (js.indexOf("function __qin_java_functional") >= 0) {
            return;
        }
        js.append("""
                function __qin_java_functional(fn) {
                  if (fn == null || fn.__qinJavaFunctional) return fn;
                  const functional = (...args) => fn(...args);
                  functional.__qinJavaFunctional = true;
                  functional.get = () => fn();
                  functional.run = () => fn();
                  functional.execute = () => fn();
                  functional.apply = (...args) => fn(...args);
                  functional.accept = (...args) => {
                    fn(...args);
                    return null;
                  };
                  functional.test = (...args) => !!fn(...args);
                  functional.compare = (...args) => fn(...args);
                  __qin_copy_subhuti_rule_metadata(functional, fn);
                  return functional;
                }

                function __qin_subhuti_rule_name(source, fallbackRuleName = "") {
                  if (source == null) return String(fallbackRuleName || "");
                  const directRuleName = source.__qinSubhutiRuleName || source.name || "";
                  if (directRuleName) return String(directRuleName);
                  const nestedMethod = typeof source.method === "function" ? source.method : null;
                  if (nestedMethod) {
                    const nestedMethodRuleName = nestedMethod.__qinSubhutiRuleName || nestedMethod.name || "";
                    if (nestedMethodRuleName) return String(nestedMethodRuleName);
                  }
                  const nestedValue = typeof source.value === "function" ? source.value : null;
                  if (nestedValue) {
                    const nestedValueRuleName = nestedValue.__qinSubhutiRuleName || nestedValue.name || "";
                    if (nestedValueRuleName) return String(nestedValueRuleName);
                  }
                  return String(fallbackRuleName || "");
                }

                function __qin_copy_subhuti_rule_metadata(target, source, fallbackRuleName = "") {
                  if (target == null || source == null) return target;
                  const ruleName = __qin_subhuti_rule_name(source, fallbackRuleName);
                  if (!(source.__isSubhutiRule__ === true || source.__qinSubhutiRuleWrapped === true || ruleName || typeof source.method === "function" || typeof source.value === "function")) {
                    return target;
                  }
                  target.__isSubhutiRule__ = true;
                  target.__qinSubhutiRuleWrapped = true;
                  if (ruleName) {
                    target.__qinSubhutiRuleName = ruleName;
                    try {
                      Object.defineProperty(target, "name", {
                        value: ruleName,
                        writable: false,
                        enumerable: false,
                        configurable: true
                      });
                    } catch (error) {
                    }
                  }
                  if (typeof source.method === "function") {
                    const nestedSource = source.method;
                    const nestedRuleName = nestedSource.__qinSubhutiRuleName || nestedSource.name || ruleName;
                    const nestedTarget = nestedSource === source || nestedSource.method === nestedSource
                      ? (...args) => nestedSource(...args)
                      : nestedSource;
                    __qin_copy_subhuti_rule_metadata(nestedTarget, nestedSource, nestedRuleName);
                    target.method = nestedTarget;
                  }
                  if (typeof source.value === "function") {
                    const nestedValueSource = source.value;
                    const nestedValueRuleName = nestedValueSource.__qinSubhutiRuleName || nestedValueSource.name || ruleName;
                    const nestedValueTarget = nestedValueSource === source || nestedValueSource.method === nestedValueSource
                      ? (...args) => nestedValueSource(...args)
                      : nestedValueSource;
                    __qin_copy_subhuti_rule_metadata(nestedValueTarget, nestedValueSource, nestedValueRuleName);
                    target.value = nestedValueTarget;
                  }
                  return target;
                }
                """);
    }

    private void emitSubhutiRuleRuntimeHelpers(StringBuilder js, QinIrProgram program) {
        if (externalJavaSdkRuntime) {
            if (program == null || usesSubhutiRuleMethod(program)) {
                requireExternalJavaSdkRuntime("__qin_subhuti_rule_cache_key");
            }
            return;
        }
        if (program != null && !usesSubhutiRuleMethod(program)) {
            return;
        }
        emitJavaHashRuntimeHelpers(js);
        js.append("""
                let __qin_subhuti_next_rule_cache_id = 1;
                const __qin_subhuti_rule_cache_identity_ids = new Map();
                const __qin_subhuti_rule_cache_value_buckets = new Map();
                function __qin_subhuti_identity_rule_cache_id(value) {
                  if (!__qin_subhuti_rule_cache_identity_ids.has(value)) {
                    __qin_subhuti_rule_cache_identity_ids.set(value, __qin_subhuti_next_rule_cache_id++);
                  }
                  return __qin_subhuti_rule_cache_identity_ids.get(value);
                }
                function __qin_subhuti_value_rule_cache_id(value) {
                  const hash = __qin_java_hash_key__(value);
                  let bucket = __qin_subhuti_rule_cache_value_buckets.get(hash);
                  if (bucket == null) {
                    bucket = [];
                    __qin_subhuti_rule_cache_value_buckets.set(hash, bucket);
                  }
                  for (const entry of bucket) {
                    if (__qin_java_hash_key_equals__(entry.value, value)) {
                      return entry.id;
                    }
                  }
                  const id = __qin_subhuti_next_rule_cache_id++;
                  bucket.push({ value, id });
                  return id;
                }
                function __qin_subhuti_rule_cache_key(args) {
                  if (args == null || args.length === 0) return "";
                  const format = (value) => {
                    if (value == null) return "null";
                    const type = typeof value;
                    if (type === "string") return value;
                    if (type === "number" || type === "boolean" || type === "bigint") return "" + value;
                    if (Array.isArray(value)) return "[" + value.map(format).join(", ") + "]";
                    if (type === "object" || type === "function") {
                      if (typeof value.hashCode === "function" || typeof value.equals === "function") {
                        return type + "#value:" + __qin_subhuti_value_rule_cache_id(value);
                      }
                      return type + "#identity:" + __qin_subhuti_identity_rule_cache_id(value);
                    }
                    return "" + value;
                  };
                  const parts = [];
                  for (let i = 0; i < args.length; i++) {
                    parts.push(format(args[i]));
                  }
                  return "[" + parts.join(", ") + "]";
                }
                """);
    }

    private boolean usesSubhutiRuleMethod(QinIrProgram program) {
        for (QinIrClassDeclaration classDeclaration : program.classDeclarations()) {
            for (QinIrMethodDeclaration method : classDeclaration.methods()) {
                if (isSubhutiRuleMethod(method)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean usesBuiltin(QinIrProgram program, String methodName) {
        for (QinIrConstDeclaration declaration : program.declarations()) {
            if (usesBuiltin(declaration.initializer(), methodName)) {
                return true;
            }
        }
        for (QinIrExpressionStatement expressionStatement : program.expressionStatements()) {
            if (usesBuiltin(expressionStatement.expression(), methodName)) {
                return true;
            }
        }
        for (QinIrConsoleLogValue consoleValueLog : program.consoleValueLogs()) {
            if (usesBuiltin(consoleValueLog.value(), methodName)) {
                return true;
            }
        }
        for (QinIrConsoleLogJavaStaticCall call : program.javaStaticConsoleLogs()) {
            for (QinIrExpression argument : call.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
        }
        for (QinIrJavaInstanceMethodCall call : program.javaInstanceMethodCalls()) {
            for (QinIrExpression argument : call.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
        }
        for (QinIrConsoleLogJavaInstanceCall call : program.javaInstanceConsoleLogs()) {
            for (QinIrExpression argument : call.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
        }
        for (QinIrClassDeclaration classDeclaration : program.classDeclarations()) {
            for (QinIrFieldDeclaration field : classDeclaration.fields()) {
                if (usesBuiltin(field.initializer(), methodName)) {
                    return true;
                }
            }
            for (QinIrMethodDeclaration method : classDeclaration.methods()) {
                if (usesBuiltin(method.returnExpression(), methodName)) {
                    return true;
                }
                if (usesBuiltin(method.bodyStatements(), methodName)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean usesBuiltin(List<QinIrStatement> statements, String methodName) {
        for (QinIrStatement statement : statements) {
            if (statement instanceof QinIrLocalDeclarationStatement localDeclarationStatement) {
                if (usesBuiltin(localDeclarationStatement.initializer(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrStatementExpression statementExpression) {
                if (usesBuiltin(statementExpression.expression(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrReturnStatement returnStatement) {
                if (usesBuiltin(returnStatement.value(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrThrowStatement throwStatement) {
                if (usesBuiltin(throwStatement.value(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrIfStatement ifStatement) {
                if (usesBuiltin(ifStatement.test(), methodName)
                        || usesBuiltin(ifStatement.consequent(), methodName)
                        || usesBuiltin(ifStatement.alternate(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrWhileStatementNode whileStatement) {
                if (usesBuiltin(whileStatement.test(), methodName)
                        || usesBuiltin(whileStatement.body(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrDoWhileStatementNode doWhileStatement) {
                if (usesBuiltin(doWhileStatement.body(), methodName)
                        || usesBuiltin(doWhileStatement.test(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrForStatement forStatement) {
                for (QinIrLocalVariableDeclaration declaration : forStatement.initializerDeclarations()) {
                    if (usesBuiltin(declaration.initializer(), methodName)) {
                        return true;
                    }
                }
                for (QinIrExpression expression : forStatement.initializerExpressions()) {
                    if (usesBuiltin(expression, methodName)) {
                        return true;
                    }
                }
                if (usesBuiltin(forStatement.test(), methodName)) {
                    return true;
                }
                for (QinIrExpression expression : forStatement.updateExpressions()) {
                    if (usesBuiltin(expression, methodName)) {
                        return true;
                    }
                }
                if (usesBuiltin(forStatement.body(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrForEachStatement forEachStatement) {
                if (usesBuiltin(forEachStatement.iterable(), methodName)
                        || usesBuiltin(forEachStatement.body(), methodName)) {
                    return true;
                }
                continue;
            }
            if (statement instanceof QinIrTryStatement tryStatement) {
                for (QinIrTryResource resource : tryStatement.resources()) {
                    if ((resource.initializer() != null && usesBuiltin(resource.initializer(), methodName))
                            || (resource.reference() != null && usesBuiltin(resource.reference(), methodName))) {
                        return true;
                    }
                }
                if (usesBuiltin(tryStatement.tryBody(), methodName)
                        || usesBuiltin(tryStatement.finallyBody(), methodName)) {
                    return true;
                }
                for (QinIrCatchClause catchClause : tryStatement.catchClauses()) {
                    if (usesBuiltin(catchClause.body(), methodName)) {
                        return true;
                    }
                }
                continue;
            }
            if (statement instanceof QinIrSwitchStatement switchStatement) {
                if (usesBuiltin(switchStatement.discriminant(), methodName)) {
                    return true;
                }
                for (QinIrSwitchCase switchCase : switchStatement.cases()) {
                    if (usesBuiltin(switchCase.test(), methodName)
                            || usesBuiltin(switchCase.consequent(), methodName)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean usesBuiltin(QinIrExpression expression, String methodName) {
        if (expression == null) {
            return false;
        }
        if (expression instanceof QinIrOptionalCallExpression call) {
            if (usesBuiltin(call.callee(), methodName)) {
                return true;
            }
            for (QinIrExpression argument : call.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrAssignmentExpression assignmentExpression) {
            return usesBuiltin(assignmentExpression.target(), methodName)
                    || usesBuiltin(assignmentExpression.value(), methodName);
        }
        if (expression instanceof QinIrLocalDeclarationExpression localDeclarationExpression) {
            return usesBuiltin(localDeclarationExpression.initializer(), methodName);
        }
        if (expression instanceof QinIrThrowExpression throwExpression) {
            return usesBuiltin(throwExpression.value(), methodName);
        }
        if (expression instanceof QinIrCastExpression castExpression) {
            return usesBuiltin(castExpression.expression(), methodName);
        }
        if (expression instanceof QinIrUnaryExpression unaryExpression) {
            return usesBuiltin(unaryExpression.operand(), methodName);
        }
        if (expression instanceof QinIrIfExpression ifExpression) {
            return usesBuiltin(ifExpression.test(), methodName)
                    || usesBuiltin(ifExpression.consequent(), methodName)
                    || usesBuiltin(ifExpression.alternate(), methodName);
        }
        if (expression instanceof QinIrShortCircuitExpression shortCircuitExpression) {
            return usesBuiltin(shortCircuitExpression.left(), methodName)
                    || usesBuiltin(shortCircuitExpression.right(), methodName);
        }
        if (expression instanceof QinIrFunctionLiteral functionLiteral) {
            return (functionLiteral.returnExpression() != null && usesBuiltin(functionLiteral.returnExpression(), methodName))
                    || usesBuiltin(functionLiteral.bodyStatements(), methodName);
        }
        if (expression instanceof QinIrForExpression forExpression) {
            for (QinIrLocalVariableDeclaration declaration : forExpression.initializerDeclarations()) {
                if (usesBuiltin(declaration.initializer(), methodName)) {
                    return true;
                }
            }
            for (QinIrExpression initializerExpression : forExpression.initializerExpressions()) {
                if (usesBuiltin(initializerExpression, methodName)) {
                    return true;
                }
            }
            if (usesBuiltin(forExpression.test(), methodName)) {
                return true;
            }
            for (QinIrExpression updateExpression : forExpression.updateExpressions()) {
                if (usesBuiltin(updateExpression, methodName)) {
                    return true;
                }
            }
            for (QinIrLocalVariableDeclaration declaration : forExpression.bodyLocalDeclarations()) {
                if (usesBuiltin(declaration.initializer(), methodName)) {
                    return true;
                }
            }
            for (QinIrExpression bodyExpression : forExpression.bodyExpressions()) {
                if (usesBuiltin(bodyExpression, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrForEachExpression forEachExpression) {
            if (usesBuiltin(forEachExpression.iterable(), methodName)) {
                return true;
            }
            for (QinIrLocalVariableDeclaration declaration : forEachExpression.bodyLocalDeclarations()) {
                if (usesBuiltin(declaration.initializer(), methodName)) {
                    return true;
                }
            }
            for (QinIrExpression bodyExpression : forEachExpression.bodyExpressions()) {
                if (usesBuiltin(bodyExpression, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrDoWhileExpression doWhileExpression) {
            for (QinIrLocalVariableDeclaration declaration : doWhileExpression.localDeclarations()) {
                if (usesBuiltin(declaration.initializer(), methodName)) {
                    return true;
                }
            }
            for (QinIrExpression bodyExpression : doWhileExpression.bodyExpressions()) {
                if (usesBuiltin(bodyExpression, methodName)) {
                    return true;
                }
            }
            return usesBuiltin(doWhileExpression.test(), methodName);
        }
        if (expression instanceof QinIrWhileExpression whileExpression) {
            if (usesBuiltin(whileExpression.test(), methodName)) {
                return true;
            }
            for (QinIrLocalVariableDeclaration declaration : whileExpression.localDeclarations()) {
                if (usesBuiltin(declaration.initializer(), methodName)) {
                    return true;
                }
            }
            for (QinIrExpression bodyExpression : whileExpression.bodyExpressions()) {
                if (usesBuiltin(bodyExpression, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrSwitchExpression switchExpression) {
            if (usesBuiltin(switchExpression.discriminant(), methodName)) {
                return true;
            }
            for (QinIrSwitchCase switchCase : switchExpression.cases()) {
                if (usesBuiltin(switchCase.test(), methodName)
                        || usesBuiltin(switchCase.consequent(), methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrArrayLiteral arrayLiteral) {
            for (QinIrExpression element : arrayLiteral.elements()) {
                if (usesBuiltin(element, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrArrayCreationExpression arrayCreationExpression) {
            for (QinIrExpression dimension : arrayCreationExpression.dimensions()) {
                if (usesBuiltin(dimension, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression) {
            if (methodName.equals(builtinCallExpression.methodName())) {
                return true;
            }
            for (QinIrExpression argument : builtinCallExpression.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrJavaNewExpression javaNewExpression) {
            for (QinIrExpression argument : javaNewExpression.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrJavaMethodReferenceExpression) {
            return false;
        }
        if (expression instanceof QinIrJavaInstanceofPatternExpression instanceofPatternExpression) {
            return usesBuiltin(instanceofPatternExpression.value(), methodName);
        }
        if (expression instanceof QinIrJavaInstanceofExpression instanceofExpression) {
            return usesBuiltin(instanceofExpression.value(), methodName);
        }
        if (expression instanceof QinIrStaticMethodCallExpression staticMethodCallExpression) {
            for (QinIrExpression argument : staticMethodCallExpression.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrInstanceMethodCallExpression instanceMethodCallExpression) {
            if (usesBuiltin(instanceMethodCallExpression.receiver(), methodName)) {
                return true;
            }
            for (QinIrExpression argument : instanceMethodCallExpression.arguments()) {
                if (usesBuiltin(argument, methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrObjectLiteral objectLiteral) {
            for (QinIrObjectProperty property : objectLiteral.properties()) {
                if (usesBuiltin(property.value(), methodName)) {
                    return true;
                }
            }
            return false;
        }
        if (expression instanceof QinIrLetExpression letExpression) {
            for (QinIrLocalVariableDeclaration declaration : letExpression.localDeclarations()) {
                if (usesBuiltin(declaration.initializer(), methodName)) {
                    return true;
                }
            }
            for (QinIrExpression leadingExpression : letExpression.leadingExpressions()) {
                if (usesBuiltin(leadingExpression, methodName)) {
                    return true;
                }
            }
            return usesBuiltin(letExpression.resultExpression(), methodName);
        }
        if (expression instanceof QinIrSequenceExpression sequenceExpression) {
            for (QinIrExpression leadingExpression : sequenceExpression.leadingExpressions()) {
                if (usesBuiltin(leadingExpression, methodName)) {
                    return true;
                }
            }
            return usesBuiltin(sequenceExpression.resultExpression(), methodName);
        }
        if (expression instanceof QinIrPropertyAccessExpression propertyAccessExpression) {
            return usesBuiltin(propertyAccessExpression.receiver(), methodName);
        }
        return false;
    }

    private void emitObjectLiteral(StringBuilder js, QinIrObjectLiteral objectLiteral) {
        js.append("{ ");
        List<QinIrObjectProperty> properties = objectLiteral.properties();
        for (int i = 0; i < properties.size(); i++) {
            QinIrObjectProperty property = properties.get(i);
            js.append(property.key()).append(": ");
            emitExpression(js, property.value());
            if (i < properties.size() - 1) {
                js.append(", ");
            }
        }
        js.append(" }");
    }

    private void emitArrayLiteral(StringBuilder js, QinIrArrayLiteral arrayLiteral) {
        js.append("[");
        List<QinIrExpression> elements = arrayLiteral.elements();
        for (int i = 0; i < elements.size(); i++) {
            emitExpression(js, elements.get(i));
            if (i < elements.size() - 1) {
                js.append(", ");
            }
        }
        js.append("]");
    }

    private void emitArrayCreation(StringBuilder js, QinIrArrayCreationExpression arrayCreationExpression) {
        emitArrayCreation(js, arrayCreationExpression, 0);
    }

    private void emitArrayCreation(
            StringBuilder js,
            QinIrArrayCreationExpression arrayCreationExpression,
            int dimensionIndex) {
        js.append("Array.from({ length: ");
        emitExpression(js, arrayCreationExpression.dimensions().get(dimensionIndex));
        js.append(" }, () => ");
        if (dimensionIndex + 1 < arrayCreationExpression.dimensions().size()) {
            emitArrayCreation(js, arrayCreationExpression, dimensionIndex + 1);
        } else {
            js.append(javaArrayCreationDefaultElement(arrayCreationExpression));
        }
        js.append(")");
    }

    private String javaArrayCreationDefaultElement(QinIrArrayCreationExpression arrayCreationExpression) {
        if (arrayCreationExpression.trailingEmptyDimensions() > 0) {
            return "null";
        }
        return javaDefaultFieldInitializer(arrayCreationExpression.componentType());
    }

    private void emitJavaClassLiteral(StringBuilder js, QinIrJavaClassLiteralExpression classLiteralExpression) {
        String displayName = classLiteralExpression.binaryName() == null
                ? classLiteralExpression.typeName()
                : classLiteralExpression.binaryName();
        requireExternalJavaSdkRuntime("__qin_java_class_info__");
        String constructorReference = classLiteralExpression.binaryName() == null
                ? null
                : javaOwnerReference(classLiteralExpression.binaryName(), simpleClassName(classLiteralExpression.binaryName()));
        boolean interfaceOwner = classLiteralExpression.binaryName() != null
                && isJavaInterfaceOwner(classLiteralExpression.binaryName());
        js.append("__qin_java_class_info__(");
        js.append(constructorReference != null && !interfaceOwner ? constructorReference : "null");
        js.append(", { name: \"")
                .append(escapeJs(displayName))
                .append("\"");
        if (interfaceOwner) {
            js.append(", interfaceName: \"")
                    .append(escapeJs(classLiteralExpression.binaryName()))
                    .append("\"");
        }
        js.append(" })");
    }

    private void emitClassDeclarations(StringBuilder js, List<QinIrClassDeclaration> classDeclarations) {
        Map<String, Integer> simpleNameCounts = javaClassSimpleNameCounts(classDeclarations);
        emitJavaRecordRuntimesRequiredByOverloadGuards(js, classDeclarations);
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            js.append("class ").append(jsClassReference(classDeclaration.binaryName()));
            if (classDeclaration.superType() != null) {
                js.append(" extends ").append(jsClassReference(classDeclaration.superType().binaryName()));
            }
            js.append(" {\n");
            Map<String, String> previousFieldAliases = currentJavaFieldAliases;
            QinIrClassDeclaration previousClassDeclaration = currentJavaClassDeclaration;
            currentJavaFieldAliases = javaFieldAliases(classDeclaration);
            currentJavaClassDeclaration = classDeclaration;
            emitTypeScriptFieldDeclarations(js, classDeclaration);
            List<QinIrMethodDeclaration> explicitConstructors = explicitConstructors(classDeclaration);
            emitClassConstructor(js, classDeclaration, explicitConstructors);
            emitClassConstructorInitializers(js, classDeclaration, explicitConstructors);
            emitClassMethods(js, classDeclaration);
            emitJavaRecordDefaultMethods(js, classDeclaration);
            currentJavaFieldAliases = previousFieldAliases;
            currentJavaClassDeclaration = previousClassDeclaration;
            js.append("}\n");
            emitJavaInterfaceDeclarationMetadata(js, classDeclaration);
            emitJavaInterfaceMetadata(js, classDeclaration);
            emitJavaClassSimpleNameAlias(js, classDeclaration, simpleNameCounts);
        }
        List<QinIrClassDeclaration> simpleEnums = classDeclarations.stream()
                .filter(this::isEnumWithOnlyDefaultConstants)
                .toList();
        // A static initializer can read an enum constant declared later in the same module.
        emitJavaEnumStaticValues(js, simpleEnums);
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            emitStaticFieldInitializers(js, classDeclaration);
            emitStaticInitializers(js, classDeclaration);
        }
        emitJavaEnumStaticValues(js, classDeclarations.stream()
                .filter(declaration -> !isEnumWithOnlyDefaultConstants(declaration))
                .toList());
        if (!classDeclarations.isEmpty()) {
            js.append("\n");
        }
    }

    private void emitJavaRecordRuntimesRequiredByOverloadGuards(
            StringBuilder js,
            List<QinIrClassDeclaration> classDeclarations) {
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            for (QinIrMethodDeclaration method : classDeclaration.methods()) {
                for (QinIrParameter parameter : method.parameters()) {
                    ensureJavaRecordRuntimeForTypeGuard(js, parameter.type());
                    if (parameter.varargs()) {
                        ensureJavaRecordRuntimeForTypeGuard(js, varargsElementType(parameter.type()));
                    }
                }
            }
        }
    }

    private void ensureJavaRecordRuntimeForTypeGuard(StringBuilder js, QinIrTypeRef type) {
        if (type == null || type.kind() != QinIrTypeKind.CLASS || type.binaryName() == null) {
            return;
        }
        ensureJavaRecordRuntime(js, type.binaryName());
        for (QinIrTypeRef typeArgument : type.typeArguments()) {
            ensureJavaRecordRuntimeForTypeGuard(js, typeArgument);
        }
    }

    private void emitJavaInterfaceMetadata(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        Set<String> interfaceNames = javaInterfaceNames(classDeclaration.implementsTypes());
        if (interfaceNames.isEmpty()) {
            return;
        }
        js.append(jsClassReference(classDeclaration.binaryName()))
                .append(".__qin_java_interfaces = [");
        int index = 0;
        for (String interfaceName : interfaceNames) {
            if (index++ > 0) {
                js.append(", ");
            }
            js.append("\"").append(escapeJs(interfaceName)).append("\"");
        }
        js.append("];\n");
    }

    private void emitJavaInterfaceDeclarationMetadata(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        if (!classDeclaration.interfaceClass()) {
            return;
        }
        js.append(jsClassReference(classDeclaration.binaryName()))
                .append(".__qin_java_interface = true;\n");
    }

    private Set<String> javaInterfaceNames(List<QinIrTypeRef> interfaceTypes) {
        Set<String> interfaceNames = new LinkedHashSet<>();
        for (QinIrTypeRef interfaceType : interfaceTypes) {
            if (interfaceType.binaryName() == null) {
                continue;
            }
            collectGeneratedInterfaceName(interfaceType.binaryName(), interfaceNames);
            Class<?> interfaceClass = loadJavaOwnerIfAvailable(interfaceType.binaryName());
            if (interfaceClass != null) {
                collectJavaInterfaceName(interfaceClass, interfaceNames);
            }
        }
        return interfaceNames;
    }

    private void collectGeneratedInterfaceName(String binaryName, Set<String> interfaceNames) {
        if (binaryName == null || !interfaceNames.add(binaryName)) {
            return;
        }
        QinIrClassDeclaration generatedInterface = generatedClassesByBinaryName.get(binaryName);
        if (generatedInterface == null) {
            return;
        }
        for (QinIrTypeRef parentInterface : generatedInterface.implementsTypes()) {
            collectGeneratedInterfaceName(parentInterface.binaryName(), interfaceNames);
        }
    }

    private void emitTypeScriptFieldDeclarations(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        if (!emitTypeAnnotations()) {
            return;
        }
        for (QinIrFieldDeclaration field : classDeclaration.fields()) {
            js.append("  ");
            if (field.staticField() || isJavaEnumConstant(classDeclaration, field)) {
                js.append("static ");
            }
            js.append(jsCurrentJavaFieldName(field.name()));
            emitNullableTypeAnnotation(js, field.type());
            js.append(" = ");
            if (classDeclaration.interfaceClass() && field.staticField() && field.initializer() != null) {
                emitExpression(js, field.initializer());
            } else {
                js.append(javaDefaultFieldInitializer(field.type()));
            }
            js.append(" as any;\n");
        }
    }

    private String javaDefaultFieldInitializer(QinIrTypeRef type) {
        if (type == null) {
            return "null";
        }
        return switch (type.kind()) {
            case BOOLEAN -> "false";
            case INT, DOUBLE -> "0";
            default -> "null";
        };
    }

    private boolean emitJavaArrayConstructorMethodReference(StringBuilder js, String ownerBinaryName) {
        int dimensions = javaArrayDimensions(ownerBinaryName);
        if (dimensions <= 0) {
            return false;
        }
        requireExternalJavaSdkRuntime("__qin_java_new_array__");
        js.append("((...__qin_args) => __qin_java_new_array__(\"")
                .append(escapeJs(ownerBinaryName))
                .append("\", (__qin_args.length === 0 ? 0 : Number(__qin_args[0]))))");
        return true;
    }

    private int javaArrayDimensions(String binaryName) {
        if (binaryName == null || binaryName.isBlank()) {
            return 0;
        }
        if (binaryName.startsWith("[")) {
            int dimensions = 0;
            while (dimensions < binaryName.length() && binaryName.charAt(dimensions) == '[') {
                dimensions++;
            }
            return dimensions;
        }
        int dimensions = 0;
        String remaining = binaryName;
        while (remaining.endsWith("[]")) {
            dimensions++;
            remaining = remaining.substring(0, remaining.length() - 2);
        }
        return dimensions;
    }

    private String javaArrayConstructorDefaultElement(String binaryName, int dimensions) {
        if (dimensions > 1 || binaryName == null || binaryName.isBlank()) {
            return "null";
        }
        if (binaryName.startsWith("[")) {
            char component = binaryName.length() > dimensions ? binaryName.charAt(dimensions) : 'L';
            return component == 'Z' ? "false" : (isPrimitiveArrayDescriptor(component) ? "0" : "null");
        }
        String component = binaryName;
        while (component.endsWith("[]")) {
            component = component.substring(0, component.length() - 2);
        }
        return "boolean".equals(component) ? "false" : (isPrimitiveArrayComponent(component) ? "0" : "null");
    }

    private boolean isPrimitiveArrayDescriptor(char descriptor) {
        return switch (descriptor) {
            case 'B', 'C', 'D', 'F', 'I', 'J', 'S', 'Z' -> true;
            default -> false;
        };
    }

    private boolean isPrimitiveArrayComponent(String component) {
        return switch (component) {
            case "byte", "char", "double", "float", "int", "long", "short", "boolean" -> true;
            default -> false;
        };
    }

    private Map<String, Integer> javaClassSimpleNameCounts(List<QinIrClassDeclaration> classDeclarations) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            counts.merge(classDeclaration.simpleName(), 1, Integer::sum);
        }
        return counts;
    }

    private boolean hasJavaRecordClass(List<QinIrClassDeclaration> classDeclarations) {
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            if (classDeclaration.recordClass()) {
                return true;
            }
        }
        return false;
    }

    private void emitJavaClassSimpleNameAlias(
            StringBuilder js,
            QinIrClassDeclaration classDeclaration,
            Map<String, Integer> simpleNameCounts) {
        String simpleName = classDeclaration.simpleName();
        String classReference = jsClassReference(classDeclaration.binaryName());
        if (!isJsIdentifier(simpleName)
                || simpleName.equals(classReference)
                || simpleNameCounts.getOrDefault(simpleName, 0) != 1) {
            return;
        }
        js.append("const ").append(simpleName).append(" = ").append(classReference).append(";\n");
    }

    private void emitJavaEnumStaticValues(StringBuilder js, List<QinIrClassDeclaration> classDeclarations) {
        if (!hasJavaEnumStaticValues(classDeclarations)) {
            return;
        }
        if (externalJavaSdkRuntime) {
            requireExternalJavaSdkRuntime("__qin_init_enum_value");
        } else {
            emitJavaEnumValueRuntimeHelper(js);
        }
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            if (!isJavaEnumClass(classDeclaration)) {
                continue;
            }
            int ordinal = 0;
            for (QinIrFieldDeclaration field : classDeclaration.fields()) {
                if (!isJavaEnumConstant(classDeclaration, field)) {
                    continue;
                }
                js.append(jsClassReference(classDeclaration.binaryName()))
                        .append(".")
                        .append(jsJavaFieldName(field.name()))
                        .append(" = __qin_init_enum_value(");
                if (field.initializer() == null) {
                    js.append("new ").append(jsClassReference(classDeclaration.binaryName())).append("()");
                } else {
                    emitExpression(js, field.initializer());
                }
                js.append(", \"")
                        .append(escapeJs(field.name()))
                        .append("\", ")
                        .append(ordinal)
                        .append(");\n");
                ordinal++;
            }
        }
    }

    private void emitJavaEnumValueRuntimeHelper(StringBuilder js) {
        if (js.indexOf("function __qin_init_enum_value") >= 0) {
            return;
        }
        js.append("""
                function __qin_init_enum_value(value, name, ordinal) {
                  value.__qinEnumName = "" + name;
                  value.__qinEnumOrdinal = ordinal;
                  return value;
                }
                """);
    }

    private void emitJavaRecordDefaultMethods(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        if (!classDeclaration.recordClass()) {
            return;
        }
        List<QinIrFieldDeclaration> components = javaRecordComponentFields(classDeclaration);
        String classReference = jsClassReference(classDeclaration.binaryName());
        Set<String> instanceMethods = instanceMethodNames(classDeclaration);
        if (!instanceMethods.contains("equals")) {
            requireExternalJavaSdkRuntime("__qin_instanceof__");
            js.append("  equals(other: any): boolean {\n")
                    .append("    if (this === other) return true;\n")
                    .append("    if (!__qin_instanceof__(other, ").append(classReference).append(")) return false;\n");
            js.append("    const __qin_record_other: ").append(classReference).append(" = other;\n");
            if (components.isEmpty()) {
                js.append("    return true;\n");
            } else {
                js.append("    return ");
                for (int i = 0; i < components.size(); i++) {
                    QinIrFieldDeclaration component = components.get(i);
                    if (i > 0) {
                        js.append("\n      && ");
                    }
                    js.append("__qin_java_values_equal__(this.")
                            .append(jsJavaFieldName(component.name()))
                            .append(", __qin_record_other.")
                            .append(jsJavaFieldName(component.name()))
                            .append(")");
                }
                js.append(";\n");
            }
            js.append("  }\n");
        }
        if (!instanceMethods.contains("hashCode")) {
            js.append("  hashCode(): number {\n")
                    .append("    let result = 1;\n");
            for (QinIrFieldDeclaration component : components) {
                js.append("    result = result * 31 + __qin_java_value_hash_code__(this.")
                        .append(jsJavaFieldName(component.name()))
                        .append(");\n");
            }
            js.append("    return result;\n")
                    .append("  }\n");
        }
        if (!instanceMethods.contains("toString")) {
            js.append("  toString(): string {\n");
            if (components.isEmpty()) {
                js.append("    return \"").append(escapeJs(classDeclaration.simpleName())).append("[]\";\n");
            } else {
                js.append("    return [\"").append(escapeJs(classDeclaration.simpleName())).append("[\"");
                for (int i = 0; i < components.size(); i++) {
                    QinIrFieldDeclaration component = components.get(i);
                    if (i > 0) {
                        js.append(", \", \"");
                    }
                    js.append(", \"").append(escapeJs(component.name())).append("=\", this.")
                            .append(jsJavaFieldName(component.name()));
                }
                js.append(", \"]\"].join(\"\");\n");
            }
            js.append("  }\n");
        }
    }

    private List<QinIrFieldDeclaration> javaRecordComponentFields(QinIrClassDeclaration classDeclaration) {
        return classDeclaration.fields().stream()
                .filter(field -> !field.staticField())
                .toList();
    }

    private Set<String> instanceMethodNames(QinIrClassDeclaration classDeclaration) {
        Set<String> names = new LinkedHashSet<>();
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if (!method.staticMethod() && !"constructor".equals(method.name())) {
                names.add(method.name());
            }
        }
        return names;
    }

    private boolean hasJavaEnumStaticValues(List<QinIrClassDeclaration> classDeclarations) {
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            if (!isJavaEnumClass(classDeclaration)) {
                continue;
            }
            for (QinIrFieldDeclaration field : classDeclaration.fields()) {
                if (isJavaEnumConstant(classDeclaration, field)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isJavaEnumClass(QinIrClassDeclaration classDeclaration) {
        return classDeclaration.superType() != null
                && "java.lang.Enum".equals(classDeclaration.superType().binaryName());
    }

    private boolean isEnumWithOnlyDefaultConstants(QinIrClassDeclaration declaration) {
        return isJavaEnumClass(declaration) && declaration.staticInitializers().isEmpty()
                && explicitConstructors(declaration).isEmpty()
                && declaration.fields().stream().allMatch(field -> isJavaEnumConstant(declaration, field)
                        && (field.initializer() == null
                            || field.initializer() instanceof QinIrJavaNewExpression initializer
                                && initializer.ownerBinaryName().equals(declaration.binaryName())
                                && initializer.arguments().isEmpty()));
    }

    private boolean isJavaEnumConstant(QinIrClassDeclaration classDeclaration, QinIrFieldDeclaration field) {
        return isJavaEnumClass(classDeclaration)
                && field.type().binaryName() != null
                && field.type().binaryName().equals(classDeclaration.binaryName());
    }

    private List<QinIrMethodDeclaration> explicitConstructors(QinIrClassDeclaration classDeclaration) {
        List<QinIrMethodDeclaration> constructors = new java.util.ArrayList<>();
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if ("constructor".equals(method.name())) {
                constructors.add(method);
            }
        }
        return List.copyOf(constructors);
    }

    private void emitClassConstructor(
            StringBuilder js,
            QinIrClassDeclaration classDeclaration,
            List<QinIrMethodDeclaration> explicitConstructors) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        installStaticFieldBindingAliases(classDeclaration);
        js.append("  constructor(...__qin_args");
        if (emitTypeAnnotations()) {
            js.append(": any[]");
        }
        js.append(") {\n");
        if (!explicitConstructors.isEmpty()) {
            for (int constructorIndex = 0; constructorIndex < explicitConstructors.size(); constructorIndex++) {
                QinIrMethodDeclaration constructor = explicitConstructors.get(constructorIndex);
                int arity = constructor.parameters().size();
                String guard = isVarargsMethod(constructor)
                        ? overloadVarargsGuard(constructor)
                        : "__qin_args.length === " + arity + " && " + overloadTypeGuard(constructor);
                js.append("    if (").append(guard).append(") {\n");
                List<QinIrParameter> constructorParameters = constructor.parameters();
                for (int i = 0; i < constructorParameters.size(); i++) {
                    js.append("      const ")
                            .append(declareBindingName(constructorParameters.get(i).name()));
                    emitAnyTypeAnnotation(js);
                    js.append(" = __qin_args[")
                            .append(i)
                            .append("];\n");
                }
                emitSuperCall(js, classDeclaration, constructor, constructorParameters, "      ");
                js.append("      this.")
                        .append(constructorInitializerName(classDeclaration, arity, constructorIndex))
                        .append("(");
                for (int i = 0; i < constructorParameters.size(); i++) {
                    js.append(jsBindingName(constructorParameters.get(i).name()));
                    if (i < constructorParameters.size() - 1) {
                        js.append(", ");
                    }
                }
                js.append(");\n");
                js.append("      return;\n");
                js.append("    }\n");
            }
            js.append("    throw new Error(\"Unsupported Java constructor overload: ")
                    .append(escapeJs(classDeclaration.simpleName()))
                    .append("/\" + __qin_args.length);\n");
            js.append("  }\n");
            bindingAliases = previousAliases;
            return;
        }
        QinIrMethodDeclaration selectedConstructor = null;
        List<QinIrParameter> parameters = List.of();
        js.append("    if (__qin_args.length !== 0) {\n");
        js.append("      throw new Error(\"Unsupported Java constructor arity: ")
                .append(escapeJs(classDeclaration.simpleName()))
                .append("/\" + __qin_args.length);\n");
        js.append("    }\n");
        emitSuperCall(js, classDeclaration, selectedConstructor, parameters, "    ");
        emitFieldInitializers(js, classDeclaration);
        js.append("  }\n");
        bindingAliases = previousAliases;
    }

    private void emitClassConstructorInitializers(
            StringBuilder js,
            QinIrClassDeclaration classDeclaration,
            List<QinIrMethodDeclaration> explicitConstructors) {
        if (explicitConstructors.isEmpty()) {
            return;
        }
        for (int constructorIndex = 0; constructorIndex < explicitConstructors.size(); constructorIndex++) {
            emitClassConstructorInitializer(js, classDeclaration, explicitConstructors.get(constructorIndex), constructorIndex);
        }
    }

    private void emitClassConstructorInitializer(
            StringBuilder js,
            QinIrClassDeclaration classDeclaration,
            QinIrMethodDeclaration constructor,
            int constructorIndex) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        installStaticFieldBindingAliases(classDeclaration);
        List<QinIrParameter> parameters = constructor.parameters();
        js.append("  ").append(constructorInitializerName(classDeclaration, parameters.size(), constructorIndex)).append("(");
        for (int i = 0; i < parameters.size(); i++) {
            QinIrParameter parameter = parameters.get(i);
            js.append(declareBindingName(parameter.name()));
            emitTypeAnnotation(js, parameter.type());
            if (i < parameters.size() - 1) {
                js.append(", ");
            }
        }
        js.append(")");
        if (emitTypeAnnotations()) {
            js.append(": void");
        }
        js.append(" {\n");
        emitPatternVariableDeclarations(js, constructor.bodyStatements(), constructor.returnExpression(), "    ");
        if (!hasThisConstructorDelegation(constructor)) {
            emitFieldInitializers(js, classDeclaration);
        }
        if (!constructor.bodyStatements().isEmpty()) {
            emitStatements(js, constructor.bodyStatements(), "    ");
        } else if (constructor.returnExpression() != null) {
            js.append("    ");
            emitExpression(js, constructor.returnExpression());
            js.append(";\n");
        }
        js.append("  }\n");
        bindingAliases = previousAliases;
    }

    private void emitSuperCall(
            StringBuilder js,
            QinIrClassDeclaration classDeclaration,
            QinIrMethodDeclaration constructor,
            List<QinIrParameter> parameters,
            String indent) {
        if (classDeclaration.superType() != null) {
            js.append(indent).append("super(");
            List<QinIrExpression> superArguments = constructor == null
                    ? List.of()
                    : constructor.superArguments();
            if (!superArguments.isEmpty()) {
                for (int i = 0; i < superArguments.size(); i++) {
                    emitExpression(js, superArguments.get(i));
                    if (i < superArguments.size() - 1) {
                        js.append(", ");
                    }
                }
            }
            js.append(");\n");
        }
    }

    private boolean hasThisConstructorDelegation(QinIrMethodDeclaration constructor) {
        return usesThisConstructorDelegation(constructor.returnExpression());
    }

    private boolean usesThisConstructorDelegation(QinIrExpression expression) {
        if (expression == null) {
            return false;
        }
        if (expression instanceof QinIrInstanceMethodCallExpression methodCallExpression) {
            return "constructor".equals(methodCallExpression.methodName())
                    && methodCallExpression.receiver() instanceof QinIrThisExpression;
        }
        if (expression instanceof QinIrLetExpression letExpression) {
            for (QinIrExpression leadingExpression : letExpression.leadingExpressions()) {
                if (usesThisConstructorDelegation(leadingExpression)) {
                    return true;
                }
            }
            return usesThisConstructorDelegation(letExpression.resultExpression());
        }
        if (expression instanceof QinIrIfExpression ifExpression) {
            return usesThisConstructorDelegation(ifExpression.consequent())
                    || usesThisConstructorDelegation(ifExpression.alternate());
        }
        if (expression instanceof QinIrUnaryExpression unaryExpression) {
            return usesThisConstructorDelegation(unaryExpression.operand());
        }
        if (expression instanceof QinIrShortCircuitExpression shortCircuitExpression) {
            return usesThisConstructorDelegation(shortCircuitExpression.left())
                    || usesThisConstructorDelegation(shortCircuitExpression.right());
        }
        return false;
    }

    private void emitFieldInitializers(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        for (QinIrFieldDeclaration field : classDeclaration.fields()) {
            if (field.staticField() || isJavaEnumConstant(classDeclaration, field)) {
                continue;
            }
            js.append("    this.").append(jsCurrentJavaFieldName(field.name())).append(" = ");
            if (field.initializer() == null) {
                js.append(javaDefaultFieldInitializer(field.type()));
            } else {
                emitExpression(js, field.initializer());
            }
            js.append(";\n");
        }
    }

    private void emitStaticFieldInitializers(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        Map<String, String> previousFieldAliases = currentJavaFieldAliases;
        Map<String, String> previousBindingAliases = bindingAliases;
        currentJavaFieldAliases = javaFieldAliases(classDeclaration);
        bindingAliases = new LinkedHashMap<>(previousBindingAliases);
        installStaticFieldBindingAliases(classDeclaration);
        for (QinIrFieldDeclaration field : classDeclaration.fields()) {
            if (!field.staticField() || isJavaEnumConstant(classDeclaration, field)) {
                continue;
            }
            if (emitTypeAnnotations() && classDeclaration.interfaceClass()) {
                continue;
            }
            js.append(jsClassReference(classDeclaration.binaryName()))
                    .append(".")
                    .append(jsCurrentJavaFieldName(field.name()))
                    .append(" = ");
            if (field.initializer() == null) {
                js.append(javaDefaultFieldInitializer(field.type()));
            } else {
                emitExpression(js, field.initializer());
            }
            js.append(";\n");
        }
        currentJavaFieldAliases = previousFieldAliases;
        bindingAliases = previousBindingAliases;
    }

    private void emitStaticInitializers(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        if (classDeclaration.staticInitializers().isEmpty()) {
            return;
        }
        Map<String, String> previousFieldAliases = currentJavaFieldAliases;
        Map<String, String> previousBindingAliases = bindingAliases;
        QinIrClassDeclaration previousClassDeclaration = currentJavaClassDeclaration;
        currentJavaFieldAliases = javaFieldAliases(classDeclaration);
        bindingAliases = new LinkedHashMap<>(previousBindingAliases);
        installStaticFieldBindingAliases(classDeclaration);
        currentJavaClassDeclaration = classDeclaration;
        for (QinIrExpression staticInitializer : classDeclaration.staticInitializers()) {
            js.append("(() => {\n");
            js.append("  ");
            emitExpression(js, staticInitializer);
            js.append(";\n");
            js.append("})();\n");
        }
        currentJavaFieldAliases = previousFieldAliases;
        bindingAliases = previousBindingAliases;
        currentJavaClassDeclaration = previousClassDeclaration;
    }

    private void installStaticFieldBindingAliases(QinIrClassDeclaration classDeclaration) {
        String classReference = jsClassReference(classDeclaration.binaryName());
        for (QinIrFieldDeclaration field : classDeclaration.fields()) {
            if (field.staticField() && !isJavaEnumConstant(classDeclaration, field)) {
                bindingAliases.put(
                        field.name(),
                        classReference + "." + jsCurrentJavaFieldName(field.name()));
            }
        }
    }

    private String constructorInitializerName(QinIrClassDeclaration classDeclaration, int arity) {
        int constructorIndex = 0;
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if (!"constructor".equals(method.name())) {
                continue;
            }
            if (method.parameters().size() == arity) {
                return constructorInitializerName(classDeclaration, arity, constructorIndex);
            }
            constructorIndex++;
        }
        return constructorInitializerName(classDeclaration, arity, 0);
    }

    private String constructorInitializerName(QinIrClassDeclaration classDeclaration, int arity, int constructorIndex) {
        return "__qin_constructor_" + jsClassReference(classDeclaration.binaryName()) + "_" + arity + "_" + constructorIndex;
    }

    public static String generatedJavaClassIdentifier(String binaryName) {
        if (binaryName == null || binaryName.isBlank()) {
            throw new IllegalArgumentException("Missing JS class reference");
        }
        StringBuilder identifier = new StringBuilder(binaryName.length());
        for (int i = 0; i < binaryName.length(); i++) {
            char ch = binaryName.charAt(i);
            if (i == 0) {
                identifier.append(isJsIdentifierStart(ch) ? ch : '_');
            } else {
                identifier.append(isJsIdentifierPart(ch) ? ch : '_');
            }
        }
        return identifier.toString();
    }

    private String jsClassReference(String binaryName) {
        return generatedJavaClassIdentifier(binaryName);
    }

    private void emitGeneratedTsStaticAdmissionContract(
            StringBuilder js,
            String member,
            String owner,
            String method,
            String receiver,
            int arity) {
        if (!isStaticAdmissionDynamicFunctionMember(member)) {
            return;
        }
        if (owner == null || owner.isBlank()
                || method == null || method.isBlank()
                || receiver == null || receiver.isBlank()) {
            return;
        }
        js.append("/* @qin-static-admission member=")
                .append(member)
                .append(" owner=")
                .append(escapeJs(owner))
                .append(" method=")
                .append(escapeJs(method))
                .append(" receiver=")
                .append(escapeJs(receiver))
                .append(" arity=")
                .append(arity)
                .append(" */ ");
    }

    private static boolean isStaticAdmissionDynamicFunctionMember(String member) {
        return "call".equals(member) || "apply".equals(member) || "bind".equals(member);
    }

    private static boolean isJsIdentifierStart(char ch) {
        return ch == '_' || ch == '$'
                || (ch >= 'A' && ch <= 'Z')
                || (ch >= 'a' && ch <= 'z');
    }

    private static boolean isJsIdentifierPart(char ch) {
        return isJsIdentifierStart(ch) || (ch >= '0' && ch <= '9');
    }

    private Set<String> generatedClassBinaryNames(List<QinIrClassDeclaration> classDeclarations) {
        Set<String> names = new LinkedHashSet<>();
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            names.add(classDeclaration.binaryName());
        }
        return Set.copyOf(names);
    }

    private Map<String, QinIrClassDeclaration> generatedClassesByBinaryName(
            List<QinIrClassDeclaration> classDeclarations) {
        Map<String, QinIrClassDeclaration> classes = new LinkedHashMap<>();
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            classes.put(classDeclaration.binaryName(), classDeclaration);
        }
        return Map.copyOf(classes);
    }

    private Map<String, String> generatedClassReferencesBySimpleName(
            List<QinIrClassDeclaration> classDeclarations) {
        Map<String, String> references = new LinkedHashMap<>();
        Set<String> ambiguousNames = new LinkedHashSet<>();
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            String reference = jsClassReference(classDeclaration.binaryName());
            addGeneratedClassReference(references, ambiguousNames, classDeclaration.simpleName(), reference);
            addGeneratedClassReference(
                    references,
                    ambiguousNames,
                    simpleClassName(classDeclaration.binaryName()),
                    reference);
            addGeneratedClassReference(
                    references,
                    ambiguousNames,
                    nestedSimpleClassName(classDeclaration.binaryName()),
                    reference);
        }
        for (String ambiguousName : ambiguousNames) {
            references.remove(ambiguousName);
        }
        return Map.copyOf(references);
    }

    private void addGeneratedClassReference(
            Map<String, String> references,
            Set<String> ambiguousNames,
            String name,
            String reference) {
        if (name == null || name.isBlank() || ambiguousNames.contains(name)) {
            return;
        }
        String previous = references.putIfAbsent(name, reference);
        if (previous != null && !previous.equals(reference)) {
            ambiguousNames.add(name);
            references.remove(name);
        }
    }

    private boolean isGeneratedClassOwner(String ownerBinaryName) {
        return ownerBinaryName != null
                && (generatedClassBinaryNames.contains(ownerBinaryName)
                || generatedClassesByBinaryName.containsKey(ownerBinaryName));
    }

    private boolean isArrayBinaryName(String ownerBinaryName) {
        return ownerBinaryName != null && ownerBinaryName.startsWith("[");
    }

    private Map<String, String> javaFieldAliases(QinIrClassDeclaration classDeclaration) {
        LinkedHashMap<String, String> aliases = new LinkedHashMap<>();
        if (classDeclaration.superType() != null) {
            QinIrClassDeclaration superClass =
                    generatedClassesByBinaryName.get(classDeclaration.superType().binaryName());
            if (superClass != null) {
                aliases.putAll(javaFieldAliases(superClass));
            }
        }
        for (QinIrFieldDeclaration field : classDeclaration.fields()) {
            aliases.put(field.name(), jsJavaFieldName(field.name()));
        }
        return Map.copyOf(aliases);
    }

    private Map<String, String> javaFieldAliases(List<QinIrClassDeclaration> classDeclarations) {
        LinkedHashMap<String, String> aliases = new LinkedHashMap<>();
        for (QinIrClassDeclaration classDeclaration : classDeclarations) {
            for (QinIrFieldDeclaration field : classDeclaration.fields()) {
                aliases.putIfAbsent(field.name(), jsJavaFieldName(field.name()));
            }
        }
        return Map.copyOf(aliases);
    }

    private void emitClassMethods(StringBuilder js, QinIrClassDeclaration classDeclaration) {
        Map<String, List<QinIrMethodDeclaration>> methodsByName = new LinkedHashMap<>();
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if ("constructor".equals(method.name())) {
                continue;
            }
            String groupKey = method.name() + "\u0000" + method.staticMethod();
            methodsByName.computeIfAbsent(groupKey, ignored -> new java.util.ArrayList<>()).add(method);
        }
        for (List<QinIrMethodDeclaration> declaredOverloads : methodsByName.values()) {
            List<QinIrMethodDeclaration> concreteOverloads = declaredOverloads.stream()
                    .filter(method -> !method.abstractMethod())
                    .toList();
            if (concreteOverloads.isEmpty()) {
                continue;
            }
            boolean hasAbstractOverload = concreteOverloads.size() != declaredOverloads.size();
            List<QinIrMethodDeclaration> overloads = hasAbstractOverload
                    ? declaredOverloads
                    : concreteOverloads;
            if (overloads.size() == 1) {
                emitMethodDeclaration(
                        js,
                        classDeclaration,
                        overloads.get(0),
                        jsJavaMethodName(overloads.get(0).name()));
                continue;
            }
            emitOverloadedMethodDispatcher(js, overloads.get(0).name(), overloads);
            for (int i = 0; i < overloads.size(); i++) {
                QinIrMethodDeclaration overload = overloads.get(i);
                emitMethodDeclaration(
                        js,
                        classDeclaration,
                        overload,
                        overloadedMethodImplementationName(overload.name(), overload.parameters().size(), i));
            }
        }
    }

    private void emitOverloadedMethodDispatcher(
            StringBuilder js,
            String methodName,
            List<QinIrMethodDeclaration> overloads) {
        js.append("  ");
        if (overloads.get(0).staticMethod()) {
            js.append("static ");
        }
        js.append(jsJavaMethodName(methodName)).append("(...__qin_args");
        if (emitTypeAnnotations()) {
            js.append(": any[]");
        }
        js.append(")");
        QinIrTypeRef returnType = commonOverloadReturnType(overloads);
        if (returnType == null) {
            emitAnyTypeAnnotation(js);
        } else {
            emitMethodReturnTypeAnnotation(js, returnType);
        }
        js.append(" {\n");
        emitSubhutiExecuteRuleWrapperExternalArgsDispatch(js, methodName, overloads);
        for (int i : overloadDispatchOrder(overloads, false)) {
            QinIrMethodDeclaration overload = overloads.get(i);
            if (isVarargsMethod(overload)) {
                continue;
            }
            int arity = overload.parameters().size();
            js.append("    if (__qin_args.length === ")
                    .append(arity)
                    .append(" && ")
                    .append(overloadTypeGuard(overload))
                    .append(") return this.")
                    .append(overloadedMethodImplementationName(methodName, arity, i))
                    .append("(")
                    .append(overloadDispatchArguments(overload))
                    .append(");\n");
        }
        for (int i : overloadDispatchOrder(overloads, true)) {
            QinIrMethodDeclaration overload = overloads.get(i);
            if (!isVarargsMethod(overload)) {
                continue;
            }
            emitOverloadedVarargsDispatcher(js, methodName, overload, i);
        }
        js.append("    throw new Error(\"Unsupported Java overload: ")
                .append(escapeJs(methodName))
                .append("/\" + __qin_args.length);\n");
        js.append("  }\n");
    }

    private QinIrTypeRef commonOverloadReturnType(List<QinIrMethodDeclaration> overloads) {
        QinIrTypeRef commonType = null;
        for (QinIrMethodDeclaration overload : overloads) {
            if (commonType == null) {
                commonType = overload.returnType();
                continue;
            }
            if (!commonType.equals(overload.returnType())) {
                return null;
            }
        }
        return commonType;
    }

    private List<Integer> overloadDispatchOrder(List<QinIrMethodDeclaration> overloads, boolean varargs) {
        List<Integer> indexes = new java.util.ArrayList<>();
        for (int i = 0; i < overloads.size(); i++) {
            if (isVarargsMethod(overloads.get(i)) == varargs) {
                indexes.add(i);
            }
        }
        indexes.sort((left, right) -> {
            QinIrMethodDeclaration leftMethod = overloads.get(left);
            QinIrMethodDeclaration rightMethod = overloads.get(right);
            int priority = Integer.compare(
                    overloadDispatchPriority(rightMethod),
                    overloadDispatchPriority(leftMethod));
            if (priority != 0) {
                return priority;
            }
            return Integer.compare(left, right);
        });
        return indexes;
    }

    private int overloadDispatchPriority(QinIrMethodDeclaration overload) {
        int score = 0;
        if (hasJavaFunctionalParameter(overload)) {
            score += 10;
            if (overload.returnType().kind() != QinIrTypeKind.VOID) {
                score += 100;
            }
        }
        return score;
    }

    private boolean hasJavaFunctionalParameter(QinIrMethodDeclaration overload) {
        for (QinIrParameter parameter : overload.parameters()) {
            if (parameter.type().kind() == QinIrTypeKind.CLASS
                    && isJavaFunctionalInterface(parameter.type().binaryName())) {
                return true;
            }
        }
        return false;
    }

    private void emitSubhutiExecuteRuleWrapperExternalArgsDispatch(
            StringBuilder js,
            String methodName,
            List<QinIrMethodDeclaration> overloads) {
        if (!hasSubhutiExecuteRuleWrapperCacheKeyOverload(methodName, overloads)) {
            return;
        }
        String cacheKeyMethodName = null;
        for (int i = 0; i < overloads.size(); i++) {
            QinIrMethodDeclaration overload = overloads.get(i);
            if (isSubhutiExecuteRuleWrapperCacheKeyOverload(overload)) {
                cacheKeyMethodName = overloadedMethodImplementationName(methodName, overload.parameters().size(), i);
                break;
            }
        }
        if (cacheKeyMethodName == null) {
            return;
        }
        requireExternalJavaSdkRuntime("__qin_subhuti_rule_cache_key");
        emitJavaFunctionalRuntime(js);
        js.append("    if (__qin_args.length >= 4\n");
        js.append("        && __qin_args[0] !== null\n");
        js.append("        && typeof __qin_args[0] === \"function\"\n");
        js.append("        && (__qin_args[1] === null || typeof __qin_args[1] === \"string\")\n");
        js.append("        && (__qin_args[2] === null || typeof __qin_args[2] === \"string\")) {\n");
        js.append("      const __qin_targetFun = __qin_args[0];\n");
        js.append("      const __qin_ruleArgs = __qin_args.slice(3);\n");
        js.append("      return this.")
                .append(cacheKeyMethodName)
                .append("(__qin_java_functional(() => /* @qin-static-admission member=call owner=com.qin.lang.backend.js.QinJsBackend method=executeRuleWrapper receiver=this arity=rest */ __qin_targetFun.call(this, ...__qin_ruleArgs)), ")
                .append("__qin_args[1], __qin_args[2], __qin_subhuti_rule_cache_key(__qin_ruleArgs));\n")
                .append("    }\n");
    }

    private boolean hasSubhutiExecuteRuleWrapperCacheKeyOverload(
            String methodName,
            List<QinIrMethodDeclaration> overloads) {
        if (!"executeRuleWrapper".equals(methodName)) {
            return false;
        }
        for (QinIrMethodDeclaration overload : overloads) {
            if (isSubhutiExecuteRuleWrapperCacheKeyOverload(overload)) {
                return true;
            }
        }
        return false;
    }

    private boolean isVarargsMethod(QinIrMethodDeclaration method) {
        List<QinIrParameter> parameters = method.parameters();
        return !parameters.isEmpty() && parameters.get(parameters.size() - 1).varargs();
    }

    private String overloadDispatchArguments(QinIrMethodDeclaration overload) {
        return overloadDispatchArguments(overload, null);
    }

    private String overloadDispatchArguments(QinIrMethodDeclaration overload, String varargsArrayName) {
        List<QinIrParameter> parameters = overload.parameters();
        List<String> arguments = new java.util.ArrayList<>();
        for (int i = 0; i < parameters.size(); i++) {
            QinIrParameter parameter = parameters.get(i);
            if (parameter.varargs() && i == parameters.size() - 1) {
                if (varargsArrayName != null && !varargsArrayName.isBlank()) {
                    arguments.add("..." + varargsArrayName);
                    continue;
                }
                QinIrTypeRef elementType = varargsElementType(parameter.type());
                arguments.add("...__qin_args.slice(" + i + ").map((__qin_arg) => "
                        + adaptOverloadArgument("__qin_arg", elementType)
                        + ")");
            } else {
                arguments.add(adaptOverloadArgument("__qin_args[" + i + "]", parameter.type()));
            }
        }
        return String.join(", ", arguments);
    }

    private String adaptOverloadArgument(String argumentExpression, QinIrTypeRef type) {
        if (type.kind() != QinIrTypeKind.CLASS || type.binaryName() == null) {
            return argumentExpression;
        }
        if ("java.util.List".equals(type.binaryName())) {
            requireExternalJavaSdkRuntime("__QinJavaUtilArrayList");
            return "(Array.isArray(" + argumentExpression + ") ? new __QinJavaUtilArrayList("
                    + argumentExpression + ") : " + argumentExpression + ")";
        }
        if ("com.subhuti.parser.Alternative".equals(type.binaryName())) {
            return "(" + argumentExpression + " === null"
                    + " || " + argumentExpression + ".__qinSubhutiAlternative === true"
                    + " || typeof " + argumentExpression + ".execute === \"function\""
                    + " ? " + argumentExpression
                    + " : com_subhuti_parser_Alternative.of(" + argumentExpression + "))";
        }
        return argumentExpression;
    }

    private String overloadTypeGuard(QinIrMethodDeclaration overload) {
        List<String> checks = new java.util.ArrayList<>();
        List<QinIrParameter> parameters = overload.parameters();
        for (int i = 0; i < parameters.size(); i++) {
            checks.add(isSubhutiExecuteRuleWrapperCacheKeyParameter(overload, i)
                    ? "true"
                    : overloadArgumentTypeGuard("__qin_args[" + i + "]", parameters.get(i).type()));
        }
        return checks.isEmpty() ? "true" : String.join(" && ", checks);
    }

    private boolean isSubhutiExecuteRuleWrapperCacheKeyParameter(QinIrMethodDeclaration overload, int parameterIndex) {
        return false;
    }

    private boolean isSubhutiExecuteRuleWrapperCacheKeyOverload(QinIrMethodDeclaration overload) {
        return "executeRuleWrapper".equals(overload.name())
                && overload.parameters().size() == 4
                && overload.parameters().get(3).type().kind() == QinIrTypeKind.STRING;
    }

    private void emitOverloadedVarargsDispatcher(
            StringBuilder js,
            String methodName,
            QinIrMethodDeclaration overload,
            int overloadIndex) {
        List<QinIrParameter> parameters = overload.parameters();
        int fixedArity = parameters.size() - 1;
        String okName = "__qin_varargs_ok_" + overloadIndex;
        String indexName = "__qin_varargs_i_" + overloadIndex;
        String argName = "__qin_arg_" + overloadIndex;
        String valuesName = "__qin_varargs_values_" + overloadIndex;
        QinIrTypeRef elementType = varargsElementType(parameters.get(parameters.size() - 1).type());
        js.append("    if (")
                .append(overloadVarargsFixedGuard(overload))
                .append(") {\n");
        js.append("      let ").append(okName).append(" = true;\n");
        js.append("      for (let ").append(indexName).append(" = ")
                .append(fixedArity)
                .append("; ")
                .append(indexName)
                .append(" < __qin_args.length; ")
                .append(indexName)
                .append("++) {\n");
        js.append("        const ").append(argName).append(" = __qin_args[")
                .append(indexName)
                .append("];\n");
        js.append("        if (!(")
                .append(overloadArgumentTypeGuard(
                        argName,
                        elementType))
                .append(")) { ")
                .append(okName)
                .append(" = false; break; }\n");
        js.append("      }\n");
        js.append("      if (").append(okName).append(") {\n");
        js.append("        const ").append(valuesName).append(" = new Array(__qin_args.length - ")
                .append(fixedArity)
                .append(");\n");
        js.append("        for (let ").append(indexName).append(" = ")
                .append(fixedArity)
                .append("; ")
                .append(indexName)
                .append(" < __qin_args.length; ")
                .append(indexName)
                .append("++) {\n");
        js.append("          ").append(valuesName).append("[")
                .append(indexName)
                .append(" - ")
                .append(fixedArity)
                .append("] = ")
                .append(adaptOverloadArgument("__qin_args[" + indexName + "]", elementType))
                .append(";\n");
        js.append("        }\n");
        js.append("        return this.")
                .append(overloadedMethodImplementationName(methodName, parameters.size(), overloadIndex))
                .append("(")
                .append(overloadDispatchArguments(overload, valuesName))
                .append(");\n");
        js.append("      }\n");
        js.append("    }\n");
    }

    private String overloadVarargsFixedGuard(QinIrMethodDeclaration overload) {
        List<QinIrParameter> parameters = overload.parameters();
        int fixedArity = parameters.size() - 1;
        List<String> checks = new java.util.ArrayList<>();
        checks.add("__qin_args.length >= " + fixedArity);
        for (int i = 0; i < fixedArity; i++) {
            checks.add(overloadArgumentTypeGuard("__qin_args[" + i + "]", parameters.get(i).type()));
        }
        return String.join(" && ", checks);
    }

    private String overloadVarargsGuard(QinIrMethodDeclaration overload) {
        return overloadVarargsFixedGuard(overload);
    }

    private QinIrTypeRef varargsElementType(QinIrTypeRef varargsType) {
        if (varargsType.kind() != QinIrTypeKind.CLASS || varargsType.binaryName() == null
                || !varargsType.binaryName().startsWith("[")) {
            return varargsType;
        }
        String elementBinaryName = varargsType.binaryName().substring(1);
        return switch (elementBinaryName) {
            case "Z" -> QinIrTypeRef.booleanType();
            case "B", "S", "I", "J", "C" -> QinIrTypeRef.intType();
            case "F", "D" -> QinIrTypeRef.doubleType();
            default -> {
                if (elementBinaryName.startsWith("[")) {
                    yield QinIrTypeRef.classType(elementBinaryName);
                }
                if (elementBinaryName.startsWith("L") && elementBinaryName.endsWith(";")) {
                    String className = elementBinaryName.substring(1, elementBinaryName.length() - 1);
                    if (String.class.getName().equals(className)) {
                        yield QinIrTypeRef.stringType();
                    }
                    yield QinIrTypeRef.classType(className);
                }
                yield QinIrTypeRef.classType(Object.class.getName());
            }
        };
    }

    private String overloadArgumentTypeGuard(String argumentExpression, QinIrTypeRef type) {
        return switch (type.kind()) {
            case BOOLEAN -> "typeof " + argumentExpression + " === \"boolean\"";
            case INT, DOUBLE -> "typeof " + argumentExpression + " === \"number\"";
            case STRING -> "(" + argumentExpression + " === null || typeof " + argumentExpression + " === \"string\")";
            case CLASS -> overloadClassTypeGuard(argumentExpression, type.binaryName());
            case VOID -> "false";
        };
    }

    private String overloadClassTypeGuard(String argumentExpression, String binaryName) {
        if ("java.lang.Object".equals(binaryName)) {
            return "(" + argumentExpression + " === null || typeof " + argumentExpression + " !== \"undefined\")";
        }
        if ("java.lang.Class".equals(binaryName)) {
            return "(" + argumentExpression + " === null"
                    + " || typeof " + argumentExpression + " === \"function\""
                    + " || (typeof " + argumentExpression + " === \"object\""
                    + " && typeof " + argumentExpression + ".getName === \"function\""
                    + " && typeof " + argumentExpression + ".isAssignableFrom === \"function\"))";
        }
        if ("java.lang.String".equals(binaryName)) {
            return "(" + argumentExpression + " === null || typeof " + argumentExpression + " === \"string\")";
        }
        if ("java.lang.Boolean".equals(binaryName)) {
            return "(" + argumentExpression + " === null || typeof " + argumentExpression + " === \"boolean\")";
        }
        if ("java.lang.Integer".equals(binaryName) || "java.lang.Double".equals(binaryName)
                || "java.lang.Long".equals(binaryName)
                || "java.lang.Number".equals(binaryName)) {
            return "(" + argumentExpression + " === null || typeof " + argumentExpression + " === \"number\")";
        }
        if (isJavaFunctionalInterface(binaryName)) {
            return "(" + argumentExpression + " === null"
                    + " || typeof " + argumentExpression + " === \"function\")";
        }
        if ("com.subhuti.parser.Alternative".equals(binaryName)) {
            return "(" + argumentExpression + " === null || "
                    + "(typeof " + argumentExpression + " !== \"function\" && ("
                    + argumentExpression + ".__qinSubhutiAlternative === true"
                    + " || typeof " + argumentExpression + ".alt === \"function\""
                    + " || typeof " + argumentExpression + ".execute === \"function\""
                    + " || typeof " + argumentExpression + ".run === \"function\")))";
        }
        if ("java.util.Collection".equals(binaryName)) {
            requireExternalJavaSdkRuntime(
                    "__QinJavaUtilArrayList",
                    "__QinJavaUtilUnmodifiableList",
                    "__QinJavaUtilHashSet",
                    "__QinJavaUtilTreeSet",
                    "__QinJavaUtilUnmodifiableSet");
            String collectionGuard = javaSdkAliasInstanceGuards(
                    argumentExpression,
                    "__QinJavaUtilArrayList",
                    "__QinJavaUtilUnmodifiableList",
                    "__QinJavaUtilHashSet",
                    "__QinJavaUtilTreeSet",
                    "__QinJavaUtilUnmodifiableSet");
            return "(" + argumentExpression + " === null"
                    + " || Array.isArray(" + argumentExpression + ")"
                    + " || " + collectionGuard + ")";
        }
        if ("java.util.List".equals(binaryName)) {
            requireExternalJavaSdkRuntime("__QinJavaUtilArrayList", "__QinJavaUtilUnmodifiableList");
            String listGuard = javaSdkAliasInstanceGuards(
                    argumentExpression,
                    "__QinJavaUtilArrayList",
                    "__QinJavaUtilUnmodifiableList");
            return "(" + argumentExpression + " === null"
                    + " || Array.isArray(" + argumentExpression + ")"
                    + " || " + listGuard + ")";
        }
        if ("java.util.Set".equals(binaryName)) {
            requireExternalJavaSdkRuntime(
                    "__QinJavaUtilHashSet",
                    "__QinJavaUtilTreeSet",
                    "__QinJavaUtilUnmodifiableSet");
            String setGuard = javaSdkAliasInstanceGuards(
                    argumentExpression,
                    "__QinJavaUtilHashSet",
                    "__QinJavaUtilTreeSet",
                    "__QinJavaUtilUnmodifiableSet");
            return "(" + argumentExpression + " === null"
                    + " || " + setGuard + ")";
        }
        if ("java.util.Map".equals(binaryName)) {
            String mapGuard = javaSdkAliasInstanceGuards(
                    argumentExpression,
                    "__QinJavaUtilHashMap",
                    "__QinJavaUtilUnmodifiableMap");
            return "(" + argumentExpression + " === null"
                    + " || " + mapGuard + ")";
        }
        if (isSlimeParserParamsClass(binaryName)) {
            String ownerReference = javaOwnerReference(binaryName, simpleClassName(binaryName));
            if (ownerReference != null && isJsIdentifier(ownerReference)) {
                requireExternalJavaSdkRuntime("__qin_instanceof__");
                return "(" + argumentExpression + " === null"
                        + " || __qin_instanceof__(" + argumentExpression + ", " + ownerReference + ")"
                        + " || __qin_structural_object__(" + argumentExpression + "))";
            }
        }
        String ownerReference = javaOwnerReference(binaryName, simpleClassName(binaryName));
        if (ownerReference != null && isJsIdentifier(ownerReference)) {
            if (isExternalJavaInterfaceOwner(binaryName)) {
                requireExternalJavaSdkRuntime("__qin_java_implements");
                return "(" + argumentExpression + " === null || __qin_java_implements("
                        + argumentExpression
                        + ", \""
                        + escapeJs(binaryName)
                        + "\"))";
            }
            if (isGeneratedJavaInterfaceOwner(binaryName)) {
                requireExternalJavaSdkRuntime("__qin_java_implements");
                return "(" + argumentExpression + " === null || __qin_java_implements("
                        + argumentExpression
                        + ", \""
                        + escapeJs(binaryName)
                        + "\"))";
            }
            if (loadJavaOwner(binaryName).isRecord()) {
                requireExternalJavaSdkRuntime("__qin_instanceof__");
                return "(" + argumentExpression + " === null"
                        + " || __qin_instanceof__(" + argumentExpression + ", " + ownerReference + "))";
            }
            requireExternalJavaSdkRuntime("__qin_instanceof__");
            return "(" + argumentExpression + " === null || __qin_instanceof__("
                    + argumentExpression
                    + ", "
                    + ownerReference
                    + "))";
        }
        return "true";
    }

    private String javaSdkAliasInstanceGuards(String argumentExpression, String... aliasNames) {
        requireExternalJavaSdkRuntime("__qin_instanceof__");
        List<String> checks = new java.util.ArrayList<>();
        for (String aliasName : aliasNames) {
            checks.add("__qin_instanceof__(" + argumentExpression + ", " + aliasName + ")");
        }
        return String.join(" || ", checks);
    }

    private boolean isSlimeParserParamsClass(String binaryName) {
        return binaryName.startsWith("com.slime.parser.base.SlimeJavascriptParserBase$")
                && binaryName.endsWith("Params");
    }

    private boolean isJavaFunctionalInterface(String binaryName) {
        return switch (binaryName) {
            case "java.lang.Runnable",
                    "java.util.Comparator",
                    "java.util.concurrent.Callable",
                    "java.util.function.BiConsumer",
                    "java.util.function.BiFunction",
                    "java.util.function.BiPredicate",
                    "java.util.function.Consumer",
                    "java.util.function.Function",
                    "java.util.function.Predicate",
                    "java.util.function.Supplier",
                    "java.util.function.UnaryOperator" -> true;
            default -> false;
        };
    }

    private String simpleClassName(String binaryName) {
        int dot = binaryName.lastIndexOf('.');
        return dot < 0 ? binaryName : binaryName.substring(dot + 1);
    }

    private String nestedSimpleClassName(String binaryName) {
        String simpleName = simpleClassName(binaryName);
        int nestedSeparator = simpleName.lastIndexOf('$');
        return nestedSeparator < 0 ? simpleName : simpleName.substring(nestedSeparator + 1);
    }

    private String overloadedMethodImplementationName(String methodName, int arity, int overloadIndex) {
        return overloadedMethodImplementationPrefix(methodName, arity) + overloadIndex;
    }

    private String overloadedMethodImplementationPrefix(String methodName, int arity) {
        return "__qin_overload_" + jsJavaMethodName(methodName) + "_" + arity + "_";
    }

    private String subhutiRawMethodName(String jsMethodName) {
        return "__qin_subhuti_raw_" + jsMethodName;
    }

    private String functionalParameterAlias(String parameterName, int parameterIndex) {
        return "__qin_functional_" + jsIdentifier(parameterName) + "_" + parameterIndex;
    }

    private void emitFunctionalInterfaceParameterNormalization(
            StringBuilder js,
            List<QinIrParameter> parameters,
            List<String> jsParameterNames,
            List<String> executionParameterNames,
            String indent) {
        for (int i = 0; i < parameters.size(); i++) {
            QinIrParameter parameter = parameters.get(i);
            String parameterName = jsParameterNames.get(i);
            QinIrTypeRef parameterType = parameter.type();
            if (parameter.varargs() && i == parameters.size() - 1) {
                QinIrTypeRef elementType = varargsElementType(parameterType);
                if (elementType.binaryName() != null && isJavaFunctionalInterface(elementType.binaryName())) {
                    emitJavaFunctionalRuntime(js);
                    requireExternalJavaSdkRuntime("__QinJavaUtilArrayList");
                    emitJavaUtilArrayListRuntime(js);
                    // Normalize through a fresh alias so lowering never rewrites the original parameter symbol.
                    String aliasName = functionalParameterAlias(parameterName, i);
                    js.append(indent)
                            .append("const ")
                            .append(aliasName)
                            .append(": __QinJavaUtilArrayList<")
                            .append(tsTypeName(elementType))
                            .append("> = new __QinJavaUtilArrayList();\n");
                    js.append(indent)
                            .append("for (const __qin_arg of ")
                            .append(parameterName)
                            .append(") {\n");
                    js.append(indent)
                            .append("  ")
                            .append(aliasName)
                            .append(".add(__qin_java_functional(__qin_arg));\n");
                    js.append(indent)
                            .append("}\n");
                    executionParameterNames.set(i, aliasName);
                    bindingAliases.put(parameter.name(), aliasName);
                }
            } else if (parameterType != null
                    && parameterType.binaryName() != null
                    && isJavaFunctionalInterface(parameterType.binaryName())) {
                emitJavaFunctionalRuntime(js);
                // Normalize through a fresh alias so lowering never rewrites the original parameter symbol.
                String aliasName = functionalParameterAlias(parameterName, i);
                js.append(indent)
                        .append("const ")
                        .append(aliasName)
                        .append(" = __qin_java_functional(")
                        .append(parameterName)
                        .append(");\n");
                executionParameterNames.set(i, aliasName);
                bindingAliases.put(parameter.name(), aliasName);
            }
        }
    }

    private void emitMethodDeclaration(
            StringBuilder js,
            QinIrClassDeclaration classDeclaration,
            QinIrMethodDeclaration method,
            String jsMethodName) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        installStaticFieldBindingAliases(classDeclaration);
        js.append("  ");
        if (method.staticMethod()) {
            js.append("static ");
        }
        js.append(jsMethodName).append("(");
        List<QinIrParameter> parameters = method.parameters();
        List<String> jsParameterNames = new java.util.ArrayList<>();
        for (int i = 0; i < parameters.size(); i++) {
            if (parameters.get(i).varargs() && i == parameters.size() - 1) {
                js.append("...");
            }
            QinIrParameter parameter = parameters.get(i);
            String parameterName = declareBindingName(parameters.get(i).name());
            jsParameterNames.add(parameterName);
            js.append(parameterName);
            if (parameter.varargs() && i == parameters.size() - 1) {
                if (emitTypeAnnotations()) {
                    js.append(": ").append(tsTypeName(varargsElementType(parameter.type()))).append("[]");
                }
            } else {
                emitTypeAnnotation(js, parameter.type());
            }
            if (i < parameters.size() - 1) {
                js.append(", ");
            }
        }
        js.append(")");
        emitMethodReturnTypeAnnotation(js, method.returnType());
        js.append(" {\n");
        if (method.abstractMethod()) {
            js.append("    throw new Error(\"Abstract Java method is not implemented: ")
                    .append(escapeJs(method.name()))
                    .append("\");\n");
            js.append("  }\n");
            bindingAliases = previousAliases;
            return;
        }
        List<String> executionParameterNames = new java.util.ArrayList<>(jsParameterNames);
        emitFunctionalInterfaceParameterNormalization(
                js,
                parameters,
                jsParameterNames,
                executionParameterNames,
                "    ");
        if (isSubhutiRuleMethod(method)) {
            emitJavaFunctionalRuntime(js);
            js.append("    return this.executeRuleWrapper(__qin_java_functional(() => {\n");
            String declaringRawReceiver = method.staticMethod()
                    ? jsClassReference(classDeclaration.binaryName())
                    : jsClassReference(classDeclaration.binaryName()) + ".prototype";
            js.append("      return /* @qin-static-admission member=call owner=")
                    .append(escapeJs(classDeclaration.binaryName()))
                    .append(" method=")
                    .append(escapeJs(subhutiRawMethodName(jsMethodName)))
                    .append(" receiver=this arity=")
                    .append(executionParameterNames.size())
                    .append(" */ ")
                    .append(declaringRawReceiver)
                    .append(".")
                    .append(subhutiRawMethodName(jsMethodName))
                    .append(".call(this")
                    .append(executionParameterNames.isEmpty() ? "" : ", ")
                    .append(String.join(", ", executionParameterNames))
                    .append(");\n");
            js.append("    }), \"")
                    .append(escapeJs(subhutiRuleName(method)))
                    .append("\", \"")
                    .append(escapeJs(classDeclaration.simpleName()))
                    .append("\", __qin_subhuti_rule_cache_key(")
                    .append(subhutiRuleCacheKeyArguments(executionParameterNames, parameters))
                    .append("));\n");
            js.append("  }\n");
            bindingAliases = new LinkedHashMap<>(previousAliases);
            installStaticFieldBindingAliases(classDeclaration);
            js.append("  ");
            if (method.staticMethod()) {
                js.append("static ");
            }
            js.append(subhutiRawMethodName(jsMethodName)).append("(");
            for (int i = 0; i < parameters.size(); i++) {
                if (parameters.get(i).varargs() && i == parameters.size() - 1) {
                    js.append("...");
                }
                js.append(declareBindingName(parameters.get(i).name()));
                if (parameters.get(i).varargs() && i == parameters.size() - 1) {
                    if (emitTypeAnnotations()) {
                        js.append(": ").append(tsTypeName(varargsElementType(parameters.get(i).type()))).append("[]");
                    }
                } else {
                    emitTypeAnnotation(js, parameters.get(i).type());
                }
                if (i < parameters.size() - 1) {
                    js.append(", ");
                }
            }
            js.append(")");
            emitMethodReturnTypeAnnotation(js, method.returnType());
            js.append(" {\n");
            emitPatternVariableDeclarations(js, method.bodyStatements(), method.returnExpression(), "    ");
            if (!method.bodyStatements().isEmpty()) {
                emitStatements(js, method.bodyStatements(), "    ");
                if (!endsWithTerminalStatement(method.bodyStatements())) {
                    js.append("    return null;\n");
                }
            } else {
                js.append("    return ");
                if (method.returnExpression() == null) {
                    js.append("null");
                } else {
                    emitExpression(js, method.returnExpression());
                }
                js.append(";\n");
            }
        } else {
            emitPatternVariableDeclarations(js, method.bodyStatements(), method.returnExpression(), "    ");
            if (!method.bodyStatements().isEmpty()) {
                emitStatements(js, method.bodyStatements(), "    ");
                if (!endsWithTerminalStatement(method.bodyStatements())) {
                    js.append("    return null;\n");
                }
            } else {
                js.append("    return ");
                if (method.returnExpression() == null) {
                    js.append("null");
                } else {
                    emitExpression(js, method.returnExpression());
                }
                js.append(";\n");
            }
        }
        js.append("  }\n");
        bindingAliases = previousAliases;
    }

    private void emitPatternVariableDeclarations(
            StringBuilder js,
            List<QinIrStatement> statements,
            QinIrExpression returnExpression,
            String indent) {
        Map<String, QinIrTypeRef> patternVariables = new LinkedHashMap<>();
        collectPatternVariablesFromStatements(statements, patternVariables);
        collectPatternVariables(returnExpression, patternVariables);
        for (Map.Entry<String, QinIrTypeRef> patternVariable : patternVariables.entrySet()) {
            String variableName = patternVariable.getKey();
            js.append(indent).append("let ").append(declareBindingName(variableName));
            if (!emitTypeAnnotations()) {
                js.append(" = null;\n");
                continue;
            }
            QinIrTypeRef type = patternVariable.getValue();
            String javaPatternTypeName = javaPatternVariableTypeName(type);
            if (javaPatternTypeName != null) {
                js.append(": ").append(javaPatternTypeName).append(" = null as any;\n");
            } else if (type == null || Object.class.getName().equals(type.binaryName())) {
                emitAnyTypeAnnotation(js);
                js.append(" = null;\n");
            } else {
                emitTypeAnnotation(js, type);
                js.append(" = null as any;\n");
            }
        }
    }

    private String javaPatternVariableTypeName(QinIrTypeRef type) {
        if (type == null || type.kind() != QinIrTypeKind.CLASS || type.binaryName() == null) {
            return null;
        }
        return switch (type.binaryName()) {
            case "java.lang.Number", "java.lang.Integer", "java.lang.Double", "java.lang.Long" ->
                    javaOwnerReference(type.binaryName(), null);
            default -> null;
        };
    }

    private void collectPatternVariablesFromStatements(
            List<QinIrStatement> statements,
            Map<String, QinIrTypeRef> patternVariables) {
        for (QinIrStatement statement : statements) {
            collectPatternVariables(statement, patternVariables);
        }
    }

    private void collectPatternVariables(QinIrStatement statement, Map<String, QinIrTypeRef> patternVariables) {
        if (statement instanceof QinIrReturnStatement returnStatement) {
            collectPatternVariables(returnStatement.value(), patternVariables);
        } else if (statement instanceof QinIrThrowStatement throwStatement) {
            collectPatternVariables(throwStatement.value(), patternVariables);
        } else if (statement instanceof QinIrStatementExpression statementExpression) {
            collectPatternVariables(statementExpression.expression(), patternVariables);
        } else if (statement instanceof QinIrLocalDeclarationStatement localDeclarationStatement) {
            collectPatternVariables(localDeclarationStatement.initializer(), patternVariables);
        } else if (statement instanceof QinIrIfStatement ifStatement) {
            collectPatternVariables(ifStatement.test(), patternVariables);
            collectPatternVariablesFromStatements(ifStatement.consequent(), patternVariables);
            collectPatternVariablesFromStatements(ifStatement.alternate(), patternVariables);
        } else if (statement instanceof QinIrForStatement forStatement) {
            collectPatternVariablesFromLocalDeclarations(forStatement.initializerDeclarations(), patternVariables);
            collectPatternVariablesFromExpressions(forStatement.initializerExpressions(), patternVariables);
            collectPatternVariables(forStatement.test(), patternVariables);
            collectPatternVariablesFromExpressions(forStatement.updateExpressions(), patternVariables);
            collectPatternVariablesFromStatements(forStatement.body(), patternVariables);
        } else if (statement instanceof QinIrForEachStatement forEachStatement) {
            collectPatternVariables(forEachStatement.iterable(), patternVariables);
            collectPatternVariablesFromStatements(forEachStatement.body(), patternVariables);
        } else if (statement instanceof QinIrWhileStatementNode whileStatement) {
            collectPatternVariables(whileStatement.test(), patternVariables);
            collectPatternVariablesFromStatements(whileStatement.body(), patternVariables);
        } else if (statement instanceof QinIrDoWhileStatementNode doWhileStatement) {
            collectPatternVariablesFromStatements(doWhileStatement.body(), patternVariables);
            collectPatternVariables(doWhileStatement.test(), patternVariables);
        } else if (statement instanceof QinIrTryStatement tryStatement) {
            for (QinIrTryResource resource : tryStatement.resources()) {
                collectPatternVariables(resource.initializer(), patternVariables);
                collectPatternVariables(resource.reference(), patternVariables);
            }
            collectPatternVariablesFromStatements(tryStatement.tryBody(), patternVariables);
            for (QinIrCatchClause catchClause : tryStatement.catchClauses()) {
                collectPatternVariablesFromStatements(catchClause.body(), patternVariables);
            }
            collectPatternVariablesFromStatements(tryStatement.finallyBody(), patternVariables);
        } else if (statement instanceof QinIrSwitchStatement switchStatement) {
            collectPatternVariables(switchStatement.discriminant(), patternVariables);
            for (QinIrSwitchCase switchCase : switchStatement.cases()) {
                collectPatternVariables(switchCase.test(), patternVariables);
                collectPatternVariablesFromStatements(switchCase.consequent(), patternVariables);
            }
        }
    }

    private void collectPatternVariablesFromLocalDeclarations(
            List<QinIrLocalVariableDeclaration> declarations,
            Map<String, QinIrTypeRef> patternVariables) {
        for (QinIrLocalVariableDeclaration declaration : declarations) {
            collectPatternVariables(declaration.initializer(), patternVariables);
        }
    }

    private void emitIfConsequent(
            StringBuilder js,
            QinIrIfStatement statement,
            String indent) {
        Map<String, QinIrTypeRef> branchPatterns = new LinkedHashMap<>();
        collectBranchTruePatternVariables(statement.test(), branchPatterns);
        branchPatterns.values().removeIf(type -> type == null || type.kind() != QinIrTypeKind.CLASS
                || Object.class.getName().equals(type.binaryName()));
        if (branchPatterns.isEmpty()) {
            emitStatements(js, statement.consequent(), indent);
            return;
        }
        // Capture the condition binding outside the block that redeclares its name.
        for (String name : branchPatterns.keySet()) {
            String bindingName = declareBindingName(name);
            js.append(indent).append("const __qin_pattern_").append(bindingName)
                    .append(" = ").append(bindingName).append(";\n");
        }
        js.append(indent).append("{\n");
        String bodyIndent = indent + "  ";
        for (Map.Entry<String, QinIrTypeRef> entry : branchPatterns.entrySet()) {
            QinIrTypeRef type = entry.getValue();
            String bindingName = declareBindingName(entry.getKey());
            js.append(bodyIndent).append("let ").append(bindingName);
            String javaPatternTypeName = javaPatternVariableTypeName(type);
            if (javaPatternTypeName != null) {
                js.append(": ").append(javaPatternTypeName);
            } else {
                emitTypeAnnotation(js, type);
            }
            js.append(" = __qin_pattern_").append(bindingName).append(" as any;\n");
        }
        emitStatements(js, statement.consequent(), bodyIndent);
        js.append(indent).append("}\n");
    }

    private void collectBranchTruePatternVariables(
            QinIrExpression expression,
            Map<String, QinIrTypeRef> patternVariables) {
        if (expression == null) {
            return;
        }
        if (expression instanceof QinIrJavaInstanceofPatternExpression instanceofPatternExpression) {
            patternVariables.put(
                    instanceofPatternExpression.variableName(),
                    QinIrTypeRef.classType(instanceofPatternExpression.ownerBinaryName()));
            return;
        }
        if (expression instanceof QinIrShortCircuitExpression shortCircuitExpression
                && "&&".equals(shortCircuitExpression.operator())) {
            collectBranchTruePatternVariables(shortCircuitExpression.left(), patternVariables);
            collectBranchTruePatternVariables(shortCircuitExpression.right(), patternVariables);
            return;
        }
        if (expression instanceof QinIrSequenceExpression sequenceExpression) {
            collectBranchTruePatternVariables(sequenceExpression.resultExpression(), patternVariables);
        }
    }

    private void collectPatternVariables(QinIrExpression expression, Map<String, QinIrTypeRef> patternVariables) {
        if (expression == null) {
            return;
        }
        if (expression instanceof QinIrOptionalCallExpression call) {
            collectPatternVariables(call.callee(), patternVariables);
            collectPatternVariablesFromExpressions(call.arguments(), patternVariables);
        } else if (expression instanceof QinIrJavaInstanceofPatternExpression instanceofPatternExpression) {
            collectPatternVariable(patternVariables, instanceofPatternExpression);
            collectPatternVariables(instanceofPatternExpression.value(), patternVariables);
        } else if (expression instanceof QinIrJavaInstanceofExpression instanceofExpression) {
            collectPatternVariables(instanceofExpression.value(), patternVariables);
        } else if (expression instanceof QinIrAssignmentExpression assignmentExpression) {
            collectPatternVariables(assignmentExpression.target(), patternVariables);
            collectPatternVariables(assignmentExpression.value(), patternVariables);
        } else if (expression instanceof QinIrArrayLiteral arrayLiteral) {
            collectPatternVariablesFromExpressions(arrayLiteral.elements(), patternVariables);
        } else if (expression instanceof QinIrArrayCreationExpression arrayCreationExpression) {
            collectPatternVariablesFromExpressions(arrayCreationExpression.dimensions(), patternVariables);
        } else if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression) {
            collectPatternVariablesFromExpressions(builtinCallExpression.arguments(), patternVariables);
        } else if (expression instanceof QinIrCastExpression castExpression) {
            collectPatternVariables(castExpression.expression(), patternVariables);
        } else if (expression instanceof QinIrUnaryExpression unaryExpression) {
            collectPatternVariables(unaryExpression.operand(), patternVariables);
        } else if (expression instanceof QinIrElementAccessExpression elementAccessExpression) {
            collectPatternVariables(elementAccessExpression.receiver(), patternVariables);
            collectPatternVariables(elementAccessExpression.index(), patternVariables);
        } else if (expression instanceof QinIrForEachExpression forEachExpression) {
            collectPatternVariables(forEachExpression.iterable(), patternVariables);
            collectPatternVariablesFromLocalDeclarations(forEachExpression.bodyLocalDeclarations(), patternVariables);
            collectPatternVariablesFromExpressions(forEachExpression.bodyExpressions(), patternVariables);
        } else if (expression instanceof QinIrForExpression forExpression) {
            collectPatternVariablesFromLocalDeclarations(forExpression.initializerDeclarations(), patternVariables);
            collectPatternVariablesFromExpressions(forExpression.initializerExpressions(), patternVariables);
            collectPatternVariables(forExpression.test(), patternVariables);
            collectPatternVariablesFromExpressions(forExpression.updateExpressions(), patternVariables);
            collectPatternVariablesFromLocalDeclarations(forExpression.bodyLocalDeclarations(), patternVariables);
            collectPatternVariablesFromExpressions(forExpression.bodyExpressions(), patternVariables);
        } else if (expression instanceof QinIrIfExpression ifExpression) {
            collectPatternVariables(ifExpression.test(), patternVariables);
            collectPatternVariables(ifExpression.consequent(), patternVariables);
            collectPatternVariables(ifExpression.alternate(), patternVariables);
        } else if (expression instanceof QinIrShortCircuitExpression shortCircuitExpression) {
            collectPatternVariables(shortCircuitExpression.left(), patternVariables);
            collectPatternVariables(shortCircuitExpression.right(), patternVariables);
        } else if (expression instanceof QinIrInstanceMethodCallExpression methodCallExpression) {
            collectPatternVariables(methodCallExpression.receiver(), patternVariables);
            collectPatternVariablesFromExpressions(methodCallExpression.arguments(), patternVariables);
        } else if (expression instanceof QinIrJavaNewExpression javaNewExpression) {
            collectPatternVariablesFromExpressions(javaNewExpression.arguments(), patternVariables);
        } else if (expression instanceof QinIrLetExpression letExpression) {
            collectPatternVariablesFromLocalDeclarations(letExpression.localDeclarations(), patternVariables);
            collectPatternVariablesFromExpressions(letExpression.leadingExpressions(), patternVariables);
            collectPatternVariables(letExpression.resultExpression(), patternVariables);
        } else if (expression instanceof QinIrLocalDeclarationExpression localDeclarationExpression) {
            collectPatternVariables(localDeclarationExpression.initializer(), patternVariables);
        } else if (expression instanceof QinIrObjectLiteral objectLiteral) {
            for (QinIrObjectProperty property : objectLiteral.properties()) {
                collectPatternVariables(property.value(), patternVariables);
            }
        } else if (expression instanceof QinIrPropertyAccessExpression propertyAccessExpression) {
            collectPatternVariables(propertyAccessExpression.receiver(), patternVariables);
        } else if (expression instanceof QinIrSequenceExpression sequenceExpression) {
            collectPatternVariablesFromExpressions(sequenceExpression.leadingExpressions(), patternVariables);
            collectPatternVariables(sequenceExpression.resultExpression(), patternVariables);
        } else if (expression instanceof QinIrSpreadArgumentExpression spreadArgumentExpression) {
            collectPatternVariables(spreadArgumentExpression.expression(), patternVariables);
        } else if (expression instanceof QinIrStaticMethodCallExpression staticMethodCallExpression) {
            collectPatternVariablesFromExpressions(staticMethodCallExpression.arguments(), patternVariables);
        } else if (expression instanceof QinIrSwitchExpression switchExpression) {
            collectPatternVariables(switchExpression.discriminant(), patternVariables);
            for (QinIrSwitchCase switchCase : switchExpression.cases()) {
                collectPatternVariables(switchCase.test(), patternVariables);
                collectPatternVariablesFromStatements(switchCase.consequent(), patternVariables);
            }
        } else if (expression instanceof QinIrThrowExpression throwExpression) {
            collectPatternVariables(throwExpression.value(), patternVariables);
        } else if (expression instanceof QinIrWhileExpression whileExpression) {
            collectPatternVariables(whileExpression.test(), patternVariables);
            collectPatternVariablesFromLocalDeclarations(whileExpression.localDeclarations(), patternVariables);
            collectPatternVariablesFromExpressions(whileExpression.bodyExpressions(), patternVariables);
        }
    }

    private void collectPatternVariable(
            Map<String, QinIrTypeRef> patternVariables,
            QinIrJavaInstanceofPatternExpression expression) {
        QinIrTypeRef type = QinIrTypeRef.classType(expression.ownerBinaryName());
        patternVariables.merge(
                expression.variableName(),
                type,
                (existing, replacement) -> Objects.equals(existing, replacement)
                        ? existing
                        : QinIrTypeRef.classType(Object.class.getName()));
    }

    private void collectPatternVariablesFromExpressions(
            List<QinIrExpression> expressions,
            Map<String, QinIrTypeRef> patternVariables) {
        for (QinIrExpression expression : expressions) {
            collectPatternVariables(expression, patternVariables);
        }
    }

    private boolean endsWithTerminalStatement(List<QinIrStatement> statements) {
        if (statements.isEmpty()) {
            return false;
        }
        QinIrStatement last = statements.get(statements.size() - 1);
        return last instanceof QinIrReturnStatement
                || last instanceof QinIrThrowStatement
                || last instanceof QinIrBreakStatement
                || last instanceof QinIrContinueStatement;
    }

    private void emitStatements(StringBuilder js, List<QinIrStatement> statements, String indent) {
        for (QinIrStatement statement : statements) {
            emitStatement(js, statement, indent);
        }
    }

    private void emitCatchTypeGuard(StringBuilder js, QinIrCatchClause catchClause, String indent) {
        String catchType = javaCatchTypeReference(catchClause.parameterType());
        if (catchType == null || "__QinJavaLangThrowable".equals(catchType)) {
            return;
        }
        String errorName = declareBindingName(catchClause.parameterName());
        js.append(indent)
                .append("if (!(")
                .append(errorName)
                .append(" instanceof ")
                .append(catchType);
        if ("__QinJavaLangStackOverflowError".equals(catchType)) {
            js.append(" || ").append(errorName).append(" instanceof RangeError");
        }
        js.append(")) {\n")
                .append(indent)
                .append("  throw ")
                .append(errorName)
                .append(";\n")
                .append(indent)
                .append("}\n");
    }

    private void emitCatchTypeCondition(StringBuilder js, QinIrCatchClause catchClause, String errorName) {
        String catchType = javaCatchTypeReference(catchClause.parameterType());
        if (catchType == null || "__QinJavaLangThrowable".equals(catchType)) {
            js.append("true");
            return;
        }
        js.append(errorName)
                .append(" instanceof ")
                .append(catchType);
        if ("__QinJavaLangStackOverflowError".equals(catchType)) {
            js.append(" || ").append(errorName).append(" instanceof RangeError");
        }
    }

    private String javaCatchTypeReference(QinIrTypeRef type) {
        if (type == null || type.binaryName() == null) {
            return null;
        }
        if (isGeneratedClassOwner(type.binaryName())) {
            return jsClassReference(type.binaryName());
        }
        return javaOwnerReference(type.binaryName(), simpleClassName(type.binaryName()));
    }

    private void emitStatement(StringBuilder js, QinIrStatement statement, String indent) {
        if (statement instanceof QinIrLocalDeclarationStatement localDeclarationStatement) {
            js.append(indent)
                    .append("let ")
                    .append(declareBindingName(localDeclarationStatement.name()));
            emitLocalTypeAnnotation(js, localDeclarationStatement.declaredType());
            js.append(" = ");
            emitExpression(js, localDeclarationStatement.initializer());
            js.append(";\n");
            return;
        }
        if (statement instanceof QinIrStatementExpression statementExpression) {
            if (statementExpression.expression() instanceof QinIrInstanceMethodCallExpression instanceMethodCall
                    && shouldEmitInstanceReceiverTypeAscription(instanceMethodCall)) {
                emitGeneratedOwnerInstanceStatement(js, instanceMethodCall, indent);
                return;
            }
            js.append(indent);
            emitExpression(js, statementExpression.expression());
            js.append(";\n");
            return;
        }
        if (statement instanceof QinIrReturnStatement returnStatement) {
            js.append(indent).append("return ");
            if (returnStatement.value() == null) {
                js.append("null");
            } else {
                emitExpression(js, returnStatement.value());
            }
            js.append(";\n");
            return;
        }
        if (statement instanceof QinIrThrowStatement throwStatement) {
            js.append(indent).append("throw ");
            emitExpression(js, throwStatement.value());
            js.append(";\n");
            return;
        }
        if (statement instanceof QinIrBreakStatement breakStatement) {
            js.append(indent).append("break");
            emitOptionalLabel(js, breakStatement.label());
            js.append(";\n");
            return;
        }
        if (statement instanceof QinIrContinueStatement continueStatement) {
            js.append(indent).append("continue");
            emitOptionalLabel(js, continueStatement.label());
            js.append(";\n");
            return;
        }
        if (statement instanceof QinIrIfStatement ifStatement) {
            js.append(indent).append("if (");
            emitExpression(js, ifStatement.test());
            js.append(") {\n");
            emitIfConsequent(js, ifStatement, indent + "  ");
            if (ifStatement.alternate().isEmpty()) {
                js.append(indent).append("}\n");
            } else {
                js.append(indent).append("} else {\n");
                emitStatements(js, ifStatement.alternate(), indent + "  ");
                js.append(indent).append("}\n");
            }
            return;
        }
        if (statement instanceof QinIrWhileStatementNode whileStatement) {
            js.append(indent).append("while (");
            emitExpression(js, whileStatement.test());
            js.append(") {\n");
            emitStatements(js, whileStatement.body(), indent + "  ");
            js.append(indent).append("}\n");
            return;
        }
        if (statement instanceof QinIrDoWhileStatementNode doWhileStatement) {
            js.append(indent).append("do {\n");
            emitStatements(js, doWhileStatement.body(), indent + "  ");
            js.append(indent).append("} while (");
            emitExpression(js, doWhileStatement.test());
            js.append(");\n");
            return;
        }
        if (statement instanceof QinIrTryStatement tryStatement) {
            emitTryStatement(js, tryStatement, indent);
            return;
        }
        if (statement instanceof QinIrForStatement forStatement) {
            js.append(indent).append("for (");
            emitForStatementInitializers(js, forStatement);
            js.append("; ");
            if (forStatement.test() != null) {
                emitExpression(js, forStatement.test());
            } else {
                js.append("true");
            }
            js.append("; ");
            emitCommaSeparatedExpressions(js, forStatement.updateExpressions());
            js.append(") {\n");
            emitStatements(js, forStatement.body(), indent + "  ");
            js.append(indent).append("}\n");
            return;
        }
        if (statement instanceof QinIrForEachStatement forEachStatement) {
            js.append(indent)
                    .append("for (const ")
                    .append(declareBindingName(forEachStatement.itemName()))
                    .append(" of ");
            emitExpression(js, forEachStatement.iterable());
            js.append(") {\n");
            emitStatements(js, forEachStatement.body(), indent + "  ");
            js.append(indent).append("}\n");
            return;
        }
        if (statement instanceof QinIrSwitchStatement switchStatement) {
            emitSwitchStatement(js, switchStatement, indent);
            return;
        }
        throw new IllegalArgumentException("Unsupported statement: " + statement.getClass().getSimpleName());
    }

    private void emitTryStatement(StringBuilder js, QinIrTryStatement tryStatement, String indent) {
        if (tryStatement.resources().isEmpty()) {
            emitTryCore(js, tryStatement.tryBody(), tryStatement.catchClauses(), tryStatement.finallyBody(), indent);
            return;
        }
        js.append(indent).append("{\n");
        String innerIndent = indent + "  ";
        for (QinIrTryResource resource : tryStatement.resources()) {
            if (resource.declaration()) {
                js.append(innerIndent)
                        .append("let ")
                        .append(declareBindingName(resource.name()));
                emitNullableTypeAnnotation(js, resource.type());
                js.append(" = null;\n");
            }
        }
        if (tryStatement.catchClauses().isEmpty() && tryStatement.finallyBody().isEmpty()) {
            emitTryWithResourcesBody(js, tryStatement, innerIndent);
        } else {
            js.append(innerIndent).append("try {\n");
            emitTryWithResourcesBody(js, tryStatement, innerIndent + "  ");
            js.append(innerIndent).append("}");
            emitCatchAndFinally(js, tryStatement.catchClauses(), tryStatement.finallyBody(), innerIndent);
        }
        js.append(indent).append("}\n");
    }

    private void emitTryWithResourcesBody(StringBuilder js, QinIrTryStatement tryStatement, String indent) {
        js.append(indent).append("try {\n");
        for (QinIrTryResource resource : tryStatement.resources()) {
            if (resource.declaration()) {
                js.append(indent)
                        .append("  ")
                        .append(declareBindingName(resource.name()))
                        .append(" = ");
                emitExpression(js, resource.initializer());
                js.append(";\n");
            }
        }
        emitStatements(js, tryStatement.tryBody(), indent + "  ");
        js.append(indent).append("} finally {\n");
        for (int i = tryStatement.resources().size() - 1; i >= 0; i--) {
            QinIrTryResource resource = tryStatement.resources().get(i);
            QinIrExpression reference = resource.declaration()
                    ? new QinIrIdentifierReference(resource.name())
                    : resource.reference();
            js.append(indent).append("  if (");
            emitExpression(js, reference);
            js.append(" != null) ");
            emitExpression(js, reference);
            js.append(".").append(jsJavaMethodName("close")).append("();\n");
        }
        js.append(indent).append("}\n");
    }

    private void emitTryCore(
            StringBuilder js,
            List<QinIrStatement> tryBody,
            List<QinIrCatchClause> catchClauses,
            List<QinIrStatement> finallyBody,
            String indent) {
        js.append(indent).append("try {\n");
        emitStatements(js, tryBody, indent + "  ");
        js.append(indent).append("}");
        emitCatchAndFinally(js, catchClauses, finallyBody, indent);
    }

    private void emitCatchAndFinally(
            StringBuilder js,
            List<QinIrCatchClause> catchClauses,
            List<QinIrStatement> finallyBody,
            String indent) {
        if (catchClauses.isEmpty()) {
            js.append("\n");
        } else if (catchClauses.size() == 1) {
            QinIrCatchClause catchClause = catchClauses.get(0);
            js.append(" catch (")
                    .append(declareBindingName(catchClause.parameterName()))
                    .append(") {\n");
            emitCatchTypeGuard(js, catchClause, indent + "  ");
            emitStatements(js, catchClause.body(), indent + "  ");
            js.append(indent).append("}\n");
        } else {
            String caughtName = "__qin_caught";
            js.append(" catch (")
                    .append(caughtName)
                    .append(") {\n");
            for (int i = 0; i < catchClauses.size(); i++) {
                QinIrCatchClause catchClause = catchClauses.get(i);
                if (i == 0) {
                    js.append(indent).append("  if (");
                } else {
                    js.append(indent).append("  } else if (");
                }
                emitCatchTypeCondition(js, catchClause, caughtName);
                js.append(") {\n")
                        .append(indent)
                        .append("    let ")
                        .append(declareBindingName(catchClause.parameterName()))
                        .append(" = ")
                        .append(caughtName)
                        .append(";\n");
                emitStatements(js, catchClause.body(), indent + "    ");
            }
            js.append(indent)
                    .append("  } else {\n")
                    .append(indent)
                    .append("    throw ")
                    .append(caughtName)
                    .append(";\n")
                    .append(indent)
                    .append("  }\n")
                    .append(indent)
                    .append("}\n");
        }
        if (!finallyBody.isEmpty()) {
            js.setLength(js.length() - 1);
            js.append(" finally {\n");
            emitStatements(js, finallyBody, indent + "  ");
            js.append(indent).append("}\n");
        }
    }

    private void emitSwitchStatement(StringBuilder js, QinIrSwitchStatement switchStatement, String indent) {
        if (hasPatternSwitchCase(switchStatement.cases())) {
            emitPatternSwitchStatement(js, switchStatement, indent);
            return;
        }
        js.append(indent).append("switch (");
        emitExpression(js, switchStatement.discriminant());
        js.append(") {\n");
        for (QinIrSwitchCase switchCase : switchStatement.cases()) {
            if (switchCase.isDefault()) {
                js.append(indent).append("  default: {\n");
            } else {
                js.append(indent).append("  case ");
                emitExpression(js, switchCase.test());
                js.append(": {\n");
            }
            emitStatements(js, switchCase.consequent(), indent + "    ");
            if (!switchCase.fallthroughAllowed()) {
                js.append(indent).append("    break;\n");
            }
            js.append(indent).append("  }\n");
        }
        js.append(indent).append("}\n");
    }

    private void emitSwitchExpression(StringBuilder js, QinIrSwitchExpression switchExpression) {
        if (hasPatternSwitchCase(switchExpression.cases())) {
            emitPatternSwitchExpression(js, switchExpression);
            return;
        }
        js.append("(() => {\n");
        js.append("      const __switch_discriminant = ");
        emitExpression(js, switchExpression.discriminant());
        js.append(";\n");
        boolean emittedConditional = false;
        boolean pendingDefault = false;
        List<QinIrExpression> pendingTests = new ArrayList<>();
        for (QinIrSwitchCase switchCase : switchExpression.cases()) {
            if (switchCase.isDefault()) {
                pendingDefault = true;
            } else {
                pendingTests.add(switchCase.test());
            }
            if (switchCase.consequent().isEmpty() && switchCase.fallthroughAllowed()) {
                continue;
            }
            js.append("      ");
            if (emittedConditional) {
                js.append("else ");
            }
            if (!pendingDefault) {
                js.append("if (");
                emitSwitchExpressionCondition(js, pendingTests);
                js.append(") ");
            }
            js.append("{\n");
            emitStatements(js, switchCase.consequent(), "        ");
            js.append("      }\n");
            emittedConditional = true;
            pendingDefault = false;
            pendingTests.clear();
        }
        js.append("      return null;\n");
        js.append("    })()");
    }

    private void emitSwitchExpressionCondition(StringBuilder js, List<QinIrExpression> tests) {
        if (tests.isEmpty()) {
            js.append("false");
            return;
        }
        for (int i = 0; i < tests.size(); i++) {
            if (i > 0) {
                js.append(" || ");
            }
            js.append("__switch_discriminant === ");
            emitExpression(js, tests.get(i));
        }
    }

    private boolean hasPatternSwitchCase(List<QinIrSwitchCase> cases) {
        for (QinIrSwitchCase switchCase : cases) {
            if (!switchCase.isDefault() && switchCase.test() instanceof QinIrJavaInstanceofPatternExpression) {
                return true;
            }
        }
        return false;
    }

    private void emitPatternSwitchStatement(StringBuilder js, QinIrSwitchStatement switchStatement, String indent) {
        js.append(indent).append("{\n");
        js.append(indent).append("  const __switch_discriminant = ");
        emitExpression(js, switchStatement.discriminant());
        js.append(";\n");
        boolean emittedConditional = false;
        for (QinIrSwitchCase switchCase : switchStatement.cases()) {
            if (switchCase.isDefault()) {
                js.append(indent).append("  ");
                if (emittedConditional) {
                    js.append("else ");
                }
                js.append("{\n");
                emitStatements(js, switchCase.consequent(), indent + "    ");
                js.append(indent).append("  }\n");
                continue;
            }
            js.append(indent).append("  ");
            if (emittedConditional) {
                js.append("else ");
            }
            js.append("if (");
            emitExpression(js, switchCase.test());
            js.append(") {\n");
            emitStatements(js, switchCase.consequent(), indent + "    ");
            js.append(indent).append("  }\n");
            emittedConditional = true;
        }
        js.append(indent).append("}\n");
    }

    private void emitPatternSwitchExpression(StringBuilder js, QinIrSwitchExpression switchExpression) {
        js.append("(() => {\n");
        js.append("      const __switch_discriminant = ");
        emitExpression(js, switchExpression.discriminant());
        js.append(";\n");
        boolean emittedConditional = false;
        for (QinIrSwitchCase switchCase : switchExpression.cases()) {
            if (switchCase.isDefault()) {
                js.append("      ");
                if (emittedConditional) {
                    js.append("else ");
                }
                js.append("{\n");
                emitStatements(js, switchCase.consequent(), "        ");
                js.append("      }\n");
                continue;
            }
            js.append("      ");
            if (emittedConditional) {
                js.append("else ");
            }
            js.append("if (");
            emitExpression(js, switchCase.test());
            js.append(") {\n");
            emitStatements(js, switchCase.consequent(), "        ");
            js.append("      }\n");
            emittedConditional = true;
        }
        js.append("      return null;\n");
        js.append("    })()");
    }

    private void emitOptionalLabel(StringBuilder js, String label) {
        if (label != null && !label.isBlank()) {
            js.append(" ").append(jsBindingName(label));
        }
    }

    private void emitForStatementInitializers(StringBuilder js, QinIrForStatement forStatement) {
        boolean emitted = false;
        if (!forStatement.initializerDeclarations().isEmpty()) {
            js.append("let ");
            for (int i = 0; i < forStatement.initializerDeclarations().size(); i++) {
                if (i > 0) {
                    js.append(", ");
                }
                QinIrLocalVariableDeclaration declaration = forStatement.initializerDeclarations().get(i);
                js.append(declareBindingName(declaration.name()));
                emitLocalTypeAnnotation(js, declaration.declaredType());
                js.append(" = ");
                emitExpression(js, declaration.initializer());
            }
            emitted = true;
        }
        if (!forStatement.initializerExpressions().isEmpty()) {
            if (emitted) {
                js.append(", ");
            }
            emitCommaSeparatedExpressions(js, forStatement.initializerExpressions());
        }
    }

    private boolean isSubhutiRuleMethod(QinIrMethodDeclaration method) {
        for (QinIrAnnotation annotation : method.annotations()) {
            if ("com.subhuti.parser.SubhutiRule".equals(annotation.ownerBinaryName())) {
                return true;
            }
        }
        return false;
    }

    private boolean isSubhutiStaticGrammarOnlyMethod(QinIrMethodDeclaration method) {
        for (QinIrAnnotation annotation : method.annotations()) {
            if ("com.subhuti.parser.SubhutiStaticGrammarOnly".equals(annotation.ownerBinaryName())) {
                return true;
            }
        }
        return false;
    }

    private String subhutiRuleName(QinIrMethodDeclaration method) {
        return method.name();
    }

    private String subhutiRuleCacheKeyArguments(
            List<String> parameterNames,
            List<QinIrParameter> parameters) {
        if (parameterNames.isEmpty()) {
            return "[]";
        }
        List<String> values = new java.util.ArrayList<>();
        for (int i = 0; i < parameterNames.size(); i++) {
            QinIrParameter parameter = parameters.get(i);
            if (parameter.varargs() && i == parameterNames.size() - 1) {
                values.add("..." + parameterNames.get(i));
            } else {
                values.add(parameterNames.get(i));
            }
        }
        return "[" + String.join(", ", values) + "]";
    }

    private void emitConsoleLogs(
            StringBuilder js,
            Map<String, QinIrExpression> declarations,
            List<QinIrConsoleLogStatement> consoleLogs) {
        for (QinIrConsoleLogStatement consoleLog : consoleLogs) {
            QinIrExpression declaration = declarations.get(consoleLog.objectName());
            if (!(declaration instanceof QinIrObjectLiteral objectLiteral)) {
                throw new IllegalArgumentException(
                        "console.log(object.property) requires object literal declaration: " + consoleLog.objectName());
            }
            boolean propertyExists = objectLiteral.properties().stream()
                    .anyMatch(property -> property.key().equals(consoleLog.propertyName()));
            if (!propertyExists) {
                throw new IllegalArgumentException(
                        "Unknown property in console.log: " + consoleLog.propertyName());
            }

            js.append("  console.log(")
                    .append(consoleLog.objectName())
                    .append(".")
                    .append(consoleLog.propertyName())
                    .append(");\n");
        }
    }

    private void emitConsoleValueLogs(
            StringBuilder js,
            List<QinIrConsoleLogValue> consoleValueLogs) {
        for (QinIrConsoleLogValue consoleValueLog : consoleValueLogs) {
            js.append("  console.log(");
            emitExpression(js, consoleValueLog.value());
            js.append(");\n");
        }
    }

    private void emitExpressionStatements(
            StringBuilder js,
            List<QinIrExpressionStatement> expressionStatements) {
        for (QinIrExpressionStatement expressionStatement : expressionStatements) {
            js.append("  ");
            emitExpression(js, expressionStatement.expression());
            js.append(";\n");
        }
    }

    private void emitJavaStaticConsoleLogs(
            StringBuilder js,
            List<QinIrConsoleLogJavaStaticCall> javaStaticConsoleLogs) {
        for (QinIrConsoleLogJavaStaticCall call : javaStaticConsoleLogs) {
            emitJavaStaticConsoleLog(js, call);
        }
    }

    private void emitJavaStaticConsoleLog(StringBuilder js, QinIrConsoleLogJavaStaticCall call) {
        js.append("  console.log(")
                .append(call.receiverName())
                .append(".")
                .append(call.methodName())
                .append("(");
        emitArguments(js, call.arguments());
        js.append("));\n");
    }

    private void emitJavaInstanceMethodCall(StringBuilder js, QinIrJavaInstanceMethodCall call) {
        ensureSupportedJavaOwner(call.ownerBinaryName());
        js.append("  ")
                .append(call.receiverName())
                .append(".")
                .append(call.methodName())
                .append("(");
        emitArguments(js, call.arguments());
        js.append(");\n");
    }

    private void emitJavaInstanceConsoleLog(StringBuilder js, QinIrConsoleLogJavaInstanceCall call) {
        ensureSupportedJavaOwner(call.ownerBinaryName());
        js.append("  console.log(")
                .append(call.receiverName())
                .append(".")
                .append(call.methodName())
                .append("(");
        emitArguments(js, call.arguments());
        js.append("));\n");
    }

    private void emitRuntimeStatements(
            StringBuilder js,
            QinIrProgram program,
            Map<String, QinIrExpression> declarationMap) {
        if (program.executionSteps().isEmpty()) {
            emitExpressionStatements(js, program.expressionStatements());
            emitConsoleValueLogs(js, program.consoleValueLogs());
            emitConsoleLogs(js, declarationMap, program.consoleLogs());
            emitJavaStaticConsoleLogs(js, program.javaStaticConsoleLogs());
            for (QinIrJavaInstanceMethodCall call : program.javaInstanceMethodCalls()) {
                emitJavaInstanceMethodCall(js, call);
            }
            for (QinIrConsoleLogJavaInstanceCall call : program.javaInstanceConsoleLogs()) {
                emitJavaInstanceConsoleLog(js, call);
            }
            return;
        }

        for (QinIrProgram.TopLevelExecutionStep step : program.executionSteps()) {
            switch (step.kind()) {
                case DECLARATION -> {
                    // Declarations are emitted as module-level const bindings above run().
                }
                case EXPRESSION_STATEMENT -> emitExpressionStatement(
                        js,
                        program.expressionStatements().get(step.index()));
                case CONSOLE_VALUE -> emitConsoleValueLog(
                        js,
                        program.consoleValueLogs().get(step.index()));
                case CONSOLE_OBJECT -> emitConsoleLog(
                        js,
                        declarationMap,
                        program.consoleLogs().get(step.index()));
                case JAVA_STATIC_CONSOLE -> emitJavaStaticConsoleLog(
                        js,
                        program.javaStaticConsoleLogs().get(step.index()));
                case JAVA_INSTANCE_CALL -> emitJavaInstanceMethodCall(
                        js,
                        program.javaInstanceMethodCalls().get(step.index()));
                case JAVA_INSTANCE_CONSOLE -> emitJavaInstanceConsoleLog(
                        js,
                        program.javaInstanceConsoleLogs().get(step.index()));
            }
        }
    }

    private void emitExpressionStatement(StringBuilder js, QinIrExpressionStatement expressionStatement) {
        js.append("  ");
        emitExpression(js, expressionStatement.expression());
        js.append(";\n");
    }

    private void emitConsoleValueLog(StringBuilder js, QinIrConsoleLogValue consoleValueLog) {
        js.append("  console.log(");
        emitExpression(js, consoleValueLog.value());
        js.append(");\n");
    }

    private void emitConsoleLog(
            StringBuilder js,
            Map<String, QinIrExpression> declarations,
            QinIrConsoleLogStatement consoleLog) {
        QinIrExpression declaration = declarations.get(consoleLog.objectName());
        if (!(declaration instanceof QinIrObjectLiteral objectLiteral)) {
            throw new IllegalArgumentException(
                    "console.log(object.property) requires object literal declaration: " + consoleLog.objectName());
        }
        boolean propertyExists = objectLiteral.properties().stream()
                .anyMatch(property -> property.key().equals(consoleLog.propertyName()));
        if (!propertyExists) {
            throw new IllegalArgumentException(
                    "Unknown property in console.log: " + consoleLog.propertyName());
        }

        js.append("  console.log(")
                .append(consoleLog.objectName())
                .append(".")
                .append(consoleLog.propertyName())
                .append(");\n");
    }

    private void emitExpression(StringBuilder js, QinIrExpression expression) {
        if (expression instanceof QinIrOptionalCallExpression call) {
            js.append("(");
            emitExpression(js, call.callee());
            js.append("?.(");
            emitArguments(js, call.arguments());
            js.append(") ?? null)");
            return;
        }
        if (expression instanceof QinIrNumberLiteral numberLiteral) {
            js.append(numberLiteral.value());
            return;
        }
        if (expression instanceof QinIrStringLiteral stringLiteral) {
            js.append("\"").append(escapeJs(stringLiteral.value())).append("\"");
            return;
        }
        if (expression instanceof QinIrBooleanLiteral booleanLiteral) {
            js.append(booleanLiteral.value() ? "true" : "false");
            return;
        }
        if (expression instanceof QinIrNullLiteral) {
            js.append("null");
            return;
        }
        if (expression instanceof QinIrMemberAccessExpression memberAccessExpression) {
            js.append(memberAccessObjectReference(memberAccessExpression.objectName()))
                    .append(".")
                    .append(javaMemberAccessPropertyName(memberAccessExpression));
            return;
        }
        if (expression instanceof QinIrThisExpression) {
            js.append("this");
            return;
        }
        if (expression instanceof QinIrAssignmentExpression assignmentExpression) {
            emitExpression(js, assignmentExpression.target());
            js.append(" ").append(assignmentExpression.operator()).append(" ");
            emitExpression(js, assignmentExpression.value());
            return;
        }
        if (expression instanceof QinIrUpdateExpression updateExpression) {
            if (updateExpression.prefix()) {
                js.append(updateExpression.operator());
                emitExpression(js, updateExpression.target());
            } else {
                emitExpression(js, updateExpression.target());
                js.append(updateExpression.operator());
            }
            return;
        }
        if (expression instanceof QinIrLocalDeclarationExpression localDeclarationExpression) {
            js.append("let ")
                    .append(declareBindingName(localDeclarationExpression.name()));
            emitLocalTypeAnnotation(js, localDeclarationExpression.declaredType());
            js.append(" = ");
            emitExpression(js, localDeclarationExpression.initializer());
            return;
        }
        if (expression instanceof QinIrThrowExpression throwExpression) {
            js.append("(() => { throw ");
            emitExpression(js, throwExpression.value());
            js.append("; })()");
            return;
        }
        if (expression instanceof QinIrCastExpression castExpression) {
            emitCastExpression(js, castExpression);
            return;
        }
        if (expression instanceof QinIrUnaryExpression unaryExpression) {
            emitUnaryExpression(js, unaryExpression);
            return;
        }
        if (expression instanceof QinIrIfExpression ifExpression) {
            emitIfExpression(js, ifExpression);
            return;
        }
        if (expression instanceof QinIrShortCircuitExpression shortCircuitExpression) {
            emitShortCircuitExpression(js, shortCircuitExpression);
            return;
        }
        if (expression instanceof QinIrForExpression forExpression) {
            emitForExpression(js, forExpression);
            return;
        }
        if (expression instanceof QinIrForEachExpression forEachExpression) {
            emitForEachExpression(js, forEachExpression);
            return;
        }
        if (expression instanceof QinIrDoWhileExpression doWhileExpression) {
            emitDoWhileExpression(js, doWhileExpression);
            return;
        }
        if (expression instanceof QinIrWhileExpression whileExpression) {
            emitWhileExpression(js, whileExpression);
            return;
        }
        if (expression instanceof QinIrSwitchExpression switchExpression) {
            emitSwitchExpression(js, switchExpression);
            return;
        }
        if (expression instanceof QinIrPropertyAccessExpression propertyAccessExpression) {
            if (propertyAccessExpression.optional()) {
                js.append("(");
            }
            emitExpression(js, propertyAccessExpression.receiver());
            js.append(propertyAccessExpression.optional() ? "?." : ".")
                    .append(javaFieldAwarePropertyName(propertyAccessExpression));
            if (propertyAccessExpression.optional()) {
                js.append(" ?? null)");
            }
            return;
        }
        if (expression instanceof QinIrElementAccessExpression elementAccessExpression) {
            if (elementAccessExpression.optional()) {
                js.append("(");
            }
            emitExpression(js, elementAccessExpression.receiver());
            js.append(elementAccessExpression.optional() ? "?.[" : "[");
            emitExpression(js, elementAccessExpression.index());
            js.append("]");
            if (elementAccessExpression.optional()) {
                js.append(" ?? null)");
            }
            return;
        }
        if (expression instanceof QinIrArrayLiteral arrayLiteral) {
            emitArrayLiteral(js, arrayLiteral);
            return;
        }
        if (expression instanceof QinIrArrayCreationExpression arrayCreationExpression) {
            emitArrayCreation(js, arrayCreationExpression);
            return;
        }
        if (expression instanceof QinIrJavaClassLiteralExpression classLiteralExpression) {
            emitJavaClassLiteral(js, classLiteralExpression);
            return;
        }
        if (expression instanceof QinIrJavaInstanceofExpression instanceofExpression) {
            emitJavaInstanceofExpression(js, instanceofExpression);
            return;
        }
        if (expression instanceof QinIrInstanceMethodCallExpression instanceMethodCallExpression) {
            if (instanceMethodCallExpression.optionalReceiver()) {
                js.append("(");
                emitExpression(js, instanceMethodCallExpression.receiver());
                js.append("?.").append(jsJavaMethodName(instanceMethodCallExpression.methodName())).append("(");
                emitArguments(js, instanceMethodCallExpression.arguments());
                js.append(") ?? null)");
                return;
            }
            if ("java.lang.Number".equals(instanceMethodCallExpression.ownerBinaryName())
                    && emitJavaLangNumberInstanceMethodCall(js, instanceMethodCallExpression)) {
                return;
            }
            if ("regionMatches".equals(instanceMethodCallExpression.methodName())
                    && emitJavaLangStringInstanceMethodCall(js, instanceMethodCallExpression)) {
                return;
            }
            if ((isKnownJavaLangStringReceiver(instanceMethodCallExpression.receiver())
                    || "java.lang.String".equals(instanceMethodCallExpression.ownerBinaryName()))
                    && emitJavaLangStringInstanceMethodCall(js, instanceMethodCallExpression)) {
                return;
            }
            if ("java.lang.Object".equals(instanceMethodCallExpression.ownerBinaryName())
                    && emitJavaLangObjectInstanceMethodCall(js, instanceMethodCallExpression)) {
                return;
            }
            if (isJavaUtilCollectionLikeOwner(instanceMethodCallExpression.ownerBinaryName())
                    && emitJavaUtilCollectionLikeInstanceMethodCall(js, instanceMethodCallExpression)) {
                return;
            }
            String superSubhutiRawMethodName = isSuperReference(instanceMethodCallExpression.receiver())
                    ? superSubhutiRawMethodName(
                            instanceMethodCallExpression.methodName(),
                            instanceMethodCallExpression.arguments().size())
                    : null;
            if ("constructor".equals(instanceMethodCallExpression.methodName())
                    && instanceMethodCallExpression.receiver() instanceof QinIrThisExpression) {
                if (currentJavaClassDeclaration == null) {
                    throw new IllegalStateException("Java constructor delegation requires current class context");
                }
                emitThisConstructorDelegationCall(js, currentJavaClassDeclaration, instanceMethodCallExpression);
                return;
            }
            if (isSuperReference(instanceMethodCallExpression.receiver())) {
                emitGeneratedTsStaticAdmissionContract(
                        js,
                        jsJavaMethodName(instanceMethodCallExpression.methodName()),
                        instanceMethodCallExpression.ownerBinaryName(),
                        instanceMethodCallExpression.methodName(),
                        "super",
                        instanceMethodCallExpression.arguments().size());
                js.append("super.");
            } else {
                emitGeneratedTsStaticAdmissionContract(
                        js,
                        jsJavaMethodName(instanceMethodCallExpression.methodName()),
                        instanceMethodCallExpression.ownerBinaryName(),
                        instanceMethodCallExpression.methodName(),
                        "receiver",
                        instanceMethodCallExpression.arguments().size());
                emitExpression(js, instanceMethodCallExpression.receiver());
                js.append(".");
            }
            js.append(superSubhutiRawMethodName == null
                    ? jsJavaMethodName(instanceMethodCallExpression.methodName())
                    : superSubhutiRawMethodName);
            js.append("(");
            emitArguments(js, instanceMethodCallExpression.arguments());
            js.append(")");
            return;
        }
        if (expression instanceof QinIrStaticMethodCallExpression staticMethodCallExpression) {
            ensureSupportedJavaOwner(staticMethodCallExpression.ownerBinaryName());
            if (emitJavaLangPrimitiveStaticHashCode(js, staticMethodCallExpression)) {
                return;
            }
            if (emitJavaUtilArraysStaticMethodCall(js, staticMethodCallExpression)) {
                return;
            }
            String ownerReference = javaOwnerReference(
                    staticMethodCallExpression.ownerBinaryName(),
                    staticMethodCallExpression.classLocalName());
            emitGeneratedTsStaticAdmissionContract(
                    js,
                    jsJavaMethodName(staticMethodCallExpression.methodName()),
                    staticMethodCallExpression.ownerBinaryName(),
                    staticMethodCallExpression.methodName(),
                    ownerReference,
                    staticMethodCallExpression.arguments().size());
            js.append(ownerReference)
                    .append(".")
                    .append(jsJavaMethodName(staticMethodCallExpression.methodName()))
                    .append("(");
            emitArguments(js, staticMethodCallExpression.arguments());
            js.append(")");
            return;
        }
        if (expression instanceof QinIrJavaNewExpression javaNewExpression) {
            if ("java.lang.Object".equals(javaNewExpression.ownerBinaryName())) {
                if (!javaNewExpression.arguments().isEmpty()) {
                    throw new IllegalArgumentException("java.lang.Object constructor takes no arguments");
                }
                js.append("({})");
                return;
            }
            ensureSupportedJavaOwner(javaNewExpression.ownerBinaryName());
            js.append("new ")
                    .append(javaOwnerReference(
                            javaNewExpression.ownerBinaryName(),
                            javaNewExpression.classLocalName()))
                    .append("(");
            emitArguments(js, javaNewExpression.arguments());
            js.append(")");
            return;
        }
        if (expression instanceof QinIrJavaMethodReferenceExpression methodReferenceExpression) {
            if ("new".equals(methodReferenceExpression.methodName())
                    && emitJavaArrayConstructorMethodReference(js, methodReferenceExpression.ownerBinaryName())) {
                return;
            }
            ensureSupportedJavaOwner(methodReferenceExpression.ownerBinaryName());
            String ownerReference = javaOwnerReference(
                    methodReferenceExpression.ownerBinaryName(),
                    methodReferenceExpression.classLocalName());
            MethodReferenceInvocationShape invocationShape = methodReferenceInvocationShape(
                    methodReferenceExpression.ownerBinaryName(),
                    methodReferenceExpression.methodName());
            if ("new".equals(methodReferenceExpression.methodName())) {
                js.append("((...__qin_args) => new ")
                        .append(ownerReference)
                        .append("(...__qin_args))");
                return;
            }
            if (ownerReference == null || "null".equals(ownerReference)) {
                js.append("((__qin_receiver, ...__qin_args) => __qin_receiver.")
                        .append(methodReferenceExpression.methodName())
                        .append("(...__qin_args))");
                return;
            }
            if (invocationShape != null) {
                if (invocationShape.staticMethod()) {
                    js.append("((...__qin_args) => ")
                            .append(ownerReference)
                            .append(".")
                            .append(methodReferenceExpression.methodName())
                            .append("(...__qin_args.slice(0, ")
                            .append(invocationShape.parameterCount())
                            .append(")))");
                    return;
                }
                js.append("((...__qin_args) => { const __qin_receiver = __qin_args[0]; return __qin_receiver.")
                        .append(methodReferenceExpression.methodName())
                        .append("(...__qin_args.slice(1, ")
                        .append(invocationShape.parameterCount() + 1)
                        .append(")); })");
                return;
            }
            js.append("((...__qin_args) => { const __qin_method = ")
                    .append(ownerReference)
                    .append(".")
                    .append(methodReferenceExpression.methodName())
                    .append("; if (typeof __qin_method === \"function\") { return /* @qin-static-admission member=apply owner=")
                    .append(escapeJs(methodReferenceExpression.ownerBinaryName()))
                    .append(" method=")
                    .append(escapeJs(methodReferenceExpression.methodName()))
                    .append(" receiver=")
                    .append(escapeJs(ownerReference))
                    .append(" arity=spread */ __qin_method.apply(")
                    .append(ownerReference)
                    .append(", __qin_args); } const __qin_receiver = __qin_args[0]; return __qin_receiver.")
                    .append(methodReferenceExpression.methodName())
                    .append("(...__qin_args.slice(1)); })");
            return;
        }
        if (expression instanceof QinIrBoundMethodReferenceExpression boundMethodReferenceExpression) {
            js.append("(() => { const __qin_bound_receiver = ");
            emitExpression(js, boundMethodReferenceExpression.receiver());
            js.append("; return /* @qin-static-admission member=bind owner=com.qin.lang.backend.js.QinJsBackend method=")
                    .append(escapeJs(boundMethodReferenceExpression.methodName()))
                    .append(" receiver=__qin_bound_receiver arity=bound */ __qin_bound_receiver.")
                    .append(jsJavaMethodName(boundMethodReferenceExpression.methodName()))
                    .append(".bind(__qin_bound_receiver); })()");
            return;
        }
        if (expression instanceof QinIrJavaInstanceofPatternExpression instanceofPatternExpression) {
            emitJavaInstanceofPatternExpression(js, instanceofPatternExpression);
            return;
        }
        if (expression instanceof QinIrIdentifierReference identifierReference) {
            js.append(jsBindingName(identifierReference.name()));
            return;
        }
        if (expression instanceof QinIrFunctionLiteral functionLiteral) {
            emitJavaFunctionalRuntime(js);
            Map<String, String> previousAliases = bindingAliases;
            bindingAliases = new LinkedHashMap<>(previousAliases);
            js.append("__qin_java_functional((");
            for (int i = 0; i < functionLiteral.parameterNames().size(); i++) {
                js.append(declareBindingName(functionLiteral.parameterNames().get(i)));
                if (i < functionLiteral.parameterNames().size() - 1) {
                    js.append(", ");
                }
            }
            js.append(") => {\n");
            if (!functionLiteral.bodyStatements().isEmpty()) {
                emitStatements(js, functionLiteral.bodyStatements(), "      ");
                if (!endsWithTerminalStatement(functionLiteral.bodyStatements())) {
                    js.append("      return null;\n");
                }
            } else {
                js.append("      return ");
                if (functionLiteral.returnExpression() == null) {
                    js.append("null");
                } else {
                    emitExpression(js, functionLiteral.returnExpression());
                }
                js.append(";\n");
            }
            js.append("    })");
            bindingAliases = previousAliases;
            return;
        }
        if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression) {
            if ("Global".equals(builtinCallExpression.receiverName())
                    && "__qin_conditional__".equals(builtinCallExpression.methodName())
                    && builtinCallExpression.arguments().size() == 3) {
                emitIfExpression(js, new QinIrIfExpression(builtinCallExpression.arguments().get(0),
                        builtinCallExpression.arguments().get(1), builtinCallExpression.arguments().get(2)));
                return;
            }
            if (isStringConcatExpression(builtinCallExpression)) {
                emitStringConcatExpression(js, builtinCallExpression);
                return;
            }
            if ("Global".equals(builtinCallExpression.receiverName())) {
                js.append(builtinCallExpression.methodName()).append("(");
            } else {
                js.append(builtinCallExpression.receiverName())
                        .append(".")
                        .append(builtinCallExpression.methodName())
                        .append("(");
            }
            emitArguments(js, builtinCallExpression.arguments());
            js.append(")");
            return;
        }
        if (expression instanceof QinIrLetExpression letExpression) {
            emitLetExpression(js, letExpression);
            return;
        }
        if (expression instanceof QinIrSequenceExpression sequenceExpression) {
            emitSequenceExpression(js, sequenceExpression);
            return;
        }
        if (expression instanceof QinIrSpreadArgumentExpression spreadArgumentExpression) {
            js.append("...");
            emitExpression(js, spreadArgumentExpression.expression());
            return;
        }
        if (expression instanceof QinIrObjectLiteral objectLiteral) {
            emitObjectLiteral(js, objectLiteral);
            return;
        }
        throw new IllegalArgumentException("Unsupported expression: " + expression.getClass().getSimpleName());
    }

    private boolean shouldEmitInstanceReceiverTypeAscription(QinIrInstanceMethodCallExpression expression) {
        return emitTypeAnnotations()
                && expression.ownerBinaryName() != null
                && !expression.ownerBinaryName().isBlank()
                && isGeneratedClassOwner(expression.ownerBinaryName());
    }

    private void emitGeneratedOwnerInstanceStatement(
            StringBuilder js,
            QinIrInstanceMethodCallExpression call,
            String indent) {
        if ("constructor".equals(call.methodName()) && call.receiver() instanceof QinIrThisExpression) {
            if (currentJavaClassDeclaration == null) {
                throw new IllegalStateException("Java constructor delegation requires current class context");
            }
            js.append(indent);
            emitThisConstructorDelegationCall(js, currentJavaClassDeclaration, call);
            js.append(";\n");
            return;
        }
        String receiverName = "__qin_typed_receiver_" + (++generatedOwnerReceiverCounter);
        js.append(indent).append("{\n");
        js.append(indent).append("  const ")
                .append(receiverName)
                .append(": ")
                .append(tsTypeName(QinIrTypeRef.classType(call.ownerBinaryName())))
                .append(" = ");
        emitExpression(js, call.receiver());
        js.append(";\n");
        js.append(indent).append("  ")
                .append(receiverName)
                .append(".")
                .append(jsJavaMethodName(call.methodName()))
                .append("(");
        emitArguments(js, call.arguments());
        js.append(");\n");
        js.append(indent).append("}\n");
    }

    private boolean emitJavaUtilArraysStaticMethodCall(
            StringBuilder js,
            QinIrStaticMethodCallExpression call) {
        if (!"java.util.Arrays".equals(call.ownerBinaryName())) {
            return false;
        }
        if ("asList".equals(call.methodName()) && call.arguments().size() == 1) {
            requireExternalJavaSdkRuntime("__QinJavaUtilArrays");
            emitJavaUtilArraysRuntime(js);
            js.append("__QinJavaUtilArrays.asListArray(");
            emitExpression(js, call.arguments().get(0));
            js.append(")");
            return true;
        }
        return false;
    }

    private boolean emitJavaLangPrimitiveStaticHashCode(
            StringBuilder js,
            QinIrStaticMethodCallExpression call) {
        if (!"hashCode".equals(call.methodName()) || call.arguments().size() != 1) {
            return false;
        }
        switch (call.ownerBinaryName()) {
            case "java.lang.Boolean" -> {
                js.append("(");
                emitExpression(js, call.arguments().get(0));
                js.append(" ? 1231 : 1237)");
                return true;
            }
            case "java.lang.Integer" -> {
                js.append("(Number(");
                emitExpression(js, call.arguments().get(0));
                js.append(") | 0)");
                return true;
            }
            case "java.lang.Long" -> {
                js.append("((__qin_long_hash_input) => { const __qin_long_hash_number = Number(__qin_long_hash_input); ");
                js.append("return (__qin_long_hash_number ^ Math.trunc(__qin_long_hash_number / 4294967296)) | 0; })(");
                emitExpression(js, call.arguments().get(0));
                js.append(")");
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private boolean emitJavaLangObjectInstanceMethodCall(
            StringBuilder js,
            QinIrInstanceMethodCallExpression call) {
        String methodName = call.methodName();
        int arity = call.arguments().size();
        if ("hashCode".equals(methodName) && arity == 0) {
            requireExternalJavaSdkRuntime("__qin_java_value_hash_code__");
            javaHashRuntimeHelpersRequired = true;
            js.append("__qin_java_value_hash_code__(");
            emitExpression(js, call.receiver());
            js.append(")");
            return true;
        }
        if ("equals".equals(methodName) && arity == 1) {
            requireExternalJavaSdkRuntime("__qin_java_values_equal__");
            javaHashRuntimeHelpersRequired = true;
            js.append("__qin_java_values_equal__(");
            emitExpression(js, call.receiver());
            js.append(", ");
            emitExpression(js, call.arguments().get(0));
            js.append(")");
            return true;
        }
        if ("toString".equals(methodName) && arity == 0) {
            js.append("String(");
            emitExpression(js, call.receiver());
            js.append(")");
            return true;
        }
        return false;
    }

    private boolean isJavaUtilCollectionLikeOwner(String ownerBinaryName) {
        return switch (ownerBinaryName == null ? "" : ownerBinaryName) {
            case "java.util.Collection",
                    "java.util.List",
                    "java.util.ArrayList",
                    "java.util.Set",
                    "java.util.HashSet",
                    "java.util.TreeSet" -> true;
            default -> false;
        };
    }

    private boolean emitJavaUtilCollectionLikeInstanceMethodCall(
            StringBuilder js,
            QinIrInstanceMethodCallExpression call) {
        String methodName = call.methodName();
        int arity = call.arguments().size();
        if ("isEmpty".equals(methodName) && arity == 0) {
            requireExternalJavaSdkRuntime("__qin_collection_is_empty__");
            js.append("__qin_collection_is_empty__(");
            emitExpression(js, call.receiver());
            js.append(")");
            return true;
        }
        if ("size".equals(methodName) && arity == 0) {
            requireExternalJavaSdkRuntime("__qin_collection_size__");
            js.append("__qin_collection_size__(");
            emitExpression(js, call.receiver());
            js.append(")");
            return true;
        }
        if ("get".equals(methodName) && arity == 1) {
            requireExternalJavaSdkRuntime("__qin_collection_get__");
            js.append("__qin_collection_get__(");
            emitExpression(js, call.receiver());
            js.append(", ");
            emitExpression(js, call.arguments().get(0));
            js.append(")");
            return true;
        }
        if ("toArray".equals(methodName) && (arity == 0 || arity == 1)) {
            requireExternalJavaSdkRuntime("__qin_collection_to_array__");
            js.append("__qin_collection_to_array__(");
            emitExpression(js, call.receiver());
            js.append(")");
            return true;
        }
        if ("stream".equals(methodName) && arity == 0) {
            requireExternalJavaSdkRuntime("__QinJavaUtilArrays");
            emitJavaUtilArraysRuntime(js);
            js.append("__QinJavaUtilArrays.stream(");
            emitExpression(js, call.receiver());
            js.append(")");
            return true;
        }
        if ("contains".equals(methodName) && arity == 1) {
            requireExternalJavaSdkRuntime("__qin_collection_contains__");
            emitJavaHashRuntimeHelpers(js);
            js.append("__qin_collection_contains__(");
            emitExpression(js, call.receiver());
            js.append(", ");
            emitExpression(js, call.arguments().get(0));
            js.append(")");
            return true;
        }
        if ("subList".equals(methodName) && arity == 2) {
            requireExternalJavaSdkRuntime("__QinJavaUtilArrayList");
            emitJavaUtilArrayListRuntime(js);
            requireExternalJavaSdkRuntime("__qin_collection_to_array__");
            js.append("new __QinJavaUtilArrayList(__qin_collection_to_array__(");
            emitExpression(js, call.receiver());
            js.append(").slice(Number(");
            emitExpression(js, call.arguments().get(0));
            js.append("), Number(");
            emitExpression(js, call.arguments().get(1));
            js.append(")))");
            return true;
        }
        return false;
    }

    private void emitThisConstructorDelegationCall(
            StringBuilder js,
            QinIrClassDeclaration classDeclaration,
            QinIrInstanceMethodCallExpression call) {
        int arity = call.arguments().size();
        List<QinIrMethodDeclaration> constructors = explicitConstructors(classDeclaration);
        js.append("((...__qin_delegate_args) => {");
        int constructorIndex = 0;
        for (QinIrMethodDeclaration constructor : constructors) {
            if (!"constructor".equals(constructor.name())) {
                continue;
            }
            if (constructor.parameters().size() == arity) {
                String guard = isVarargsMethod(constructor)
                        ? overloadVarargsGuard(constructor)
                        : "__qin_args.length === " + arity + " && " + overloadTypeGuard(constructor);
                guard = guard.replace("__qin_args", "__qin_delegate_args");
                js.append(" if (").append(guard).append(") { return this.")
                        .append(constructorInitializerName(classDeclaration, arity, constructorIndex))
                        .append("(...__qin_delegate_args); }");
            }
            constructorIndex++;
        }
        js.append(" throw new Error(\"Unsupported Java constructor delegation: ")
                .append(escapeJs(classDeclaration.simpleName()))
                .append("/\" + __qin_delegate_args.length); })(");
        for (int i = 0; i < call.arguments().size(); i++) {
            emitExpression(js, call.arguments().get(i));
            if (i < call.arguments().size() - 1) {
                js.append(", ");
            }
        }
        js.append(")");
    }

    private void emitCastExpression(StringBuilder js, QinIrCastExpression castExpression) {
        switch (castExpression.typeName()) {
            case "byte", "short", "int", "char" -> {
                js.append("(");
                emitExpression(js, castExpression.expression());
                js.append(" | 0)");
            }
            case "long" -> {
                js.append("Math.trunc(");
                emitExpression(js, castExpression.expression());
                js.append(")");
            }
            case "float", "double" -> {
                js.append("Number(");
                emitExpression(js, castExpression.expression());
                js.append(")");
            }
            case "boolean", "String", "java.lang.String" -> {
                js.append("(");
                emitExpression(js, castExpression.expression());
                js.append(")");
            }
            default -> {
                js.append("(");
                emitExpression(js, castExpression.expression());
                String typeName = tsTypeName(QinIrTypeRef.classType(castExpression.typeName()));
                if (emitTypeAnnotations() && !"any".equals(typeName)) {
                    js.append(" as ").append(typeName);
                }
                js.append(")");
            }
        }
    }

    private void emitJavaInstanceofPatternExpression(
            StringBuilder js,
            QinIrJavaInstanceofPatternExpression expression) {
        ensureSupportedJavaOwner(expression.ownerBinaryName());
        if (isSideEffectFreePatternValue(expression.value())) {
            js.append("(");
            emitJavaInstanceofTest(js, expression.value(), expression.ownerBinaryName(), expression.classLocalName());
            js.append(" && (")
                    .append(declareBindingName(expression.variableName()))
                    .append(" = ");
            emitExpression(js, expression.value());
            js.append(", true))");
            return;
        }
        js.append("(() => { const __qin_pattern_value = ");
        emitExpression(js, expression.value());
        js.append("; return ");
        emitJavaInstanceofTest(js, "__qin_pattern_value", expression.ownerBinaryName(), expression.classLocalName());
        js.append(" && (")
                .append(declareBindingName(expression.variableName()))
                .append(" = __qin_pattern_value, true)");
        js.append("; })()");
    }

    private boolean isSideEffectFreePatternValue(QinIrExpression expression) {
        return expression instanceof QinIrIdentifierReference
                || expression instanceof QinIrThisExpression
                || expression instanceof QinIrMemberAccessExpression
                || expression instanceof QinIrPropertyAccessExpression;
    }

    private void emitJavaInstanceofTest(
            StringBuilder js,
            QinIrExpression valueExpression,
            String ownerBinaryName,
            String classLocalName) {
        emitJavaInstanceofTest(js, expressionToInlineJs(valueExpression), ownerBinaryName, classLocalName);
    }

    private String expressionToInlineJs(QinIrExpression expression) {
        StringBuilder inline = new StringBuilder();
        emitExpression(inline, expression);
        return inline.toString();
    }

    private void emitJavaInstanceofExpression(
            StringBuilder js,
            QinIrJavaInstanceofExpression expression) {
        ensureSupportedJavaOwner(expression.ownerBinaryName());
        js.append("(() => { const __qin_instanceof_value = ");
        emitExpression(js, expression.value());
        js.append("; return ");
        emitJavaInstanceofTest(js, "__qin_instanceof_value", expression.ownerBinaryName(), expression.classLocalName());
        js.append("; })()");
    }

    private void emitJavaInstanceofTest(
            StringBuilder js,
            String valueExpression,
            String ownerBinaryName,
            String classLocalName) {
        if (isArrayBinaryName(ownerBinaryName)) {
            js.append("Array.isArray(").append(valueExpression).append(")");
            return;
        }
        if (isJavaInterfaceInstanceofOwner(ownerBinaryName)) {
            js.append("__qin_java_implements(")
                    .append(valueExpression)
                    .append(", \"")
                    .append(escapeJs(ownerBinaryName))
                    .append("\")");
            return;
        }
        String ownerReference = javaOwnerReference(ownerBinaryName, classLocalName);
        if (ownerReference == null) {
            throw new IllegalArgumentException(
                    "JS backend cannot emit Java instanceof owner reference: " + ownerBinaryName);
        }
        requireExternalJavaSdkRuntime("__qin_instanceof__");
        js.append("__qin_instanceof__(").append(valueExpression).append(", ").append(ownerReference).append(")");
    }

    private void emitLetExpression(StringBuilder js, QinIrLetExpression letExpression) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        js.append("(() => {\n");
        for (QinIrLocalVariableDeclaration declaration : letExpression.localDeclarations()) {
            js.append("      let ").append(declareBindingName(declaration.name()));
            emitLocalTypeAnnotation(js, declaration.declaredType());
            js.append(" = ");
            emitExpression(js, declaration.initializer());
            js.append(";\n");
        }
        for (QinIrExpression leadingExpression : letExpression.leadingExpressions()) {
            js.append("      ");
            emitExpression(js, leadingExpression);
            js.append(";\n");
        }
        js.append("      return ");
        emitExpression(js, letExpression.resultExpression());
        js.append(";\n");
        js.append("    })()");
        bindingAliases = previousAliases;
    }

    private void emitIfExpression(StringBuilder js, QinIrIfExpression ifExpression) {
        js.append("(");
        emitExpression(js, ifExpression.test());
        js.append(" ? ");
        emitExpression(js, ifExpression.consequent());
        js.append(" : ");
        emitExpression(js, ifExpression.alternate());
        js.append(")");
    }

    private void emitShortCircuitExpression(StringBuilder js, QinIrShortCircuitExpression expression) {
        js.append("(");
        List<QinIrExpression> operands = new ArrayList<>();
        collectShortCircuitOperands(expression, expression.operator(), operands);
        for (int i = 0; i < operands.size(); i++) {
            if (i > 0) {
                js.append(" ").append(expression.operator()).append(" ");
            }
            QinIrExpression operand = operands.get(i);
            if (operand instanceof QinIrShortCircuitExpression nested
                    && !expression.operator().equals(nested.operator())) {
                emitShortCircuitExpression(js, nested);
            } else if (operand instanceof QinIrUnaryExpression unary
                    && "!".equals(unary.operator())) {
                js.append("!");
                emitExpression(js, unary.operand());
            } else {
                emitExpression(js, operand);
            }
        }
        js.append(")");
    }

    private void collectShortCircuitOperands(
            QinIrExpression expression,
            String operator,
            List<QinIrExpression> operands) {
        if (expression instanceof QinIrShortCircuitExpression shortCircuitExpression
                && operator.equals(shortCircuitExpression.operator())) {
            collectShortCircuitOperands(shortCircuitExpression.left(), operator, operands);
            collectShortCircuitOperands(shortCircuitExpression.right(), operator, operands);
            return;
        }
        operands.add(expression);
    }

    private boolean isStringConcatExpression(QinIrBuiltinCallExpression expression) {
        if (!isBinaryBuiltin(expression, "+")) {
            return false;
        }
        return containsStringConcatOperand(expression.arguments().get(1))
                || containsStringConcatOperand(expression.arguments().get(2));
    }

    private boolean containsStringConcatOperand(QinIrExpression expression) {
        if (expression instanceof QinIrStringLiteral) {
            return true;
        }
        if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression
                && isBinaryBuiltin(builtinCallExpression, "+")) {
            return containsStringConcatOperand(builtinCallExpression.arguments().get(1))
                    || containsStringConcatOperand(builtinCallExpression.arguments().get(2));
        }
        return false;
    }

    private boolean isBinaryBuiltin(QinIrBuiltinCallExpression expression, String operator) {
        return "Global".equals(expression.receiverName())
                && "__qin_binary__".equals(expression.methodName())
                && expression.arguments().size() == 3
                && expression.arguments().get(0) instanceof QinIrStringLiteral operatorLiteral
                && operator.equals(operatorLiteral.value());
    }

    private void emitStringConcatExpression(StringBuilder js, QinIrBuiltinCallExpression expression) {
        js.append("(");
        List<QinIrExpression> operands = new ArrayList<>();
        collectStringConcatOperands(expression, operands);
        for (int i = 0; i < operands.size(); i++) {
            if (i > 0) {
                js.append(" + ");
            }
            emitExpression(js, operands.get(i));
        }
        js.append(")");
    }

    private void collectStringConcatOperands(QinIrExpression expression, List<QinIrExpression> operands) {
        if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression
                && isBinaryBuiltin(builtinCallExpression, "+")
                && isStringConcatExpression(builtinCallExpression)) {
            collectStringConcatOperands(builtinCallExpression.arguments().get(1), operands);
            collectStringConcatOperands(builtinCallExpression.arguments().get(2), operands);
            return;
        }
        operands.add(expression);
    }

    private void emitUnaryExpression(StringBuilder js, QinIrUnaryExpression expression) {
        if (!"!".equals(expression.operator())) {
            throw new IllegalArgumentException("Unsupported unary operator: " + expression.operator());
        }
        js.append("(!");
        emitExpression(js, expression.operand());
        js.append(")");
    }

    private void emitWhileExpression(StringBuilder js, QinIrWhileExpression whileExpression) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        js.append("(() => {\n");
        js.append("      while (");
        emitExpression(js, whileExpression.test());
        js.append(") {\n");
        for (QinIrLocalVariableDeclaration declaration : whileExpression.localDeclarations()) {
            js.append("        let ").append(declareBindingName(declaration.name()));
            emitLocalTypeAnnotation(js, declaration.declaredType());
            js.append(" = ");
            emitExpression(js, declaration.initializer());
            js.append(";\n");
        }
        for (QinIrExpression bodyExpression : whileExpression.bodyExpressions()) {
            js.append("        ");
            emitExpression(js, bodyExpression);
            js.append(";\n");
        }
        js.append("      }\n");
        js.append("      return null;\n");
        js.append("    })()");
        bindingAliases = previousAliases;
    }

    private void emitDoWhileExpression(StringBuilder js, QinIrDoWhileExpression doWhileExpression) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        js.append("(() => {\n");
        js.append("      do {\n");
        for (QinIrLocalVariableDeclaration declaration : doWhileExpression.localDeclarations()) {
            js.append("        let ").append(declareBindingName(declaration.name()));
            emitLocalTypeAnnotation(js, declaration.declaredType());
            js.append(" = ");
            emitExpression(js, declaration.initializer());
            js.append(";\n");
        }
        for (QinIrExpression bodyExpression : doWhileExpression.bodyExpressions()) {
            js.append("        ");
            emitExpression(js, bodyExpression);
            js.append(";\n");
        }
        js.append("      } while (");
        emitExpression(js, doWhileExpression.test());
        js.append(");\n");
        js.append("      return null;\n");
        js.append("    })()");
        bindingAliases = previousAliases;
    }

    private void emitForExpression(StringBuilder js, QinIrForExpression forExpression) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        js.append("(() => {\n");
        js.append("      for (");
        emitForInitializers(js, forExpression);
        js.append("; ");
        if (forExpression.test() != null) {
            emitExpression(js, forExpression.test());
        }
        js.append("; ");
        emitCommaSeparatedExpressions(js, forExpression.updateExpressions());
        js.append(") {\n");
        for (QinIrLocalVariableDeclaration declaration : forExpression.bodyLocalDeclarations()) {
            js.append("        let ").append(declareBindingName(declaration.name()));
            emitLocalTypeAnnotation(js, declaration.declaredType());
            js.append(" = ");
            emitExpression(js, declaration.initializer());
            js.append(";\n");
        }
        for (QinIrExpression bodyExpression : forExpression.bodyExpressions()) {
            js.append("        ");
            emitExpression(js, bodyExpression);
            js.append(";\n");
        }
        js.append("      }\n");
        js.append("      return null;\n");
        js.append("    })()");
        bindingAliases = previousAliases;
    }

    private void emitForEachExpression(StringBuilder js, QinIrForEachExpression forEachExpression) {
        Map<String, String> previousAliases = bindingAliases;
        bindingAliases = new LinkedHashMap<>(previousAliases);
        js.append("(() => {\n");
        js.append("      for (const ").append(declareBindingName(forEachExpression.itemName()));
        emitAnyTypeAnnotation(js);
        js.append(" of ");
        emitExpression(js, forEachExpression.iterable());
        js.append(") {\n");
        for (QinIrLocalVariableDeclaration declaration : forEachExpression.bodyLocalDeclarations()) {
            js.append("        let ").append(declareBindingName(declaration.name()));
            emitLocalTypeAnnotation(js, declaration.declaredType());
            js.append(" = ");
            emitExpression(js, declaration.initializer());
            js.append(";\n");
        }
        for (QinIrExpression bodyExpression : forEachExpression.bodyExpressions()) {
            js.append("        ");
            emitExpression(js, bodyExpression);
            js.append(";\n");
        }
        js.append("      }\n");
        js.append("      return null;\n");
        js.append("    })()");
        bindingAliases = previousAliases;
    }

    private void emitForInitializers(StringBuilder js, QinIrForExpression forExpression) {
        boolean emitted = false;
        if (!forExpression.initializerDeclarations().isEmpty()) {
            js.append("let ");
            for (int i = 0; i < forExpression.initializerDeclarations().size(); i++) {
                if (i > 0) {
                    js.append(", ");
                }
                QinIrLocalVariableDeclaration declaration = forExpression.initializerDeclarations().get(i);
                js.append(declareBindingName(declaration.name())).append(" = ");
                emitExpression(js, declaration.initializer());
            }
            emitted = true;
        }
        if (!forExpression.initializerExpressions().isEmpty()) {
            if (emitted) {
                js.append(", ");
            }
            emitCommaSeparatedExpressions(js, forExpression.initializerExpressions());
        }
    }

    private void emitCommaSeparatedExpressions(StringBuilder js, List<QinIrExpression> expressions) {
        for (int i = 0; i < expressions.size(); i++) {
            if (i > 0) {
                js.append(", ");
            }
            emitExpression(js, expressions.get(i));
        }
    }

    private void emitSequenceExpression(StringBuilder js, QinIrSequenceExpression sequenceExpression) {
        js.append("(() => {\n");
        for (QinIrExpression leadingExpression : sequenceExpression.leadingExpressions()) {
            js.append("      ");
            emitExpression(js, leadingExpression);
            js.append(";\n");
        }
        js.append("      return ");
        emitExpression(js, sequenceExpression.resultExpression());
        js.append(";\n");
        js.append("    })()");
    }

    private void ensureSupportedJavaOwner(String ownerBinaryName) {
        if (isArrayBinaryName(ownerBinaryName)) {
            return;
        }
        if (isGeneratedClassOwner(ownerBinaryName)) {
            return;
        }
        if (externallyBoundJavaBinaryNames.contains(ownerBinaryName)) {
            return;
        }
        if (isJavaInterfaceOwner(ownerBinaryName)) {
            return;
        }
        if ("java.util.ArrayList".equals(ownerBinaryName)
                || "java.util.ArrayDeque".equals(ownerBinaryName)
                || "java.util.List".equals(ownerBinaryName)
                || "java.util.Set".equals(ownerBinaryName)
                || "java.util.Arrays".equals(ownerBinaryName)
                || "java.util.Collections".equals(ownerBinaryName)
                || "java.util.HashSet".equals(ownerBinaryName)
                || "java.util.LinkedHashSet".equals(ownerBinaryName)
                || "java.util.HashMap".equals(ownerBinaryName)
                || "java.util.IdentityHashMap".equals(ownerBinaryName)
                || "java.util.LinkedHashMap".equals(ownerBinaryName)
                || "java.util.TreeMap".equals(ownerBinaryName)
                || "java.util.SortedMap".equals(ownerBinaryName)
                || "java.util.NavigableMap".equals(ownerBinaryName)
                || "java.util.concurrent.ConcurrentHashMap".equals(ownerBinaryName)
                || "java.util.concurrent.ConcurrentMap".equals(ownerBinaryName)
                || "java.util.Objects".equals(ownerBinaryName)
                || "java.util.Optional".equals(ownerBinaryName)
                || "java.util.Comparator".equals(ownerBinaryName)
                || "java.util.stream.Stream".equals(ownerBinaryName)
                || "java.util.stream.Collectors".equals(ownerBinaryName)
                || "java.lang.String".equals(ownerBinaryName)
                || "java.lang.Class".equals(ownerBinaryName)
                || "java.lang.Boolean".equals(ownerBinaryName)
                || "java.lang.StringBuilder".equals(ownerBinaryName)
                || "java.lang.Integer".equals(ownerBinaryName)
                || "java.lang.Number".equals(ownerBinaryName)
                || "java.lang.Double".equals(ownerBinaryName)
                || "java.lang.Long".equals(ownerBinaryName)
                || "java.math.BigInteger".equals(ownerBinaryName)
                || "java.lang.Throwable".equals(ownerBinaryName)
                || "java.lang.Exception".equals(ownerBinaryName)
                || "java.lang.RuntimeException".equals(ownerBinaryName)
                || "java.lang.ReflectiveOperationException".equals(ownerBinaryName)
                || "java.lang.ClassNotFoundException".equals(ownerBinaryName)
                || "java.lang.ClassCastException".equals(ownerBinaryName)
                || "java.lang.NoSuchMethodException".equals(ownerBinaryName)
                || "java.lang.reflect.Method".equals(ownerBinaryName)
                || "java.lang.reflect.InvocationTargetException".equals(ownerBinaryName)
                || "java.lang.NumberFormatException".equals(ownerBinaryName)
                || "java.lang.UnsupportedOperationException".equals(ownerBinaryName)
                || "java.lang.Error".equals(ownerBinaryName)
                || "java.lang.StackOverflowError".equals(ownerBinaryName)
                || "java.lang.IllegalArgumentException".equals(ownerBinaryName)
                || "java.lang.IllegalStateException".equals(ownerBinaryName)
                || "java.lang.System".equals(ownerBinaryName)
                || "java.lang.Character".equals(ownerBinaryName)
                || "java.io.IOException".equals(ownerBinaryName)
                || "java.lang.Math".equals(ownerBinaryName)
                || "java.io.File".equals(ownerBinaryName)
                || "java.io.ByteArrayOutputStream".equals(ownerBinaryName)
                || "java.io.ByteArrayInputStream".equals(ownerBinaryName)
                || "java.io.DataOutputStream".equals(ownerBinaryName)
                || "java.io.DataInputStream".equals(ownerBinaryName)
                || "java.io.FileWriter".equals(ownerBinaryName)
                || "java.io.BufferedWriter".equals(ownerBinaryName)
                || "java.nio.file.Path".equals(ownerBinaryName)
                || "java.nio.file.Paths".equals(ownerBinaryName)
                || "java.nio.file.Files".equals(ownerBinaryName)
                || "java.nio.charset.StandardCharsets".equals(ownerBinaryName)
                || "java.time.LocalDateTime".equals(ownerBinaryName)
                || "java.time.format.DateTimeFormatter".equals(ownerBinaryName)
                || "java.util.regex.Pattern".equals(ownerBinaryName)
                || "java.util.regex.Matcher".equals(ownerBinaryName)
                || "java.util.TreeSet".equals(ownerBinaryName)
                || "java.util.SortedSet".equals(ownerBinaryName)
                || "java.util.NavigableSet".equals(ownerBinaryName)
                || "java.util.Base64".equals(ownerBinaryName)
                || "java.util.zip.GZIPOutputStream".equals(ownerBinaryName)
                || "java.util.zip.GZIPInputStream".equals(ownerBinaryName)
                || "java.security.MessageDigest".equals(ownerBinaryName)
                || "java.security.NoSuchAlgorithmException".equals(ownerBinaryName)
                || "java.util.HexFormat".equals(ownerBinaryName)
                || "java.util.concurrent.atomic.AtomicLong".equals(ownerBinaryName)
                || "com.github.benmanes.caffeine.cache.Caffeine".equals(ownerBinaryName)
                || "com.github.benmanes.caffeine.cache.Cache".equals(ownerBinaryName)
                || "com.github.benmanes.caffeine.cache.RemovalCause".equals(ownerBinaryName)
                || "com.subhuti.parser.SubhutiCompileOnlyDsl".equals(ownerBinaryName)
                || "org.slf4j.LoggerFactory".equals(ownerBinaryName)
                || "org.slf4j.Logger".equals(ownerBinaryName)) {
            return;
        }
        if (loadJavaOwner(ownerBinaryName).isRecord()) {
            return;
        }
        throw new IllegalArgumentException("JS backend does not support Java interop owner yet: " + ownerBinaryName);
    }

    private boolean isJavaInterfaceOwner(String ownerBinaryName) {
        return loadJavaOwner(ownerBinaryName).isInterface();
    }

    private boolean isExternalJavaInterfaceOwner(String ownerBinaryName) {
        return ownerBinaryName != null
                && !isGeneratedClassOwner(ownerBinaryName)
                && !generatedClassesByBinaryName.containsKey(ownerBinaryName)
                && !externallyBoundJavaBinaryNames.contains(ownerBinaryName)
                && isJavaInterfaceOwner(ownerBinaryName);
    }

    private boolean isJavaInterfaceInstanceofOwner(String ownerBinaryName) {
        return isExternalJavaInterfaceOwner(ownerBinaryName)
                || isGeneratedJavaInterfaceOwner(ownerBinaryName);
    }

    private boolean isGeneratedJavaInterfaceOwner(String ownerBinaryName) {
        QinIrClassDeclaration classDeclaration = generatedClassesByBinaryName.get(ownerBinaryName);
        if (classDeclaration == null) {
            return false;
        }
        if (hasGeneratedImplementor(ownerBinaryName)) {
            return true;
        }
        if (isJavaEnumClass(classDeclaration)) {
            return false;
        }
        for (QinIrFieldDeclaration field : classDeclaration.fields()) {
            if (!field.staticField()) {
                return false;
            }
        }
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if ("constructor".equals(method.name())) {
                return false;
            }
            if (!method.staticMethod() && !method.abstractMethod()) {
                return false;
            }
        }
        return true;
    }

    private boolean hasGeneratedImplementor(String ownerBinaryName) {
        for (QinIrClassDeclaration classDeclaration : generatedClassesByBinaryName.values()) {
            for (QinIrTypeRef implementedType : classDeclaration.implementsTypes()) {
                if (ownerBinaryName.equals(implementedType.binaryName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private String javaOwnerReference(String ownerBinaryName, String classLocalName) {
        if (isGeneratedClassOwner(ownerBinaryName)) {
            return jsClassReference(ownerBinaryName);
        }
        if (externallyBoundJavaBinaryNames.contains(ownerBinaryName)) {
            return jsClassReference(ownerBinaryName);
        }
        String runtimeOwner = switch (ownerBinaryName) {
            case "java.lang.Math" -> "Math";
            case "java.lang.String" -> "__QinJavaLangString";
            case "java.lang.Boolean" -> "__QinJavaLangBoolean";
            case "java.lang.StringBuilder" -> "__QinJavaLangStringBuilder";
            case "java.lang.Integer" -> "__QinJavaLangInteger";
            case "java.lang.Number" -> "__QinJavaLangNumber";
            case "java.lang.Double" -> "__QinJavaLangDouble";
            case "java.lang.Long" -> "__QinJavaLangLong";
            case "java.math.BigInteger" -> "__QinJavaMathBigInteger";
            case "java.lang.Throwable" -> "__QinJavaLangThrowable";
            case "java.lang.Exception" -> "__QinJavaLangException";
            case "java.lang.RuntimeException" -> "__QinJavaLangRuntimeException";
            case "java.lang.ReflectiveOperationException" -> "__QinJavaLangReflectiveOperationException";
            case "java.lang.ClassNotFoundException" -> "__QinJavaLangClassNotFoundException";
            case "java.lang.ClassCastException" -> "__QinJavaLangClassCastException";
            case "java.lang.NoSuchMethodException" -> "__QinJavaLangNoSuchMethodException";
            case "java.lang.reflect.Method" -> "__QinJavaLangReflectMethod";
            case "java.lang.reflect.InvocationTargetException" -> "__QinJavaLangReflectInvocationTargetException";
            case "java.lang.NumberFormatException" -> "__QinJavaLangNumberFormatException";
            case "java.lang.UnsupportedOperationException" -> "__QinJavaLangUnsupportedOperationException";
            case "java.lang.Error" -> "__QinJavaLangError";
            case "java.lang.StackOverflowError" -> "__QinJavaLangStackOverflowError";
            case "java.lang.IllegalArgumentException" -> "__QinJavaLangIllegalArgumentException";
            case "java.lang.IllegalStateException" -> "__QinJavaLangIllegalStateException";
            case "java.lang.System" -> "__QinJavaLangSystem";
            case "java.lang.Character" -> "__QinJavaLangCharacter";
            case "java.io.IOException" -> "__QinJavaIoIOException";
            case "java.io.File" -> "__QinJavaIoFile";
            case "java.io.ByteArrayOutputStream" -> "__QinJavaIoByteArrayOutputStream";
            case "java.io.ByteArrayInputStream" -> "__QinJavaIoByteArrayInputStream";
            case "java.io.DataOutputStream" -> "__QinJavaIoDataOutputStream";
            case "java.io.DataInputStream" -> "__QinJavaIoDataInputStream";
            case "java.io.FileWriter" -> "__QinJavaIoFileWriter";
            case "java.io.BufferedWriter" -> "__QinJavaIoBufferedWriter";
            case "java.nio.file.Path" -> "__QinJavaNioFilePath";
            case "java.nio.file.Paths" -> "__QinJavaNioFilePaths";
            case "java.nio.file.Files" -> "__QinJavaNioFileFiles";
            case "java.nio.charset.StandardCharsets" -> "__QinJavaNioCharsetStandardCharsets";
            case "java.time.LocalDateTime" -> "__QinJavaTimeLocalDateTime";
            case "java.time.format.DateTimeFormatter" -> "__QinJavaTimeFormatDateTimeFormatter";
            case "java.util.List" -> "__QinJavaUtilList";
            case "java.util.Set" -> "__QinJavaUtilSet";
            case "java.util.Arrays" -> "__QinJavaUtilArrays";
            case "java.util.Collections" -> "__QinJavaUtilCollections";
            case "java.util.ArrayList" -> "__QinJavaUtilArrayList";
            case "java.util.ArrayDeque" -> "__QinJavaUtilArrayDeque";
            case "java.util.HashSet", "java.util.LinkedHashSet" -> "__QinJavaUtilHashSet";
            case "java.util.TreeSet", "java.util.SortedSet", "java.util.NavigableSet" -> "__QinJavaUtilTreeSet";
            case "java.util.Map",
                    "java.util.HashMap", "java.util.LinkedHashMap", "java.util.TreeMap",
                    "java.util.SortedMap", "java.util.NavigableMap",
                    "java.util.concurrent.ConcurrentHashMap", "java.util.concurrent.ConcurrentMap" ->
                    "__QinJavaUtilHashMap";
            case "java.util.IdentityHashMap" -> "__QinJavaUtilIdentityHashMap";
            case "java.util.Objects" -> "__QinJavaUtilObjects";
            case "java.util.Optional" -> "__QinJavaUtilOptional";
            case "java.util.Comparator" -> "__QinJavaUtilComparator";
            case "java.util.stream.Stream" -> "__QinJavaUtilStream";
            case "java.util.stream.Collectors" -> "__QinJavaUtilStreamCollectors";
            case "java.util.regex.Pattern" -> "__QinJavaUtilRegexPattern";
            case "java.util.regex.Matcher" -> "__QinJavaUtilRegexMatcher";
            case "java.util.Base64" -> "__QinJavaUtilBase64";
            case "java.util.zip.GZIPOutputStream" -> "__QinJavaUtilZipGZIPOutputStream";
            case "java.util.zip.GZIPInputStream" -> "__QinJavaUtilZipGZIPInputStream";
            case "java.security.MessageDigest" -> "__QinJavaSecurityMessageDigest";
            case "java.security.NoSuchAlgorithmException" -> "__QinJavaLangException";
            case "java.util.HexFormat" -> "__QinJavaUtilHexFormat";
            case "java.util.concurrent.atomic.AtomicLong" -> "__QinJavaUtilConcurrentAtomicLong";
            case "com.github.benmanes.caffeine.cache.Caffeine" -> "__QinCaffeine";
            case "com.github.benmanes.caffeine.cache.Cache" -> "__QinCaffeineCache";
            case "com.github.benmanes.caffeine.cache.RemovalCause" -> "__QinCaffeineRemovalCause";
            case "org.slf4j.LoggerFactory" -> "__QinSlf4jLoggerFactory";
            case "org.slf4j.Logger" -> "__QinSlf4jLogger";
            default -> null;
        };
        if (runtimeOwner != null) {
            requireExternalJavaSdkRuntime(runtimeOwner);
            return runtimeOwner;
        }
        if (isJavaRecordOwner(ownerBinaryName)) {
            return jsClassReference(ownerBinaryName);
        }
        if (isJsIdentifier(classLocalName)) {
            return classLocalName;
        }
        return null;
    }

    private String memberAccessObjectReference(String objectName) {
        if (generatedClassBinaryNames.contains(objectName)) {
            return jsClassReference(objectName);
        }
        if (externallyBoundJavaBinaryNames.contains(objectName)) {
            return jsClassReference(objectName);
        }
        if (objectName != null && objectName.contains(".") && loadJavaOwnerIfAvailable(objectName) != null) {
            return javaOwnerReference(objectName, simpleClassName(objectName));
        }
        String generatedReference = generatedClassReferencesBySimpleName.get(objectName);
        if (generatedReference != null) {
            return generatedReference;
        }
        return jsBindingName(objectName);
    }

    private String javaFieldAwarePropertyName(QinIrPropertyAccessExpression propertyAccessExpression) {
        if (propertyAccessExpression.receiver() instanceof QinIrThisExpression) {
            return jsCurrentJavaFieldName(propertyAccessExpression.propertyName());
        }
        return generatedJavaFieldAliases.getOrDefault(
                propertyAccessExpression.propertyName(),
                propertyAccessExpression.propertyName());
    }

    private String javaMemberAccessPropertyName(QinIrMemberAccessExpression memberAccessExpression) {
        if (generatedClassBinaryNames.contains(memberAccessExpression.objectName())
                && currentJavaFieldAliases.containsKey(memberAccessExpression.propertyName())) {
            return jsCurrentJavaFieldName(memberAccessExpression.propertyName());
        }
        if (isJavaEnumOwner(memberAccessExpression.objectName())) {
            return jsJavaFieldName(memberAccessExpression.propertyName());
        }
        return generatedJavaFieldAliases.getOrDefault(
                memberAccessExpression.propertyName(),
                memberAccessExpression.propertyName());
    }

    private boolean isJavaEnumOwner(String ownerBinaryName) {
        Class<?> ownerClass = loadJavaOwnerIfAvailable(ownerBinaryName);
        return ownerClass != null && ownerClass.isEnum();
    }

    private boolean isJavaRecordOwner(String ownerBinaryName) {
        return ownerBinaryName != null && loadJavaOwner(ownerBinaryName).isRecord();
    }

    private Class<?> loadJavaOwner(String ownerBinaryName) {
        try {
            return Class.forName(ownerBinaryName);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unknown Java interop owner: " + ownerBinaryName, e);
        }
    }

    private Class<?> loadJavaOwnerIfAvailable(String ownerBinaryName) {
        try {
            return Class.forName(ownerBinaryName);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private void emitArguments(StringBuilder js, List<QinIrExpression> arguments) {
        for (int i = 0; i < arguments.size(); i++) {
            emitExpression(js, arguments.get(i));
            if (i < arguments.size() - 1) {
                js.append(", ");
            }
        }
    }

    private boolean emitJavaLangStringInstanceMethodCall(
            StringBuilder js,
            QinIrInstanceMethodCallExpression methodCallExpression) {
        String sdkMethod = switch (methodCallExpression.methodName()) {
            case "length" -> methodCallExpression.arguments().isEmpty() ? "length" : null;
            case "equals" -> methodCallExpression.arguments().size() == 1 ? "equals" : null;
            case "contains" -> methodCallExpression.arguments().size() == 1 ? "contains" : null;
            case "isEmpty" -> methodCallExpression.arguments().isEmpty() ? "isEmpty" : null;
            case "isBlank" -> methodCallExpression.arguments().isEmpty() ? "isBlank" : null;
            case "hashCode" -> methodCallExpression.arguments().isEmpty() ? "hashCode" : null;
            case "regionMatches" -> methodCallExpression.arguments().size() == 4
                    || methodCallExpression.arguments().size() == 5 ? "regionMatches" : null;
            case "startsWith" -> methodCallExpression.arguments().size() == 1 ? "startsWith" : null;
            case "endsWith" -> methodCallExpression.arguments().size() == 1 ? "endsWith" : null;
            case "charAt" -> methodCallExpression.arguments().size() == 1 ? "charAt" : null;
            case "substring" -> methodCallExpression.arguments().size() == 1
                    || methodCallExpression.arguments().size() == 2 ? "substring" : null;
            case "getBytes" -> methodCallExpression.arguments().isEmpty()
                    || methodCallExpression.arguments().size() == 1 ? "getBytes" : null;
            default -> null;
        };
        if (sdkMethod == null) {
            return false;
        }
        js.append("__QinJavaLangString.").append(sdkMethod).append("(");
        emitExpression(js, methodCallExpression.receiver());
        if (!methodCallExpression.arguments().isEmpty()) {
            js.append(", ");
            emitArguments(js, methodCallExpression.arguments());
        }
        js.append(")");
        return true;
    }

    private boolean emitJavaLangNumberInstanceMethodCall(
            StringBuilder js,
            QinIrInstanceMethodCallExpression methodCallExpression) {
        String sdkMethod = switch (methodCallExpression.methodName()) {
            case "intValue" -> methodCallExpression.arguments().isEmpty() ? "intValue" : null;
            case "longValue" -> methodCallExpression.arguments().isEmpty() ? "longValue" : null;
            case "floatValue" -> methodCallExpression.arguments().isEmpty() ? "floatValue" : null;
            case "doubleValue" -> methodCallExpression.arguments().isEmpty() ? "doubleValue" : null;
            case "byteValue" -> methodCallExpression.arguments().isEmpty() ? "byteValue" : null;
            case "shortValue" -> methodCallExpression.arguments().isEmpty() ? "shortValue" : null;
            default -> null;
        };
        if (sdkMethod == null) {
            return false;
        }
        emitJavaLangNumberRuntime(js);
        js.append("__QinJavaLangNumber.").append(sdkMethod).append("(");
        emitExpression(js, methodCallExpression.receiver());
        js.append(")");
        return true;
    }

    private boolean isKnownJavaLangStringReceiver(QinIrExpression expression) {
        if (expression instanceof QinIrStringLiteral) {
            return true;
        }
        if (expression instanceof QinIrStaticMethodCallExpression staticMethodCallExpression) {
            return "java.lang.String".equals(staticMethodCallExpression.ownerBinaryName());
        }
        if (expression instanceof QinIrJavaNewExpression javaNewExpression) {
            return "java.lang.String".equals(javaNewExpression.ownerBinaryName());
        }
        if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression) {
            return "String".equals(builtinCallExpression.receiverName())
                    || ("globalThis".equals(builtinCallExpression.receiverName())
                    && "String".equals(builtinCallExpression.methodName()));
        }
        return false;
    }

    private boolean isSuperReference(QinIrExpression expression) {
        return expression instanceof QinIrIdentifierReference identifierReference
                && "super".equals(identifierReference.name());
    }

    private String superSubhutiRawMethodName(String methodName, int arity) {
        if (currentJavaClassDeclaration == null || currentJavaClassDeclaration.superType() == null) {
            return null;
        }
        QinIrClassDeclaration superClass =
                generatedClassesByBinaryName.get(currentJavaClassDeclaration.superType().binaryName());
        return superSubhutiRawMethodName(superClass, methodName, arity);
    }

    private String superSubhutiRawMethodName(QinIrClassDeclaration classDeclaration, String methodName, int arity) {
        if (classDeclaration == null) {
            return null;
        }
        String directStaticGrammarOnlyRawName = directStaticGrammarOnlySubhutiRawMethodName(
                classDeclaration,
                methodName,
                arity);
        if (directStaticGrammarOnlyRawName != null) {
            return directStaticGrammarOnlyRawName;
        }
        String overloadBridgeRawName = superSubhutiRawOverloadBridgeMethodNameInHierarchy(
                classDeclaration,
                methodName,
                arity);
        if (overloadBridgeRawName != null) {
            return overloadBridgeRawName;
        }
        String sourceOverloadRawName = superSubhutiRawSourceOverloadMethodNameInHierarchy(
                classDeclaration,
                methodName,
                arity);
        if (sourceOverloadRawName != null) {
            return sourceOverloadRawName;
        }
        List<QinIrMethodDeclaration> overloads = new java.util.ArrayList<>();
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if (!method.staticMethod() && method.name().equals(methodName) && !"constructor".equals(method.name())) {
                overloads.add(method);
            }
        }
        if (!overloads.isEmpty()) {
            for (int i = 0; i < overloads.size(); i++) {
                QinIrMethodDeclaration overload = overloads.get(i);
                if (overload.parameters().size() == arity && isSubhutiRuleMethod(overload)) {
                    String jsMethodName = overloads.size() == 1
                            ? overload.name()
                            : overloadedMethodImplementationName(overload.name(), arity, i);
                    return subhutiRawMethodName(jsMethodName);
                }
            }
            return null;
        }
        if (classDeclaration.superType() == null) {
            return null;
        }
        return superSubhutiRawMethodName(
                generatedClassesByBinaryName.get(classDeclaration.superType().binaryName()),
                methodName,
                arity);
    }

    private String directStaticGrammarOnlySubhutiRawMethodName(
            QinIrClassDeclaration classDeclaration,
            String methodName,
            int arity) {
        List<QinIrMethodDeclaration> overloads = new java.util.ArrayList<>();
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if (!method.staticMethod() && method.name().equals(methodName) && !"constructor".equals(method.name())) {
                overloads.add(method);
            }
        }
        String rawName = null;
        for (int i = 0; i < overloads.size(); i++) {
            QinIrMethodDeclaration overload = overloads.get(i);
            if (overload.parameters().size() == arity
                    && isSubhutiRuleMethod(overload)
                    && isSubhutiStaticGrammarOnlyMethod(overload)) {
                if (rawName != null) {
                    return null;
                }
                String jsMethodName = overloads.size() == 1
                        ? overload.name()
                        : overloadedMethodImplementationName(overload.name(), arity, i);
                rawName = subhutiRawMethodName(jsMethodName);
            }
        }
        return rawName;
    }

    private String superSubhutiRawOverloadBridgeMethodNameInHierarchy(
            QinIrClassDeclaration classDeclaration,
            String methodName,
            int arity) {
        String rawName = null;
        QinIrClassDeclaration current = classDeclaration;
        while (current != null) {
            String candidate = superSubhutiRawOverloadBridgeMethodName(current, methodName, arity);
            if (candidate != null) {
                if (rawName != null) {
                    return null;
                }
                rawName = candidate;
            }
            if (current.superType() == null) {
                break;
            }
            current = generatedClassesByBinaryName.get(current.superType().binaryName());
        }
        return rawName;
    }

    private String superSubhutiRawSourceOverloadMethodNameInHierarchy(
            QinIrClassDeclaration classDeclaration,
            String methodName,
            int arity) {
        String rawName = null;
        QinIrClassDeclaration current = classDeclaration;
        while (current != null) {
            List<QinIrMethodDeclaration> overloads = new java.util.ArrayList<>();
            for (QinIrMethodDeclaration method : current.methods()) {
                if (!method.staticMethod()
                        && method.name().equals(methodName)
                        && !"constructor".equals(method.name())) {
                    overloads.add(method);
                }
            }
            if (overloads.size() > 1) {
                for (int i = 0; i < overloads.size(); i++) {
                    QinIrMethodDeclaration overload = overloads.get(i);
                    if (overload.parameters().size() == arity && isSubhutiRuleMethod(overload)) {
                        if (rawName != null) {
                            return null;
                        }
                        rawName = subhutiRawMethodName(overloadedMethodImplementationName(overload.name(), arity, i));
                    }
                }
            }
            if (current.superType() == null) {
                break;
            }
            current = generatedClassesByBinaryName.get(current.superType().binaryName());
        }
        return rawName;
    }

    private String superSubhutiRawOverloadBridgeMethodName(
            QinIrClassDeclaration classDeclaration,
            String methodName,
            int arity) {
        String prefix = overloadedMethodImplementationPrefix(methodName, arity);
        String rawName = null;
        for (QinIrMethodDeclaration method : classDeclaration.methods()) {
            if (method.staticMethod()
                    || "constructor".equals(method.name())
                    || !method.name().startsWith(prefix)
                    || !isSubhutiRuleMethod(method)) {
                continue;
            }
            if (rawName != null) {
                return null;
            }
            rawName = subhutiRawMethodName(method.name());
        }
        return rawName;
    }

    private MethodReferenceInvocationShape methodReferenceInvocationShape(String ownerBinaryName, String methodName) {
        MethodReferenceInvocationShape generatedShape =
                generatedMethodReferenceInvocationShape(ownerBinaryName, methodName);
        if (generatedShape != null) {
            return generatedShape;
        }
        if (ownerBinaryName == null
                || generatedClassesByBinaryName.containsKey(ownerBinaryName)
                || externallyBoundJavaBinaryNames.contains(ownerBinaryName)) {
            return null;
        }
        try {
            Class<?> owner = loadJavaOwner(ownerBinaryName);
            MethodReferenceInvocationShape shape = null;
            for (Method method : owner.getMethods()) {
                if (!method.getName().equals(methodName)) {
                    continue;
                }
                MethodReferenceInvocationShape candidate = new MethodReferenceInvocationShape(
                        Modifier.isStatic(method.getModifiers()),
                        method.getParameterCount());
                if (shape != null && !shape.equals(candidate)) {
                    return null;
                }
                shape = candidate;
            }
            return shape;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private MethodReferenceInvocationShape generatedMethodReferenceInvocationShape(
            String ownerBinaryName,
            String methodName) {
        QinIrClassDeclaration classDeclaration = generatedClassesByBinaryName.get(ownerBinaryName);
        MethodReferenceInvocationShape shape = null;
        while (classDeclaration != null) {
            for (QinIrMethodDeclaration method : classDeclaration.methods()) {
                if ("constructor".equals(method.name()) || !method.name().equals(methodName)) {
                    continue;
                }
                MethodReferenceInvocationShape candidate = new MethodReferenceInvocationShape(
                        method.staticMethod(),
                        method.parameters().size());
                if (shape != null && !shape.equals(candidate)) {
                    return null;
                }
                shape = candidate;
            }
            if (classDeclaration.superType() == null) {
                break;
            }
            classDeclaration = generatedClassesByBinaryName.get(classDeclaration.superType().binaryName());
        }
        return shape;
    }

    private record MethodReferenceInvocationShape(boolean staticMethod, int parameterCount) {
    }

    private String escapeJs(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '\\' -> out.append("\\\\");
                case '"' -> out.append("\\\"");
                case '\b' -> out.append("\\b");
                case '\t' -> out.append("\\t");
                case '\n' -> out.append("\\n");
                case '\f' -> out.append("\\f");
                case '\r' -> out.append("\\r");
                default -> {
                    if (ch < 0x20) {
                        out.append(String.format("\\u%04x", (int) ch));
                    } else {
                        out.append(ch);
                    }
                }
            }
        }
        return out.toString();
    }

    private String lastDeclarationName(List<QinIrConstDeclaration> declarations) {
        if (declarations.isEmpty()) {
            return null;
        }
        return declarations.get(declarations.size() - 1).name();
    }

}
