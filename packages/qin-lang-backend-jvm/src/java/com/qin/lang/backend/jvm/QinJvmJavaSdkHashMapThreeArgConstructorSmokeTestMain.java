package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves the generated Java SDK HashMap facade can represent the LinkedHashMap
 * three-argument constructor used by generated parser/cache sources.
 */
public final class QinJvmJavaSdkHashMapThreeArgConstructorSmokeTestMain {
    private QinJvmJavaSdkHashMapThreeArgConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/qin-parser-ts/com/subhuti/cache/SubhutiPackratCache.ts")
                .toAbsolutePath()
                .normalize();
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (!compiled.containsKey("com_subhuti_cache_SubhutiPackratCache")) {
            throw new IllegalStateException("Expected SubhutiPackratCache declaration class from " + sourceFile);
        }

        System.out.println("QinJvmJavaSdkHashMapThreeArgConstructorSmokeTestMain OK");
    }
}
