package com.qin.orm;

import java.util.List;
import java.util.Objects;

public final class QinOrmScalarQuery<E, V> {
    private final QinOrmDatabase database;
    private final QinOrmExpression<E, V> expression;

    QinOrmScalarQuery(QinOrmDatabase database, QinOrmExpression<E, V> expression) {
        this.database = database;
        this.expression = Objects.requireNonNull(expression, "expression");
    }

    public V where(QinOrmPredicate<?> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return database.execute(expression.entityClass(), session -> session.select(expression).where(predicate).one());
    }

    public V one() {
        return database.execute(expression.entityClass(), session -> session.select(expression).one());
    }

    public List<V> all() {
        return database.execute(expression.entityClass(), session -> session.select(expression).all());
    }
}
