package com.qin.lang.ir;

import java.util.List;
import java.util.Objects;

/** Calls a nullable function value, evaluating arguments only when it is present. */
public record QinIrOptionalCallExpression(
        QinIrExpression callee,
        List<QinIrExpression> arguments) implements QinIrExpression {
    public QinIrOptionalCallExpression {
        Objects.requireNonNull(callee, "callee cannot be null");
        Objects.requireNonNull(arguments, "arguments cannot be null");
        arguments = List.copyOf(arguments);
    }
}
