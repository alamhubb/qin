package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated subclass constructor invokes the superclass constructor
 * with the target constructor descriptor, not with the narrower emitted
 * expression type of an argument such as an object literal.
 */
public final class QinJvmSuperConstructorTargetDescriptorSmokeTestMain {
    private QinJvmSuperConstructorTargetDescriptorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        proveTargetDescriptorForObjectLiteralSuperArgument();
        proveExactNoArgSuperConstructorWinsOverPaddedOptionalConstructor();
        proveGeneratedHelperKeepsExplicitEmptySuper();
        proveProtectedJavaSuperConstructorIsAvailable();
        System.out.println("QinJvmSuperConstructorTargetDescriptorSmokeTestMain OK");
    }

    private static void proveTargetDescriptorForObjectLiteralSuperArgument() throws Exception {
        String source = """
                class SuperCtorDescriptorProbe {
                  value: any = "";

                  constructor(source: string = "", options?: any) {
                    this.value = options
                  }

                  getValue(): any {
                    return this.value
                  }
                }

                class SubCtorDescriptorProbe extends SuperCtorDescriptorProbe {
                  constructor(source: string = "") {
                    super(source, { tokenConsumer: "OvsTokenConsumer" })
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("SuperCtorDescriptorProbe", compiled.get("SuperCtorDescriptorProbe"));
        Class<?> subClass = loader.define("SubCtorDescriptorProbe", compiled.get("SubCtorDescriptorProbe"));

        Object instance = subClass.getDeclaredConstructor(String.class).newInstance("source");
        Object value = subClass.getMethod("getValue").invoke(instance);
        if (!(value instanceof Map<?, ?> map) || !"OvsTokenConsumer".equals(map.get("tokenConsumer"))) {
            throw new IllegalStateException("Unexpected superclass constructor value: " + value);
        }
        Object defaultInstance = subClass.getDeclaredConstructor().newInstance();
        Object defaultValue = subClass.getMethod("getValue").invoke(defaultInstance);
        if (!(defaultValue instanceof Map<?, ?> defaultMap)
                || !"OvsTokenConsumer".equals(defaultMap.get("tokenConsumer"))) {
            throw new IllegalStateException("Unexpected default-argument superclass constructor value: " + defaultValue);
        }
    }

    private static void proveExactNoArgSuperConstructorWinsOverPaddedOptionalConstructor() throws Exception {
        QinIrClassDeclaration superDeclaration = new QinIrClassDeclaration(
                null,
                "SuperCtorExactArityProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "constructor",
                                QinIrTypeRef.voidType(),
                                List.of(),
                                List.of(),
                                null),
                        new QinIrMethodDeclaration(
                                "constructor",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter(
                                        "value",
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        List.of())),
                                List.of(),
                                null)));
        QinIrClassDeclaration subDeclaration = new QinIrClassDeclaration(
                null,
                "SubCtorExactArityProbe",
                QinIrTypeRef.classType("SuperCtorExactArityProbe"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(),
                        null)));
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
                List.of(superDeclaration, subDeclaration));
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("SuperCtorExactArityProbe", compiled.get("SuperCtorExactArityProbe"));
        Class<?> subClass = loader.define("SubCtorExactArityProbe", compiled.get("SubCtorExactArityProbe"));
        subClass.getDeclaredConstructor().newInstance();
    }

    private static void proveGeneratedHelperKeepsExplicitEmptySuper() throws Exception {
        String source = """
                class ExplicitEmptySuperBaseProbe {
                  marker: any = "unset";

                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length !== 0) {
                      throw new Error("Base received forwarded args/" + __qin_args.length)
                    }
                    this.marker = "zero"
                  }

                  getMarker(): any {
                    return this.marker
                  }
                }

                class ExplicitEmptySuperSubProbe extends ExplicitEmptySuperBaseProbe {
                  value: any = null as any;

                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 3) {
                      const sourceCode: any = __qin_args[0]
                      const tokenConsumerClass: any = __qin_args[1]
                      const tokens: any = __qin_args[2]
                      super()
                      this.__qin_constructor_ExplicitEmptySuperSubProbe_3_0(sourceCode, tokenConsumerClass, tokens)
                      return
                    }
                    throw new Error("Unsupported constructor overload: ExplicitEmptySuperSubProbe/" + __qin_args.length)
                  }

                  __qin_constructor_ExplicitEmptySuperSubProbe_3_0(sourceCode: any, tokenConsumerClass: any, tokens: any): void {
                    this.value = tokens
                  }

                  getValue(): any {
                    return this.value
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("ExplicitEmptySuperBaseProbe", compiled.get("ExplicitEmptySuperBaseProbe"));
        Class<?> subClass = loader.define("ExplicitEmptySuperSubProbe", compiled.get("ExplicitEmptySuperSubProbe"));

        Object instance = subClass
                .getDeclaredConstructor(Object.class, Object.class, Object.class)
                .newInstance("source", Object.class, "tokens");
        Object marker = subClass.getMethod("getMarker").invoke(instance);
        Object value = subClass.getMethod("getValue").invoke(instance);
        if (!"zero".equals(marker)) {
            throw new IllegalStateException("Expected explicit empty super to call base with 0 args, marker=" + marker);
        }
        if (!"tokens".equals(value)) {
            throw new IllegalStateException("Expected helper body to receive child args, value=" + value);
        }
    }

    private static void proveProtectedJavaSuperConstructorIsAvailable() throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ProtectedErrorSuperProbe",
                QinIrTypeRef.classType("java.lang.Error"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(),
                        null,
                        List.of(),
                        List.of(
                                new com.qin.lang.ir.QinIrNullLiteral(),
                                new com.qin.lang.ir.QinIrNullLiteral(),
                                new com.qin.lang.ir.QinIrBooleanLiteral(false),
                                new com.qin.lang.ir.QinIrBooleanLiteral(false)),
                        true,
                        null,
                        false)));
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
                List.of(declaration));
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define("ProtectedErrorSuperProbe", compiled.get("ProtectedErrorSuperProbe"));
        Object instance = probeClass.getDeclaredConstructor().newInstance();
        if (!(instance instanceof Error)) {
            throw new IllegalStateException("Expected generated class to extend java.lang.Error, got " + instance);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
