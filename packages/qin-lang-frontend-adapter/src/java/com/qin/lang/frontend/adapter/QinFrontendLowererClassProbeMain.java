package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinFrontendLowererClassProbeMain {
    private QinFrontendLowererClassProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException("Usage: QinFrontendLowererClassProbeMain <source-file>");
        }
        Path file = Path.of(args[0]).toAbsolutePath().normalize();
        QinIrProgram program = new QinFrontendLowerer().lowerSource(Files.readString(file, StandardCharsets.UTF_8));
        System.out.println("file=" + file);
        for (QinIrClassDeclaration declaration : program.classDeclarations()) {
            System.out.println("class=" + declaration.binaryName());
            System.out.println("  super=" + declaration.superType());
            for (QinIrFieldDeclaration field : declaration.fields()) {
                System.out.println("  field=" + field.name() + " type=" + field.type());
            }
            for (QinIrMethodDeclaration method : declaration.methods()) {
                System.out.println("  method=" + method.name() + "/" + method.parameters().size());
            }
        }
    }
}
