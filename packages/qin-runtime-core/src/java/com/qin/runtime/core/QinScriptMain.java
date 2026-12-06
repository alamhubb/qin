package com.qin.runtime.core;

import com.qin.lang.module.resolver.QinModuleGraphBuilder;
import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import com.qin.parser.QinParserFacade;
import com.slime.ast.nodes.misc.ImportSpecifier;
import com.slime.ast.nodes.modules.ImportDeclaration;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Runs a Qin source file and its imports through the JVM module compiler. */
public final class QinScriptMain {
    private QinScriptMain() {
    }

    public static List<String[]> javaImports(Path root, Path source) throws Exception {
        var parser = new QinParserFacade();
        List<String[]> imports = new ArrayList<>();
        for (var module : new QinModuleGraphBuilder(root).build(source).modules()) {
            if (!module.source().contains("java:")) {
                continue;
            }
            var program = parser.parseProgram(module.source());
            for (var statement : program.body()) {
                if (statement instanceof ImportDeclaration declaration
                        && declaration.source() != null && declaration.source().value() instanceof String specifier
                        && specifier.startsWith("java:")) {
                    for (var binding : declaration.specifiers()) {
                        if (binding instanceof ImportSpecifier named) {
                            imports.add(new String[]{specifier, named.imported().name(), module.file().toString()});
                        }
                    }
                }
            }
        }
        return imports;
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: QinScriptMain <project-root> <file.qin>");
        }
        Path root = Path.of(args[0]);
        Path source = root.resolve(args[1]);
        var parent = Thread.currentThread().getContextClassLoader();
        var runner = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler(),
                parent == null ? QinScriptMain.class.getClassLoader() : parent);
        runner.compileAndRunModuleClasses(source, root, "com.qin.runtime.generated.Script",
                System.getProperty("java.class.path"));
    }
}
