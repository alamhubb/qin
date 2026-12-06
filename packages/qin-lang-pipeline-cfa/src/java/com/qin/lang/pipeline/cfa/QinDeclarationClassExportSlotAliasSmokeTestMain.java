package com.qin.lang.pipeline.cfa;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.module.resolver.QinLinkedModuleSection;
import com.qin.lang.module.resolver.QinLinkedModuleSource;
import com.qin.lang.module.resolver.QinLinkedModuleSourceEmitter;
import com.qin.lang.module.resolver.QinModuleGraph;
import com.qin.lang.module.resolver.QinModuleGraphBuilder;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves declaration class export slots follow default/re-export alias chains.
 */
public final class QinDeclarationClassExportSlotAliasSmokeTestMain {
    private QinDeclarationClassExportSlotAliasSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-declaration-slot-alias-");
        Path base = root.resolve("base.ts");
        Path barrel = root.resolve("barrel.ts");
        Path namedBarrel = root.resolve("named-barrel.ts");
        Path namedReexport = root.resolve("named-reexport.ts");
        Path reexport = root.resolve("reexport.ts");
        Path derived = root.resolve("derived.ts");

        Files.writeString(base, """
                export class BaseParser {
                  value(): number {
                    return 7
                  }
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(barrel, """
                import { BaseParser as ImportedBaseParser } from './base.ts'
                export default ImportedBaseParser
                """, StandardCharsets.UTF_8);
        Files.writeString(reexport, """
                export { default as ReExportedBaseParser } from './barrel.ts'
                """, StandardCharsets.UTF_8);
        Files.writeString(namedBarrel, """
                export { BaseParser as NamedBaseParser } from './base.ts'
                """, StandardCharsets.UTF_8);
        Files.writeString(namedReexport, """
                export { NamedBaseParser } from './named-barrel.ts'
                """, StandardCharsets.UTF_8);
        Files.writeString(derived, """
                import BaseParserDefault from './barrel.ts'
                import { ReExportedBaseParser } from './reexport.ts'
                import { NamedBaseParser } from './named-reexport.ts'

                export class DirectDerivedParser extends BaseParserDefault {
                  direct(): number {
                    return this.value()
                  }
                }

                export class ReExportDerivedParser extends ReExportedBaseParser {
                  indirect(): number {
                    return this.value()
                  }
                }

                export class ConstructorUser extends BaseParserDefault {
                  constructor() {
                    super(new ReExportedBaseParser())
                  }
                }

                export class NamedConstructorUser extends BaseParserDefault {
                  constructor() {
                    super(new NamedBaseParser())
                  }
                }
                """, StandardCharsets.UTF_8);

        QinModuleGraph graph = new QinModuleGraphBuilder().build(derived);
        QinLinkedModuleSource linked = new QinLinkedModuleSourceEmitter().emit(graph);
        Map<String, String> exportSlots = declarationClassExportSlots(linked);

        QinLinkedModuleSection derivedSection = linked.moduleSections().stream()
                .filter(section -> section.file().equals(derived.toAbsolutePath().normalize()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing derived module section"));
        QinIrProgram program = new QinFrontendLowerer().lowerSource(derivedSection.classSource(), exportSlots);

        requireSuperType(program, "DirectDerivedParser", "BaseParser");
        requireSuperType(program, "ReExportDerivedParser", "BaseParser");
        requireSuperArgumentConstructorOwner(program, "ConstructorUser", "BaseParser");
        requireSuperArgumentConstructorOwner(program, "NamedConstructorUser", "BaseParser");
        System.out.println("QinDeclarationClassExportSlotAliasSmokeTestMain OK");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> declarationClassExportSlots(QinLinkedModuleSource linked) throws Exception {
        Method method = QinSlimeCfaCompiler.class.getDeclaredMethod(
                "buildDeclarationClassExportSlots",
                QinLinkedModuleSource.class);
        method.setAccessible(true);
        return (Map<String, String>) method.invoke(new QinSlimeCfaCompiler(), linked);
    }

    private static void requireSuperType(QinIrProgram program, String className, String expectedSuperType) {
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> className.equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing class declaration: " + className));
        if (!expectedSuperType.equals(declaration.superType().binaryName())) {
            throw new IllegalStateException("Unexpected superclass for " + className + ": "
                    + declaration.superType());
        }
    }

    private static void requireSuperArgumentConstructorOwner(QinIrProgram program, String className, String expectedOwner) {
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> className.equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing class declaration: " + className));
        QinIrMethodDeclaration constructor = declaration.methods().stream()
                .filter(candidate -> "constructor".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing constructor on " + className));
        if (constructor.superArguments().size() != 1
                || !(constructor.superArguments().get(0) instanceof QinIrJavaNewExpression javaNewExpression)) {
            throw new IllegalStateException("Expected Java new super argument for " + className + ", got "
                    + constructor.superArguments());
        }
        if (!expectedOwner.equals(javaNewExpression.ownerBinaryName())) {
            throw new IllegalStateException("Unexpected constructor owner for " + className + ": "
                    + javaNewExpression.ownerBinaryName());
        }
    }
}
