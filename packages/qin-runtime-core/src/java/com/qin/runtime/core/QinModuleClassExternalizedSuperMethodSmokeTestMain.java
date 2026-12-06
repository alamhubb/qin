package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for externalized generated methods that still contain a
 * source-level {@code super.method(...)} call. Generated Subhuti raw methods
 * are intentionally externalized to runtime function definitions, but they
 * still execute on JVM module classes and must resolve the Java superclass
 * method instead of losing the super owner context.
 */
public final class QinModuleClassExternalizedSuperMethodSmokeTestMain {
    private QinModuleClassExternalizedSuperMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        proveExternalizedSuperMethodUsesLexicalOwner();
        proveExternalizedGeneratedRawSuperMethodSkipsReceiverSuperclass();
        System.out.println("QinModuleClassExternalizedSuperMethodSmokeTestMain OK");
    }

    private static void proveExternalizedSuperMethodUsesLexicalOwner() throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-externalized-super-method-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class BaseParser {
                  marker: any = "";

                  __qin_subhuti_raw_AssignmentExpression(value: any): any {
                    this.marker = "base-" + value;
                    return this.marker;
                  }
                }

                class SlimeParser extends BaseParser {
                  __qin_subhuti_raw_AssignmentExpression(value: any): any {
                    super.__qin_subhuti_raw_AssignmentExpression(value);
                    return this.marker + "-child";
                  }
                }

                class OvsParser extends SlimeParser {
                }

                export const result = new OvsParser().__qin_subhuti_raw_AssignmentExpression("ok");
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassExternalizedSuperMethodSmoke",
                "externalized-super-method");
        if (!"base-ok-child".equals(result)) {
            throw new IllegalStateException("Expected externalized super method result, got: " + result);
        }
    }

    private static void proveExternalizedGeneratedRawSuperMethodSkipsReceiverSuperclass() throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-externalized-super-raw-method-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class SlimeParserRuntimeBase {
                  marker: any = "";

                  __qin_subhuti_raw_PrimaryExpression(value: any): any {
                    this.marker = this.marker + "runtime-" + value;
                    return this.marker;
                  }
                }

                class SlimeParser extends SlimeParserRuntimeBase {
                  __qin_subhuti_raw_PrimaryExpression(value: any): any {
                    this.marker = this.marker + "slime-";
                    super.__qin_subhuti_raw_PrimaryExpression(value);
                    return this.marker + "-done";
                  }
                }

                class QinParser extends SlimeParser {
                }

                class CssTsParser extends QinParser {
                }

                export const result = new CssTsParser().__qin_subhuti_raw_PrimaryExpression("ok");
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassExternalizedSuperRawMethodSmoke",
                "externalized-super-raw-method");
        if (!"slime-runtime-ok-done".equals(result)) {
            throw new IllegalStateException("Expected externalized raw super method result, got: " + result);
        }
    }
}
