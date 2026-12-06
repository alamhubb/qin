package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrJsImport;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.util.List;

/**
 * Proves direct named imports from @qin/java-sdk-js can lower static facade
 * calls to their real JVM owner.
 */
public final class QinJvmJavaSdkImportedStaticMethodSmokeTestMain {
    private QinJvmJavaSdkImportedStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaSdkImportedStaticMethodProbe {
                  algorithm(): string {
                    const digest = __QinJavaSecurityMessageDigest.getInstance("SHA-256")
                    return digest.getAlgorithm()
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
                        "__QinJavaSecurityMessageDigest",
                        "__QinJavaSecurityMessageDigest"))));
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "JavaSdkImportedStaticMethodProbe");
        Class<?> defined = new ByteArrayClassLoader().define(
                "JavaSdkImportedStaticMethodProbe",
                classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("algorithm").invoke(instance);
        if (!"SHA-256".equals(result)) {
            throw new IllegalStateException("Unexpected MessageDigest algorithm: " + result);
        }
        System.out.println("QinJvmJavaSdkImportedStaticMethodSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
