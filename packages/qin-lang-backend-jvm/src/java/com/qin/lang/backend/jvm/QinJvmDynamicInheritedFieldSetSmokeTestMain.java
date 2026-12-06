package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves constructor code can assign an inherited generated field through the
 * dynamic `(this as any).__qin_field_name = value` shape used by parser wrappers.
 */
public final class QinJvmDynamicInheritedFieldSetSmokeTestMain {
    private QinJvmDynamicInheritedFieldSetSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class DynamicInheritedFieldBase {
                  __qin_field_tokenConsumer: any = null as any;
                  getTokenConsumer(): any { return this.__qin_field_tokenConsumer; }
                }
                class DynamicInheritedConsumer {
                  setParser(parser: any): void {}
                  IdentifierName(): string { return "ok"; }
                }
                class DynamicInheritedFieldMid extends DynamicInheritedFieldBase {
                  tokenConsumer: any = null as any;
                  constructor(source: string = "", options?: any) {
                    super();
                    const Consumer = (options?.tokenConsumer ?? DynamicInheritedConsumer) as any;
                    const consumer = new Consumer();
                    consumer.setParser(this);
                    (this as any).__qin_field_tokenConsumer = consumer;
                    (this as any).tokenConsumer = consumer;
                  }
                }
                class DynamicInheritedFieldChild extends DynamicInheritedFieldMid {
                  declare getTokenConsumer: () => any;
                  constructor(source: string = "") {
                    super(source, { tokenConsumer: DynamicInheritedConsumer });
                  }
                  run(): string {
                    return this.getTokenConsumer().IdentifierName();
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("DynamicInheritedFieldBase", compiled.get("DynamicInheritedFieldBase"));
        loader.define("DynamicInheritedConsumer", compiled.get("DynamicInheritedConsumer"));
        loader.define("DynamicInheritedFieldMid", compiled.get("DynamicInheritedFieldMid"));
        Class<?> child = loader.define("DynamicInheritedFieldChild", compiled.get("DynamicInheritedFieldChild"));
        Object instance = null;
        for (var constructor : child.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                instance = constructor.newInstance();
                break;
            }
            if (constructor.getParameterCount() == 1 && constructor.getParameterTypes()[0] == Object[].class) {
                instance = constructor.newInstance((Object) new Object[0]);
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
            throw new IllegalStateException("Unexpected dynamic inherited field set result: " + result);
        }
        Object tokenConsumerField = child.getSuperclass().getDeclaredField("tokenConsumer").get(instance);
        if (tokenConsumerField == null) {
            throw new IllegalStateException("Expected dynamic this.tokenConsumer assignment to populate tokenConsumer field");
        }

        System.out.println("QinJvmDynamicInheritedFieldSetSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
