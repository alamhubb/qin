package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS facade fields keep static Java IO receiver types.
 */
public final class QinJvmGeneratedTsBufferedWriterFieldStaticSmokeTestMain {
    private QinJvmGeneratedTsBufferedWriterFieldStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaIoBufferedWriter, __QinJavaIoFileWriter } from "@qin/java-sdk-js/tooling";

                class GeneratedTsBufferedWriterFieldProbe {
                  __qin_field_path: string | null = null as any;
                  __qin_field_writer: __QinJavaIoBufferedWriter | null = null as any;

                  init(path: string): void {
                    this.__qin_field_path = path;
                    this.__qin_field_writer = new __QinJavaIoBufferedWriter(
                      new __QinJavaIoFileWriter(this.__qin_field_path, false)
                    );
                  }

                  write(message: string): void {
                    if (this.__qin_field_writer != null) {
                      this.__qin_field_writer.write(message);
                      this.__qin_field_writer.newLine();
                      this.__qin_field_writer.flush();
                    }
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            if (!compiled.containsKey("GeneratedTsBufferedWriterFieldProbe")) {
                throw new IllegalStateException("Missing GeneratedTsBufferedWriterFieldProbe class");
            }
            System.out.println("QinJvmGeneratedTsBufferedWriterFieldStaticSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
