package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves generated Java IO facade calls such as DataOutputStream.writeInt use
 * reflected static JVM invocation instead of dynamic method helpers.
 */
public final class QinJvmJavaIoDataOutputStreamStaticSmokeTestMain {
    private QinJvmJavaIoDataOutputStreamStaticSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class JavaIoDataOutputStreamStaticProbe {
                  static encode(): void {
                    let bytes: __QinJavaIoByteArrayOutputStream = new __QinJavaIoByteArrayOutputStream()
                    let output: __QinJavaIoDataOutputStream | null = null
                    output = new __QinJavaIoDataOutputStream(bytes)
                    output.writeInt(1.0)
                    output.writeUTF("ok")
                    output.close()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            System.out.println("QinJvmJavaIoDataOutputStreamStaticSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
