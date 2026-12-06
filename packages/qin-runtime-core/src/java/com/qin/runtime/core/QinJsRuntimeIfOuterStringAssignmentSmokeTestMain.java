package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmGlobal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsRuntimeIfOuterStringAssignmentSmokeTestMain {
    private QinJsRuntimeIfOuterStringAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-runtime-if-outer-string-assignment-");
        Files.writeString(root.resolve("qin.config.js"), "export default { name: \"qin-js-runtime-if-outer-string-assignment\" };\n",
                StandardCharsets.UTF_8);
        JavaEsmGlobal.setInterpretedCallCountLimit(50_000);
        try {
            Object result = new QinJsPackageRunner().runModuleSource(root, """
                    let current = "start";
                    const emptyParseDetected = true;
                    if (emptyParseDetected) {
                      current = "changed";
                    }
                    current;
                    """, "js_runtime_if_outer_string_assignment");
            if (!"changed".equals(String.valueOf(result))) {
                throw new IllegalStateException("Expected outer if string assignment to update outer scope, got: " + result);
            }
        } finally {
            JavaEsmGlobal.clearInterpretedCallCountLimit();
        }
        System.out.println("QinJsRuntimeIfOuterStringAssignmentSmokeTestMain OK");
    }
}
