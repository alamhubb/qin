package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Checks primitive module bindings after control-flow and direct assignments. */
public final class QinMutableTopLevelBindingSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-mutable-top-level-");
        Path source = root.resolve("entry.qin");
        Files.writeString(source, """
                let caught: boolean = false;
                try { throw "expected"; }
                catch (error) { caught = true; }
                let text: string = "old";
                text = "updated";
                let count: number = 2 + 3;
                if (caught) { count += 1; }
                const snapshot: number = count;
                count = 9;
                let empty: any = null;
                empty = "filled";
                class Reader {
                    read(): string { return text + "/" + count; }
                }
                export const result = caught + "/" + text + "/" + count
                    + "/" + snapshot + "/" + empty + "/" + new Reader().read();
                """, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(source, root,
                        "probe.QinMutableTopLevelBinding", "mutable-top-level-v1");
        if (!"true/updated/9/6/filled/updated/9".equals(String.valueOf(result))) {
            throw new AssertionError("Unexpected mutable module binding result " + result);
        }
        System.out.println("QinMutableTopLevelBindingSmokeTestMain OK");
    }
}
