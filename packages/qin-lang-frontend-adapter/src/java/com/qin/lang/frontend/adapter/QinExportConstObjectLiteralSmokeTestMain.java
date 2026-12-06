package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrProgram;

/**
 * Smoke test for generated-package style {@code export const x = { ... }}
 * object literal lowering.
 */
public final class QinExportConstObjectLiteralSmokeTestMain {
    private QinExportConstObjectLiteralSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                export const qinJavaSdkCompatibility = {
                  target: "java8-web-subset",
                  supported: {
                    "java.lang.String": "partial",
                    "java.util.ArrayDeque": "partial"
                  },
                  unsupported: ["JNI", "Unsafe"]
                };
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        if (program.declarations().size() != 1) {
            throw new IllegalStateException("Expected one declaration, got " + program.declarations().size());
        }
        QinIrConstDeclaration declaration = program.declarations().get(0);
        if (!"qinJavaSdkCompatibility".equals(declaration.name())) {
            throw new IllegalStateException("Unexpected declaration name: " + declaration.name());
        }
        if (!(declaration.initializer() instanceof QinIrObjectLiteral objectLiteral)) {
            throw new IllegalStateException(
                    "Expected exported const initializer to be QinIrObjectLiteral, got "
                            + declaration.initializer().getClass().getSimpleName()
                            + ": "
                            + declaration.initializer());
        }
        if (objectLiteral.properties().size() != 3) {
            throw new IllegalStateException("Expected three top-level properties, got "
                    + objectLiteral.properties().size());
        }
        QinIrObjectLiteral supported = objectLiteral.properties().stream()
                .filter(property -> "supported".equals(property.key()))
                .findFirst()
                .map(property -> property.value())
                .filter(QinIrObjectLiteral.class::isInstance)
                .map(QinIrObjectLiteral.class::cast)
                .orElseThrow(() -> new IllegalStateException("Expected supported to be a nested object literal"));
        if (supported.properties().size() != 2) {
            throw new IllegalStateException("Expected two supported entries, got "
                    + supported.properties().size());
        }
        QinIrArrayLiteral unsupported = objectLiteral.properties().stream()
                .filter(property -> "unsupported".equals(property.key()))
                .findFirst()
                .map(property -> property.value())
                .filter(QinIrArrayLiteral.class::isInstance)
                .map(QinIrArrayLiteral.class::cast)
                .orElseThrow(() -> new IllegalStateException("Expected unsupported to be an array literal"));
        if (unsupported.elements().size() != 2) {
            throw new IllegalStateException("Expected two unsupported entries, got "
                    + unsupported.elements().size());
        }

        System.out.println("QinExportConstObjectLiteralSmokeTestMain passed.");
    }
}
