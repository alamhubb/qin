package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java generic map types survive the IR -> generated TypeScript path.
 */
public final class QinJsBackendJavaGenericMapTypeSmokeTestMain {
    private QinJsBackendJavaGenericMapTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrTypeRef keyType = QinIrTypeRef.classType("demo.MapOwner$Key");
        QinIrTypeRef valueType = QinIrTypeRef.classType("demo.MapOwner");
        QinIrTypeRef cacheType = QinIrTypeRef.classType(
                "java.util.concurrent.ConcurrentHashMap",
                List.of(keyType, valueType));
        QinIrTypeRef nullableBooleanMapType = QinIrTypeRef.classType(
                "java.util.HashMap",
                List.of(keyType, QinIrTypeRef.classType("java.lang.Boolean")));
        QinIrTypeRef nullableIntegerMapType = QinIrTypeRef.classType(
                "java.util.HashMap",
                List.of(keyType, QinIrTypeRef.classType("java.lang.Integer")));
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                "demo",
                "MapOwner",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "CACHE",
                        cacheType,
                        List.<QinIrAnnotation>of(),
                        null,
                        true)),
                List.of(
                        new QinIrMethodDeclaration(
                                "cache",
                                cacheType,
                                List.of(),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("CACHE")),
                        new QinIrMethodDeclaration(
                                "replaceCache",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter("cache", cacheType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("cache")),
                        new QinIrMethodDeclaration(
                                "nullableFlags",
                                nullableBooleanMapType,
                                List.of(),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("CACHE")),
                        new QinIrMethodDeclaration(
                                "nullableIds",
                                nullableIntegerMapType,
                                List.of(),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("CACHE"))),
                List.of(),
                false,
                false);
        QinIrClassDeclaration key = new QinIrClassDeclaration(
                "demo",
                "MapOwner$Key",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                false,
                false);
        QinIrProgram program = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(owner, key));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        String mapType = "__QinJavaUtilHashMap<demo_MapOwner$Key, demo_MapOwner>";
        require(ts.contains("static __qin_field_CACHE: " + mapType + " | null = null as any;"),
                "static CACHE TS type");
        require(ts.contains("cache(): " + mapType + " {"), "cache() TS return type");
        require(ts.contains("replaceCache(cache: " + mapType + "): void {"), "replaceCache TS parameter type");
        require(ts.contains("nullableFlags(): __QinJavaUtilHashMap<demo_MapOwner$Key, boolean | null> {"),
                "boxed Boolean map value stays nullable");
        require(ts.contains("nullableIds(): __QinJavaUtilHashMap<demo_MapOwner$Key, number | null> {"),
                "boxed Integer map value stays nullable");
        require(!ts.contains("static __qin_field_CACHE: any"), "no dynamic CACHE field type");

        System.out.println("QinJsBackendJavaGenericMapTypeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
