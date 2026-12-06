package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Proves generated Slime AST interface annotations such as SlimeIdentifier
 * lower to Map, so fixed node properties stay on the static .class path.
 */
public final class QinJvmParsedSlimeAstStructuralMapSmokeTestMain {
    private QinJvmParsedSlimeAstStructuralMapSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class SlimeAstStructuralMapProbe {
                  static readLoc(imported: SlimeIdentifier): any {
                    return imported.loc
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define(
                "SlimeAstStructuralMapProbe",
                compiled.get("SlimeAstStructuralMapProbe"));
        Map<String, Object> node = new LinkedHashMap<>();
        Map<String, Object> loc = new LinkedHashMap<>();
        loc.put("type", "Location");
        node.put("loc", loc);

        Object result = probeClass.getMethod("readLoc", Map.class).invoke(null, node);
        if (result != loc) {
            throw new IllegalStateException("Expected SlimeIdentifier.loc to lower to Map.get, got: " + result);
        }

        System.out.println("QinJvmParsedSlimeAstStructuralMapSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null || bytes.length == 0) {
                throw new IllegalStateException("Missing class bytes for " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
