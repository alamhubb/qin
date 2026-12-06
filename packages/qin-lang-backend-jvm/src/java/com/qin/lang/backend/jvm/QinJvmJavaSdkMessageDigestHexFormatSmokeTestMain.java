package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrJsImport;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.List;
import java.util.Map;

/**
 * Proves the generated java-sdk-js MessageDigest facade lowers the SHA-256
 * update/digest/HexFormat path to real JDK calls on the JVM .class target.
 */
public final class QinJvmJavaSdkMessageDigestHexFormatSmokeTestMain {
    private QinJvmJavaSdkMessageDigestHexFormatSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaSecurityMessageDigestRuntime {
                  static getInstance(algorithm: any): any {
                    return new __QinJavaSecurityMessageDigestRuntime()
                  }
                  update(value: any): void {
                  }
                  digest(): any {
                    return null
                  }
                }

                const __QinJavaSecurityMessageDigest = __QinJavaSecurityMessageDigestRuntime

                class JavaSdkMessageDigestHexFormatProbe {
                  fingerprint(): string {
                    const digest = __QinJavaSecurityMessageDigest.getInstance("SHA-256")
                    digest.update((97 | 0))
                    digest.update((98 | 0))
                    digest.update((99 | 0))
                    return __QinJavaUtilHexFormat.of().formatHex(digest.digest())
                  }
                }
                """;
        QinParsedSource parsed = new QinParserFacade().parseSource(source);
        QinIrProgram program = new QinIrLowerer().lowerParsedSource(new QinParsedSource(
                parsed.originalSource(),
                parsed.effectiveSource(),
                parsed.cst(),
                parsed.programAst(),
                parsed.javaImports(),
                List.of(new QinIrJsImport(
                        "@qin/java-sdk-js",
                        "__QinJavaUtilHexFormat",
                        "__QinJavaUtilHexFormat"))));
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Class<?> defined = loader.loadClass("JavaSdkMessageDigestHexFormatProbe");
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("fingerprint").invoke(instance);
        if (!"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad".equals(result)) {
            throw new IllegalStateException("Unexpected SHA-256 hex digest: " + result);
        }
        System.out.println("QinJvmJavaSdkMessageDigestHexFormatSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
