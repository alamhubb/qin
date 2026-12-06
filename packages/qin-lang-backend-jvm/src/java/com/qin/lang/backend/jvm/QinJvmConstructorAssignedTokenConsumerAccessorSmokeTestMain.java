package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves constructor-discovered fields and generated accessors stay aligned for
 * the parser wrapper shape used by CssTsParser/OvsParser.
 */
public final class QinJvmConstructorAssignedTokenConsumerAccessorSmokeTestMain {
    private QinJvmConstructorAssignedTokenConsumerAccessorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ConstructorAssignedConsumer {
                  setParser(parser: any): void {}
                  IdentifierName(): string { return "ok"; }
                }
                class ConstructorAssignedParser {
                  constructor(source: string = "", options?: any) {
                    const Consumer = (options?.tokenConsumer ?? ConstructorAssignedConsumer) as any;
                    const consumer = new Consumer();
                    consumer.setParser(this);
                    (this as any).__qin_field_tokenConsumer = consumer;
                    (this as any).tokenConsumer = consumer;
                  }
                }
                class ConstructorAssignedChild extends ConstructorAssignedParser {
                  declare getTokenConsumer: () => any;
                  constructor(source: string = "") {
                    super(source, { tokenConsumer: ConstructorAssignedConsumer });
                  }
                  run(): string {
                    return this.getTokenConsumer().IdentifierName();
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("ConstructorAssignedConsumer", compiled.get("ConstructorAssignedConsumer"));
        loader.define("ConstructorAssignedParser", compiled.get("ConstructorAssignedParser"));
        Class<?> child = loader.define("ConstructorAssignedChild", compiled.get("ConstructorAssignedChild"));
        Object instance = null;
        for (var constructor : child.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                instance = constructor.newInstance();
                break;
            }
            if (constructor.getParameterCount() == 1 && constructor.getParameterTypes()[0] == Object[].class) {
                instance = constructor.newInstance((Object) new Object[] {"source"});
                break;
            }
            if (constructor.getParameterCount() == 1 && constructor.getParameterTypes()[0] == String.class) {
                instance = constructor.newInstance("source");
                break;
            }
            if (constructor.getParameterCount() == 2
                    && constructor.getParameterTypes()[0] == String.class
                    && constructor.getParameterTypes()[1] == Object.class) {
                instance = constructor.newInstance("source", null);
                break;
            }
        }
        if (instance == null) {
            throw new IllegalStateException("No compatible constructor: "
                    + java.util.Arrays.toString(child.getDeclaredConstructors()));
        }
        Object result = child.getDeclaredMethod("run").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Unexpected generated accessor result: " + result);
        }
        System.out.println("QinJvmConstructorAssignedTokenConsumerAccessorSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
