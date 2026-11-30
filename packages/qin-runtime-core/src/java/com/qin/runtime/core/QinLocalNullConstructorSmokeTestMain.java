package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinLocalNullConstructorSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-null-constructor-");
        Path entry = root.resolve("entry.qin");
        Files.writeString(entry, """
                class Payload { value: string; constructor() { this.value = "present"; } }
                class Box {
                    payload: Payload;
                    constructor(payload: Payload) { this.payload = payload; }
                    empty(): boolean { return this.payload == null; }
                }
                class Child extends Box { constructor() { super(null); } }
                export const result = new Box(null).empty() + "/"
                    + new Box(new Payload()).empty() + "/" + new Child().empty();
                """, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(entry, root, "probe.QinLocalNullConstructor", "null-constructor-v1");
        if (!"true/false/true".equals(String.valueOf(result))) {
            throw new AssertionError("Unexpected null constructor result " + result);
        }
        System.out.println("QinLocalNullConstructorSmokeTestMain OK");
    }
}
