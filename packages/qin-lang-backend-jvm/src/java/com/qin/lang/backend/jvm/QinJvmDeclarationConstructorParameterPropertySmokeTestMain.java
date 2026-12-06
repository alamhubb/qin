package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThrowStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;

/**
 * Proves TypeScript constructor parameter properties are lowered to JVM
 * declaration fields and initialized by the generated constructor.
 */
public final class QinJvmDeclarationConstructorParameterPropertySmokeTestMain {
    private QinJvmDeclarationConstructorParameterPropertySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ParamProps {
                    constructor(
                        private readonly enabled: boolean,
                        private readonly count: number
                    ) {}

                    __qin_enabled(): boolean {
                        return this.enabled
                    }

                    countValue(): number {
                        return this.count
                    }
                }

                class CastThisField {
                    constructor() {
                        ;(this as any)._cache = 42
                    }

                    cache(): any {
                        return (this as any)._cache
                    }
                }

                class NestedCounter {
                    laCalls: number = 0
                }

                class NestedUpdateOwner {
                    private readonly profileCounters: NestedCounter = new NestedCounter()

                    post(): number {
                        return this.profileCounters.laCalls++
                    }

                    pre(): number {
                        return ++this.profileCounters.laCalls
                    }

                    value(): number {
                        return this.profileCounters.laCalls
                    }
                }

                const java_lang_RuntimeException = __QinJavaLangRuntimeException
                class AliasLexerException extends java_lang_RuntimeException {
                    constructor(message: string) {
                        super(message)
                    }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> paramPropsClass = loader.define("ParamProps", compiled.get("ParamProps"));
        Class<?> castThisFieldClass = loader.define("CastThisField", compiled.get("CastThisField"));
        loader.define("NestedCounter", compiled.get("NestedCounter"));
        Class<?> nestedUpdateOwnerClass = loader.define("NestedUpdateOwner", compiled.get("NestedUpdateOwner"));
        Class<?> aliasLexerExceptionClass = loader.define("AliasLexerException", compiled.get("AliasLexerException"));
        if (!RuntimeException.class.isAssignableFrom(aliasLexerExceptionClass)) {
            throw new IllegalStateException("Expected AliasLexerException to extend RuntimeException");
        }
        Object instance = paramPropsClass.getDeclaredConstructor(boolean.class, double.class)
                .newInstance(true, 7.0d);

        Object enabled = paramPropsClass.getDeclaredMethod("__qin_enabled").invoke(instance);
        if (!Boolean.TRUE.equals(enabled)) {
            throw new IllegalStateException("Expected enabled=true, got " + enabled);
        }
        Object count = paramPropsClass.getDeclaredMethod("countValue").invoke(instance);
        if (!(count instanceof Double doubleValue) || doubleValue.doubleValue() != 7.0d) {
            throw new IllegalStateException("Expected count=7.0, got " + count);
        }
        Object castThisFieldInstance = castThisFieldClass.getDeclaredConstructor().newInstance();
        Object cache = castThisFieldClass.getDeclaredMethod("cache").invoke(castThisFieldInstance);
        if (!(cache instanceof Double cacheValue) || cacheValue.doubleValue() != 42.0d) {
            throw new IllegalStateException("Expected cache=42.0, got " + cache);
        }
        Object nestedUpdateOwner = nestedUpdateOwnerClass.getDeclaredConstructor().newInstance();
        Object post = nestedUpdateOwnerClass.getDeclaredMethod("post").invoke(nestedUpdateOwner);
        if (!(post instanceof Double postValue) || postValue.doubleValue() != 0.0d) {
            throw new IllegalStateException("Expected post=0.0, got " + post);
        }
        Object pre = nestedUpdateOwnerClass.getDeclaredMethod("pre").invoke(nestedUpdateOwner);
        if (!(pre instanceof Double preValue) || preValue.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected pre=2.0, got " + pre);
        }
        Object value = nestedUpdateOwnerClass.getDeclaredMethod("value").invoke(nestedUpdateOwner);
        if (!(value instanceof Double valueValue) || valueValue.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected value=2.0, got " + value);
        }
        assertGeneratedJavaSdkAliasConstructor();

        System.out.println("QinJvmDeclarationConstructorParameterPropertySmokeTestMain OK");
    }

    private static void assertGeneratedJavaSdkAliasConstructor() throws Exception {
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
                List.of(new QinIrClassDeclaration(
                        null,
                        "GeneratedJavaSdkAliasCtor",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        List.of(new QinIrMethodDeclaration(
                                "make",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                null,
                                List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                                        "__QinJavaIoByteArrayOutputStream",
                                        "__QinJavaIoByteArrayOutputStream",
                                        List.of()))),
                                List.of(),
                                null,
                                false)))));
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> aliasClass = loader.define("GeneratedJavaSdkAliasCtor", compiled.get("GeneratedJavaSdkAliasCtor"));
        Object aliasInstance = aliasClass.getDeclaredConstructor().newInstance();
        Object value = aliasClass.getDeclaredMethod("make").invoke(aliasInstance);
        if (!(value instanceof ByteArrayOutputStream)) {
            throw new IllegalStateException("Expected ByteArrayOutputStream, got " + value);
        }

        QinIrProgram localAliasProgram = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrClassDeclaration(
                                null,
                                "__QinJavaTimeFormatDateTimeFormatter",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                List.of(new QinIrMethodDeclaration(
                                        "constructor",
                                        QinIrTypeRef.voidType(),
                                        List.of(new QinIrParameter("pattern", QinIrTypeRef.stringType(), List.of())),
                                        List.of(),
                                        null,
                                        List.of(),
                                        List.of(),
                                        null,
                                        false))),
                        new QinIrClassDeclaration(
                                null,
                                "GeneratedJavaSdkLocalAliasCtor",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                List.of(new QinIrMethodDeclaration(
                                        "make",
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        List.of(),
                                        List.of(),
                                        null,
                                        List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                                                "__QinJavaTimeFormatDateTimeFormatter",
                                                "__QinJavaTimeFormatDateTimeFormatter",
                                                List.of(new QinIrStringLiteral("yyyy"))))),
                                        List.of(),
                                        null,
                                        false)))));
        Map<String, byte[]> localAliasCompiled =
                new QinJvmDeclarationClassEmitter().compileAllClasses(localAliasProgram);
        ByteArrayClassLoader localAliasLoader = new ByteArrayClassLoader();
        localAliasLoader.define(
                "__QinJavaTimeFormatDateTimeFormatter",
                localAliasCompiled.get("__QinJavaTimeFormatDateTimeFormatter"));
        Class<?> localAliasMakerClass = localAliasLoader.define(
                "GeneratedJavaSdkLocalAliasCtor",
                localAliasCompiled.get("GeneratedJavaSdkLocalAliasCtor"));
        Object localAliasMaker = localAliasMakerClass.getDeclaredConstructor().newInstance();
        Object localAliasValue = localAliasMakerClass.getDeclaredMethod("make").invoke(localAliasMaker);
        if (!"__QinJavaTimeFormatDateTimeFormatter".equals(localAliasValue.getClass().getName())) {
            throw new IllegalStateException("Expected local alias class, got " + localAliasValue.getClass().getName());
        }

        QinIrProgram throwableAliasProgram = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrClassDeclaration(
                        null,
                        "GeneratedJavaSdkThrowableAlias",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        List.of(new QinIrMethodDeclaration(
                                "fail",
                                QinIrTypeRef.voidType(),
                                List.of(),
                                List.of(),
                                null,
                                List.of(new QinIrThrowStatement(new QinIrJavaNewExpression(
                                        "__QinJavaLangIllegalArgumentException",
                                        "__QinJavaLangIllegalArgumentException",
                                        List.of(new QinIrStringLiteral("bad"))))),
                                List.of(),
                                null,
                                false)))));
        Map<String, byte[]> throwableAliasCompiled =
                new QinJvmDeclarationClassEmitter().compileAllClasses(throwableAliasProgram);
        ByteArrayClassLoader throwableAliasLoader = new ByteArrayClassLoader();
        Class<?> throwableAliasClass = throwableAliasLoader.define(
                "GeneratedJavaSdkThrowableAlias",
                throwableAliasCompiled.get("GeneratedJavaSdkThrowableAlias"));
        Object throwableAlias = throwableAliasClass.getDeclaredConstructor().newInstance();
        try {
            throwableAliasClass.getDeclaredMethod("fail").invoke(throwableAlias);
            throw new IllegalStateException("Expected IllegalArgumentException to be thrown");
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (!(cause instanceof IllegalArgumentException)
                    || !"bad".equals(cause.getMessage())) {
                throw new IllegalStateException("Expected IllegalArgumentException('bad'), got " + cause, cause);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
