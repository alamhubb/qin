package com.qin.runtime.core;

import java.nio.file.Path;

public final class QinModuleClassLongToNumberFieldSmokeTestMain {
    private QinModuleClassLongToNumberFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { __QinJavaUtilConcurrentAtomicLong, __QinJavaUtilConcurrentAtomicLong as AtomicLong } from "@qin/java-sdk-js";

                class LongToNumberFieldProbe {
                  static __qin_field_NEXT: __QinJavaUtilConcurrentAtomicLong | null = new AtomicLong();
                  __qin_field_id: number | null = 0 as any;

                  constructor() {
                    this.__qin_field_id = LongToNumberFieldProbe.__qin_field_NEXT.incrementAndGet();
                  }

                  id(): number {
                    return this.__qin_field_id;
                  }
                }

                const probe = new LongToNumberFieldProbe();
                probe.id();
                """, "module_class_long_to_number_field");
        if (!(result instanceof Number number) || number.doubleValue() != 1.0d) {
            throw new IllegalStateException("Unexpected Long to number field result: " + result);
        }
        System.out.println("QinModuleClassLongToNumberFieldSmokeTestMain OK");
    }
}
