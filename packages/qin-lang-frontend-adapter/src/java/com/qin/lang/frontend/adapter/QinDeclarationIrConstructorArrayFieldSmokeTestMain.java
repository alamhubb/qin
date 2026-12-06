package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeKind;

/**
 * Smoke test for statically inferring constructor-assigned Array.from fields.
 */
public final class QinDeclarationIrConstructorArrayFieldSmokeTestMain {
    private QinDeclarationIrConstructorArrayFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class StreamProbe {
                  constructor(source) {
                    this.__items = source == null ? [] : Array.from(source).map(item => Number(item))
                  }
                  count(): number {
                    return this.__items.length
                  }
                  values(source) {
                    return __qin_collection_to_array__(source)
                  }
                  first(source) {
                    return this.values(source)[0]
                  }
                  bucket(source): any[] {
                    return __qin_collection_to_array__(source)
                  }
                  bucketLength(source): number {
                    const bucket = this.bucket(source)
                    return bucket.length
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "StreamProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing StreamProbe declaration"));

        QinIrFieldDeclaration items = declaration.fields().stream()
                .filter(candidate -> "__items".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing __items field"));

        if (items.type().kind() != QinIrTypeKind.CLASS
                || !"java.lang.Object[]".equals(items.type().binaryName())) {
            throw new IllegalStateException("Expected __items to be Object[], got " + items.type());
        }
        QinIrMethodDeclaration values = declaration.methods().stream()
                .filter(candidate -> "values".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing values method"));
        if (values.returnType().kind() != QinIrTypeKind.CLASS
                || !"java.lang.Object[]".equals(values.returnType().binaryName())) {
            throw new IllegalStateException("Expected values() to return Object[], got " + values.returnType());
        }
        QinIrMethodDeclaration bucket = declaration.methods().stream()
                .filter(candidate -> "bucket".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing bucket method"));
        if (bucket.returnType().kind() != QinIrTypeKind.CLASS
                || !"java.lang.Object[]".equals(bucket.returnType().binaryName())) {
            throw new IllegalStateException("Expected bucket() to return Object[], got " + bucket.returnType());
        }

        System.out.println("QinDeclarationIrConstructorArrayFieldSmokeTestMain passed.");
    }
}
