package com.qin.runtime.core;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrAssignmentExpression;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.pipeline.cfa.QinCfaCompileRequest;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassCompileResult;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassFile;
import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;

import java.lang.reflect.RecordComponent;
import java.nio.file.Path;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compiles module classes, then verifies each module's declaration classes with
 * the same external declaration index used by the in-memory module-class runner.
 */
public final class QinModuleDeclarationClassCompileProbeMain {
    private QinModuleDeclarationClassCompileProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        if (args == null || args.length < 3) {
            throw new IllegalArgumentException(
                    "Usage: QinModuleDeclarationClassCompileProbeMain <entry-file> <project-root> <class-name>");
        }
        Path entry = Path.of(args[0]).toAbsolutePath().normalize();
        Path root = Path.of(args[1]).toAbsolutePath().normalize();
        String className = args[2];
        QinCfaModuleClassCompileResult result = new QinSlimeCfaCompiler().compileModuleClasses(
                QinCfaCompileRequest.forJvm(entry, root, className));
        Map<String, QinIrClassDeclaration> declarationIndex = collectDeclarationIndex(result);
        if (Boolean.getBoolean("qin.moduleDeclarationProbe.printIndex")) {
            printNearbyDeclarationIndex(declarationIndex, "SlimeCstToAst");
        }
        printRequestedClassIr(result);
        verify("initializer", result.initializerClass(), declarationIndex);
        for (QinCfaModuleClassFile moduleClass : result.moduleClasses()) {
            verify("module", moduleClass, declarationIndex);
        }
        System.out.println("QinModuleDeclarationClassCompileProbeMain OK modules="
                + result.moduleClasses().size()
                + " declarations="
                + declarationIndex.size());
    }

    private static Map<String, QinIrClassDeclaration> collectDeclarationIndex(QinCfaModuleClassCompileResult result) {
        Map<String, QinIrClassDeclaration> index = new LinkedHashMap<>();
        addDeclarationIndex(index, result.initializerClass());
        for (QinCfaModuleClassFile moduleClass : result.moduleClasses()) {
            addDeclarationIndex(index, moduleClass);
        }
        return Map.copyOf(index);
    }

    private static void printRequestedClassIr(QinCfaModuleClassCompileResult result) {
        String requestedClass = System.getProperty("qin.moduleDeclarationProbe.printClass");
        if (requestedClass == null || requestedClass.isBlank()) {
            requestedClass = System.getenv("QIN_MODULE_DECLARATION_PROBE_PRINT_CLASS");
        }
        if (requestedClass == null || requestedClass.isBlank()) {
            return;
        }
        printRequestedClassIr(result.initializerClass(), requestedClass);
        for (QinCfaModuleClassFile moduleClass : result.moduleClasses()) {
            printRequestedClassIr(moduleClass, requestedClass);
        }
    }

    private static void printRequestedClassIr(QinCfaModuleClassFile moduleClass, String requestedClass) {
        if (moduleClass == null || moduleClass.loweredProgram() == null) {
            return;
        }
        for (QinIrClassDeclaration declaration : moduleClass.loweredProgram().classDeclarations()) {
            if (!requestedClass.equals(declaration.binaryName()) && !requestedClass.equals(declaration.simpleName())) {
                continue;
            }
            System.out.println("requestedClassIr file=" + moduleClass.sourceFile()
                    + " moduleIndex=" + moduleClass.moduleIndex()
                    + " binary=" + declaration.binaryName()
                    + " simple=" + declaration.simpleName()
                    + " fields=" + declaration.fields());
            for (QinIrMethodDeclaration method : declaration.methods()) {
                System.out.println("requestedMethodIr owner=" + declaration.binaryName()
                        + " name=" + method.name()
                        + " static=" + method.staticMethod()
                        + " return=" + method.returnType()
                        + " params=" + method.parameters()
                        + " superArguments=" + method.superArguments()
                        + " bodyStatements=" + method.bodyStatements()
                        + " returnExpression=" + method.returnExpression()
                        + " runtimeFunctionDefinition=" + method.runtimeFunctionDefinition());
            }
        }
    }

    private static void addDeclarationIndex(Map<String, QinIrClassDeclaration> index, QinCfaModuleClassFile moduleClass) {
        if (moduleClass == null || moduleClass.loweredProgram() == null) {
            return;
        }
        for (QinIrClassDeclaration declaration : moduleClass.loweredProgram().classDeclarations()) {
            if (declaration.binaryName() == null || declaration.binaryName().isBlank()) {
                continue;
            }
            index.put(declaration.binaryName(), declaration);
            if (declaration.simpleName() != null && !declaration.simpleName().isBlank()) {
                index.putIfAbsent(declaration.simpleName(), declaration);
            }
        }
    }

    private static void verify(
            String label,
            QinCfaModuleClassFile moduleClass,
            Map<String, QinIrClassDeclaration> declarationIndex) {
        if (moduleClass == null
                || moduleClass.loweredProgram() == null
                || moduleClass.loweredProgram().classDeclarations().isEmpty()) {
            return;
        }
        try {
            new QinJvmDeclarationClassEmitter().compileAllClasses(
                    moduleClass.loweredProgram(),
                    declarationIndex);
            System.out.println("declarationCompile=ok"
                    + " label=" + label
                    + " moduleIndex=" + moduleClass.moduleIndex()
                    + " file=" + moduleClass.sourceFile());
        } catch (RuntimeException error) {
            printFailureIr(moduleClass);
            printNearbyDeclarationIndex(declarationIndex, "RuntimeStore");
            throw new IllegalStateException(
                    "Declaration class compile failed"
                            + " label=" + label
                            + " moduleIndex=" + moduleClass.moduleIndex()
                            + " file=" + moduleClass.sourceFile(),
                    error);
        }
    }

    private static void printNearbyDeclarationIndex(
            Map<String, QinIrClassDeclaration> declarationIndex,
            String needle) {
        if (declarationIndex == null || declarationIndex.isEmpty()) {
            System.out.println("failureDeclarationIndex empty");
            return;
        }
        for (Map.Entry<String, QinIrClassDeclaration> entry : declarationIndex.entrySet()) {
            String key = entry.getKey();
            QinIrClassDeclaration declaration = entry.getValue();
            String binaryName = declaration == null ? null : declaration.binaryName();
            String simpleName = declaration == null ? null : declaration.simpleName();
            if ((key != null && key.contains(needle))
                    || (binaryName != null && binaryName.contains(needle))
                    || (simpleName != null && simpleName.contains(needle))) {
                System.out.println("failureDeclarationIndex key=" + key
                        + " binary=" + binaryName
                        + " simple=" + simpleName
                        + " methods=" + (declaration == null ? -1 : declaration.methods().size()));
                if (declaration != null) {
                    for (QinIrMethodDeclaration method : declaration.methods()) {
                        System.out.println("failureDeclarationMethod"
                                + " owner=" + binaryName
                                + " name=" + method.name()
                                + " static=" + method.staticMethod()
                                + " return=" + method.returnType()
                                + " params=" + method.parameters().size()
                                + " bodyStatements=" + method.bodyStatements().size()
                                + " returnExpression=" + (method.returnExpression() == null
                                ? "<null>"
                                : method.returnExpression().getClass().getSimpleName()));
                    }
                }
            }
        }
    }

    private static void printFailureIr(QinCfaModuleClassFile moduleClass) {
        System.out.println("failureIr file=" + moduleClass.sourceFile()
                + " moduleIndex=" + moduleClass.moduleIndex());
        for (QinIrClassDeclaration declaration : moduleClass.loweredProgram().classDeclarations()) {
            System.out.println("failureClass binary=" + declaration.binaryName()
                    + " simple=" + declaration.simpleName()
                    + " super=" + declaration.superType()
                    + " methods=" + declaration.methods().size());
        }
        for (QinIrConstDeclaration declaration : moduleClass.loweredProgram().declarations()) {
            if ("SlimeAstTypeName".equals(declaration.name())
                    || declaration.name().contains("SlimeAstTypeName")) {
                System.out.println("failureDeclaration name=" + declaration.name()
                        + " initializerClass=" + declaration.initializer().getClass().getSimpleName()
                        + " initializer=" + declaration.initializer());
            }
        }
        for (QinIrClassDeclaration declaration : moduleClass.loweredProgram().classDeclarations()) {
            printUnsupportedAssignments(declaration);
            if (!"CssTsCstToAst".equals(declaration.simpleName())
                    && !"CssTsCstToAst".equals(declaration.binaryName())) {
                continue;
            }
            System.out.println("failureClass binary=" + declaration.binaryName()
                    + " methods=" + declaration.methods().size()
                    + " super=" + declaration.superType());
            for (QinIrMethodDeclaration method : declaration.methods()) {
                if ("createCsstsImport".equals(method.name())) {
                    System.out.println("failureMethod name=" + method.name()
                            + " returnExpression=" + method.returnExpression()
                            + " bodyStatements=" + method.bodyStatements());
                }
            }
        }
    }

    private static void printUnsupportedAssignments(QinIrClassDeclaration declaration) {
        for (QinIrExpression initializer : declaration.staticInitializers()) {
            printUnsupportedAssignments(
                    "class=" + declaration.binaryName() + " staticInitializer",
                    initializer);
        }
        for (QinIrMethodDeclaration method : declaration.methods()) {
            String owner = "class=" + declaration.binaryName() + " method=" + method.name();
            printUnsupportedAssignments(owner + " returnExpression", method.returnExpression());
            printUnsupportedAssignments(owner + " bodyStatements", method.bodyStatements());
            printUnsupportedAssignments(owner + " superArguments", method.superArguments());
            printUnsupportedAssignments(owner + " runtimeFunctionDefinition", method.runtimeFunctionDefinition());
        }
    }

    private static void printUnsupportedAssignments(String owner, Object root) {
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        printUnsupportedAssignments(owner, "$", root, seen);
    }

    private static void printUnsupportedAssignments(
            String owner,
            String path,
            Object value,
            Set<Object> seen) {
        if (value == null) {
            return;
        }
        if (value instanceof String
                || value instanceof Number
                || value instanceof Boolean
                || value instanceof Character
                || value instanceof Enum<?>) {
            return;
        }
        if (!seen.add(value)) {
            return;
        }
        if (value instanceof QinIrAssignmentExpression assignmentExpression
                && !"=".equals(assignmentExpression.operator())) {
            System.out.println("unsupportedAssignment owner=" + owner
                    + " path=" + path
                    + " operator=" + assignmentExpression.operator()
                    + " target=" + assignmentExpression.target()
                    + " value=" + assignmentExpression.value()
                    + " expression=" + assignmentExpression);
        }
        if (value instanceof Iterable<?> iterable) {
            int index = 0;
            for (Object element : iterable) {
                printUnsupportedAssignments(owner, path + "[" + index + "]", element, seen);
                index++;
            }
            return;
        }
        Class<?> valueClass = value.getClass();
        if (!valueClass.isRecord()
                || valueClass.getPackageName() == null
                || !valueClass.getPackageName().startsWith("com.qin.lang.ir")) {
            return;
        }
        for (RecordComponent component : valueClass.getRecordComponents()) {
            try {
                Object child = component.getAccessor().invoke(value);
                printUnsupportedAssignments(owner, path + "." + component.getName(), child, seen);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException(
                        "Unable to inspect IR component "
                                + valueClass.getName()
                                + "."
                                + component.getName(),
                        error);
            }
        }
    }
}
