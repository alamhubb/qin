package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmGlobal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsRuntimeIfOuterAssignmentSmokeTestMain {
    private QinJsRuntimeIfOuterAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-runtime-if-outer-assignment-");
        Files.writeString(root.resolve("qin.config.js"), "export default { name: \"qin-js-runtime-if-outer-assignment\" };\n",
                StandardCharsets.UTF_8);
        JavaEsmGlobal.setInterpretedCallCountLimit(50_000);
        try {
            Object result = new QinJsPackageRunner().runModuleSource(root, """
                    let current = "start";
                    let parseFailure = null;
                    const emptyParseDetected = true;
                    if (parseFailure == null) {
                      if (emptyParseDetected) {
                        parseFailure = { parseOk: false, transformOk: false, reason: "empty" };
                      }
                    }
                    current + ";" + (parseFailure ? parseFailure.reason : "none");
                    """, "js_runtime_if_outer_assignment");
            if (!"start;empty".equals(String.valueOf(result))) {
                throw new IllegalStateException("Expected outer if assignment to update outer scope, got: " + result);
            }
        } finally {
            JavaEsmGlobal.clearInterpretedCallCountLimit();
        }
        System.out.println("QinJsRuntimeIfOuterAssignmentSmokeTestMain OK");
    }
}
