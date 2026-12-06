package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.runtime.JavaEsmGlobal;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves the generated Java SDK time facade compiles on the JVM declaration
 * path, including the local fixed-now helper used by now().
 */
public final class QinJvmGeneratedJavaTimeFacadeSmokeTestMain {
    private QinJvmGeneratedJavaTimeFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/java-sdk-js/time/index.js").toAbsolutePath().normalize();
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration localDateTime = program.classDeclarations().stream()
                .filter(candidate -> "__QinJavaTimeLocalDateTime".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing __QinJavaTimeLocalDateTime declaration"));
        QinIrClassDeclaration formatter = program.classDeclarations().stream()
                .filter(candidate -> "__QinJavaTimeFormatDateTimeFormatter".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing __QinJavaTimeFormatDateTimeFormatter declaration"));
        requireField(formatter, "__pattern", "java.lang.String");
        requireParameterType(localDateTime, "format", "formatter", "__QinJavaTimeFormatDateTimeFormatter");
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (!compiled.containsKey(localDateTime.binaryName())) {
            throw new IllegalStateException("Missing compiled time facade class bytes");
        }
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        defineIfPresent(loader, compiled, "__QinJavaTimeFormatDateTimeFormatter");
        Class<?> defined = loader.define(localDateTime.binaryName(), compiled.get(localDateTime.binaryName()));
        JavaEsmGlobal.__qin_bind_global__(defined.getSimpleName(), defined);
        JavaEsmGlobal.__qin_bind_global__(localDateTime.binaryName(), defined);
        Object now = defined.getDeclaredMethod("now").invoke(null);
        if (now == null) {
            throw new IllegalStateException("Expected non-null now() result");
        }
        System.out.println("QinJvmGeneratedJavaTimeFacadeSmokeTestMain passed.");
    }

    private static void requireField(
            QinIrClassDeclaration declaration,
            String fieldName,
            String binaryName) {
        for (QinIrFieldDeclaration field : declaration.fields()) {
            if (fieldName.equals(field.name())) {
                if (!binaryName.equals(field.type().binaryName())) {
                    throw new IllegalStateException("Unexpected field type for "
                            + declaration.binaryName() + "." + fieldName + ": " + field.type());
                }
                return;
            }
        }
        throw new IllegalStateException("Missing field " + declaration.binaryName() + "." + fieldName
                + " fields=" + declaration.fields());
    }

    private static void requireParameterType(
            QinIrClassDeclaration declaration,
            String methodName,
            String parameterName,
            String binaryName) {
        for (QinIrMethodDeclaration method : declaration.methods()) {
            if (!methodName.equals(method.name())) {
                continue;
            }
            for (QinIrParameter parameter : method.parameters()) {
                if (parameterName.equals(parameter.name())) {
                    if (!binaryName.equals(parameter.type().binaryName())) {
                        throw new IllegalStateException("Unexpected parameter type for "
                                + declaration.binaryName() + "." + methodName + "(" + parameterName + "): "
                                + parameter.type());
                    }
                    return;
                }
            }
        }
        throw new IllegalStateException("Missing parameter "
                + declaration.binaryName() + "." + methodName + "(" + parameterName + ")");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }

    private static void defineIfPresent(
            ByteArrayClassLoader loader,
            Map<String, byte[]> compiled,
            String binaryName) {
        byte[] bytes = compiled.get(binaryName);
        if (bytes != null) {
            loader.define(binaryName, bytes);
        }
    }
}
