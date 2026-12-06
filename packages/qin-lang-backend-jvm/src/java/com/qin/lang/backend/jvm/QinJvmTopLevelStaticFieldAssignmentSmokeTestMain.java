package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves top-level assignments to generated class constants create static
 * declaration fields that later class methods can read.
 */
public final class QinJvmTopLevelStaticFieldAssignmentSmokeTestMain {
    private QinJvmTopLevelStaticFieldAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaUtilRegexPattern {
                  constructor(flags) {
                    this.__flags = flags
                  }

                  caseInsensitive(): any {
                    return ((__qin_binary__("!=", __qin_binary__("&", this.__flags, __QinJavaUtilRegexPattern.CASE_INSENSITIVE), 0.0)) ? "yes" : "no")
                  }
                }

                __QinJavaUtilRegexPattern.CASE_INSENSITIVE = 2
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Class<?> defined = new ByteArrayClassLoader().define(
                "__QinJavaUtilRegexPattern",
                compiled.get("__QinJavaUtilRegexPattern"));
        defined.getField("CASE_INSENSITIVE").set(null, 2.0d);
        Object instance = defined.getDeclaredConstructor(Object.class).newInstance(2.0d);
        Object result = defined.getDeclaredMethod("caseInsensitive").invoke(instance);
        if (!"yes".equals(result)) {
            throw new IllegalStateException("Unexpected static field assignment result: " + result);
        }

        System.out.println("QinJvmTopLevelStaticFieldAssignmentSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
