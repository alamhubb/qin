package com.qin.lang.ir;

import java.util.Objects;

/**
 * Receiver-based property access, for example this.service or payload.name.
 */
public record QinIrPropertyAccessExpression(
        QinIrExpression receiver,
        String propertyName,
        boolean optional) implements QinIrExpression {
    public QinIrPropertyAccessExpression(QinIrExpression receiver, String propertyName) {
        this(receiver, propertyName, false);
    }

    public QinIrPropertyAccessExpression {
        Objects.requireNonNull(receiver, "receiver cannot be null");
        Objects.requireNonNull(propertyName, "propertyName cannot be null");
        if (propertyName.isBlank()) {
            throw new IllegalArgumentException("propertyName cannot be blank");
        }
    }
}
