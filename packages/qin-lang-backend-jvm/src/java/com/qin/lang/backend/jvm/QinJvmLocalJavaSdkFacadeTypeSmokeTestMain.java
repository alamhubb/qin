package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves locally declared Java SDK facade classes keep their local field
 * surface instead of being canonicalized to the external JDK class.
 */
public final class QinJvmLocalJavaSdkFacadeTypeSmokeTestMain {
    private QinJvmLocalJavaSdkFacadeTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class __QinJavaTimeFormatDateTimeFormatter {
                  __pattern: string = ""
                  static ofPattern(pattern: string): __QinJavaTimeFormatDateTimeFormatter {
                    return new __QinJavaTimeFormatDateTimeFormatter()
                  }
                }
                class __QinJavaTimeLocalDateTime {
                  format(formatter: __QinJavaTimeFormatDateTimeFormatter): string {
                    const pattern = formatter == null ? "" : formatter.__pattern
                    return pattern
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            System.out.println("QinJvmLocalJavaSdkFacadeTypeSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
