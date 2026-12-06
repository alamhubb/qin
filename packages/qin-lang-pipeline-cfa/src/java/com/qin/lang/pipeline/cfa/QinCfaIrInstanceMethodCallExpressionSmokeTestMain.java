package com.qin.lang.pipeline.cfa;

import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrConsoleLogValue;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class QinCfaIrInstanceMethodCallExpressionSmokeTestMain {
    private QinCfaIrInstanceMethodCallExpressionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram ir = new QinIrProgram(
                List.of(
                        new QinIrConstDeclaration(
                                "builder",
                                new QinIrJavaNewExpression(
                                        "StringBuilder",
                                        "java.lang.StringBuilder",
                                        List.of(new QinIrStringLiteral("qin")))),
                        new QinIrConstDeclaration(
                                "text",
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("builder"),
                                        "java.lang.StringBuilder",
                                        "toString",
                                        List.of()))),
                List.of(),
                List.of(new QinIrConsoleLogValue(new QinIrIdentifierReference("text"))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());

        QinCfaProgram cfa = new QinIrToCfaIrLowerer().lower(ir);
        if (!(cfa.declarations().get(1).initializer()
                instanceof QinCfaProgram.JavaInstanceMethodCallExpression)) {
            throw new AssertionError("instance method call initializer did not lower to CFA expression");
        }

        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaIrInstanceMethodCallExpressionSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(cfa, generatedName);
        Class<?> generatedClass = new Loader(QinCfaIrInstanceMethodCallExpressionSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        String output = invokeAndCaptureStdout(generatedClass);
        if (!"qin".equals(output.strip())) {
            throw new AssertionError("Expected qin output, got: " + output);
        }
        System.out.println("QinCfaIrInstanceMethodCallExpressionSmokeTestMain OK");
    }

    private static String invokeAndCaptureStdout(Class<?> generatedClass) throws Exception {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            generatedClass.getMethod("run").invoke(null);
        } finally {
            System.setOut(originalOut);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
