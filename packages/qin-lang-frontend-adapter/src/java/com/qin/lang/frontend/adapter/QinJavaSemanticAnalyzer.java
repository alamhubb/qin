package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinJavaSdkAliasSupport;
import com.qin.lang.ir.QinIrTypeKind;
import com.qin.lang.ir.QinIrTypeRef;
import com.slime.java.ast.JavaAstAssignmentExpression;
import com.slime.java.ast.JavaAstArrayAccessExpression;
import com.slime.java.ast.JavaAstArrayCreationExpression;
import com.slime.java.ast.JavaAstArrayLiteralExpression;
import com.slime.java.ast.JavaAstBinaryExpression;
import com.slime.java.ast.JavaAstBooleanLiteral;
import com.slime.java.ast.JavaAstCastExpression;
import com.slime.java.ast.JavaAstClassLiteralExpression;
import com.slime.java.ast.JavaAstClassDeclaration;
import com.slime.java.ast.JavaAstConditionalExpression;
import com.slime.java.ast.JavaAstDoWhileStatement;
import com.slime.java.ast.JavaAstEnhancedForStatement;
import com.slime.java.ast.JavaAstExpression;
import com.slime.java.ast.JavaAstExpressionStatement;
import com.slime.java.ast.JavaAstFieldDeclaration;
import com.slime.java.ast.JavaAstForStatement;
import com.slime.java.ast.JavaAstIdentifierExpression;
import com.slime.java.ast.JavaAstIfStatement;
import com.slime.java.ast.JavaAstImportDeclaration;
import com.slime.java.ast.JavaAstInstanceofExpression;
import com.slime.java.ast.JavaAstInstanceofPatternExpression;
import com.slime.java.ast.JavaAstLambdaExpression;
import com.slime.java.ast.JavaAstLocalVariableDeclaration;
import com.slime.java.ast.JavaAstMemberAccessExpression;
import com.slime.java.ast.JavaAstMethodCallExpression;
import com.slime.java.ast.JavaAstMethodDeclaration;
import com.slime.java.ast.JavaAstMethodReferenceExpression;
import com.slime.java.ast.JavaAstNewExpression;
import com.slime.java.ast.JavaAstNullLiteral;
import com.slime.java.ast.JavaAstNumberLiteral;
import com.slime.java.ast.JavaAstParameter;
import com.slime.java.ast.JavaAstProgram;
import com.slime.java.ast.JavaAstReturnStatement;
import com.slime.java.ast.JavaAstStatement;
import com.slime.java.ast.JavaAstStringLiteral;
import com.slime.java.ast.JavaAstSwitchCase;
import com.slime.java.ast.JavaAstSwitchExpression;
import com.slime.java.ast.JavaAstThrowStatement;
import com.slime.java.ast.JavaAstThisExpression;
import com.slime.java.ast.JavaAstUnaryExpression;
import com.slime.java.ast.JavaAstUpdateExpression;
import com.slime.java.ast.JavaAstWhileStatement;
import com.slime.java.ast.JavaAstYieldStatement;
import com.slime.java.ast.JavaCstToAst;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class QinJavaSemanticAnalyzer {
    private static final String LAMBDA_BINARY_NAME = "__qin.java.Lambda";
    private static final String NULL_BINARY_NAME = "__qin.java.Null";
    private Map<String, JavaAstClassDeclaration> sourceClassesByBinaryName = Map.of();
    private Map<String, Map<String, String>> sourceImportedTypesByBinaryName = Map.of();
    private Map<String, String> sourceOuterClassByBinaryName = Map.of();
    private final Map<JavaAstExpression, String> enclosingStaticOwners = new IdentityHashMap<>();
    private final Map<String, Class<?>> loadableClassCache = new LinkedHashMap<>();
    private final Set<String> unloadableClassCache = new HashSet<>();

    public QinJavaSemanticModel analyzeSource(String source) {
        return analyzeProgram(JavaCstToAst.parse(source));
    }

    public QinJavaSemanticModel analyzeProgram(JavaAstProgram program) {
        return analyzePrograms(List.of(program));
    }

    public QinJavaSemanticModel analyzePrograms(List<JavaAstProgram> programs) {
        enclosingStaticOwners.clear();
        long profileStarted = System.nanoTime();
        long profileLast = profileStarted;
        if (profileEnabled()) {
            System.out.println("[QinProfile] java-semantic-analyzer start :: programs=" + programs.size());
        }
        Map<String, JavaAstClassDeclaration> sourceClasses = new LinkedHashMap<>();
        Map<String, String> sourceOuterClasses = new LinkedHashMap<>();
        for (JavaAstProgram program : programs) {
            for (JavaAstClassDeclaration classDeclaration : program.classes()) {
                collectSourceClasses(program.packageName(), null, null, classDeclaration, sourceClasses, sourceOuterClasses);
            }
        }
        profileLast = profileCheckpoint(
                profileStarted,
                profileLast,
                "java-semantic-analyzer",
                "collect source classes",
                "classes=" + sourceClasses.size());
        sourceClassesByBinaryName = sourceClasses;
        sourceOuterClassByBinaryName = sourceOuterClasses;
        Map<String, Map<String, String>> importedTypesByClass = new LinkedHashMap<>();
        sourceImportedTypesByBinaryName = importedTypesByClass;
        for (JavaAstProgram program : programs) {
            Map<String, String> importedTypes = importedTypes(program.imports());
            for (JavaAstClassDeclaration classDeclaration : program.classes()) {
                collectSemanticClassScopes(program.packageName(), importedTypes, null, classDeclaration, importedTypesByClass);
            }
        }
        sourceImportedTypesByBinaryName = withInheritedTypeScopes(importedTypesByClass);
        profileLast = profileCheckpoint(
                profileStarted,
                profileLast,
                "java-semantic-analyzer",
                "collect class scopes",
                "classes=" + importedTypesByClass.size());
        List<QinJavaSemanticClass> classes = new ArrayList<>();
        int analyzedProgramCount = 0;
        for (JavaAstProgram program : programs) {
            for (JavaAstClassDeclaration classDeclaration : program.classes()) {
                collectSemanticClasses(program.packageName(), null, classDeclaration, classes);
            }
            analyzedProgramCount++;
            if (profileEnabled() && (analyzedProgramCount % 25 == 0 || analyzedProgramCount == programs.size())) {
                profileLast = profileCheckpoint(
                        profileStarted,
                        profileLast,
                        "java-semantic-analyzer",
                        "analyze class batch",
                        "programs=" + analyzedProgramCount + ", classes=" + classes.size());
            }
        }
        profileCheckpoint(
                profileStarted,
                profileLast,
                "java-semantic-analyzer",
                "done",
                "classes=" + classes.size());
        return new QinJavaSemanticModel(classes);
    }

    private static boolean profileEnabled() {
        return Boolean.getBoolean("qin.profile")
                || "1".equals(System.getenv("QIN_PROFILE"))
                || "true".equalsIgnoreCase(System.getenv("QIN_PROFILE"));
    }

    private static long profileCheckpoint(
            long startedNanos,
            long lastNanos,
            String scope,
            String phase,
            String detail) {
        if (!profileEnabled()) {
            return lastNanos;
        }
        long now = System.nanoTime();
        long phaseMs = (now - lastNanos) / 1_000_000L;
        long totalMs = (now - startedNanos) / 1_000_000L;
        String suffix = detail == null || detail.isBlank() ? "" : " :: " + detail;
        System.out.println("[QinProfile] " + scope + " " + phase
                + " +" + phaseMs + "ms total=" + totalMs + "ms" + suffix);
        return now;
    }

    public QinJavaSemanticModel analyzeProgramLegacy(JavaAstProgram program) {
        enclosingStaticOwners.clear();
        Map<String, String> importedTypes = importedTypes(program.imports());
        Map<String, JavaAstClassDeclaration> sourceClasses = new LinkedHashMap<>();
        Map<String, String> sourceOuterClasses = new LinkedHashMap<>();
        for (JavaAstClassDeclaration classDeclaration : program.classes()) {
            collectSourceClasses(program.packageName(), null, null, classDeclaration, sourceClasses, sourceOuterClasses);
        }
        sourceClassesByBinaryName = sourceClasses;
        sourceOuterClassByBinaryName = sourceOuterClasses;
        Map<String, Map<String, String>> importedTypesByClass = new LinkedHashMap<>();
        sourceImportedTypesByBinaryName = importedTypesByClass;
        for (JavaAstClassDeclaration classDeclaration : program.classes()) {
            collectSemanticClassScopes(program.packageName(), importedTypes, null, classDeclaration, importedTypesByClass);
        }
        sourceImportedTypesByBinaryName = withInheritedTypeScopes(importedTypesByClass);
        List<QinJavaSemanticClass> classes = new ArrayList<>();
        for (JavaAstClassDeclaration classDeclaration : program.classes()) {
            collectSemanticClasses(program.packageName(), null, classDeclaration, classes);
        }
        return new QinJavaSemanticModel(classes);
    }

    private void collectSourceClasses(
            String packageName,
            String ownerSimpleName,
            String ownerBinaryName,
            JavaAstClassDeclaration classDeclaration,
            Map<String, JavaAstClassDeclaration> classes,
            Map<String, String> outerClasses) {
        String simpleName = ownerSimpleName == null
                ? classDeclaration.name()
                : ownerSimpleName + "$" + classDeclaration.name();
        String binaryName = packageName == null || packageName.isBlank()
                ? simpleName
                : packageName + "." + simpleName;
        classes.put(binaryName, classDeclaration);
        if (ownerBinaryName != null) {
            outerClasses.put(binaryName, ownerBinaryName);
        }
        for (JavaAstClassDeclaration nestedClass : classDeclaration.nestedClasses()) {
            collectSourceClasses(packageName, simpleName, binaryName, nestedClass, classes, outerClasses);
        }
    }

    private void collectSemanticClassScopes(
            String packageName,
            Map<String, String> importedTypes,
            String ownerSimpleName,
            JavaAstClassDeclaration classDeclaration,
            Map<String, Map<String, String>> importedTypesByClass) {
        String simpleName = ownerSimpleName == null
                ? classDeclaration.name()
                : ownerSimpleName + "$" + classDeclaration.name();
        String binaryName = packageName == null || packageName.isBlank()
                ? simpleName
                : packageName + "." + simpleName;
        Map<String, String> classImportedTypes = new LinkedHashMap<>(importedTypes);
        classImportedTypes.put(classDeclaration.name(), binaryName);
        addOwnerNestedTypes(classImportedTypes, packageName, simpleName);
        for (JavaAstClassDeclaration nestedClass : classDeclaration.nestedClasses()) {
            String nestedSimpleName = nestedClass.name();
            String nestedBinaryName = packageName == null || packageName.isBlank()
                    ? simpleName + "$" + nestedSimpleName
                    : packageName + "." + simpleName + "$" + nestedSimpleName;
            classImportedTypes.put(nestedSimpleName, nestedBinaryName);
        }
        addTypeParameterBounds(classImportedTypes, classDeclaration);
        importedTypesByClass.put(binaryName, classImportedTypes);
        for (JavaAstClassDeclaration nestedClass : classDeclaration.nestedClasses()) {
            collectSemanticClassScopes(packageName, classImportedTypes, simpleName, nestedClass, importedTypesByClass);
        }
    }

    private void collectSemanticClasses(
            String packageName,
            String ownerSimpleName,
            JavaAstClassDeclaration classDeclaration,
            List<QinJavaSemanticClass> classes) {
        String simpleName = ownerSimpleName == null
                ? classDeclaration.name()
                : ownerSimpleName + "$" + classDeclaration.name();
        String binaryName = packageName == null || packageName.isBlank()
                ? simpleName
                : packageName + "." + simpleName;
        Map<String, String> importedTypes = sourceImportedTypesByBinaryName.getOrDefault(binaryName, Map.of());
        long startedNanos = System.nanoTime();
        classes.add(analyzeClass(packageName, importedTypes, simpleName, classDeclaration));
        profileSlowClass("java-semantic-analyzer", "analyze class", binaryName, startedNanos);
        for (JavaAstClassDeclaration nestedClass : classDeclaration.nestedClasses()) {
            collectSemanticClasses(packageName, simpleName, nestedClass, classes);
        }
    }

    private Map<String, Map<String, String>> withInheritedTypeScopes(Map<String, Map<String, String>> scopes) {
        Map<String, Map<String, String>> expanded = new LinkedHashMap<>();
        scopes.forEach((name, types) -> expanded.put(name,
                withInheritedNestedTypes(types, sourceClassesByBinaryName.get(name).superTypeName(), packageName(name))));
        return expanded;
    }

    private static void profileSlowClass(String scope, String phase, String binaryName, long startedNanos) {
        if (!profileEnabled()) {
            return;
        }
        long elapsedMs = (System.nanoTime() - startedNanos) / 1_000_000L;
        if (elapsedMs >= 250L) {
            System.out.println("[QinProfile] " + scope + " " + phase
                    + " slow=" + elapsedMs + "ms :: " + binaryName);
        }
    }

    private void addOwnerNestedTypes(Map<String, String> importedTypes, String packageName, String simpleName) {
        String ownerPrefix = (packageName == null || packageName.isBlank() ? "" : packageName + ".") + simpleName + "$";
        for (String binaryName : sourceClassesByBinaryName.keySet()) {
            if (!binaryName.startsWith(ownerPrefix)) {
                continue;
            }
            String suffix = binaryName.substring(ownerPrefix.length());
            if (!suffix.contains("$")) {
                importedTypes.putIfAbsent(suffix, binaryName);
            }
        }
    }

    private void addTypeParameterBounds(Map<String, String> importedTypes, JavaAstClassDeclaration classDeclaration) {
        for (var typeParameter : classDeclaration.typeParameters()) {
            String boundTypeName = typeParameter.boundTypeName() == null ? "Object" : typeParameter.boundTypeName();
            importedTypes.put(typeParameter.name(), resolveType(boundTypeName, null, importedTypes).binaryName());
        }
    }

    QinIrTypeRef resolveType(String typeName, String packageName, Map<String, String> importedTypes) {
        String normalizedTypeName = normalizeTypeName(typeName);
        int arrayDimensions = arrayDimensions(normalizedTypeName);
        String componentTypeName = stripArrayDimensions(normalizedTypeName);
        String rawTypeName = rawTypeName(componentTypeName);
        if (arrayDimensions > 0) {
            return QinIrTypeRef.classType(arrayBinaryName(rawTypeName, arrayDimensions, packageName, importedTypes));
        }
        return switch (rawTypeName) {
            case "void" -> QinIrTypeRef.voidType();
            case "boolean" -> QinIrTypeRef.booleanType();
            case "byte", "short", "int", "long", "char" -> QinIrTypeRef.intType();
            case "float", "double" -> QinIrTypeRef.doubleType();
            case "String", "java.lang.String" -> QinIrTypeRef.stringType();
            default -> QinIrTypeRef.classType(
                    resolveClassName(rawTypeName, packageName, importedTypes),
                    resolveTypeArguments(componentTypeName, packageName, importedTypes));
        };
    }

    String rawTypeName(String typeName) {
        String normalizedTypeName = normalizeTypeName(typeName);
        StringBuilder builder = new StringBuilder();
        int genericDepth = 0;
        for (int i = 0; i < normalizedTypeName.length(); i++) {
            char current = normalizedTypeName.charAt(i);
            if (current == '<') {
                genericDepth++;
                continue;
            }
            if (current == '>') {
                genericDepth--;
                if (genericDepth < 0) {
                    throw new IllegalArgumentException("Unbalanced Java generic type name: " + typeName);
                }
                continue;
            }
            if (genericDepth == 0) {
                builder.append(current);
            }
        }
        if (genericDepth != 0) {
            throw new IllegalArgumentException("Unbalanced Java generic type name: " + typeName);
        }
        return builder.toString();
    }

    Map<String, String> importedTypes(List<JavaAstImportDeclaration> imports) {
        Map<String, String> importedTypes = new LinkedHashMap<>();
        for (JavaAstImportDeclaration importDeclaration : imports) {
            if (importDeclaration.onDemand()) {
                importedTypes.put("*" + importDeclaration.name(), importDeclaration.name());
                continue;
            }
            String name = importDeclaration.name();
            int dot = name.lastIndexOf('.');
            if (dot >= 0 && dot < name.length() - 1) {
                importedTypes.put(name.substring(dot + 1), name);
            }
        }
        return importedTypes;
    }

    private QinJavaSemanticClass analyzeClass(
            String packageName,
            Map<String, String> importedTypes,
            String simpleName,
            JavaAstClassDeclaration classDeclaration) {
        List<QinJavaSemanticField> fields = new ArrayList<>();
        Map<String, QinIrTypeRef> fieldTypes = collectInheritedFieldTypes(
                classDeclaration.superTypeName(),
                packageName,
                importedTypes);
        for (JavaAstFieldDeclaration field : classDeclaration.fields()) {
            QinIrTypeRef type = resolveType(field.typeName(), packageName, importedTypes);
            fields.add(new QinJavaSemanticField(field.name(), type));
            fieldTypes.put(field.name(), type);
        }

        List<QinJavaSemanticMethod> methods = new ArrayList<>();
        String binaryName = packageName == null || packageName.isBlank()
                ? simpleName
                : packageName + "." + simpleName;
        Map<String, QinIrTypeRef> methodReturnTypes = collectInheritedMethodReturnTypes(
                classDeclaration.superTypeName(),
                packageName,
                importedTypes);
        for (JavaAstMethodDeclaration method : classDeclaration.methods()) {
            methodReturnTypes.put(method.name(), resolveType(method.returnTypeName(), packageName, importedTypes));
        }
        for (JavaAstMethodDeclaration method : classDeclaration.methods()) {
            try {
                methods.add(analyzeMethod(method, packageName, importedTypes, fieldTypes, methodReturnTypes, binaryName));
            } catch (RuntimeException e) {
                throw new IllegalArgumentException(
                        "Could not analyze Java method: " + binaryName + "." + method.name(),
                        e);
            }
        }

        return new QinJavaSemanticClass(packageName, simpleName, binaryName, fields, methods);
    }

    private QinJavaSemanticMethod analyzeMethod(
            JavaAstMethodDeclaration method,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        List<QinJavaSemanticParameter> parameters = new ArrayList<>();
        Map<String, QinIrTypeRef> locals = new LinkedHashMap<>(fieldTypes);
        for (JavaAstParameter parameter : method.parameters()) {
            QinIrTypeRef type = resolveType(parameter.typeName(), packageName, importedTypes);
            parameters.add(new QinJavaSemanticParameter(parameter.name(), type));
            locals.put(parameter.name(), type);
        }
        QinIrTypeRef returnType = resolveType(method.returnTypeName(), packageName, importedTypes);
        QinIrTypeRef returnExpressionType = QinIrTypeRef.voidType();
        for (JavaAstStatement statement : method.bodyStatements()) {
            if (isExplicitSuperConstructorInvocation(statement)) {
                continue;
            }
            if (statement instanceof JavaAstLocalVariableDeclaration localVariable) {
                if (localVariable.initializer() != null) {
                    expressionType(
                            localVariable.initializer(),
                            packageName,
                            importedTypes,
                            locals,
                            fieldTypes,
                            methodReturnTypes,
                            classBinaryName);
                }
                QinIrTypeRef localType = "var".equals(localVariable.typeName())
                        ? expressionType(
                                localVariable.initializer(),
                                packageName,
                                importedTypes,
                                locals,
                                fieldTypes,
                                methodReturnTypes,
                                classBinaryName)
                        : resolveType(localVariable.typeName(), packageName, importedTypes);
                locals.put(localVariable.name(), localType);
                continue;
            }
            if (statement instanceof JavaAstReturnStatement returnStatement) {
                returnExpressionType = expressionType(
                        returnStatement.expression(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstExpressionStatement expressionStatement) {
                expressionType(
                        expressionStatement.expression(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstDoWhileStatement doWhileStatement) {
                analyzeDoWhileStatement(packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName,
                        doWhileStatement);
                continue;
            }
            if (statement instanceof JavaAstForStatement forStatement) {
                analyzeForStatement(packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName,
                        forStatement);
                continue;
            }
            if (statement instanceof JavaAstEnhancedForStatement enhancedForStatement) {
                analyzeEnhancedForStatement(
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName,
                        enhancedForStatement);
                continue;
            }
            if (statement instanceof JavaAstIfStatement ifStatement) {
                expressionType(
                        ifStatement.test(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                Boolean constantTest = constantBooleanValue(ifStatement.test());
                if (Boolean.TRUE.equals(constantTest)) {
                    Map<String, QinIrTypeRef> consequentLocals = new LinkedHashMap<>(locals);
                    addPositiveInstanceofPatternLocals(
                            ifStatement.test(),
                            packageName,
                            importedTypes,
                            consequentLocals);
                    analyzeStatements(packageName, importedTypes, consequentLocals, fieldTypes, methodReturnTypes,
                            classBinaryName, ifStatement.consequentStatements());
                    locals.putAll(consequentLocals);
                    continue;
                }
                if (Boolean.FALSE.equals(constantTest)) {
                    analyzeStatements(packageName, importedTypes, new LinkedHashMap<>(locals), fieldTypes,
                            methodReturnTypes, classBinaryName, ifStatement.alternateStatements());
                    continue;
                }
                Map<String, QinIrTypeRef> consequentLocals = new LinkedHashMap<>(locals);
                Map<String, QinIrTypeRef> alternateLocals = new LinkedHashMap<>(locals);
                addInstanceofPatternLocals(
                        ifStatement.test(),
                        packageName,
                        importedTypes,
                        consequentLocals,
                        alternateLocals);
                analyzeStatements(packageName, importedTypes, consequentLocals, fieldTypes, methodReturnTypes, classBinaryName,
                        ifStatement.consequentStatements());
                analyzeStatements(packageName, importedTypes, alternateLocals, fieldTypes, methodReturnTypes, classBinaryName,
                        ifStatement.alternateStatements());
                addIfFallthroughPatternLocals(ifStatement, packageName, importedTypes, locals);
                continue;
            }
            if (statement instanceof JavaAstWhileStatement whileStatement) {
                expressionType(
                        whileStatement.test(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                Map<String, QinIrTypeRef> bodyLocals = new LinkedHashMap<>(locals);
                addPositiveInstanceofPatternLocals(whileStatement.test(), packageName, importedTypes, bodyLocals);
                analyzeStatements(packageName, importedTypes, bodyLocals, fieldTypes, methodReturnTypes, classBinaryName,
                        whileStatement.bodyStatements());
            }
        }
        if (method.bodyStatements().isEmpty()) {
            returnExpressionType = expressionType(
                    method.returnExpression(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        return new QinJavaSemanticMethod(method.name(), returnType, parameters, returnExpressionType);
    }

    private boolean isExplicitSuperConstructorInvocation(JavaAstStatement statement) {
        return statement instanceof JavaAstExpressionStatement expressionStatement
                && expressionStatement.expression() instanceof JavaAstMethodCallExpression methodCall
                && "constructor".equals(methodCall.methodName())
                && methodCall.receiver() instanceof JavaAstIdentifierExpression receiver
                && "super".equals(receiver.name());
    }

    private QinIrTypeRef expressionType(
            JavaAstExpression expression,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (expression == null) {
            return QinIrTypeRef.voidType();
        }
        if (expression instanceof JavaAstThisExpression) {
            return QinIrTypeRef.classType(classBinaryName);
        }
        if (expression instanceof JavaAstIdentifierExpression identifier) {
            QinIrTypeRef type = locals.get(identifier.name());
            if (type == null) {
                type = fieldTypes.get(identifier.name());
            }
            if (type == null) {
                type = visibleSourceFieldType(classBinaryName, identifier);
            }
            if (type == null) {
                QinIrTypeRef ownerType = staticOwnerType(identifier, packageName, importedTypes, locals);
                if (ownerType != null) {
                    return ownerType;
                }
            }
            if (type == null) {
                throw new IllegalArgumentException("Unknown Java identifier: " + identifier.name());
            }
            return type;
        }
        if (expression instanceof JavaAstNumberLiteral numberLiteral) {
            return numberLiteral.integral() ? QinIrTypeRef.intType() : QinIrTypeRef.doubleType();
        }
        if (expression instanceof JavaAstBooleanLiteral) {
            return QinIrTypeRef.booleanType();
        }
        if (expression instanceof JavaAstNullLiteral) {
            return QinIrTypeRef.classType(NULL_BINARY_NAME);
        }
        if (expression instanceof JavaAstStringLiteral) {
            return QinIrTypeRef.stringType();
        }
        if (expression instanceof JavaAstLambdaExpression lambdaExpression) {
            return QinIrTypeRef.classType(LAMBDA_BINARY_NAME);
        }
        if (expression instanceof JavaAstSwitchExpression switchExpression) {
            return switchExpressionType(
                    switchExpression,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (expression instanceof JavaAstMethodReferenceExpression methodReference) {
            if (locals.containsKey(methodReference.ownerName()) || fieldTypes.containsKey(methodReference.ownerName())) {
                return QinIrTypeRef.classType(LAMBDA_BINARY_NAME);
            }
            resolveType(methodReference.ownerName(), packageName, importedTypes);
            return QinIrTypeRef.classType(LAMBDA_BINARY_NAME);
        }
        if (expression instanceof JavaAstClassLiteralExpression) {
            return QinIrTypeRef.classType(Class.class.getName());
        }
        if (expression instanceof JavaAstInstanceofPatternExpression instanceofPattern) {
            expressionType(
                    instanceofPattern.value(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            return QinIrTypeRef.booleanType();
        }
        if (expression instanceof JavaAstInstanceofExpression instanceofExpression) {
            expressionType(
                    instanceofExpression.value(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            resolveType(instanceofExpression.typeName(), packageName, importedTypes);
            return QinIrTypeRef.booleanType();
        }
        if (expression instanceof JavaAstCastExpression castExpression) {
            expressionType(
                    castExpression.expression(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            return resolveType(castExpression.typeName(), packageName, importedTypes);
        }
        if (expression instanceof JavaAstArrayLiteralExpression arrayLiteral) {
            for (JavaAstExpression element : arrayLiteral.elements()) {
                expressionType(element, packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName);
            }
            return resolveType(arrayLiteral.typeName(), packageName, importedTypes);
        }
        if (expression instanceof JavaAstArrayCreationExpression arrayCreation) {
            for (JavaAstExpression dimension : arrayCreation.dimensions()) {
                expressionType(dimension, packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName);
            }
            return resolveType(arrayCreation.typeName() + "[]".repeat(
                    arrayCreation.dimensions().size() + arrayCreation.trailingEmptyDimensions()),
                    packageName,
                    importedTypes);
        }
        if (expression instanceof JavaAstNewExpression newExpression) {
            for (JavaAstExpression argument : newExpression.arguments()) {
                expressionType(argument, packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName);
            }
            return resolveType(newExpression.typeName(), packageName, importedTypes);
        }
        if (expression instanceof JavaAstAssignmentExpression assignment) {
            expressionType(assignment.target(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName);
            return expressionType(assignment.value(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName);
        }
        if (expression instanceof JavaAstUpdateExpression updateExpression) {
            return expressionType(updateExpression.target(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                    classBinaryName);
        }
        if (expression instanceof JavaAstUnaryExpression unaryExpression) {
            QinIrTypeRef operandType = expressionType(unaryExpression.operand(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                    classBinaryName);
            return "!".equals(unaryExpression.operator()) ? QinIrTypeRef.booleanType() : operandType;
        }
        if (expression instanceof JavaAstMemberAccessExpression memberAccess) {
            if (memberAccess.receiver() instanceof JavaAstThisExpression) {
                QinIrTypeRef fieldType = fieldTypes.get(memberAccess.propertyName());
                if (fieldType == null) {
                    throw new IllegalArgumentException("Unknown Java field: " + memberAccess.propertyName());
                }
                return fieldType;
            }
            QinIrTypeRef ownerType = staticOwnerType(memberAccess.receiver(), packageName, importedTypes, locals);
            if (ownerType != null) {
                return resolveStaticFieldType(ownerType.binaryName(), memberAccess.propertyName());
            }
            QinIrTypeRef receiverType = expressionType(
                    memberAccess.receiver(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            if ("length".equals(memberAccess.propertyName()) && isArrayBinaryName(receiverType.binaryName())) {
                return QinIrTypeRef.intType();
            }
            return resolveInstanceFieldType(receiverType, memberAccess.propertyName(), classBinaryName, importedTypes);
        }
        if (expression instanceof JavaAstArrayAccessExpression arrayAccess) {
            QinIrTypeRef receiverType = expressionType(
                    arrayAccess.receiver(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            expressionType(arrayAccess.index(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                    classBinaryName);
            QinIrTypeRef elementType = arrayElementType(receiverType.binaryName());
            if (elementType != null) {
                return elementType;
            }
            return QinIrTypeRef.classType(Object.class.getName());
        }
        if (expression instanceof JavaAstMethodCallExpression methodCall) {
            if (methodCall.receiver() instanceof JavaAstThisExpression) {
                List<QinIrTypeRef> argumentTypes = expressionTypes(
                        methodCall.arguments(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName,
                        List.of());
                QinIrTypeRef returnType = methodReturnTypes.get(methodCall.methodName());
                if (returnType != null) {
                    return returnType;
                }
                QinIrTypeRef enclosingStaticReturnType = resolveEnclosingSourceStaticMethodReturnType(
                        classBinaryName, methodCall);
                if (enclosingStaticReturnType != null) {
                    return enclosingStaticReturnType;
                }
                QinIrTypeRef staticImportedReturnType = resolveStaticImportedMethodReturnType(
                        methodCall.methodName(),
                        argumentTypes,
                        importedTypes);
                if (staticImportedReturnType != null) {
                    return staticImportedReturnType;
                }
                return resolveInstanceMethodReturnType(
                        QinIrTypeRef.classType(classBinaryName),
                        methodCall.methodName(),
                        argumentTypes,
                        List.of(),
                        packageName,
                        importedTypes,
                        methodReturnTypes,
                        classBinaryName);
            }
            if (!(methodCall.receiver() instanceof JavaAstIdentifierExpression receiverIdentifier
                    && "super".equals(receiverIdentifier.name()))) {
                QinIrTypeRef ownerType = staticOwnerType(methodCall.receiver(), packageName, importedTypes, locals);
                if (ownerType != null && isStaticCallableOwner(methodCall.receiver(), ownerType, packageName, importedTypes)) {
                    QinIrTypeRef staticComparatorReturnType = staticComparatorReturnType(
                            ownerType,
                            methodCall,
                            packageName,
                            importedTypes,
                            locals,
                            fieldTypes,
                            methodReturnTypes,
                            classBinaryName);
                    if (staticComparatorReturnType != null) {
                        return staticComparatorReturnType;
                    }
                    QinIrTypeRef staticCollectorsReturnType = staticCollectorsReturnType(
                            ownerType,
                            methodCall,
                            packageName,
                            importedTypes,
                            locals,
                            fieldTypes,
                            methodReturnTypes,
                            classBinaryName);
                    if (staticCollectorsReturnType != null) {
                        return staticCollectorsReturnType;
                    }
                    List<QinIrTypeRef> argumentTypes = expressionTypes(
                            methodCall.arguments(),
                            packageName,
                            importedTypes,
                            locals,
                            fieldTypes,
                            methodReturnTypes,
                            classBinaryName,
                            List.of());
                    return resolveStaticMethodReturnType(
                            ownerType.binaryName(),
                            methodCall.methodName(),
                            argumentTypes);
                }
            }
            if (methodCall.receiver() instanceof JavaAstIdentifierExpression receiverIdentifier
                    && !"super".equals(receiverIdentifier.name())
                    && !locals.containsKey(receiverIdentifier.name())) {
                List<QinIrTypeRef> argumentTypes = expressionTypes(
                        methodCall.arguments(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName,
                        List.of());
                QinIrTypeRef ownerType = resolveType(receiverIdentifier.name(), packageName, importedTypes);
                if (isStaticOwnerType(ownerType)) {
                    return resolveStaticMethodReturnType(
                            ownerType.binaryName(),
                            methodCall.methodName(),
                            argumentTypes);
                }
            }
            if (methodCall.receiver() instanceof JavaAstIdentifierExpression receiverIdentifier
                    && "super".equals(receiverIdentifier.name())) {
                expressionTypes(
                        methodCall.arguments(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName,
                        List.of());
                QinIrTypeRef returnType = methodReturnTypes.get(methodCall.methodName());
                return returnType == null ? QinIrTypeRef.classType(Object.class.getName()) : returnType;
            }
            QinIrTypeRef receiverType = expressionType(
                    methodCall.receiver(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            if ("collect".equals(methodCall.methodName()) && methodCall.arguments().size() == 1) {
                QinIrTypeRef collectorReturnType = collectorReturnTypeFromStream(
                        receiverType,
                        methodCall.arguments().get(0),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                if (collectorReturnType != null) {
                    return collectorReturnType;
                }
            }
            List<QinIrTypeRef> targetParameterTypes = targetParameterTypes(
                    receiverType,
                    methodCall.methodName(),
                    methodCall.arguments().size(),
                    methodCall.typeArgumentNames(),
                    packageName,
                    importedTypes);
            List<QinIrTypeRef> argumentTypes = expressionTypes(
                    methodCall.arguments(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName,
                    targetParameterTypes);
            QinIrTypeRef streamMapReturnType = streamMapReturnTypeFromLambdaBody(
                    receiverType,
                    methodCall,
                    targetParameterTypes,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            if (streamMapReturnType != null) {
                return streamMapReturnType;
            }
            try {
                return resolveInstanceMethodReturnType(
                        receiverType,
                        methodCall.methodName(),
                        argumentTypes,
                        methodCall.typeArgumentNames(),
                        packageName,
                        importedTypes,
                        methodReturnTypes,
                        classBinaryName);
            } catch (RuntimeException e) {
                throw new IllegalArgumentException(
                        "Could not resolve Java instance call: "
                                + receiverType.binaryName() + "." + methodCall.methodName()
                                + "/" + argumentTypes.size()
                                + " in " + classBinaryName
                                + " receiver=" + shortExpressionDiagnostic(methodCall.receiver()),
                        e);
            }
        }
        if (expression instanceof JavaAstBinaryExpression binary) {
            if ("&&".equals(binary.operator())) {
                QinIrTypeRef leftType = expressionType(
                        binary.left(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                Map<String, QinIrTypeRef> rightLocals = new LinkedHashMap<>(locals);
                addPositiveInstanceofPatternLocals(binary.left(), packageName, importedTypes, rightLocals);
                QinIrTypeRef rightType = expressionType(
                        binary.right(),
                        packageName,
                        importedTypes,
                        rightLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                return binaryExpressionType(binary.operator(), leftType, rightType);
            }
            if ("||".equals(binary.operator())) {
                QinIrTypeRef leftType = expressionType(
                        binary.left(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                Map<String, QinIrTypeRef> rightLocals = new LinkedHashMap<>(locals);
                addNegativeInstanceofPatternLocals(binary.left(), packageName, importedTypes, rightLocals);
                QinIrTypeRef rightType = expressionType(
                        binary.right(),
                        packageName,
                        importedTypes,
                        rightLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                return binaryExpressionType(binary.operator(), leftType, rightType);
            }
            return binaryExpressionType(
                    binary.operator(),
                    expressionType(binary.left(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName),
                    expressionType(binary.right(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName));
        }
        if (expression instanceof JavaAstConditionalExpression conditional) {
            expressionType(
                    conditional.condition(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            Map<String, QinIrTypeRef> consequentLocals = new LinkedHashMap<>(locals);
            Map<String, QinIrTypeRef> alternateLocals = new LinkedHashMap<>(locals);
            addInstanceofPatternLocals(
                    conditional.condition(),
                    packageName,
                    importedTypes,
                    consequentLocals,
                    alternateLocals);
            return conditionalExpressionType(
                    expressionType(
                            conditional.consequent(),
                            packageName,
                            importedTypes,
                            consequentLocals,
                            fieldTypes,
                            methodReturnTypes,
                            classBinaryName),
                    expressionType(
                            conditional.alternate(),
                            packageName,
                            importedTypes,
                            alternateLocals,
                            fieldTypes,
                            methodReturnTypes,
                            classBinaryName));
        }
        throw new IllegalArgumentException("Unsupported Java expression for semantics: " + expression);
    }

    private String shortExpressionDiagnostic(JavaAstExpression expression) {
        String text = String.valueOf(expression);
        int limit = 360;
        if (text.length() <= limit) {
            return text;
        }
        return text.substring(0, limit) + "...";
    }

    private QinIrTypeRef switchExpressionType(
            JavaAstSwitchExpression switchExpression,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        QinIrTypeRef discriminantType = expressionType(
                switchExpression.discriminant(),
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        QinIrTypeRef resultType = null;
        for (JavaAstSwitchCase switchCase : switchExpression.cases()) {
            switchCaseTestType(
                    switchCase.test(),
                    discriminantType,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            QinIrTypeRef caseType = switchCaseResultType(
                    switchCase,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            resultType = resultType == null ? caseType : conditionalExpressionType(resultType, caseType);
        }
        return resultType == null ? QinIrTypeRef.voidType() : resultType;
    }

    private QinIrTypeRef switchCaseTestType(
            JavaAstExpression test,
            QinIrTypeRef discriminantType,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (test == null) {
            return QinIrTypeRef.voidType();
        }
        if (test instanceof JavaAstInstanceofPatternExpression pattern) {
            resolveType(pattern.typeName(), packageName, importedTypes);
            return discriminantType;
        }
        if (test instanceof JavaAstIdentifierExpression && isEnumType(discriminantType)) {
            return discriminantType;
        }
        try {
            return expressionType(
                    test,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Could not analyze switch case test " + test + " for discriminant type " + discriminantType,
                    e);
        }
    }

    private boolean isEnumType(QinIrTypeRef type) {
        if (type == null || type.binaryName() == null) {
            return false;
        }
        JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(type.binaryName());
        if (sourceClass != null) {
            return "java.lang.Enum".equals(sourceClass.superTypeName())
                    || "Enum".equals(sourceClass.superTypeName());
        }
        try {
            return loadClass(type.binaryName()).isEnum();
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private QinIrTypeRef switchCaseResultType(
            JavaAstSwitchCase switchCase,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        QinIrTypeRef resultType = QinIrTypeRef.voidType();
        Map<String, QinIrTypeRef> caseLocals = new LinkedHashMap<>(locals);
        if (switchCase.test() instanceof JavaAstInstanceofPatternExpression pattern) {
            caseLocals.put(pattern.variableName(), resolveType(pattern.typeName(), packageName, importedTypes));
        }
        for (JavaAstStatement statement : switchCase.statements()) {
            if (statement instanceof JavaAstLocalVariableDeclaration localVariable) {
                QinIrTypeRef initializerType = localVariable.initializer() == null
                        ? null
                        : expressionType(
                                localVariable.initializer(),
                                packageName,
                                importedTypes,
                                caseLocals,
                                fieldTypes,
                                methodReturnTypes,
                                classBinaryName);
                QinIrTypeRef localType = "var".equals(localVariable.typeName())
                        ? initializerType
                        : resolveType(localVariable.typeName(), packageName, importedTypes);
                caseLocals.put(localVariable.name(), localType);
                continue;
            }
            if (statement instanceof JavaAstYieldStatement yieldStatement) {
                resultType = expressionType(
                        yieldStatement.expression(),
                        packageName,
                        importedTypes,
                        caseLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstReturnStatement returnStatement) {
                resultType = expressionType(
                        returnStatement.expression(),
                        packageName,
                        importedTypes,
                        caseLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstExpressionStatement expressionStatement) {
                resultType = expressionType(
                        expressionStatement.expression(),
                        packageName,
                        importedTypes,
                        caseLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstThrowStatement throwStatement) {
                expressionType(
                        throwStatement.expression(),
                        packageName,
                        importedTypes,
                        caseLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                resultType = QinIrTypeRef.voidType();
                continue;
            }
            analyzeStatements(
                    packageName,
                    importedTypes,
                    caseLocals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName,
                    List.of(statement));
        }
        return resultType;
    }

    QinIrTypeRef staticOwnerType(
            JavaAstExpression expression,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals) {
        String qualifiedName = qualifiedName(expression);
        if (qualifiedName == null || qualifiedName.isBlank()) {
            return null;
        }
        int dot = qualifiedName.indexOf('.');
        String rootName = dot < 0 ? qualifiedName : qualifiedName.substring(0, dot);
        if (locals.containsKey(rootName) || "this".equals(rootName) || "super".equals(rootName)) {
            return null;
        }
        QinIrTypeRef ownerType = resolveType(qualifiedName, packageName, importedTypes);
        return isStaticOwnerType(ownerType) || sourceClassesByBinaryName.containsKey(ownerType.binaryName()) ? ownerType : null;
    }

    private boolean isStaticCallableOwner(
            JavaAstExpression expression,
            QinIrTypeRef ownerType,
            String packageName,
            Map<String, String> importedTypes) {
        if (expression instanceof JavaAstMemberAccessExpression memberAccess
                && staticOwnerType(memberAccess.receiver(), packageName, importedTypes, Map.of()) != null
                && sourceStaticFieldType(ownerType.binaryName(), memberAccess.propertyName()) != null) {
            return false;
        }
        return true;
    }

    private QinIrTypeRef sourceStaticFieldType(String ownerBinaryName, String fieldName) {
        return sourceFieldType(ownerBinaryName, fieldName, true);
    }

    String enclosingStaticOwner(JavaAstExpression expression) {
        return enclosingStaticOwners.get(expression);
    }

    boolean takesStaticVarargsArray(String owner, String methodName, int arity, String arrayType) {
        JavaAstClassDeclaration declaration = sourceClassesByBinaryName.get(owner);
        if (declaration == null) {
            return false;
        }
        List<JavaAstMethodDeclaration> methods = declaration.methods().stream()
                .filter(method -> method.staticMethod() && method.name().equals(methodName)).toList();
        if (methods.size() != 1 || methods.getFirst().parameters().size() != arity) {
            return false;
        }
        JavaAstParameter lastParameter = methods.getFirst().parameters().getLast();
        Map<String, String> imports = sourceImportedTypesByBinaryName.getOrDefault(owner, Map.of());
        return lastParameter.varargs() && arrayType.equals(
                resolveType(lastParameter.typeName(), packageName(owner), imports).binaryName());
    }

    boolean hasStandardToArray(String owner) {
        Class<?> type = findLoadableClass(owner);
        return type != null && (java.util.Collection.class.isAssignableFrom(type)
                || java.util.stream.Stream.class.isAssignableFrom(type));
    }

    boolean isAssignableArrayComponent(String array, String target) {
        if (Object.class.getName().equals(target) || array.equals("[L" + target + ";")
                || array.equals("[" + target)) {
            return true;
        }
        Class<?> arrayType = findLoadableClass(array);
        Class<?> targetType = findLoadableClass(target);
        return arrayType != null && targetType != null && targetType.isAssignableFrom(arrayType.getComponentType());
    }

    private QinIrTypeRef visibleSourceFieldType(String ownerBinaryName, JavaAstIdentifierExpression identifier) {
        String fieldName = identifier.name();
        QinIrTypeRef fieldType = sourceFieldType(ownerBinaryName, fieldName, false);
        if (fieldType != null) {
            return fieldType;
        }
        String current = ownerBinaryName;
        while (current != null) {
            current = sourceOuterClassByBinaryName.get(current);
            if (current == null) {
                return null;
            }
            fieldType = sourceFieldType(current, fieldName, false);
            if (fieldType != null) {
                if (sourceStaticFieldType(current, fieldName) != null) {
                    enclosingStaticOwners.put(identifier, current);
                }
                return fieldType;
            }
        }
        return null;
    }

    private QinIrTypeRef sourceFieldType(String ownerBinaryName, String fieldName, boolean requireStatic) {
        JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(ownerBinaryName);
        if (sourceClass == null) {
            return null;
        }
        Map<String, String> importedTypes = sourceImportedTypesByBinaryName.getOrDefault(ownerBinaryName, Map.of());
        for (JavaAstFieldDeclaration field : sourceClass.fields()) {
            if ((!requireStatic || field.staticField()) && field.name().equals(fieldName)) {
                return resolveType(field.typeName(), packageName(ownerBinaryName), importedTypes);
            }
        }
        return null;
    }

    String qualifiedName(JavaAstExpression expression) {
        if (expression instanceof JavaAstIdentifierExpression identifier) {
            return identifier.name();
        }
        if (expression instanceof JavaAstMemberAccessExpression memberAccess) {
            String receiverName = qualifiedName(memberAccess.receiver());
            return receiverName == null
                    ? null
                    : receiverName + "." + memberAccess.propertyName();
        }
        return null;
    }

    private List<QinIrTypeRef> expressionTypes(
            List<JavaAstExpression> expressions,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName,
            List<QinIrTypeRef> targetParameterTypes) {
        List<QinIrTypeRef> types = new ArrayList<>();
        for (int i = 0; i < expressions.size(); i++) {
            QinIrTypeRef targetParameterType = i < targetParameterTypes.size() ? targetParameterTypes.get(i) : null;
            types.add(expressionTypeWithTarget(
                    expressions.get(i),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName,
                    targetParameterType));
        }
        return types;
    }

    private QinIrTypeRef expressionTypeWithTarget(
            JavaAstExpression expression,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName,
            QinIrTypeRef targetParameterType) {
        if (expression instanceof JavaAstLambdaExpression lambdaExpression) {
            Map<String, QinIrTypeRef> lambdaLocals = new LinkedHashMap<>(locals);
            List<QinIrTypeRef> lambdaParameterTypes = lambdaParameterTypes(
                    lambdaExpression,
                    targetParameterType,
                    packageName,
                    importedTypes);
            for (int i = 0; i < lambdaExpression.parameterNames().size(); i++) {
                QinIrTypeRef parameterType = i < lambdaParameterTypes.size()
                        ? lambdaParameterTypes.get(i)
                        : QinIrTypeRef.classType(Object.class.getName());
                lambdaLocals.put(lambdaExpression.parameterNames().get(i), parameterType);
            }
            if (lambdaExpression.bodyExpression() != null) {
                expressionType(
                        lambdaExpression.bodyExpression(),
                        packageName,
                        importedTypes,
                        lambdaLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
            }
            if (!lambdaExpression.bodyStatements().isEmpty()) {
                analyzeStatements(
                        packageName,
                        importedTypes,
                        lambdaLocals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName,
                        lambdaExpression.bodyStatements());
            }
            return targetParameterType == null ? QinIrTypeRef.classType(LAMBDA_BINARY_NAME) : targetParameterType;
        }
        if (expression instanceof JavaAstMethodReferenceExpression methodReference) {
            if (locals.containsKey(methodReference.ownerName()) || fieldTypes.containsKey(methodReference.ownerName())) {
                return targetParameterType == null ? QinIrTypeRef.classType(LAMBDA_BINARY_NAME) : targetParameterType;
            }
            resolveType(methodReference.ownerName(), packageName, importedTypes);
            return targetParameterType == null ? QinIrTypeRef.classType(LAMBDA_BINARY_NAME) : targetParameterType;
        }
        if (expression instanceof JavaAstMethodCallExpression methodCall) {
            QinIrTypeRef comparatorType = staticComparatorReturnTypeWithTarget(
                    methodCall,
                    targetParameterType,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            if (comparatorType != null) {
                return comparatorType;
            }
        }
        return expressionType(
                expression,
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
    }

    private QinIrTypeRef lambdaBodyExpressionType(
            JavaAstExpression expression,
            QinIrTypeRef targetParameterType,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (!(expression instanceof JavaAstLambdaExpression lambdaExpression)
                || (lambdaExpression.bodyExpression() == null && lambdaExpression.bodyStatements().isEmpty())) {
            return null;
        }
        Map<String, QinIrTypeRef> lambdaLocals = new LinkedHashMap<>(locals);
        List<QinIrTypeRef> lambdaParameterTypes = lambdaParameterTypes(
                lambdaExpression,
                targetParameterType,
                packageName,
                importedTypes);
        for (int i = 0; i < lambdaExpression.parameterNames().size(); i++) {
            QinIrTypeRef parameterType = i < lambdaParameterTypes.size()
                    ? lambdaParameterTypes.get(i)
                    : QinIrTypeRef.classType(Object.class.getName());
            lambdaLocals.put(lambdaExpression.parameterNames().get(i), parameterType);
        }
        if (lambdaExpression.bodyExpression() == null) {
            return blockResultExpressionType(
                    lambdaExpression.bodyStatements(),
                    packageName,
                    importedTypes,
                    lambdaLocals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        return expressionType(
                lambdaExpression.bodyExpression(),
                packageName,
                importedTypes,
                lambdaLocals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
    }

    private QinIrTypeRef blockResultExpressionType(
            List<JavaAstStatement> statements,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> inheritedLocals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        Map<String, QinIrTypeRef> locals = new LinkedHashMap<>(inheritedLocals);
        QinIrTypeRef result = null;
        for (JavaAstStatement statement : statements) {
            if (statement instanceof JavaAstLocalVariableDeclaration localVariable) {
                QinIrTypeRef initializerType = localVariable.initializer() == null
                        ? null
                        : expressionType(
                                localVariable.initializer(),
                                packageName,
                                importedTypes,
                                locals,
                                fieldTypes,
                                methodReturnTypes,
                                classBinaryName);
                QinIrTypeRef localType = "var".equals(localVariable.typeName())
                        ? initializerType
                        : resolveType(localVariable.typeName(), packageName, importedTypes);
                locals.put(localVariable.name(), localType);
                continue;
            }
            if (statement instanceof JavaAstReturnStatement returnStatement) {
                result = expressionType(
                        returnStatement.expression(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstYieldStatement yieldStatement) {
                result = expressionType(
                        yieldStatement.expression(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstExpressionStatement expressionStatement) {
                result = expressionType(
                        expressionStatement.expression(),
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName);
                continue;
            }
            analyzeStatements(
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName,
                    List.of(statement));
        }
        return result;
    }

    private QinIrTypeRef streamMapReturnTypeFromLambdaBody(
            QinIrTypeRef receiverType,
            JavaAstMethodCallExpression methodCall,
            List<QinIrTypeRef> targetParameterTypes,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (!("map".equals(methodCall.methodName()) || "flatMap".equals(methodCall.methodName()))
                || methodCall.arguments().size() != 1
                || !"java.util.stream.Stream".equals(receiverType.binaryName())
                || !methodCall.typeArgumentNames().isEmpty()
                || targetParameterTypes.isEmpty()) {
            return null;
        }
        QinIrTypeRef mappedType = lambdaBodyExpressionType(
                methodCall.arguments().get(0),
                targetParameterTypes.get(0),
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (mappedType == null) {
            mappedType = methodReferenceReturnType(
                    methodCall.arguments().get(0),
                    targetParameterTypes.get(0),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (mappedType == null) {
            return null;
        }
        if ("flatMap".equals(methodCall.methodName())) {
            if (!"java.util.stream.Stream".equals(mappedType.binaryName())
                    || mappedType.typeArguments().isEmpty()) {
                return null;
            }
            return QinIrTypeRef.classType("java.util.stream.Stream", List.of(mappedType.typeArguments().get(0)));
        }
        return QinIrTypeRef.classType("java.util.stream.Stream", List.of(mappedType));
    }

    private QinIrTypeRef methodReferenceReturnType(
            JavaAstExpression expression,
            QinIrTypeRef targetParameterType,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (!(expression instanceof JavaAstMethodReferenceExpression methodReference)
                || targetParameterType == null) {
            return null;
        }
        if ("java.util.function.Function".equals(targetParameterType.binaryName())
                && targetParameterType.typeArguments().size() >= 1) {
            return functionMethodReferenceReturnType(
                    methodReference,
                    targetParameterType.typeArguments().get(0),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if ("java.util.function.Predicate".equals(targetParameterType.binaryName())) {
            return QinIrTypeRef.booleanType();
        }
        return null;
    }

    private QinIrTypeRef functionMethodReferenceReturnType(
            JavaAstMethodReferenceExpression methodReference,
            QinIrTypeRef inputType,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if ("new".equals(methodReference.methodName())) {
            return resolveType(methodReference.ownerName(), packageName, importedTypes);
        }
        QinIrTypeRef ownerType = locals.get(methodReference.ownerName());
        if (ownerType == null) {
            ownerType = fieldTypes.get(methodReference.ownerName());
        }
        if (ownerType == null && "this".equals(methodReference.ownerName())) {
            ownerType = QinIrTypeRef.classType(classBinaryName);
        }
        if (ownerType == null) {
            ownerType = methodReferenceOwnerExpressionType(
                    methodReference.ownerName(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (ownerType != null) {
            return resolveInstanceMethodReturnType(
                    ownerType,
                    methodReference.methodName(),
                    List.of(inputType),
                    List.of(),
                    packageName,
                    importedTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        ownerType = resolveType(methodReference.ownerName(), packageName, importedTypes);
        QinIrTypeRef staticReturnType = staticMethodReferenceReturnType(
                ownerType,
                methodReference.methodName(),
                List.of(inputType));
        if (staticReturnType != null) {
            return staticReturnType;
        }
        return resolveInstanceMethodReturnType(
                ownerType,
                methodReference.methodName(),
                List.of(),
                List.of(),
                packageName,
                importedTypes,
                methodReturnTypes,
                classBinaryName);
    }

    private QinIrTypeRef staticMethodReferenceReturnType(
            QinIrTypeRef ownerType,
            String methodName,
            List<QinIrTypeRef> argumentTypes) {
        if (ownerType == null || ownerType.binaryName() == null) {
            return null;
        }
        try {
            return resolveStaticMethodReturnType(ownerType.binaryName(), methodName, argumentTypes);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private QinIrTypeRef staticComparatorReturnType(
            QinIrTypeRef ownerType,
            JavaAstMethodCallExpression methodCall,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (ownerType == null
                || !"java.util.Comparator".equals(ownerType.binaryName())
                || methodCall.arguments().size() != 1
                || !("comparing".equals(methodCall.methodName())
                || "comparingInt".equals(methodCall.methodName()))) {
            return null;
        }
        JavaAstExpression keyExtractor = methodCall.arguments().get(0);
        QinIrTypeRef comparedType = methodReferenceOwnerComparedType(
                keyExtractor,
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (comparedType == null) {
            comparedType = explicitLambdaComparedType(
                    keyExtractor,
                    packageName,
                    importedTypes);
        }
        return comparedType == null
                ? null
                : QinIrTypeRef.classType("java.util.Comparator", List.of(comparedType));
    }

    private QinIrTypeRef explicitLambdaComparedType(
            JavaAstExpression expression,
            String packageName,
            Map<String, String> importedTypes) {
        if (!(expression instanceof JavaAstLambdaExpression lambdaExpression)
                || lambdaExpression.parameterTypeNames().isEmpty()) {
            return null;
        }
        return resolveType(lambdaExpression.parameterTypeNames().get(0), packageName, importedTypes);
    }

    private QinIrTypeRef staticComparatorReturnTypeWithTarget(
            JavaAstMethodCallExpression methodCall,
            QinIrTypeRef targetParameterType,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (targetParameterType == null
                || !"java.util.Comparator".equals(targetParameterType.binaryName())
                || targetParameterType.typeArguments().isEmpty()
                || methodCall.arguments().size() != 1
                || !("comparing".equals(methodCall.methodName())
                || "comparingInt".equals(methodCall.methodName()))) {
            return null;
        }
        QinIrTypeRef ownerType = staticOwnerType(methodCall.receiver(), packageName, importedTypes, locals);
        if (ownerType == null
                || !"java.util.Comparator".equals(ownerType.binaryName())
                || !isStaticCallableOwner(methodCall.receiver(), ownerType, packageName, importedTypes)) {
            return null;
        }
        QinIrTypeRef comparedType = targetParameterType.typeArguments().get(0);
        QinIrTypeRef keyExtractorTarget = "comparingInt".equals(methodCall.methodName())
                ? functionalTargetType("java.util.function.ToIntFunction", List.of(comparedType))
                : functionalTargetType(
                        "java.util.function.Function",
                        List.of(comparedType, QinIrTypeRef.classType(Object.class.getName())));
        expressionTypeWithTarget(
                methodCall.arguments().get(0),
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName,
                keyExtractorTarget);
        return targetParameterType;
    }

    private QinIrTypeRef staticCollectorsReturnType(
            QinIrTypeRef ownerType,
            JavaAstMethodCallExpression methodCall,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (ownerType == null
                || !"java.util.stream.Collectors".equals(ownerType.binaryName())) {
            return null;
        }
        if ("collectingAndThen".equals(methodCall.methodName()) && methodCall.arguments().size() == 2) {
            return collectorsCollectingAndThenReturnType(
                    methodCall,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (!"toMap".equals(methodCall.methodName()) || methodCall.arguments().size() < 2) {
            return null;
        }
        return QinIrTypeRef.classType("java.util.stream.Collector", List.of(
                QinIrTypeRef.classType(Object.class.getName()),
                QinIrTypeRef.classType(Object.class.getName()),
                QinIrTypeRef.classType("java.util.Map", List.of(
                        QinIrTypeRef.classType(Object.class.getName()),
                        QinIrTypeRef.classType(Object.class.getName())))));
    }

    private QinIrTypeRef collectorsCollectingAndThenReturnType(
            JavaAstMethodCallExpression methodCall,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        QinIrTypeRef downstreamType = expressionType(
                methodCall.arguments().get(0),
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (!"java.util.stream.Collector".equals(downstreamType.binaryName())
                || downstreamType.typeArguments().size() < 3) {
            return null;
        }
        QinIrTypeRef downstreamReturnType = downstreamType.typeArguments().get(2);
        QinIrTypeRef finisherTarget = functionalTargetType(
                "java.util.function.Function",
                List.of(downstreamReturnType, QinIrTypeRef.classType(Object.class.getName())));
        QinIrTypeRef finisherReturnType = lambdaBodyExpressionType(
                methodCall.arguments().get(1),
                finisherTarget,
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (finisherReturnType == null) {
            finisherReturnType = methodReferenceReturnType(
                    methodCall.arguments().get(1),
                    finisherTarget,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (finisherReturnType == null) {
            finisherReturnType = QinIrTypeRef.classType(Object.class.getName());
        }
        return QinIrTypeRef.classType("java.util.stream.Collector", List.of(
                downstreamType.typeArguments().get(0),
                downstreamType.typeArguments().get(1),
                finisherReturnType));
    }

    private QinIrTypeRef collectorReturnTypeFromStream(
            QinIrTypeRef streamType,
            JavaAstExpression collectorExpression,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (!"java.util.stream.Stream".equals(streamType.binaryName())
                || streamType.typeArguments().isEmpty()
                || !(collectorExpression instanceof JavaAstMethodCallExpression methodCall)) {
            return null;
        }
        QinIrTypeRef ownerType = staticOwnerType(methodCall.receiver(), packageName, importedTypes, locals);
        if (ownerType == null || !"java.util.stream.Collectors".equals(ownerType.binaryName())) {
            return null;
        }
        if ("toMap".equals(methodCall.methodName()) && methodCall.arguments().size() >= 2) {
            return collectorsToMapReturnTypeFromStream(
                    streamType,
                    methodCall,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if ("groupingBy".equals(methodCall.methodName()) && !methodCall.arguments().isEmpty()) {
            return collectorsGroupingByReturnTypeFromStream(
                    streamType,
                    methodCall,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        return null;
    }

    private QinIrTypeRef collectorsToMapReturnTypeFromStream(
            QinIrTypeRef streamType,
            JavaAstMethodCallExpression methodCall,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        QinIrTypeRef elementType = streamType.typeArguments().get(0);
        QinIrTypeRef keyExtractorTarget = functionalTargetType(
                "java.util.function.Function",
                List.of(elementType, QinIrTypeRef.classType(Object.class.getName())));
        QinIrTypeRef valueExtractorTarget = functionalTargetType(
                "java.util.function.Function",
                List.of(elementType, QinIrTypeRef.classType(Object.class.getName())));
        QinIrTypeRef keyType = lambdaBodyExpressionType(
                methodCall.arguments().get(0),
                keyExtractorTarget,
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        QinIrTypeRef valueType = lambdaBodyExpressionType(
                methodCall.arguments().get(1),
                valueExtractorTarget,
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (keyType == null) {
            keyType = methodReferenceReturnType(
                    methodCall.arguments().get(0),
                    keyExtractorTarget,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (valueType == null) {
            valueType = methodReferenceReturnType(
                    methodCall.arguments().get(1),
                    valueExtractorTarget,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (valueType == null) {
            valueType = functionIdentityReturnType(
                    methodCall.arguments().get(1),
                    elementType,
                    packageName,
                    importedTypes,
                    locals);
        }
        if (keyType == null) {
            keyType = QinIrTypeRef.classType(Object.class.getName());
        }
        if (valueType == null) {
            valueType = QinIrTypeRef.classType(Object.class.getName());
        }
        return QinIrTypeRef.classType("java.util.Map", List.of(keyType, valueType));
    }

    private QinIrTypeRef collectorsGroupingByReturnTypeFromStream(
            QinIrTypeRef streamType,
            JavaAstMethodCallExpression methodCall,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        QinIrTypeRef elementType = streamType.typeArguments().get(0);
        QinIrTypeRef classifierTarget = functionalTargetType(
                "java.util.function.Function",
                List.of(elementType, QinIrTypeRef.classType(Object.class.getName())));
        QinIrTypeRef keyType = lambdaBodyExpressionType(
                methodCall.arguments().get(0),
                classifierTarget,
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (keyType == null) {
            keyType = methodReferenceReturnType(
                    methodCall.arguments().get(0),
                    classifierTarget,
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (keyType == null) {
            keyType = QinIrTypeRef.classType(Object.class.getName());
        }
        return QinIrTypeRef.classType("java.util.Map", List.of(
                keyType,
                QinIrTypeRef.classType("java.util.List", List.of(elementType))));
    }

    private QinIrTypeRef functionIdentityReturnType(
            JavaAstExpression expression,
            QinIrTypeRef elementType,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals) {
        if (!(expression instanceof JavaAstMethodCallExpression methodCall)
                || !"identity".equals(methodCall.methodName())
                || !methodCall.arguments().isEmpty()) {
            return null;
        }
        QinIrTypeRef ownerType = staticOwnerType(methodCall.receiver(), packageName, importedTypes, locals);
        if (ownerType == null || !"java.util.function.Function".equals(ownerType.binaryName())) {
            return null;
        }
        return elementType;
    }

    private QinIrTypeRef methodReferenceOwnerComparedType(
            JavaAstExpression expression,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        if (!(expression instanceof JavaAstMethodReferenceExpression methodReference)) {
            return null;
        }
        QinIrTypeRef ownerType = locals.get(methodReference.ownerName());
        if (ownerType == null) {
            ownerType = fieldTypes.get(methodReference.ownerName());
        }
        if (ownerType == null && "this".equals(methodReference.ownerName())) {
            ownerType = QinIrTypeRef.classType(classBinaryName);
        }
        if (ownerType == null) {
            ownerType = methodReferenceOwnerExpressionType(
                    methodReference.ownerName(),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
        }
        if (ownerType != null) {
            return null;
        }
        return resolveType(methodReference.ownerName(), packageName, importedTypes);
    }

    private QinIrTypeRef methodReferenceOwnerExpressionType(
            String ownerName,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        String trimmed = ownerName == null ? "" : ownerName.trim();
        if (!trimmed.endsWith("()")) {
            return null;
        }
        String callText = trimmed.substring(0, trimmed.length() - 2);
        int dot = callText.lastIndexOf('.');
        if (dot <= 0 || dot == callText.length() - 1) {
            return null;
        }
        QinIrTypeRef receiverType = methodReferenceSimpleOwnerType(
                callText.substring(0, dot),
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (receiverType == null) {
            return null;
        }
        return resolveInstanceMethodReturnType(
                receiverType,
                callText.substring(dot + 1),
                List.of(),
                List.of(),
                packageName,
                importedTypes,
                methodReturnTypes,
                classBinaryName);
    }

    private QinIrTypeRef methodReferenceSimpleOwnerType(
            String ownerText,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        String trimmed = ownerText == null ? "" : ownerText.trim();
        if (trimmed.isBlank()) {
            return null;
        }
        if ("this".equals(trimmed)) {
            return QinIrTypeRef.classType(classBinaryName);
        }
        QinIrTypeRef localType = locals.get(trimmed);
        if (localType != null) {
            return localType;
        }
        QinIrTypeRef fieldType = fieldTypes.get(trimmed);
        if (fieldType != null) {
            return fieldType;
        }
        QinIrTypeRef callType = methodReferenceOwnerExpressionType(
                trimmed,
                packageName,
                importedTypes,
                locals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        if (callType != null) {
            return callType;
        }
        int dot = trimmed.lastIndexOf('.');
        if (dot > 0 && dot < trimmed.length() - 1) {
            QinIrTypeRef receiverType = methodReferenceSimpleOwnerType(
                    trimmed.substring(0, dot),
                    packageName,
                    importedTypes,
                    locals,
                    fieldTypes,
                    methodReturnTypes,
                    classBinaryName);
            if (receiverType != null) {
                return resolveInstanceFieldType(receiverType, trimmed.substring(dot + 1), classBinaryName, importedTypes);
            }
        }
        return null;
    }

    private void analyzeStatements(
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> inheritedLocals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName,
            List<JavaAstStatement> statements) {
        Map<String, QinIrTypeRef> locals = new LinkedHashMap<>(inheritedLocals);
        for (JavaAstStatement statement : statements) {
            if (statement instanceof JavaAstLocalVariableDeclaration localVariable) {
                QinIrTypeRef initializerType = localVariable.initializer() == null
                        ? null
                        : expressionType(
                                localVariable.initializer(),
                                packageName,
                                importedTypes,
                                locals,
                                fieldTypes,
                                methodReturnTypes,
                                classBinaryName);
                QinIrTypeRef localType = "var".equals(localVariable.typeName())
                        ? initializerType
                        : resolveType(localVariable.typeName(), packageName, importedTypes);
                locals.put(localVariable.name(), localType);
                continue;
            }
            if (statement instanceof JavaAstReturnStatement returnStatement) {
                expressionType(returnStatement.expression(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstExpressionStatement expressionStatement) {
                expressionType(expressionStatement.expression(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                        classBinaryName);
                continue;
            }
            if (statement instanceof JavaAstDoWhileStatement doWhileStatement) {
                analyzeDoWhileStatement(packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName,
                        doWhileStatement);
                continue;
            }
            if (statement instanceof JavaAstForStatement forStatement) {
                analyzeForStatement(packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName,
                        forStatement);
                continue;
            }
            if (statement instanceof JavaAstEnhancedForStatement enhancedForStatement) {
                analyzeEnhancedForStatement(
                        packageName,
                        importedTypes,
                        locals,
                        fieldTypes,
                        methodReturnTypes,
                        classBinaryName,
                        enhancedForStatement);
                continue;
            }
            if (statement instanceof JavaAstIfStatement ifStatement) {
                expressionType(ifStatement.test(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                        classBinaryName);
                Boolean constantTest = constantBooleanValue(ifStatement.test());
                if (Boolean.TRUE.equals(constantTest)) {
                    Map<String, QinIrTypeRef> consequentLocals = new LinkedHashMap<>(locals);
                    addPositiveInstanceofPatternLocals(ifStatement.test(), packageName, importedTypes, consequentLocals);
                    analyzeStatements(packageName, importedTypes, consequentLocals, fieldTypes, methodReturnTypes,
                            classBinaryName, ifStatement.consequentStatements());
                    locals.putAll(consequentLocals);
                    continue;
                }
                if (Boolean.FALSE.equals(constantTest)) {
                    analyzeStatements(packageName, importedTypes, new LinkedHashMap<>(locals), fieldTypes, methodReturnTypes,
                            classBinaryName, ifStatement.alternateStatements());
                    continue;
                }
                Map<String, QinIrTypeRef> consequentLocals = new LinkedHashMap<>(locals);
                Map<String, QinIrTypeRef> alternateLocals = new LinkedHashMap<>(locals);
                addInstanceofPatternLocals(
                        ifStatement.test(),
                        packageName,
                        importedTypes,
                        consequentLocals,
                        alternateLocals);
                analyzeStatements(packageName, importedTypes, consequentLocals, fieldTypes, methodReturnTypes, classBinaryName,
                        ifStatement.consequentStatements());
                analyzeStatements(packageName, importedTypes, alternateLocals, fieldTypes, methodReturnTypes, classBinaryName,
                        ifStatement.alternateStatements());
                addIfFallthroughPatternLocals(ifStatement, packageName, importedTypes, locals);
                continue;
            }
            if (statement instanceof JavaAstWhileStatement whileStatement) {
                expressionType(whileStatement.test(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                        classBinaryName);
                Map<String, QinIrTypeRef> bodyLocals = new LinkedHashMap<>(locals);
                addPositiveInstanceofPatternLocals(whileStatement.test(), packageName, importedTypes, bodyLocals);
                analyzeStatements(packageName, importedTypes, bodyLocals, fieldTypes, methodReturnTypes, classBinaryName,
                        whileStatement.bodyStatements());
            }
        }
    }

    private Boolean constantBooleanValue(JavaAstExpression expression) {
        if (expression instanceof JavaAstBooleanLiteral booleanLiteral) {
            return booleanLiteral.value();
        }
        if (expression instanceof JavaAstIdentifierExpression identifierExpression) {
            if ("true".equals(identifierExpression.name())) {
                return true;
            }
            if ("false".equals(identifierExpression.name())) {
                return false;
            }
        }
        if (expression instanceof JavaAstUnaryExpression unaryExpression && "!".equals(unaryExpression.operator())) {
            Boolean operandValue = constantBooleanValue(unaryExpression.operand());
            return operandValue == null ? null : !operandValue;
        }
        return null;
    }

    private void addInstanceofPatternLocals(
            JavaAstExpression test,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> consequentLocals,
            Map<String, QinIrTypeRef> alternateLocals) {
        if (test instanceof JavaAstInstanceofPatternExpression pattern) {
            consequentLocals.put(
                    pattern.variableName(),
                    resolveType(pattern.typeName(), packageName, importedTypes));
            return;
        }
        if (test instanceof JavaAstUnaryExpression unaryExpression && "!".equals(unaryExpression.operator())) {
            addInstanceofPatternLocals(
                    unaryExpression.operand(),
                    packageName,
                    importedTypes,
                    alternateLocals,
                    consequentLocals);
            return;
        }
        if (test instanceof JavaAstBinaryExpression binaryExpression) {
            if ("&&".equals(binaryExpression.operator())) {
                addInstanceofPatternLocals(
                        binaryExpression.left(),
                        packageName,
                        importedTypes,
                        consequentLocals,
                        new LinkedHashMap<>(alternateLocals));
                addInstanceofPatternLocals(
                        binaryExpression.right(),
                        packageName,
                        importedTypes,
                        consequentLocals,
                        new LinkedHashMap<>(alternateLocals));
                return;
            }
            if ("||".equals(binaryExpression.operator())) {
                addInstanceofPatternLocals(
                        binaryExpression.left(),
                        packageName,
                        importedTypes,
                        new LinkedHashMap<>(consequentLocals),
                        alternateLocals);
                addInstanceofPatternLocals(
                        binaryExpression.right(),
                        packageName,
                        importedTypes,
                        new LinkedHashMap<>(consequentLocals),
                        alternateLocals);
            }
        }
    }

    private void addPositiveInstanceofPatternLocals(
            JavaAstExpression test,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals) {
        if (test instanceof JavaAstInstanceofPatternExpression pattern) {
            locals.put(pattern.variableName(), resolveType(pattern.typeName(), packageName, importedTypes));
            return;
        }
        if (test instanceof JavaAstBinaryExpression binaryExpression && "&&".equals(binaryExpression.operator())) {
            addPositiveInstanceofPatternLocals(binaryExpression.left(), packageName, importedTypes, locals);
            addPositiveInstanceofPatternLocals(binaryExpression.right(), packageName, importedTypes, locals);
        }
    }

    private void addNegativeInstanceofPatternLocals(
            JavaAstExpression test,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals) {
        addInstanceofPatternLocals(
                test,
                packageName,
                importedTypes,
                new LinkedHashMap<>(locals),
                locals);
    }

    void addIfFallthroughPatternLocals(
            JavaAstIfStatement statement,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals) {
        boolean consequentExits = statementsEndAbruptly(statement.consequentStatements());
        boolean alternateExits = statementsEndAbruptly(statement.alternateStatements());
        if (consequentExits && !alternateExits) {
            addNegativeInstanceofPatternLocals(statement.test(), packageName, importedTypes, locals);
        } else if (alternateExits && !consequentExits) {
            addInstanceofPatternLocals(statement.test(), packageName, importedTypes, locals, new LinkedHashMap<>());
        }
    }

    private boolean statementsEndAbruptly(List<JavaAstStatement> statements) {
        if (statements.isEmpty()) {
            return false;
        }
        return switch (statements.getLast()) {
            case JavaAstReturnStatement ignored -> true;
            case JavaAstThrowStatement ignored -> true;
            case JavaAstIfStatement nested -> statementsEndAbruptly(nested.consequentStatements())
                    && statementsEndAbruptly(nested.alternateStatements());
            default -> false;
        };
    }

    private void analyzeDoWhileStatement(
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> locals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName,
            JavaAstDoWhileStatement doWhileStatement) {
        analyzeStatements(packageName, importedTypes, locals, fieldTypes, methodReturnTypes, classBinaryName,
                doWhileStatement.bodyStatements());
        expressionType(doWhileStatement.test(), packageName, importedTypes, locals, fieldTypes, methodReturnTypes,
                classBinaryName);
    }

    private void analyzeForStatement(
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> inheritedLocals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName,
            JavaAstForStatement forStatement) {
        Map<String, QinIrTypeRef> scopedLocals = new LinkedHashMap<>(inheritedLocals);
        for (JavaAstStatement initializer : forStatement.initializerStatements()) {
            if (initializer instanceof JavaAstLocalVariableDeclaration localVariable) {
                QinIrTypeRef initializerType = localVariable.initializer() == null
                        ? null
                        : expressionType(
                                localVariable.initializer(),
                                packageName,
                                importedTypes,
                                scopedLocals,
                                fieldTypes,
                                methodReturnTypes,
                                classBinaryName);
                QinIrTypeRef localType = "var".equals(localVariable.typeName())
                        ? initializerType
                        : resolveType(localVariable.typeName(), packageName, importedTypes);
                scopedLocals.put(localVariable.name(), localType);
                continue;
            }
            if (initializer instanceof JavaAstExpressionStatement expressionStatement) {
                expressionType(expressionStatement.expression(), packageName, importedTypes, scopedLocals, fieldTypes,
                        methodReturnTypes, classBinaryName);
            }
        }
        expressionType(forStatement.test(), packageName, importedTypes, scopedLocals, fieldTypes, methodReturnTypes,
                classBinaryName);
        for (JavaAstExpression updateExpression : forStatement.updateExpressions()) {
            expressionType(updateExpression, packageName, importedTypes, scopedLocals, fieldTypes, methodReturnTypes,
                    classBinaryName);
        }
        analyzeStatements(packageName, importedTypes, scopedLocals, fieldTypes, methodReturnTypes, classBinaryName,
                forStatement.bodyStatements());
    }

    private void analyzeEnhancedForStatement(
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> inheritedLocals,
            Map<String, QinIrTypeRef> fieldTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName,
            JavaAstEnhancedForStatement enhancedForStatement) {
        QinIrTypeRef iterableType = expressionType(
                enhancedForStatement.iterableExpression(),
                packageName,
                importedTypes,
                inheritedLocals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName);
        Map<String, QinIrTypeRef> scopedLocals = new LinkedHashMap<>(inheritedLocals);
        QinIrTypeRef variableType = "var".equals(enhancedForStatement.variableTypeName())
                ? enhancedForElementType(iterableType)
                : resolveType(enhancedForStatement.variableTypeName(), packageName, importedTypes);
        scopedLocals.put(
                enhancedForStatement.variableName(),
                variableType);
        analyzeStatements(
                packageName,
                importedTypes,
                scopedLocals,
                fieldTypes,
                methodReturnTypes,
                classBinaryName,
                enhancedForStatement.bodyStatements());
    }

    private QinIrTypeRef binaryExpressionType(String operator, QinIrTypeRef left, QinIrTypeRef right) {
        if ("&&".equals(operator) || "||".equals(operator)) {
            return QinIrTypeRef.booleanType();
        }
        if ("<".equals(operator)
                || ">".equals(operator)
                || "<=".equals(operator)
                || ">=".equals(operator)
                || "==".equals(operator)
                || "!=".equals(operator)) {
            return QinIrTypeRef.booleanType();
        }
        if ("+".equals(operator) && (left.kind() == QinIrTypeKind.STRING || right.kind() == QinIrTypeKind.STRING)) {
            return QinIrTypeRef.stringType();
        }
        if (left.kind() == QinIrTypeKind.DOUBLE || right.kind() == QinIrTypeKind.DOUBLE) {
            return QinIrTypeRef.doubleType();
        }
        if (left.kind() == QinIrTypeKind.INT && right.kind() == QinIrTypeKind.INT) {
            return QinIrTypeRef.intType();
        }
        return left;
    }

    private QinIrTypeRef enhancedForElementType(QinIrTypeRef iterableType) {
        if (iterableType.kind() != QinIrTypeKind.CLASS) {
            throw new IllegalArgumentException("Cannot infer enhanced-for var element type from " + iterableType);
        }
        if (isArrayBinaryName(iterableType.binaryName())) {
            QinIrTypeRef elementType = arrayElementType(iterableType.binaryName());
            if (elementType == null) {
                throw new IllegalArgumentException("Cannot infer array element type from " + iterableType.binaryName());
            }
            return elementType;
        }
        boolean knownIterable = switch (iterableType.binaryName()) {
            case "java.lang.Iterable",
                    "java.util.Collection",
                    "java.util.List",
                    "java.util.ArrayList",
                    "java.util.Set",
                    "java.util.HashSet",
                    "java.util.LinkedHashSet" -> true;
            default -> false;
        };
        if (!knownIterable) {
            throw new IllegalArgumentException("Cannot infer enhanced-for var element type from " + iterableType);
        }
        if (iterableType.typeArguments().isEmpty()) {
            return QinIrTypeRef.classType(Object.class.getName());
        }
        return iterableType.typeArguments().get(0);
    }

    private QinIrTypeRef conditionalExpressionType(QinIrTypeRef consequent, QinIrTypeRef alternate) {
        if (consequent.equals(alternate)) {
            return consequent;
        }
        if (isNullType(consequent) && alternate.kind() == QinIrTypeKind.CLASS) {
            return alternate;
        }
        if (isNullType(alternate) && consequent.kind() == QinIrTypeKind.CLASS) {
            return consequent;
        }
        if (consequent.kind() == QinIrTypeKind.DOUBLE || alternate.kind() == QinIrTypeKind.DOUBLE) {
            return QinIrTypeRef.doubleType();
        }
        if (consequent.kind() == QinIrTypeKind.INT && alternate.kind() == QinIrTypeKind.INT) {
            return QinIrTypeRef.intType();
        }
        if (consequent.kind() == QinIrTypeKind.VOID || alternate.kind() == QinIrTypeKind.VOID) {
            return QinIrTypeRef.voidType();
        }
        return QinIrTypeRef.classType(Object.class.getName());
    }

    private boolean isNullType(QinIrTypeRef type) {
        return type.kind() == QinIrTypeKind.CLASS && NULL_BINARY_NAME.equals(type.binaryName());
    }

    private QinIrTypeRef resolveStaticMethodReturnType(
            String ownerBinaryName,
            String methodName,
            List<QinIrTypeRef> argumentTypes) {
        if ("com.github.benmanes.caffeine.cache.Caffeine".equals(ownerBinaryName)
                && "newBuilder".equals(methodName)
                && argumentTypes.isEmpty()) {
            return QinIrTypeRef.classType(
                    "com.github.benmanes.caffeine.cache.Caffeine",
                    List.of(
                            QinIrTypeRef.classType(Object.class.getName()),
                            QinIrTypeRef.classType(Object.class.getName())));
        }
        if ("java.util.List".equals(ownerBinaryName)
                && "copyOf".equals(methodName)
                && argumentTypes.size() == 1) {
            QinIrTypeRef argumentType = argumentTypes.get(0);
            QinIrTypeRef elementType = argumentType.typeArguments().isEmpty()
                    ? QinIrTypeRef.classType(Object.class.getName())
                    : argumentType.typeArguments().get(0);
            return QinIrTypeRef.classType("java.util.List", List.of(elementType));
        }
        if ("java.util.Set".equals(ownerBinaryName)
                && "copyOf".equals(methodName)
                && argumentTypes.size() == 1) {
            QinIrTypeRef argumentType = argumentTypes.get(0);
            QinIrTypeRef elementType = argumentType.typeArguments().isEmpty()
                    ? QinIrTypeRef.classType(Object.class.getName())
                    : argumentType.typeArguments().get(0);
            return QinIrTypeRef.classType("java.util.Set", List.of(elementType));
        }
        if ("java.util.stream.IntStream".equals(ownerBinaryName)
                && "of".equals(methodName)
                && !argumentTypes.isEmpty()) {
            return QinIrTypeRef.classType("java.util.stream.IntStream");
        }
        JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(ownerBinaryName);
        if (sourceClass != null) {
            Map<String, String> importedTypes = sourceImportedTypesByBinaryName.getOrDefault(ownerBinaryName, Map.of());
            for (JavaAstMethodDeclaration method : sourceClass.methods()) {
                if (method.name().equals(methodName) && method.parameters().size() == argumentTypes.size()) {
                    return resolveType(method.returnTypeName(), packageName(ownerBinaryName), importedTypes);
                }
            }
        }
        try {
            Class<?> ownerClass = loadClass(ownerBinaryName);
            Method matched = null;
            int matchedScore = Integer.MAX_VALUE;
            for (Method method : ownerClass.getMethods()) {
                if (!method.getName().equals(methodName)
                        || !Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                int score = methodParameterScore(method, argumentTypes);
                if (score < 0) {
                    continue;
                }
                if (matched != null) {
                    if (score > matchedScore) {
                        continue;
                    }
                    if (score == matchedScore) {
                        Class<?> selectedReturnType = moreSpecificReturnType(
                                matched.getReturnType(),
                                method.getReturnType(),
                                ownerBinaryName,
                                methodName,
                                argumentTypes.size());
                        if (!Objects.equals(selectedReturnType, matched.getReturnType())) {
                            matched = method;
                        }
                        continue;
                    }
                }
                matched = method;
                matchedScore = score;
            }
            if (matched == null) {
                throw new IllegalArgumentException("Unknown Java static method: "
                        + ownerBinaryName + "." + methodName + "/" + argumentTypes.size());
            }
            return typeRefFromType(
                    matched.getGenericReturnType(),
                    methodTypeBindings(matched, argumentTypes),
                    new HashSet<>());
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unknown Java static method owner: " + ownerBinaryName, e);
        }
    }

    private int methodParameterScore(Method method, List<QinIrTypeRef> argumentTypes) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        if (!method.isVarArgs()) {
            if (parameterTypes.length != argumentTypes.size()) {
                return -1;
            }
            return methodParameterScore(parameterTypes, argumentTypes);
        }
        int fixedParameterCount = parameterTypes.length - 1;
        if (argumentTypes.size() < fixedParameterCount) {
            return -1;
        }
        int score = 20;
        for (int i = 0; i < fixedParameterCount; i++) {
            int parameterScore = methodParameterScore(parameterTypes[i], argumentTypes.get(i));
            if (parameterScore < 0) {
                return -1;
            }
            score += parameterScore;
        }
        Class<?> varargArrayType = parameterTypes[parameterTypes.length - 1];
        Class<?> varargComponentType = varargArrayType.getComponentType();
        if (varargComponentType == null) {
            return -1;
        }
        for (int i = fixedParameterCount; i < argumentTypes.size(); i++) {
            int parameterScore = methodParameterScore(varargComponentType, argumentTypes.get(i));
            if (parameterScore < 0) {
                return -1;
            }
            score += parameterScore + 1;
        }
        return score;
    }

    private int methodParameterScore(Class<?>[] parameterTypes, List<QinIrTypeRef> argumentTypes) {
        int score = 0;
        for (int i = 0; i < parameterTypes.length; i++) {
            int parameterScore = methodParameterScore(parameterTypes[i], argumentTypes.get(i));
            if (parameterScore < 0) {
                return -1;
            }
            score += parameterScore;
        }
        return score;
    }

    private int methodParameterScore(Class<?> parameterType, QinIrTypeRef argumentType) {
        return switch (argumentType.kind()) {
            case BOOLEAN -> parameterType == boolean.class || parameterType == Boolean.class
                    ? 0
                    : assignableObjectScore(parameterType, Boolean.class);
            case INT -> intParameterScore(parameterType);
            case DOUBLE -> doubleParameterScore(parameterType);
            case STRING -> parameterType == String.class
                    ? 0
                    : assignableObjectScore(parameterType, String.class);
            case CLASS -> classParameterScore(parameterType, argumentType.binaryName());
            case VOID -> -1;
        };
    }

    private int intParameterScore(Class<?> parameterType) {
        if (parameterType == int.class || parameterType == Integer.class) {
            return 0;
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return 1;
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return 2;
        }
        if (parameterType == double.class || parameterType == Double.class) {
            return 3;
        }
        if (parameterType == short.class || parameterType == Short.class
                || parameterType == byte.class || parameterType == Byte.class
                || parameterType == char.class || parameterType == Character.class) {
            return 4;
        }
        return assignableObjectScore(parameterType, Integer.class);
    }

    private int doubleParameterScore(Class<?> parameterType) {
        if (parameterType == double.class || parameterType == Double.class) {
            return 0;
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return 1;
        }
        return assignableObjectScore(parameterType, Double.class);
    }

    private int classParameterScore(Class<?> parameterType, String argumentBinaryName) {
        if (LAMBDA_BINARY_NAME.equals(argumentBinaryName)) {
            return isFunctionalInterface(parameterType) ? 0 : -1;
        }
        if (NULL_BINARY_NAME.equals(argumentBinaryName)) {
            return parameterType.isPrimitive() ? -1 : 1;
        }
        if (argumentBinaryName == null || argumentBinaryName.isBlank()) {
            return parameterType == Object.class ? 10 : -1;
        }
        try {
            Class<?> argumentClass = loadClass(argumentBinaryName);
            if (parameterType.equals(argumentClass)) {
                return 0;
            }
            int numericScore = boxedNumericParameterScore(parameterType, argumentClass);
            if (numericScore >= 0) {
                return numericScore;
            }
            if (!parameterType.isPrimitive() && parameterType.isAssignableFrom(argumentClass)) {
                return 3;
            }
            return -1;
        } catch (ClassNotFoundException e) {
            return parameterType == Object.class ? 10 : -1;
        }
    }

    private int boxedNumericParameterScore(Class<?> parameterType, Class<?> argumentClass) {
        if (argumentClass == Integer.class
                || argumentClass == Long.class
                || argumentClass == Short.class
                || argumentClass == Byte.class
                || argumentClass == Character.class) {
            if (parameterType == int.class || parameterType == Integer.class) {
                return argumentClass == Integer.class ? 0 : 4;
            }
            if (parameterType == long.class || parameterType == Long.class) {
                return argumentClass == Long.class ? 0 : 1;
            }
            if (parameterType == float.class || parameterType == Float.class) {
                return 2;
            }
            if (parameterType == double.class || parameterType == Double.class) {
                return 3;
            }
        }
        if (argumentClass == Float.class || argumentClass == Double.class) {
            if (parameterType == double.class || parameterType == Double.class) {
                return argumentClass == Double.class ? 0 : 1;
            }
            if (parameterType == float.class || parameterType == Float.class) {
                return argumentClass == Float.class ? 0 : -1;
            }
        }
        return -1;
    }

    private int assignableObjectScore(Class<?> parameterType, Class<?> boxedArgumentType) {
        if (parameterType.isPrimitive()) {
            return -1;
        }
        if (parameterType.equals(boxedArgumentType)) {
            return 0;
        }
        return parameterType.isAssignableFrom(boxedArgumentType) ? 10 : -1;
    }

    private boolean isFunctionalInterface(Class<?> type) {
        if (!type.isInterface()) {
            return false;
        }
        int abstractMethodCount = 0;
        for (Method method : type.getMethods()) {
            if (!Modifier.isAbstract(method.getModifiers())) {
                continue;
            }
            if (method.getDeclaringClass() == Object.class || isObjectMethodSignature(method)) {
                continue;
            }
            abstractMethodCount++;
        }
        return abstractMethodCount == 1;
    }

    private boolean isObjectMethodSignature(Method method) {
        try {
            Object.class.getMethod(method.getName(), method.getParameterTypes());
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private QinIrTypeRef resolveEnclosingSourceStaticMethodReturnType(
            String classBinaryName,
            JavaAstMethodCallExpression call) {
        String ownerBinaryName = sourceOuterClassByBinaryName.get(classBinaryName);
        while (ownerBinaryName != null) {
            JavaAstClassDeclaration ownerClass = sourceClassesByBinaryName.get(ownerBinaryName);
            if (ownerClass != null) {
                Map<String, String> importedTypes = sourceImportedTypesByBinaryName.getOrDefault(ownerBinaryName, Map.of());
                for (JavaAstMethodDeclaration method : ownerClass.methods()) {
                    if (method.staticMethod()
                            && sourceMethodMatches(method, call.methodName(), call.arguments().size())) {
                        enclosingStaticOwners.put(call, ownerBinaryName);
                        return resolveType(method.returnTypeName(), packageName(ownerBinaryName), importedTypes);
                    }
                }
            }
            ownerBinaryName = sourceOuterClassByBinaryName.get(ownerBinaryName);
        }
        return null;
    }

    private QinIrTypeRef resolveStaticImportedMethodReturnType(
            String methodName,
            List<QinIrTypeRef> argumentTypes,
            Map<String, String> importedTypes) {
        String imported = importedTypes.get(methodName);
        if (imported != null && imported.endsWith("." + methodName)) {
            String ownerBinaryName = imported.substring(0, imported.length() - methodName.length() - 1);
            QinIrTypeRef returnType = tryResolveStaticMethodReturnType(ownerBinaryName, methodName, argumentTypes);
            if (returnType != null) {
                return returnType;
            }
        }
        for (Map.Entry<String, String> entry : importedTypes.entrySet()) {
            if (!entry.getKey().startsWith("*")) {
                continue;
            }
            String ownerBinaryName = entry.getValue();
            if (!sourceClassesByBinaryName.containsKey(ownerBinaryName) && !isLoadableClass(ownerBinaryName)) {
                continue;
            }
            QinIrTypeRef returnType = tryResolveStaticMethodReturnType(ownerBinaryName, methodName, argumentTypes);
            if (returnType != null) {
                return returnType;
            }
        }
        return null;
    }

    private QinIrTypeRef tryResolveStaticMethodReturnType(
            String ownerBinaryName,
            String methodName,
            List<QinIrTypeRef> argumentTypes) {
        try {
            return resolveStaticMethodReturnType(ownerBinaryName, methodName, argumentTypes);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private QinIrTypeRef resolveStaticFieldType(String ownerBinaryName, String fieldName) {
        try {
            Class<?> ownerClass = loadClass(ownerBinaryName);
            Field field = ownerClass.getField(fieldName);
            if (!Modifier.isStatic(field.getModifiers())) {
                throw new IllegalArgumentException("Java field is not static: " + ownerBinaryName + "." + fieldName);
            }
            return typeRefFromType(field.getGenericType(), Map.of());
        } catch (NoSuchFieldException e) {
            JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(ownerBinaryName);
            if (sourceClass != null) {
                for (JavaAstFieldDeclaration field : sourceClass.fields()) {
                    if (field.name().equals(fieldName)) {
                        Map<String, String> importedTypes = sourceImportedTypesByBinaryName.getOrDefault(ownerBinaryName, Map.of());
                        return resolveType(field.typeName(), packageName(ownerBinaryName), importedTypes);
                    }
                }
            }
            throw new IllegalArgumentException("Unknown Java static field: " + ownerBinaryName + "." + fieldName, e);
        } catch (ClassNotFoundException e) {
            JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(ownerBinaryName);
            if (sourceClass != null) {
                for (JavaAstFieldDeclaration field : sourceClass.fields()) {
                    if (field.name().equals(fieldName)) {
                        Map<String, String> importedTypes = sourceImportedTypesByBinaryName.getOrDefault(ownerBinaryName, Map.of());
                        return resolveType(field.typeName(), packageName(ownerBinaryName), importedTypes);
                    }
                }
            }
            throw new IllegalArgumentException("Unknown Java static field owner: " + ownerBinaryName, e);
        }
    }

    private QinIrTypeRef resolveInstanceFieldType(
            QinIrTypeRef receiverType,
            String fieldName,
            String classBinaryName,
            Map<String, String> currentImportedTypes) {
        if (receiverType.kind() != QinIrTypeKind.CLASS || receiverType.binaryName() == null) {
            throw new IllegalArgumentException("Unsupported Java member receiver type: " + receiverType);
        }
        JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(receiverType.binaryName());
        if (sourceClass != null) {
            Map<String, String> importedTypes = sourceImportedTypesByBinaryName.get(receiverType.binaryName());
            if (importedTypes == null || importedTypes.isEmpty()) {
                importedTypes = currentImportedTypes;
            }
            for (JavaAstFieldDeclaration field : sourceClass.fields()) {
                if (field.name().equals(fieldName)) {
                    return resolveType(field.typeName(), packageName(receiverType.binaryName()), importedTypes);
                }
            }
        }
        if (receiverType.binaryName().equals(classBinaryName)) {
            throw new IllegalArgumentException("Unknown Java field: " + receiverType.binaryName() + "." + fieldName);
        }
        if (isLoadableClass(receiverType.binaryName())) {
            return resolveReflectiveInstanceFieldType(receiverType.binaryName(), fieldName);
        }
        throw new IllegalArgumentException("Unsupported Java member receiver for semantics: " + receiverType.binaryName());
    }

    private QinIrTypeRef resolveReflectiveInstanceFieldType(String ownerBinaryName, String fieldName) {
        try {
            Class<?> ownerClass = loadClass(ownerBinaryName);
            Field field = ownerClass.getDeclaredField(fieldName);
            if (Modifier.isStatic(field.getModifiers())) {
                throw new IllegalArgumentException("Java field is static: " + ownerBinaryName + "." + fieldName);
            }
            return typeRefFromType(field.getGenericType(), Map.of());
        } catch (NoSuchFieldException e) {
            throw new IllegalArgumentException("Unknown Java instance field: " + ownerBinaryName + "." + fieldName, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unknown Java instance field owner: " + ownerBinaryName, e);
        }
    }

    private String packageName(String binaryName) {
        int dot = binaryName.lastIndexOf('.');
        return dot < 0 ? null : binaryName.substring(0, dot);
    }

    boolean isLoadableClass(String binaryName) {
        return findLoadableClass(binaryName) != null;
    }

    private Class<?> findLoadableClass(String binaryName) {
        try {
            return loadClass(binaryName);
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
    }

    private Class<?> loadClass(String binaryName) throws ClassNotFoundException {
        if (binaryName == null || binaryName.isBlank()) {
            throw new ClassNotFoundException(String.valueOf(binaryName));
        }
        Class<?> cached = loadableClassCache.get(binaryName);
        if (cached != null) {
            return cached;
        }
        if (unloadableClassCache.contains(binaryName)) {
            throw new ClassNotFoundException(binaryName);
        }
        try {
            Class<?> loaded = Class.forName(binaryName);
            loadableClassCache.put(binaryName, loaded);
            return loaded;
        } catch (ClassNotFoundException e) {
            unloadableClassCache.add(binaryName);
            throw e;
        }
    }

    private boolean isStaticOwnerType(QinIrTypeRef type) {
        return type.binaryName() != null && isLoadableClass(type.binaryName());
    }

    Map<String, QinIrTypeRef> collectInheritedFieldTypes(
            String superTypeName,
            String packageName,
            Map<String, String> importedTypes) {
        Map<String, QinIrTypeRef> fieldTypes = new LinkedHashMap<>();
        for (QinJavaInheritedField field : collectInheritedFields(superTypeName, packageName, importedTypes).values()) {
            fieldTypes.put(field.name(), field.type());
        }
        return fieldTypes;
    }

    Map<String, QinJavaInheritedField> collectInheritedFields(
            String superTypeName,
            String packageName,
            Map<String, String> importedTypes) {
        Map<String, QinJavaInheritedField> fields = new LinkedHashMap<>();
        if (superTypeName == null || superTypeName.isBlank()) {
            return fields;
        }
        QinIrTypeRef superType = resolveType(superTypeName, packageName, importedTypes);
        if (superType.binaryName() == null) {
            return fields;
        }
        JavaAstClassDeclaration sourceSuperClass = sourceClassesByBinaryName.get(superType.binaryName());
        if (sourceSuperClass != null) {
            Map<String, String> superImportedTypes = sourceImportedTypesByBinaryName.getOrDefault(
                    superType.binaryName(),
                    importedTypes);
            superImportedTypes = withTypeArgumentBindings(superImportedTypes, sourceSuperClass, superType);
            fields.putAll(collectInheritedFields(
                    sourceSuperClass.superTypeName(),
                    packageName(superType.binaryName()),
                    superImportedTypes));
            for (JavaAstFieldDeclaration field : sourceSuperClass.fields()) {
                fields.putIfAbsent(
                        field.name(),
                        new QinJavaInheritedField(
                                field.name(),
                                resolveType(field.typeName(), packageName(superType.binaryName()), superImportedTypes),
                                superType.binaryName(),
                                field.staticField()));
            }
            return fields;
        }
        if (!isLoadableClass(superType.binaryName())) {
            return fields;
        }
        try {
            Class<?> owner = loadClass(superType.binaryName());
            Map<TypeVariable<?>, Type> typeBindings = new LinkedHashMap<>();
            String accessingPackage = packageName == null ? "" : packageName;
            while (owner != null && owner != Object.class) {
                String ownerPackage = owner.getPackageName() == null ? "" : owner.getPackageName();
                for (Field field : owner.getDeclaredFields()) {
                    int modifiers = field.getModifiers();
                    if (Modifier.isPrivate(modifiers)) {
                        continue;
                    }
                    if (!Modifier.isPublic(modifiers)
                            && !Modifier.isProtected(modifiers)
                            && !ownerPackage.equals(accessingPackage)) {
                        continue;
                    }
                    fields.putIfAbsent(
                            field.getName(),
                            new QinJavaInheritedField(
                                    field.getName(),
                                    typeRefFromType(field.getGenericType(), typeBindings, new HashSet<>()),
                                    owner.getName(),
                                    Modifier.isStatic(modifiers)));
                }
                Type genericSuperclass = owner.getGenericSuperclass();
                Class<?> rawSuperclass = owner.getSuperclass();
                typeBindings = nextTypeBindings(genericSuperclass, typeBindings);
                owner = rawSuperclass;
            }
            return fields;
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unknown Java superclass: " + superType.binaryName(), e);
        }
    }

    private Map<String, String> withTypeArgumentBindings(
            Map<String, String> importedTypes,
            JavaAstClassDeclaration classDeclaration,
            QinIrTypeRef classType) {
        if (classDeclaration.typeParameters().isEmpty() || classType.typeArguments().isEmpty()) {
            return importedTypes;
        }
        Map<String, String> result = new LinkedHashMap<>(importedTypes);
        int count = Math.min(classDeclaration.typeParameters().size(), classType.typeArguments().size());
        for (int i = 0; i < count; i++) {
            QinIrTypeRef typeArgument = classType.typeArguments().get(i);
            if (typeArgument.binaryName() != null) {
                result.put(classDeclaration.typeParameters().get(i).name(), typeArgument.binaryName());
            }
        }
        return result;
    }

    Map<String, QinIrTypeRef> collectInheritedMethodReturnTypes(
            String superTypeName,
            String packageName,
            Map<String, String> importedTypes) {
        Map<String, QinIrTypeRef> methods = new LinkedHashMap<>();
        if (superTypeName == null || superTypeName.isBlank()) {
            return methods;
        }
        QinIrTypeRef superType = resolveType(superTypeName, packageName, importedTypes);
        if (superType.binaryName() == null || !isLoadableClass(superType.binaryName())) {
            return methods;
        }
        try {
            Class<?> owner = loadClass(superType.binaryName());
            Map<TypeVariable<?>, Type> typeBindings = new LinkedHashMap<>();
            String accessingPackage = packageName == null ? "" : packageName;
            while (owner != null && owner != Object.class) {
                String ownerPackage = owner.getPackageName() == null ? "" : owner.getPackageName();
                for (Method method : owner.getDeclaredMethods()) {
                    int modifiers = method.getModifiers();
                    if (Modifier.isStatic(modifiers) || Modifier.isPrivate(modifiers)) {
                        continue;
                    }
                    if (!Modifier.isPublic(modifiers)
                            && !Modifier.isProtected(modifiers)
                            && !ownerPackage.equals(accessingPackage)) {
                        continue;
                    }
                    methods.putIfAbsent(method.getName(), typeRefFromType(method.getGenericReturnType(), typeBindings, new HashSet<>()));
                }
                Type genericSuperclass = owner.getGenericSuperclass();
                Class<?> rawSuperclass = owner.getSuperclass();
                typeBindings = nextTypeBindings(genericSuperclass, typeBindings);
                owner = rawSuperclass;
            }
            return methods;
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unknown Java superclass: " + superType.binaryName(), e);
        }
    }

    Map<String, String> withInheritedNestedTypes(
            Map<String, String> importedTypes,
            String superTypeName,
            String packageName) {
        Map<String, String> resolved = new LinkedHashMap<>(importedTypes);
        if (superTypeName == null || superTypeName.isBlank()) {
            return resolved;
        }
        String ownerName = resolveType(superTypeName, packageName, importedTypes).binaryName();
        String accessingPackage = packageName == null ? "" : packageName;
        Set<String> visited = new HashSet<>();
        while (ownerName != null && !Object.class.getName().equals(ownerName) && visited.add(ownerName)) {
            JavaAstClassDeclaration sourceOwner = sourceClassesByBinaryName.get(ownerName);
            if (sourceOwner != null) {
                for (JavaAstClassDeclaration nested : sourceOwner.nestedClasses()) {
                    String nestedName = ownerName + "$" + nested.name();
                    Class<?> compiledNested = findLoadableClass(nestedName);
                    if (compiledNested == null || canInheritNestedType(compiledNested, accessingPackage)) {
                        resolved.putIfAbsent(nested.name(), nestedName);
                    }
                }
                if (sourceOwner.superTypeName() == null) {
                    break;
                }
                Map<String, String> ownerImports = sourceImportedTypesByBinaryName.getOrDefault(ownerName, Map.of());
                ownerName = resolveType(sourceOwner.superTypeName(), packageName(ownerName), ownerImports).binaryName();
                continue;
            }
            Class<?> owner = findLoadableClass(ownerName);
            if (owner == null) {
                break;
            }
            for (Class<?> nested : owner.getDeclaredClasses()) {
                if (canInheritNestedType(nested, accessingPackage)) {
                    resolved.putIfAbsent(nested.getSimpleName(), nested.getName());
                }
            }
            Class<?> superclass = owner.getSuperclass();
            ownerName = superclass == null ? null : superclass.getName();
        }
        return resolved;
    }

    private boolean canInheritNestedType(Class<?> type, String accessingPackage) {
        int modifiers = type.getModifiers();
        return !Modifier.isPrivate(modifiers) && (Modifier.isPublic(modifiers)
                || Modifier.isProtected(modifiers) || type.getPackageName().equals(accessingPackage));
    }

    private Map<TypeVariable<?>, Type> nextTypeBindings(
            Type genericSuperclass,
            Map<TypeVariable<?>, Type> currentBindings) {
        Map<TypeVariable<?>, Type> next = new LinkedHashMap<>();
        if (genericSuperclass instanceof ParameterizedType parameterizedType
                && parameterizedType.getRawType() instanceof Class<?> rawClass) {
            TypeVariable<?>[] variables = rawClass.getTypeParameters();
            Type[] arguments = parameterizedType.getActualTypeArguments();
            for (int i = 0; i < variables.length && i < arguments.length; i++) {
                next.put(variables[i], resolveBoundType(arguments[i], currentBindings));
            }
        }
        return next;
    }

    private QinIrTypeRef typeRefFromType(Type type, Map<TypeVariable<?>, Type> typeBindings) {
        return typeRefFromType(type, typeBindings, new HashSet<>());
    }

    private QinIrTypeRef typeRefFromType(
            Type type,
            Map<TypeVariable<?>, Type> typeBindings,
            Set<Type> visiting) {
        Type resolved = resolveBoundType(type, typeBindings);
        if (resolved instanceof TypeVariable<?> variable && typeBindings.containsKey(variable)) {
            return typeRefFromType(typeBindings.get(variable), typeBindings, visiting);
        }
        if (resolved instanceof WildcardType wildcardType) {
            Type[] lowerBounds = wildcardType.getLowerBounds();
            if (lowerBounds.length > 0) {
                return typeRefFromType(lowerBounds[0], typeBindings, visiting);
            }
            Type[] upperBounds = wildcardType.getUpperBounds();
            if (upperBounds.length > 0) {
                return typeRefFromType(upperBounds[0], typeBindings, visiting);
            }
        }
        if (!visiting.add(resolved)) {
            return QinIrTypeRef.classType(Object.class.getName());
        }
        if (resolved instanceof Class<?> resolvedClass) {
            return typeRefFromClass(resolvedClass);
        }
        if (resolved instanceof ParameterizedType parameterizedType
                && parameterizedType.getRawType() instanceof Class<?> rawClass) {
            List<QinIrTypeRef> typeArguments = new ArrayList<>();
            for (Type argument : parameterizedType.getActualTypeArguments()) {
                typeArguments.add(typeRefFromType(argument, typeBindings, visiting));
            }
            QinIrTypeRef rawTypeRef = typeRefFromClass(rawClass);
            if (rawTypeRef.kind() == QinIrTypeKind.CLASS) {
                return QinIrTypeRef.classType(rawTypeRef.binaryName(), typeArguments);
            }
            return rawTypeRef;
        }
        if (resolved instanceof GenericArrayType genericArrayType) {
            QinIrTypeRef componentType = typeRefFromType(
                    genericArrayType.getGenericComponentType(),
                    typeBindings,
                    visiting);
            return QinIrTypeRef.classType(arrayBinaryName(componentType));
        }
        if (resolved instanceof TypeVariable<?> variable && variable.getBounds().length > 0) {
            return typeRefFromType(variable.getBounds()[0], typeBindings, visiting);
        }
        return QinIrTypeRef.classType(Object.class.getName());
    }

    private Type resolveBoundType(Type type, Map<TypeVariable<?>, Type> typeBindings) {
        Type current = type;
        while (current instanceof TypeVariable<?> variable && typeBindings.containsKey(variable)) {
            current = typeBindings.get(variable);
        }
        return current;
    }

    private QinIrTypeRef resolveInstanceMethodReturnType(
            QinIrTypeRef receiverType,
            String methodName,
            List<QinIrTypeRef> argumentTypes,
            List<String> methodTypeArgumentNames,
            String packageName,
            Map<String, String> importedTypes,
            Map<String, QinIrTypeRef> methodReturnTypes,
            String classBinaryName) {
        int argumentCount = argumentTypes.size();
        if (receiverType.kind() == QinIrTypeKind.STRING) {
            return resolveReflectiveInstanceMethodReturnType(
                    String.class.getName(),
                    methodName,
                    argumentTypes);
        }
        if (receiverType.kind() == QinIrTypeKind.INT
                || receiverType.kind() == QinIrTypeKind.DOUBLE
                || receiverType.kind() == QinIrTypeKind.BOOLEAN) {
            QinIrTypeRef primitiveObjectMethodReturnType = objectMethodReturnType(methodName, argumentTypes);
            if (primitiveObjectMethodReturnType != null) {
                return primitiveObjectMethodReturnType;
            }
        }
        if (receiverType.kind() == QinIrTypeKind.BOOLEAN && "equals".equals(methodName) && argumentTypes.size() == 1) {
            return QinIrTypeRef.booleanType();
        }
        if (receiverType.kind() != QinIrTypeKind.CLASS || receiverType.binaryName() == null) {
            throw new IllegalArgumentException(
                    "Unsupported Java instance method receiver type: " + receiverType);
        }
        if (isArrayBinaryName(receiverType.binaryName()) && "clone".equals(methodName) && argumentTypes.isEmpty()) {
            return receiverType;
        }
        QinIrTypeRef genericCollectionReturnType = genericCollectionReturnType(receiverType, methodName, argumentTypes, methodTypeArgumentNames, packageName, importedTypes);
        if (genericCollectionReturnType != null) {
            return genericCollectionReturnType;
        }
        if (receiverType.binaryName().equals(classBinaryName)) {
            QinIrTypeRef localReturnType = methodReturnTypes.get(methodName);
            if (localReturnType != null) {
                return localReturnType;
            }
        }
        JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(receiverType.binaryName());
        if (sourceClass != null) {
            QinIrTypeRef sourceReturnType = resolveSourceInstanceMethodReturnType(
                    receiverType,
                    methodName,
                    argumentTypes,
                    new HashSet<>());
            if (sourceReturnType != null) {
                return sourceReturnType;
            }
            throw new IllegalArgumentException("Unknown Java source instance method: "
                    + receiverType.binaryName() + "." + methodName + "/" + argumentCount);
        }
        return resolveReflectiveInstanceMethodReturnType(
                receiverType,
                methodName,
                argumentTypes);
    }

    private QinIrTypeRef resolveSourceInstanceMethodReturnType(
            QinIrTypeRef receiverType,
            String methodName,
            List<QinIrTypeRef> argumentTypes,
            Set<String> visiting) {
        String receiverBinaryName = receiverType.binaryName();
        if (receiverBinaryName == null || !visiting.add(receiverBinaryName)) {
            return null;
        }
        JavaAstClassDeclaration sourceClass = sourceClassesByBinaryName.get(receiverBinaryName);
        if (sourceClass == null) {
            if (isLoadableClass(receiverBinaryName)) {
                return resolveReflectiveInstanceMethodReturnType(receiverType, methodName, argumentTypes);
            }
            return null;
        }

        Map<String, String> importedTypes = sourceImportedTypesByBinaryName.getOrDefault(receiverBinaryName, Map.of());
        String receiverPackageName = packageName(receiverBinaryName);
        for (JavaAstMethodDeclaration method : sourceClass.methods()) {
            if (sourceMethodMatches(method, methodName, argumentTypes.size())) {
                return resolveType(method.returnTypeName(), receiverPackageName, importedTypes);
            }
        }
        if (argumentTypes.isEmpty()) {
            for (JavaAstFieldDeclaration field : sourceClass.fields()) {
                if (field.name().equals(methodName)) {
                    return resolveType(field.typeName(), receiverPackageName, importedTypes);
                }
            }
        }

        if (sourceClass.superTypeName() != null) {
            QinIrTypeRef inheritedReturnType = resolveSourceInheritedInstanceMethodReturnType(
                    sourceClass.superTypeName(),
                    receiverPackageName,
                    importedTypes,
                    methodName,
                    argumentTypes,
                    visiting);
            if (inheritedReturnType != null) {
                return inheritedReturnType;
            }
        }
        for (String interfaceTypeName : sourceClass.implementsTypeNames()) {
            QinIrTypeRef inheritedReturnType = resolveSourceInheritedInstanceMethodReturnType(
                    interfaceTypeName,
                    receiverPackageName,
                    importedTypes,
                    methodName,
                    argumentTypes,
                    visiting);
            if (inheritedReturnType != null) {
                return inheritedReturnType;
            }
        }
        if (sourceClass.superTypeName() == null) {
            return resolveReflectiveInstanceMethodReturnType(
                    Object.class.getName(),
                    methodName,
                    argumentTypes);
        }
        return null;
    }

    private boolean sourceMethodMatches(JavaAstMethodDeclaration method, String methodName, int argumentCount) {
        if (!method.name().equals(methodName)) {
            return false;
        }
        int parameterCount = method.parameters().size();
        if (parameterCount == argumentCount) {
            return true;
        }
        if (parameterCount == 0) {
            return false;
        }
        JavaAstParameter lastParameter = method.parameters().get(parameterCount - 1);
        return lastParameter.varargs() && argumentCount >= parameterCount - 1;
    }

    private QinIrTypeRef resolveSourceInheritedInstanceMethodReturnType(
            String inheritedTypeName,
            String packageName,
            Map<String, String> importedTypes,
            String methodName,
            List<QinIrTypeRef> argumentTypes,
            Set<String> visiting) {
        QinIrTypeRef inheritedType = resolveType(inheritedTypeName, packageName, importedTypes);
        if (inheritedType.binaryName() == null) {
            return null;
        }
        if (sourceClassesByBinaryName.containsKey(inheritedType.binaryName())) {
            return resolveSourceInstanceMethodReturnType(
                    inheritedType,
                    methodName,
                    argumentTypes,
                    visiting);
        }
        if (isLoadableClass(inheritedType.binaryName())) {
            return resolveReflectiveInstanceMethodReturnType(
                    inheritedType,
                    methodName,
                    argumentTypes);
        }
        return null;
    }

    private QinIrTypeRef resolveReflectiveInstanceMethodReturnType(
            String ownerBinaryName,
            String methodName,
            List<QinIrTypeRef> argumentTypes) {
        return resolveReflectiveInstanceMethodReturnType(
                QinIrTypeRef.classType(ownerBinaryName),
                methodName,
                argumentTypes);
    }

    private QinIrTypeRef resolveReflectiveInstanceMethodReturnType(
            QinIrTypeRef ownerType,
            String methodName,
            List<QinIrTypeRef> argumentTypes) {
        String ownerBinaryName = ownerType.binaryName();
        int argumentCount = argumentTypes.size();
        if ("getClass".equals(methodName) && argumentTypes.isEmpty()) {
            return QinIrTypeRef.classType(Class.class.getName());
        }
        QinIrTypeRef objectMethodReturnType = objectMethodReturnType(methodName, argumentTypes);
        if (objectMethodReturnType != null) {
            return objectMethodReturnType;
        }
        try {
            Class<?> ownerClass = loadClass(ownerBinaryName);
            Method matched = null;
            int matchedScore = Integer.MAX_VALUE;
            for (Method method : ownerClass.getMethods()) {
                if (!method.getName().equals(methodName)
                        || Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                int score = methodParameterScore(method, argumentTypes);
                if (score < 0) {
                    continue;
                }
                if (matched != null) {
                    if (score > matchedScore) {
                        continue;
                    }
                    if (score == matchedScore) {
                        Class<?> selectedReturnType = moreSpecificReturnType(
                                matched.getReturnType(),
                                method.getReturnType(),
                                ownerBinaryName,
                                methodName,
                                argumentCount);
                        if (!Objects.equals(selectedReturnType, matched.getReturnType())) {
                            matched = method;
                        }
                        continue;
                    }
                }
                matched = method;
                matchedScore = score;
            }
            if (matched == null) {
                throw new IllegalArgumentException("Unknown Java instance method: "
                        + ownerBinaryName + "." + methodName + "/" + argumentCount
                        + " arguments=" + argumentTypes);
            }
            Map<TypeVariable<?>, Type> typeBindings = receiverTypeBindings(ownerClass, ownerType);
            typeBindings.putAll(methodTypeBindings(matched, argumentTypes));
            return typeRefFromType(
                    matched.getGenericReturnType(),
                    typeBindings,
                    new HashSet<>());
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unknown Java instance method owner: " + ownerBinaryName, e);
        }
    }

    private QinIrTypeRef objectMethodReturnType(String methodName, List<QinIrTypeRef> argumentTypes) {
        if ("toString".equals(methodName) && argumentTypes.isEmpty()) {
            return QinIrTypeRef.stringType();
        }
        if ("hashCode".equals(methodName) && argumentTypes.isEmpty()) {
            return QinIrTypeRef.intType();
        }
        if ("equals".equals(methodName) && argumentTypes.size() == 1) {
            return QinIrTypeRef.booleanType();
        }
        return null;
    }

    private Map<TypeVariable<?>, Type> methodTypeBindings(Method method, List<QinIrTypeRef> argumentTypes) {
        Map<TypeVariable<?>, Type> bindings = new LinkedHashMap<>();
        Type[] parameterTypes = method.getGenericParameterTypes();
        int count = Math.min(parameterTypes.length, argumentTypes.size());
        for (int i = 0; i < count; i++) {
            bindTypeVariables(parameterTypes[i], typeFromTypeRef(argumentTypes.get(i)), bindings);
        }
        return bindings;
    }

    private void bindTypeVariables(Type formalType, Type actualType, Map<TypeVariable<?>, Type> bindings) {
        if (formalType instanceof TypeVariable<?> variable) {
            bindings.put(variable, actualType);
            return;
        }
        if (formalType instanceof GenericArrayType genericArrayType && isArrayType(actualType)) {
            bindTypeVariables(genericArrayType.getGenericComponentType(), arrayComponentType(actualType), bindings);
            return;
        }
        if (formalType instanceof Class<?> formalClass && formalClass.isArray() && isArrayType(actualType)) {
            bindTypeVariables(formalClass.getComponentType(), arrayComponentType(actualType), bindings);
            return;
        }
        if (formalType instanceof ParameterizedType formalParameterizedType
                && actualType instanceof ParameterizedType actualParameterizedType) {
            Type[] formalArguments = formalParameterizedType.getActualTypeArguments();
            Type[] actualArguments = actualParameterizedType.getActualTypeArguments();
            int count = Math.min(formalArguments.length, actualArguments.length);
            for (int i = 0; i < count; i++) {
                bindTypeVariables(formalArguments[i], actualArguments[i], bindings);
            }
        }
    }

    private boolean isArrayType(Type type) {
        return type instanceof Class<?> typeClass && typeClass.isArray()
                || type instanceof GenericArrayType;
    }

    private Type arrayComponentType(Type type) {
        if (type instanceof Class<?> typeClass && typeClass.isArray()) {
            return typeClass.getComponentType();
        }
        if (type instanceof GenericArrayType genericArrayType) {
            return genericArrayType.getGenericComponentType();
        }
        return Object.class;
    }

    private Map<TypeVariable<?>, Type> receiverTypeBindings(Class<?> ownerClass, QinIrTypeRef ownerType) {
        Map<TypeVariable<?>, Type> bindings = new LinkedHashMap<>();
        if (ownerType.typeArguments().isEmpty()) {
            return bindings;
        }
        TypeVariable<?>[] variables = ownerClass.getTypeParameters();
        int count = Math.min(variables.length, ownerType.typeArguments().size());
        for (int i = 0; i < count; i++) {
            bindings.put(variables[i], typeFromTypeRef(ownerType.typeArguments().get(i)));
        }
        return bindings;
    }

    private Type typeFromTypeRef(QinIrTypeRef typeRef) {
        if (typeRef == null || typeRef.binaryName() == null) {
            return Object.class;
        }
        try {
            return switch (typeRef.kind()) {
                case BOOLEAN -> boolean.class;
                case INT -> int.class;
                case DOUBLE -> double.class;
                case STRING -> String.class;
                case VOID -> void.class;
                case CLASS -> {
                    Class<?> rawClass = loadClass(typeRef.binaryName());
                    if (typeRef.typeArguments().isEmpty()) {
                        yield rawClass;
                    }
                    yield new SimpleParameterizedType(
                            rawClass,
                            typeRef.typeArguments().stream().map(this::typeFromTypeRef).toArray(Type[]::new));
                }
            };
        } catch (ClassNotFoundException e) {
            return Object.class;
        }
    }

    private record SimpleParameterizedType(Class<?> rawType, Type[] actualTypeArguments) implements ParameterizedType {
        @Override
        public Type[] getActualTypeArguments() {
            return actualTypeArguments.clone();
        }

        @Override
        public Type getRawType() {
            return rawType;
        }

        @Override
        public Type getOwnerType() {
            return rawType.getDeclaringClass();
        }
    }

    private Class<?> moreSpecificReturnType(
            Class<?> first,
            Class<?> second,
            String ownerBinaryName,
            String methodName,
            int argumentCount) {
        if (Objects.equals(first, second)) {
            return first;
        }
        if (!first.isPrimitive() && !second.isPrimitive()) {
            if (first.isAssignableFrom(second)) {
                return second;
            }
            if (second.isAssignableFrom(first)) {
                return first;
            }
        }
        throw new IllegalArgumentException("Ambiguous Java instance method: "
                + ownerBinaryName + "." + methodName + "/" + argumentCount);
    }

    private QinIrTypeRef typeRefFromClass(Class<?> type) {
        if (type == void.class || type == Void.class) {
            return QinIrTypeRef.voidType();
        }
        if (type == boolean.class) {
            return QinIrTypeRef.booleanType();
        }
        if (type == Boolean.class) {
            return QinIrTypeRef.classType(Boolean.class.getName());
        }
        if (type == byte.class
                || type == short.class
                || type == int.class
                || type == long.class
                || type == char.class
                || type == Byte.class
                || type == Short.class
                || type == Integer.class
                || type == Long.class
                || type == Character.class) {
            return QinIrTypeRef.intType();
        }
        if (type == float.class || type == double.class || type == Float.class || type == Double.class) {
            return QinIrTypeRef.doubleType();
        }
        if (type == String.class) {
            return QinIrTypeRef.stringType();
        }
        return QinIrTypeRef.classType(type.getName());
    }

    private String resolveClassName(String typeName, String packageName, Map<String, String> importedTypes) {
        String rawTypeName = rawTypeName(typeName);
        String imported = importedTypes.get(rawTypeName);
        if (imported != null) {
            String importedNested = knownNestedBinaryName(imported);
            return importedNested == null ? imported : importedNested;
        }
        String aliasCanonicalName = QinJavaSdkAliasSupport.canonicalBinaryName(rawTypeName);
        if (!aliasCanonicalName.equals(rawTypeName)) {
            return aliasCanonicalName;
        }
        String generatedBinaryName = generatedBinaryNameOrNull(rawTypeName);
        if (generatedBinaryName != null) {
            return generatedBinaryName;
        }
        if ("String".equals(rawTypeName)) {
            return String.class.getName();
        }
        if (rawTypeName.contains(".")) {
            return resolveDottedClassName(rawTypeName, packageName, importedTypes);
        }
        String javaLangClassName = "java.lang." + rawTypeName;
        if (isLoadableClass(javaLangClassName)) {
            return javaLangClassName;
        }
        for (String key : importedTypes.keySet()) {
            if (!key.startsWith("*")) {
                continue;
            }
            String className = key.substring(1) + "." + rawTypeName;
            if (isLoadableClass(className) || sourceClassesByBinaryName.containsKey(className)) {
                return className;
            }
        }
        String sourceNestedClassName = resolveSourceNestedClassName(rawTypeName, packageName);
        if (sourceNestedClassName != null) {
            return sourceNestedClassName;
        }
        if (packageName != null && !packageName.isBlank()) {
            return packageName + "." + rawTypeName;
        }
        return rawTypeName;
    }

    private String generatedBinaryNameOrNull(String generatedIdentifier) {
        if (generatedIdentifier == null || generatedIdentifier.isBlank()) {
            return null;
        }
        String matchedBinaryName = null;
        for (String binaryName : sourceClassesByBinaryName.keySet()) {
            if (!generatedJavaClassIdentifier(binaryName).equals(generatedIdentifier)) {
                continue;
            }
            if (matchedBinaryName != null && !matchedBinaryName.equals(binaryName)) {
                throw new IllegalArgumentException("Ambiguous generated Java class identifier: " + generatedIdentifier);
            }
            matchedBinaryName = binaryName;
        }
        return matchedBinaryName;
    }

    private static String generatedJavaClassIdentifier(String binaryName) {
        if (binaryName == null || binaryName.isBlank()) {
            throw new IllegalArgumentException("Missing Java class binary name");
        }
        StringBuilder identifier = new StringBuilder(binaryName.length());
        for (int i = 0; i < binaryName.length(); i++) {
            char ch = binaryName.charAt(i);
            if (i == 0) {
                identifier.append(isJavaIdentifierStart(ch) ? ch : '_');
            } else {
                identifier.append(isJavaIdentifierPart(ch) ? ch : '_');
            }
        }
        return identifier.toString();
    }

    private static boolean isJavaIdentifierStart(char ch) {
        return ch == '_' || ch == '$'
                || (ch >= 'A' && ch <= 'Z')
                || (ch >= 'a' && ch <= 'z');
    }

    private static boolean isJavaIdentifierPart(char ch) {
        return isJavaIdentifierStart(ch) || (ch >= '0' && ch <= '9');
    }

    private String resolveSourceNestedClassName(String rawTypeName, String packageName) {
        if (rawTypeName == null || rawTypeName.isBlank() || rawTypeName.contains(".")) {
            return null;
        }
        String packagePrefix = packageName == null || packageName.isBlank() ? "" : packageName + ".";
        String suffix = "$" + rawTypeName;
        String matched = null;
        for (String binaryName : sourceClassesByBinaryName.keySet()) {
            if (!packagePrefix.isEmpty() && !binaryName.startsWith(packagePrefix)) {
                continue;
            }
            if (packagePrefix.isEmpty() && binaryName.contains(".")) {
                continue;
            }
            if (!binaryName.endsWith(suffix)) {
                continue;
            }
            if (matched != null && !matched.equals(binaryName)) {
                return null;
            }
            matched = binaryName;
        }
        return matched;
    }

    private String resolveDottedClassName(String rawTypeName, String packageName, Map<String, String> importedTypes) {
        if (isLoadableClass(rawTypeName)) {
            return rawTypeName;
        }
        String nestedCandidate = knownNestedBinaryName(rawTypeName);
        if (nestedCandidate != null) {
            return nestedCandidate;
        }
        int firstDot = rawTypeName.indexOf('.');
        String rootName = rawTypeName.substring(0, firstDot);
        String nestedSuffix = rawTypeName.substring(firstDot);
        String importedRoot = importedTypes.get(rootName);
        if (importedRoot != null) {
            String importedNested = importedRoot + nestedSuffix.replace('.', '$');
            if (isLoadableClass(importedNested) || sourceClassesByBinaryName.containsKey(importedNested)) {
                return importedNested;
            }
            if (isLoadableClass(importedRoot) || sourceClassesByBinaryName.containsKey(importedRoot)) {
                return importedRoot;
            }
        }
        for (String key : importedTypes.keySet()) {
            if (!key.startsWith("*")) {
                continue;
            }
            String importedNested = key.substring(1) + "." + rootName + nestedSuffix.replace('.', '$');
            if (isLoadableClass(importedNested) || sourceClassesByBinaryName.containsKey(importedNested)) {
                return importedNested;
            }
        }
        if (packageName != null && !packageName.isBlank()) {
            String packageNested = packageName + "." + rootName + nestedSuffix.replace('.', '$');
            if (isLoadableClass(packageNested) || sourceClassesByBinaryName.containsKey(packageNested)) {
                return packageNested;
            }
        }
        return rawTypeName;
    }

    private String knownNestedBinaryName(String rawTypeName) {
        String candidate = rawTypeName;
        int dot = candidate.lastIndexOf('.');
        while (dot > 0) {
            candidate = candidate.substring(0, dot) + "$" + candidate.substring(dot + 1);
            if (isLoadableClass(candidate) || sourceClassesByBinaryName.containsKey(candidate)) {
                return candidate;
            }
            dot = candidate.lastIndexOf('.', dot - 1);
        }
        return null;
    }

    private static String normalizeTypeName(String typeName) {
        if (typeName == null) {
            throw new IllegalArgumentException("Java type name cannot be null");
        }
        return typeName.replaceAll("\\s+", "");
    }

    private static int arrayDimensions(String typeName) {
        int dimensions = 0;
        int index = typeName.length();
        while (index >= 2 && typeName.substring(index - 2, index).equals("[]")) {
            dimensions++;
            index -= 2;
        }
        return dimensions;
    }

    private static String stripArrayDimensions(String typeName) {
        int dimensions = arrayDimensions(typeName);
        return dimensions == 0 ? typeName : typeName.substring(0, typeName.length() - dimensions * 2);
    }

    private String arrayBinaryName(
            String rawComponentTypeName,
            int dimensions,
            String packageName,
            Map<String, String> importedTypes) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < dimensions; i++) {
            builder.append("[");
        }
        builder.append(switch (rawComponentTypeName) {
            case "boolean" -> "Z";
            case "byte" -> "B";
            case "short" -> "S";
            case "int" -> "I";
            case "long" -> "J";
            case "char" -> "C";
            case "float" -> "F";
            case "double" -> "D";
            case "void" -> throw new IllegalArgumentException("Java void array type is invalid");
            default -> "L" + resolveClassName(rawComponentTypeName, packageName, importedTypes) + ";";
        });
        return builder.toString();
    }

    private String arrayBinaryName(QinIrTypeRef componentType) {
        return switch (componentType.kind()) {
            case BOOLEAN -> "[Z";
            case INT -> "[I";
            case DOUBLE -> "[D";
            case STRING -> "[Ljava.lang.String;";
            case CLASS -> componentType.binaryName() != null && componentType.binaryName().startsWith("[")
                    ? "[" + componentType.binaryName()
                    : "[L" + (componentType.binaryName() == null ? Object.class.getName() : componentType.binaryName()) + ";";
            case VOID -> throw new IllegalArgumentException("Java void array type is invalid");
        };
    }

    private List<QinIrTypeRef> resolveTypeArguments(
            String typeName,
            String packageName,
            Map<String, String> importedTypes) {
        int start = typeName.indexOf('<');
        if (start < 0) {
            return List.of();
        }
        int end = matchingGenericEnd(typeName, start);
        String text = typeName.substring(start + 1, end);
        if (text.isBlank()) {
            return List.of();
        }
        List<QinIrTypeRef> typeArguments = new ArrayList<>();
        for (String argument : splitGenericArguments(text)) {
            if (argument.equals("?") || argument.startsWith("?extends") || argument.startsWith("?super")) {
                typeArguments.add(QinIrTypeRef.classType(Object.class.getName()));
                continue;
            }
            typeArguments.add(resolveType(argument, packageName, importedTypes));
        }
        return typeArguments;
    }

    private static int matchingGenericEnd(String typeName, int start) {
        int depth = 0;
        for (int i = start; i < typeName.length(); i++) {
            char current = typeName.charAt(i);
            if (current == '<') {
                depth++;
                continue;
            }
            if (current == '>') {
                depth--;
                if (depth == 0) {
                    return i;
                }
                if (depth < 0) {
                    break;
                }
            }
        }
        throw new IllegalArgumentException("Unbalanced Java generic type name: " + typeName);
    }

    private static List<String> splitGenericArguments(String text) {
        List<String> arguments = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current == '<') {
                depth++;
                continue;
            }
            if (current == '>') {
                depth--;
                continue;
            }
            if (current == ',' && depth == 0) {
                arguments.add(text.substring(start, i));
                start = i + 1;
            }
        }
        arguments.add(text.substring(start));
        return arguments.stream().map(String::trim).filter(argument -> !argument.isBlank()).toList();
    }

    private QinIrTypeRef genericCollectionReturnType(
            QinIrTypeRef receiverType,
            String methodName,
            List<QinIrTypeRef> argumentTypes,
            List<String> methodTypeArgumentNames,
            String packageName,
            Map<String, String> importedTypes) {
        if (receiverType.typeArguments().isEmpty()) {
            return null;
        }
        if (argumentTypes.isEmpty()
                && ("java.util.Deque".equals(receiverType.binaryName())
                || "java.util.ArrayDeque".equals(receiverType.binaryName()))
                && ("removeFirst".equals(methodName)
                || "removeLast".equals(methodName)
                || "pollFirst".equals(methodName)
                || "pollLast".equals(methodName)
                || "getFirst".equals(methodName)
                || "getLast".equals(methodName)
                || "peekFirst".equals(methodName)
                || "peekLast".equals(methodName)
                || "pop".equals(methodName)
                || "poll".equals(methodName)
                || "peek".equals(methodName)
                || "remove".equals(methodName)
                || "element".equals(methodName))) {
            return receiverType.typeArguments().get(0);
        }
        if ("get".equals(methodName)) {
            if (argumentTypes.size() != 1) {
                return null;
            }
            return switch (receiverType.binaryName()) {
                case "java.util.List", "java.util.ArrayList" -> receiverType.typeArguments().get(0);
                case "java.util.Map", "java.util.HashMap", "java.util.LinkedHashMap", "java.util.IdentityHashMap" ->
                    receiverType.typeArguments().size() > 1 ? receiverType.typeArguments().get(1) : null;
                default -> null;
            };
        }
        if (argumentTypes.isEmpty()
                && ("java.util.Map$Entry".equals(receiverType.binaryName())
                || "java.util.Map.Entry".equals(receiverType.binaryName()))) {
            if ("getKey".equals(methodName)) {
                return receiverType.typeArguments().get(0);
            }
            if ("getValue".equals(methodName) && receiverType.typeArguments().size() > 1) {
                return receiverType.typeArguments().get(1);
            }
        }
        if ("remove".equals(methodName)
                && argumentTypes.size() == 1
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName())
                || "java.util.IdentityHashMap".equals(receiverType.binaryName()))) {
            return receiverType.typeArguments().size() > 1 ? receiverType.typeArguments().get(1) : null;
        }
        if ("put".equals(methodName)
                && argumentTypes.size() == 2
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName())
                || "java.util.IdentityHashMap".equals(receiverType.binaryName()))) {
            return receiverType.typeArguments().size() > 1 ? receiverType.typeArguments().get(1) : null;
        }
        if ("remove".equals(methodName) && argumentTypes.get(0).kind() == QinIrTypeKind.INT) {
            return switch (receiverType.binaryName()) {
                case "java.util.List", "java.util.ArrayList" -> receiverType.typeArguments().get(0);
                default -> null;
            };
        }
        if ("computeIfAbsent".equals(methodName)
                && argumentTypes.size() == 2
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName())
                || "java.util.IdentityHashMap".equals(receiverType.binaryName()))) {
            return receiverType.typeArguments().size() > 1 ? receiverType.typeArguments().get(1) : null;
        }
        if ("merge".equals(methodName)
                && argumentTypes.size() == 3
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName())
                || "java.util.IdentityHashMap".equals(receiverType.binaryName()))) {
            return receiverType.typeArguments().size() > 1 ? receiverType.typeArguments().get(1) : null;
        }
        if ("stream".equals(methodName)
                && argumentTypes.isEmpty()
                && ("java.util.Collection".equals(receiverType.binaryName())
                || "java.util.List".equals(receiverType.binaryName())
                || "java.util.ArrayList".equals(receiverType.binaryName())
                || "java.util.Set".equals(receiverType.binaryName())
                || "java.util.HashSet".equals(receiverType.binaryName())
                || "java.util.LinkedHashSet".equals(receiverType.binaryName()))) {
            return QinIrTypeRef.classType("java.util.stream.Stream", List.of(receiverType.typeArguments().get(0)));
        }
        if ("entrySet".equals(methodName)
                && argumentTypes.isEmpty()
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName())
                || "java.util.IdentityHashMap".equals(receiverType.binaryName()))) {
            QinIrTypeRef keyType = receiverType.typeArguments().isEmpty()
                    ? QinIrTypeRef.classType(Object.class.getName())
                    : receiverType.typeArguments().get(0);
            QinIrTypeRef valueType = receiverType.typeArguments().size() > 1
                    ? receiverType.typeArguments().get(1)
                    : QinIrTypeRef.classType(Object.class.getName());
            return QinIrTypeRef.classType("java.util.Set", List.of(
                    QinIrTypeRef.classType("java.util.Map$Entry", List.of(keyType, valueType))));
        }
        if (("anyMatch".equals(methodName) || "allMatch".equals(methodName) || "noneMatch".equals(methodName))
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return QinIrTypeRef.booleanType();
        }
        if ("filter".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return receiverType;
        }
        if ("sorted".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return receiverType;
        }
        if (("thenComparing".equals(methodName) || "thenComparingInt".equals(methodName))
                && argumentTypes.size() == 1
                && "java.util.Comparator".equals(receiverType.binaryName())) {
            return receiverType;
        }
        if ("map".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            QinIrTypeRef mappedType = streamMapReturnElementType(argumentTypes.get(0), methodTypeArgumentNames, packageName, importedTypes);
            return QinIrTypeRef.classType("java.util.stream.Stream", List.of(mappedType));
        }
        if ("mapToInt".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return QinIrTypeRef.classType("java.util.stream.IntStream");
        }
        if ("flatMapToInt".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return QinIrTypeRef.classType("java.util.stream.IntStream");
        }
        if ("flatMap".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            QinIrTypeRef mappedType = streamMapReturnElementType(argumentTypes.get(0), methodTypeArgumentNames, packageName, importedTypes);
            return QinIrTypeRef.classType("java.util.stream.Stream", List.of(mappedType));
        }
        if ("collect".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            QinIrTypeRef collectorType = argumentTypes.get(0);
            if ("java.util.stream.Collector".equals(collectorType.binaryName())
                    && collectorType.typeArguments().size() > 2) {
                return collectReturnType(receiverType, collectorType);
            }
            return QinIrTypeRef.classType("java.util.List", List.of(receiverType.typeArguments().get(0)));
        }
        if ("toList".equals(methodName)
                && argumentTypes.isEmpty()
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return QinIrTypeRef.classType("java.util.List", List.of(receiverType.typeArguments().get(0)));
        }
        if ("findFirst".equals(methodName)
                && argumentTypes.isEmpty()
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return QinIrTypeRef.classType("java.util.Optional", List.of(receiverType.typeArguments().get(0)));
        }
        if ("orElse".equals(methodName)
                && argumentTypes.size() == 1
                && "java.util.Optional".equals(receiverType.binaryName())) {
            return receiverType.typeArguments().get(0);
        }
        return null;
    }

    private QinIrTypeRef streamMapReturnElementType(
            QinIrTypeRef functionType,
            List<String> methodTypeArgumentNames,
            String packageName,
            Map<String, String> importedTypes) {
        if (!methodTypeArgumentNames.isEmpty()) {
            return resolveType(methodTypeArgumentNames.get(0), packageName, importedTypes);
        }
        if ("java.util.function.Function".equals(functionType.binaryName())
                && functionType.typeArguments().size() > 1) {
            return functionType.typeArguments().get(1);
        }
        return QinIrTypeRef.classType(Object.class.getName());
    }

    private QinIrTypeRef collectReturnType(QinIrTypeRef streamType, QinIrTypeRef collectorType) {
        QinIrTypeRef returnType = collectorType.typeArguments().get(2);
        if (streamType.typeArguments().isEmpty()) {
            return returnType;
        }
        QinIrTypeRef streamElementType = streamType.typeArguments().get(0);
        if ("java.util.List".equals(returnType.binaryName())
                && returnType.typeArguments().size() == 1
                && isObjectType(returnType.typeArguments().get(0))
                && !isObjectType(streamElementType)) {
            return QinIrTypeRef.classType("java.util.List", List.of(streamElementType));
        }
        return returnType;
    }

    private boolean isObjectType(QinIrTypeRef type) {
        return type != null
                && type.kind() == QinIrTypeKind.CLASS
                && Object.class.getName().equals(type.binaryName());
    }

    private List<QinIrTypeRef> targetParameterTypes(
            QinIrTypeRef receiverType,
            String methodName,
            int argumentCount,
            List<String> methodTypeArgumentNames,
            String packageName,
            Map<String, String> importedTypes) {
        if ("removalListener".equals(methodName)
                && argumentCount == 1
                && "com.github.benmanes.caffeine.cache.Caffeine".equals(receiverType.binaryName())) {
            QinIrTypeRef keyType = receiverType.typeArguments().size() > 0
                    ? receiverType.typeArguments().get(0)
                    : QinIrTypeRef.classType(Object.class.getName());
            QinIrTypeRef valueType = receiverType.typeArguments().size() > 1
                    ? receiverType.typeArguments().get(1)
                    : QinIrTypeRef.classType(Object.class.getName());
            return List.of(functionalTargetType(
                    "com.github.benmanes.caffeine.cache.RemovalListener",
                    List.of(
                            keyType,
                            valueType,
                            QinIrTypeRef.classType("com.github.benmanes.caffeine.cache.RemovalCause"))));
        }
        if (receiverType.typeArguments().isEmpty()) {
            return List.of();
        }
        if ("computeIfAbsent".equals(methodName)
                && argumentCount == 2
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName())
                || "java.util.IdentityHashMap".equals(receiverType.binaryName()))) {
            return List.of(QinIrTypeRef.classType(Object.class.getName()), functionalTargetType(
                    "java.util.function.Function",
                    List.of(receiverType.typeArguments().get(0), QinIrTypeRef.classType(Object.class.getName()))));
        }
        if ("merge".equals(methodName)
                && argumentCount == 3
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName()))) {
            QinIrTypeRef keyType = receiverType.typeArguments().get(0);
            QinIrTypeRef valueType = receiverType.typeArguments().size() > 1
                    ? receiverType.typeArguments().get(1)
                    : QinIrTypeRef.classType(Object.class.getName());
            return List.of(
                    keyType,
                    valueType,
                    functionalTargetType("java.util.function.BiFunction", List.of(valueType, valueType, valueType)));
        }
        if ("sort".equals(methodName)
                && argumentCount == 1
                && ("java.util.List".equals(receiverType.binaryName())
                || "java.util.ArrayList".equals(receiverType.binaryName()))) {
            QinIrTypeRef elementType = receiverType.typeArguments().get(0);
            return List.of(functionalTargetType("java.util.Comparator", List.of(elementType, elementType)));
        }
        if ("removeIf".equals(methodName) && argumentCount == 1) {
            QinIrTypeRef predicate = listRemovalPredicateType(receiverType);
            if (predicate != null) return List.of(predicate);
        }
        if (("anyMatch".equals(methodName) || "allMatch".equals(methodName) || "noneMatch".equals(methodName))
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return List.of(functionalTargetType(
                    "java.util.function.Predicate",
                    List.of(receiverType.typeArguments().get(0))));
        }
        if ("filter".equals(methodName)
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return List.of(functionalTargetType(
                    "java.util.function.Predicate",
                    List.of(receiverType.typeArguments().get(0))));
        }
        if ("forEach".equals(methodName)
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return List.of(functionalTargetType(
                    "java.util.function.Consumer",
                    List.of(receiverType.typeArguments().get(0))));
        }
        if ("forEach".equals(methodName)
                && argumentCount == 1
                && ("java.util.Map".equals(receiverType.binaryName())
                || "java.util.HashMap".equals(receiverType.binaryName())
                || "java.util.LinkedHashMap".equals(receiverType.binaryName()))) {
            QinIrTypeRef keyType = receiverType.typeArguments().isEmpty()
                    ? QinIrTypeRef.classType(Object.class.getName())
                    : receiverType.typeArguments().get(0);
            QinIrTypeRef valueType = receiverType.typeArguments().size() > 1
                    ? receiverType.typeArguments().get(1)
                    : QinIrTypeRef.classType(Object.class.getName());
            return List.of(functionalTargetType(
                    "java.util.function.BiConsumer",
                    List.of(keyType, valueType)));
        }
        if ("sorted".equals(methodName)
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            QinIrTypeRef elementType = receiverType.typeArguments().isEmpty()
                    ? QinIrTypeRef.classType(Object.class.getName())
                    : receiverType.typeArguments().get(0);
            return List.of(functionalTargetType("java.util.Comparator", List.of(elementType, elementType)));
        }
        if ("thenComparing".equals(methodName)
                && argumentCount == 1
                && "java.util.Comparator".equals(receiverType.binaryName())
                && !receiverType.typeArguments().isEmpty()) {
            return List.of(functionalTargetType(
                    "java.util.function.Function",
                    List.of(receiverType.typeArguments().get(0), QinIrTypeRef.classType(Object.class.getName()))));
        }
        if ("thenComparingInt".equals(methodName)
                && argumentCount == 1
                && "java.util.Comparator".equals(receiverType.binaryName())
                && !receiverType.typeArguments().isEmpty()) {
            return List.of(functionalTargetType(
                    "java.util.function.ToIntFunction",
                    List.of(receiverType.typeArguments().get(0))));
        }
        if ("map".equals(methodName)
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            QinIrTypeRef mappedType = methodTypeArgumentNames.isEmpty()
                    ? QinIrTypeRef.classType(Object.class.getName())
                    : resolveType(methodTypeArgumentNames.get(0), packageName, importedTypes);
            return List.of(functionalTargetType(
                    "java.util.function.Function",
                    List.of(receiverType.typeArguments().get(0), mappedType)));
        }
        if ("mapToInt".equals(methodName)
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return List.of(functionalTargetType(
                    "java.util.function.ToIntFunction",
                    List.of(receiverType.typeArguments().get(0))));
        }
        if ("flatMapToInt".equals(methodName)
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            return List.of(functionalTargetType(
                    "java.util.function.Function",
                    List.of(
                            receiverType.typeArguments().get(0),
                            QinIrTypeRef.classType("java.util.stream.IntStream"))));
        }
        if ("flatMap".equals(methodName)
                && argumentCount == 1
                && "java.util.stream.Stream".equals(receiverType.binaryName())) {
            QinIrTypeRef mappedType = methodTypeArgumentNames.isEmpty()
                    ? QinIrTypeRef.classType(Object.class.getName())
                    : resolveType(methodTypeArgumentNames.get(0), packageName, importedTypes);
            return List.of(functionalTargetType(
                    "java.util.function.Function",
                    List.of(
                            receiverType.typeArguments().get(0),
                            QinIrTypeRef.classType("java.util.stream.Stream", List.of(mappedType)))));
        }
        return List.of();
    }

    static QinIrTypeRef listRemovalPredicateType(QinIrTypeRef receiver) {
        if (receiver == null || receiver.typeArguments().isEmpty()
                || !("java.util.List".equals(receiver.binaryName())
                     || "java.util.ArrayList".equals(receiver.binaryName()))) {
            return null;
        }
        return QinIrTypeRef.classType("java.util.function.Predicate", List.of(receiver.typeArguments().getFirst()));
    }

    private QinIrTypeRef functionalTargetType(String binaryName, List<QinIrTypeRef> parameterTypes) {
        return QinIrTypeRef.classType(binaryName, parameterTypes);
    }

    private List<QinIrTypeRef> lambdaParameterTypes(
            JavaAstLambdaExpression lambdaExpression,
            QinIrTypeRef targetParameterType,
            String packageName,
            Map<String, String> importedTypes) {
        if (!lambdaExpression.parameterTypeNames().isEmpty()) {
            List<QinIrTypeRef> explicitTypes = new ArrayList<>();
            for (String typeName : lambdaExpression.parameterTypeNames()) {
                explicitTypes.add(resolveType(typeName, packageName, importedTypes));
            }
            return explicitTypes;
        }
        return lambdaParameterTypes(targetParameterType, lambdaExpression.parameterNames().size());
    }

    private List<QinIrTypeRef> lambdaParameterTypes(QinIrTypeRef targetParameterType, int parameterCount) {
        if (targetParameterType == null || targetParameterType.typeArguments().isEmpty()) {
            return List.of();
        }
        if ("java.util.function.Function".equals(targetParameterType.binaryName()) && parameterCount == 1) {
            return List.of(targetParameterType.typeArguments().get(0));
        }
        if ("java.util.function.BiFunction".equals(targetParameterType.binaryName()) && parameterCount == 2) {
            return List.of(targetParameterType.typeArguments().get(0), targetParameterType.typeArguments().get(1));
        }
        if ("java.util.function.BiConsumer".equals(targetParameterType.binaryName()) && parameterCount == 2) {
            return List.of(targetParameterType.typeArguments().get(0), targetParameterType.typeArguments().get(1));
        }
        if ("java.util.Comparator".equals(targetParameterType.binaryName()) && parameterCount == 2) {
            return List.of(targetParameterType.typeArguments().get(0), targetParameterType.typeArguments().get(1));
        }
        if ("java.util.function.Predicate".equals(targetParameterType.binaryName()) && parameterCount == 1) {
            return List.of(targetParameterType.typeArguments().get(0));
        }
        if ("java.util.function.ToIntFunction".equals(targetParameterType.binaryName()) && parameterCount == 1) {
            return List.of(targetParameterType.typeArguments().get(0));
        }
        if ("java.util.function.Consumer".equals(targetParameterType.binaryName()) && parameterCount == 1) {
            return List.of(targetParameterType.typeArguments().get(0));
        }
        if ("com.github.benmanes.caffeine.cache.RemovalListener".equals(targetParameterType.binaryName())
                && parameterCount == 3
                && targetParameterType.typeArguments().size() >= 3) {
            return List.of(
                    targetParameterType.typeArguments().get(0),
                    targetParameterType.typeArguments().get(1),
                    targetParameterType.typeArguments().get(2));
        }
        return List.of();
    }

    private QinIrTypeRef genericCollectionReturnType(
            QinIrTypeRef receiverType,
            String methodName,
            int argumentCount) {
        if (!"get".equals(methodName) || argumentCount != 1 || receiverType.typeArguments().isEmpty()) {
            if (argumentCount == 0
                    && !receiverType.typeArguments().isEmpty()
                    && ("java.util.Deque".equals(receiverType.binaryName())
                    || "java.util.ArrayDeque".equals(receiverType.binaryName()))
                    && ("removeFirst".equals(methodName)
                    || "removeLast".equals(methodName)
                    || "pollFirst".equals(methodName)
                    || "pollLast".equals(methodName)
                    || "getFirst".equals(methodName)
                    || "getLast".equals(methodName)
                    || "peekFirst".equals(methodName)
                    || "peekLast".equals(methodName)
                    || "pop".equals(methodName)
                    || "poll".equals(methodName)
                    || "peek".equals(methodName)
                    || "remove".equals(methodName)
                    || "element".equals(methodName))) {
                return receiverType.typeArguments().get(0);
            }
            return null;
        }
        return switch (receiverType.binaryName()) {
            case "java.util.List", "java.util.ArrayList" -> receiverType.typeArguments().get(0);
            case "java.util.Map", "java.util.HashMap", "java.util.LinkedHashMap" ->
                receiverType.typeArguments().size() > 1 ? receiverType.typeArguments().get(1) : null;
            default -> null;
        };
    }

    private QinIrTypeRef arrayElementType(String binaryName) {
        if (!isArrayBinaryName(binaryName)) {
            return null;
        }
        String elementBinaryName = binaryName.substring(1);
        return switch (elementBinaryName) {
            case "Z" -> QinIrTypeRef.booleanType();
            case "B", "S", "I", "J", "C" -> QinIrTypeRef.intType();
            case "F", "D" -> QinIrTypeRef.doubleType();
            default -> {
                if (elementBinaryName.startsWith("L") && elementBinaryName.endsWith(";")) {
                    String className = elementBinaryName.substring(1, elementBinaryName.length() - 1);
                    if (String.class.getName().equals(className)) {
                        yield QinIrTypeRef.stringType();
                    }
                    yield QinIrTypeRef.classType(className);
                }
                if (elementBinaryName.startsWith("[")) {
                    yield QinIrTypeRef.classType(elementBinaryName);
                }
                yield QinIrTypeRef.classType(Object.class.getName());
            }
        };
    }

    private static boolean isArrayBinaryName(String binaryName) {
        return binaryName != null && binaryName.startsWith("[");
    }
}
