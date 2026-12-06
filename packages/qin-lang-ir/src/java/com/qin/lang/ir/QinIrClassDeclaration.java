package com.qin.lang.ir;

import java.util.List;
import java.util.Objects;

/**
 * First-phase class declaration node for JVM-oriented Qin IR.
 */
public record QinIrClassDeclaration(
        String packageName,
        String simpleName,
        QinIrTypeRef superType,
        List<QinIrTypeRef> implementsTypes,
        List<QinIrAnnotation> annotations,
        List<QinIrFieldDeclaration> fields,
        List<QinIrMethodDeclaration> methods,
        List<QinIrExpression> staticInitializers,
        boolean recordClass,
        boolean interfaceClass,
        List<QinIrTypeRef> typeParameters) {
    public QinIrClassDeclaration(
            String packageName,
            String simpleName,
            QinIrTypeRef superType,
            List<QinIrTypeRef> implementsTypes,
            List<QinIrAnnotation> annotations,
            List<QinIrFieldDeclaration> fields,
            List<QinIrMethodDeclaration> methods,
            List<QinIrExpression> staticInitializers,
            boolean recordClass,
            boolean interfaceClass) {
        this(packageName, simpleName, superType, implementsTypes, annotations, fields, methods,
                staticInitializers, recordClass, interfaceClass, List.of());
    }
    public QinIrClassDeclaration(
            String packageName,
            String simpleName,
            QinIrTypeRef superType,
            List<QinIrTypeRef> implementsTypes,
            List<QinIrAnnotation> annotations,
            List<QinIrFieldDeclaration> fields,
            List<QinIrMethodDeclaration> methods,
            List<QinIrExpression> staticInitializers,
            boolean recordClass) {
        this(packageName, simpleName, superType, implementsTypes, annotations, fields, methods, staticInitializers, recordClass, false);
    }

    public QinIrClassDeclaration(
            String packageName,
            String simpleName,
            QinIrTypeRef superType,
            List<QinIrAnnotation> annotations,
            List<QinIrFieldDeclaration> fields,
            List<QinIrMethodDeclaration> methods,
            List<QinIrExpression> staticInitializers) {
        this(packageName, simpleName, superType, List.of(), annotations, fields, methods, staticInitializers, false);
    }

    public QinIrClassDeclaration(
            String packageName,
            String simpleName,
            QinIrTypeRef superType,
            List<QinIrAnnotation> annotations,
            List<QinIrFieldDeclaration> fields,
            List<QinIrMethodDeclaration> methods) {
        this(packageName, simpleName, superType, List.of(), annotations, fields, methods, List.of(), false);
    }

    public QinIrClassDeclaration {
        if (simpleName == null || simpleName.isBlank()) {
            throw new IllegalArgumentException("simpleName cannot be blank");
        }
        Objects.requireNonNull(annotations, "annotations cannot be null");
        Objects.requireNonNull(implementsTypes, "implementsTypes cannot be null");
        Objects.requireNonNull(fields, "fields cannot be null");
        Objects.requireNonNull(methods, "methods cannot be null");
        Objects.requireNonNull(staticInitializers, "staticInitializers cannot be null");
        if (packageName != null && packageName.isBlank()) {
            packageName = null;
        }
        simpleName = simpleName.trim();
        if (packageName == null && simpleName.lastIndexOf('.') > 0) {
            int separator = simpleName.lastIndexOf('.');
            packageName = simpleName.substring(0, separator);
            simpleName = simpleName.substring(separator + 1);
        }
        implementsTypes = List.copyOf(implementsTypes);
        annotations = List.copyOf(annotations);
        fields = List.copyOf(fields);
        methods = List.copyOf(methods);
        staticInitializers = List.copyOf(staticInitializers);
        typeParameters = typeParameters == null ? List.of() : List.copyOf(typeParameters);
    }

    public String binaryName() {
        return packageName == null || packageName.isBlank()
                ? simpleName
                : packageName + "." + simpleName;
    }
}
