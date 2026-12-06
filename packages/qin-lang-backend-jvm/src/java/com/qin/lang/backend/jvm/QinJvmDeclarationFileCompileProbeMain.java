package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrForEachStatement;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused diagnostic for compiling declaration classes from one lowered source file.
 */
public final class QinJvmDeclarationFileCompileProbeMain {
    private QinJvmDeclarationFileCompileProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException("Usage: QinJvmDeclarationFileCompileProbeMain <source-file>");
        }
        if (args.length >= 3) {
            try {
                Class<?> probeMain = Class.forName("com.qin.runtime.core.QinModuleDeclarationClassCompileProbeMain");
                probeMain.getMethod("main", String[].class).invoke(null, (Object) args);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Unable to delegate to QinModuleDeclarationClassCompileProbeMain", error);
            }
            return;
        }
        Path file = Path.of(args[0]).toAbsolutePath().normalize();
        String source = Files.readString(file, StandardCharsets.UTF_8);
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        System.out.println("file=" + file);
        System.out.println("declarations=" + program.declarations().size());
        System.out.println("classes=" + program.classDeclarations().size());
        if (program.classDeclarations().isEmpty()) {
            return;
        }
        printDeclarationForOfFacts(program);
        printRequestedClassIr(program);
        System.out.println("compiledClasses=" + new QinJvmDeclarationClassEmitter()
                .compileAllClasses(program)
                .keySet());
    }

    private static void printRequestedClassIr(QinIrProgram program) {
        String requestedClass = System.getProperty("qin.declarationFileProbe.printClass");
        if (requestedClass == null || requestedClass.isBlank()) {
            requestedClass = System.getenv("QIN_DECLARATION_FILE_PROBE_PRINT_CLASS");
        }
        if (requestedClass == null || requestedClass.isBlank()) {
            return;
        }
        for (QinIrClassDeclaration declaration : program.classDeclarations()) {
            if (!requestedClass.equals(declaration.binaryName()) && !requestedClass.equals(declaration.simpleName())) {
                continue;
            }
            System.out.println("requestedClassIr binary=" + declaration.binaryName()
                    + " simple=" + declaration.simpleName()
                    + " fields=" + declaration.fields());
            declaration.methods().forEach(method -> System.out.println("requestedMethodIr"
                    + " owner=" + declaration.binaryName()
                    + " name=" + method.name()
                    + " static=" + method.staticMethod()
                    + " return=" + method.returnType()
                    + " params=" + method.parameters()
                    + " superArguments=" + method.superArguments()
                    + " bodyStatements=" + method.bodyStatements()
                    + " returnExpression=" + method.returnExpression()
                    + " runtimeFunctionDefinition=" + method.runtimeFunctionDefinition()));
        }
    }

    private static void printDeclarationForOfFacts(QinIrProgram program) {
        for (QinIrClassDeclaration declaration : program.classDeclarations()) {
            declaration.fields().forEach(field -> System.out.println("fieldType"
                    + " owner=" + declaration.binaryName()
                    + " name=" + field.name()
                    + " type=" + field.type()));
            declaration.methods().forEach(method -> {
                method.parameters().forEach(parameter -> System.out.println("parameterType"
                            + " owner=" + declaration.binaryName()
                            + " method=" + method.name()
                            + " name=" + parameter.name()
                            + " type=" + parameter.type()));
                method.bodyStatements().stream()
                    .filter(QinIrForEachStatement.class::isInstance)
                    .map(QinIrForEachStatement.class::cast)
                    .forEach(forEach -> System.out.println("forOfType"
                            + " owner=" + declaration.binaryName()
                            + " method=" + method.name()
                            + " item=" + forEach.itemName()
                            + " itemType=" + forEach.itemType()
                            + " iterable=" + forEach.iterable()));
            });
        }
    }
}
