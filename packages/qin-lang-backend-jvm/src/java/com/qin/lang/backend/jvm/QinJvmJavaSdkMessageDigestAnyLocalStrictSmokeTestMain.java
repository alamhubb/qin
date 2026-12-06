package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrJsImport;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.List;

/**
 * Proves Java SDK facade results keep their static JVM receiver type even when
 * generated TypeScript annotates the local as any.
 */
public final class QinJvmJavaSdkMessageDigestAnyLocalStrictSmokeTestMain {
    private QinJvmJavaSdkMessageDigestAnyLocalStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaSecurityMessageDigest, __QinJavaUtilHexFormat } from "@qin/java-sdk-js"

                class MessageDigestAnyLocalProbe {
                  static fingerprint(text: string): string {
                    let digest: any = __QinJavaSecurityMessageDigest.getInstance("SHA-256")
                    let bytes: number[] = __QinJavaLangString.getBytes(text, __QinJavaNioCharsetStandardCharsets.UTF_8)
                    digest.update(bytes)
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
                List.of(
                        new QinIrJsImport(
                                "@qin/java-sdk-js",
                                "__QinJavaSecurityMessageDigest",
                                "__QinJavaSecurityMessageDigest"),
                        new QinIrJsImport(
                                "@qin/java-sdk-js",
                                "__QinJavaUtilHexFormat",
                                "__QinJavaUtilHexFormat"))));
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "MessageDigestAnyLocalProbe");
        Class<?> defined = new ByteArrayClassLoader().define("MessageDigestAnyLocalProbe", classBytes);
        Object result = defined.getDeclaredMethod("fingerprint", String.class).invoke(null, "abc");
        if (!"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad".equals(result)) {
            throw new IllegalStateException("Unexpected SHA-256 hex digest: " + result);
        }

        System.out.println("QinJvmJavaSdkMessageDigestAnyLocalStrictSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
