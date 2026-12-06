package com.qin.runtime.core;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.pipeline.cfa.QinCfaCompileRequest;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassCompileResult;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassFile;
import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Proves generated Subhuti compile-only DSL facades lower to their Java owner
 * instead of a dynamic module/global object receiver.
 */
public final class QinSubhutiCompileOnlyDslStaticOwnerSmokeTestMain {
    private QinSubhutiCompileOnlyDslStaticOwnerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-subhuti-compile-only-dsl-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                const __QinSubhutiCompileOnlyDsl = {
                  __fail(name) {
                    throw new Error("SubhutiCompileOnlyDsl." + name + " is compile-time-only");
                  },
                  Or(..._args) { return this.__fail("Or"); },
                  Option(..._args) { return this.__fail("Option"); },
                  Many(..._args) { return this.__fail("Many"); },
                  AtLeastOne(..._args) { return this.__fail("AtLeastOne"); },
                  gate(..._args) { return this.__fail("gate"); }
                };
                const SubhutiCompileOnlyDsl = __QinSubhutiCompileOnlyDsl;

                class ProbeParser {
                  raw() {
                    SubhutiCompileOnlyDsl.Option(__qin_java_functional(() => {
                      return this.item();
                    }));
                    SubhutiCompileOnlyDsl.Many(__qin_java_functional(() => {
                      return this.item();
                    }));
                    __QinSubhutiCompileOnlyDsl.AtLeastOne(__qin_java_functional(() => {
                      return this.item();
                    }));
                    SubhutiCompileOnlyDsl.Or(
                      SubhutiCompileOnlyDsl.gate((() => {
                        const __qin_bound_receiver = this;
                        return __qin_bound_receiver.guard.bind(__qin_bound_receiver);
                      })(), __qin_java_functional(() => {
                        return this.item();
                      })),
                      __qin_java_functional(() => {
                        return this.item();
                      }));
                  }

                  guard() {
                    return true;
                  }

                  item() {
                  }
                }

                export const ProbeParserRef = ProbeParser;
                """, StandardCharsets.UTF_8);

        String previousDynamicMode = System.getProperty("qin.dynamicSemanticMode");
        try {
            System.setProperty("qin.dynamicSemanticMode", "error");
            QinCfaModuleClassCompileResult compiled = new QinSlimeCfaCompiler().compileModuleClasses(
                    QinCfaCompileRequest.forJvm(entry, root, "probe.QinSubhutiCompileOnlyDslStaticOwnerSmoke"));
            Map<String, QinIrClassDeclaration> declarationIndex = collectDeclarationIndex(compiled);
            boolean sawProbeParser = false;
            for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
                if (moduleClassFile.loweredProgram().classDeclarations().isEmpty()) {
                    continue;
                }
                for (QinIrClassDeclaration declaration : moduleClassFile.loweredProgram().classDeclarations()) {
                    if ("ProbeParser".equals(declaration.simpleName())) {
                        sawProbeParser = true;
                    }
                }
                new QinJvmDeclarationClassEmitter()
                        .compileAllClasses(moduleClassFile.loweredProgram(), declarationIndex);
            }
            if (!sawProbeParser) {
                throw new IllegalStateException("ProbeParser declaration was not lowered.");
            }
        } finally {
            if (previousDynamicMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousDynamicMode);
            }
        }

        System.out.println("QinSubhutiCompileOnlyDslStaticOwnerSmokeTestMain OK");
    }

    private static Map<String, QinIrClassDeclaration> collectDeclarationIndex(
            QinCfaModuleClassCompileResult compiled) {
        Map<String, QinIrClassDeclaration> declarationIndex = new LinkedHashMap<>();
        for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
            for (QinIrClassDeclaration declaration : moduleClassFile.loweredProgram().classDeclarations()) {
                declarationIndex.put(declaration.binaryName(), declaration);
            }
        }
        return declarationIndex;
    }
}
