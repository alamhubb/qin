package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;
import java.util.ArrayList;

/**
 * Proves __qin_collection_get__ preserves List<T> element type so member calls
 * on the returned value stay statically dispatched.
 */
public final class QinJvmTypedCollectionGetStrictSmokeTestMain {
    private QinJvmTypedCollectionGetStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class TypedCollectionGetToken {
                  __qin_field_name: string
                  constructor(name: string) {
                    this.__qin_field_name = name
                  }
                  getTokenName(): string {
                    return this.__qin_field_name
                  }
                }

                class TypedCollectionGetProbe {
                  static name(tokens: __QinJavaUtilList<TypedCollectionGetToken>): string {
                    return __qin_collection_get__(tokens, 0.0).getTokenName()
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Class<?> tokenClass = loader.loadClass("TypedCollectionGetToken");
        Object token = tokenClass.getDeclaredConstructor(String.class).newInstance("ok");
        ArrayList<Object> tokens = new ArrayList<>();
        tokens.add(token);
        Class<?> defined = loader.loadClass("TypedCollectionGetProbe");
        Object result = defined.getDeclaredMethod("name", java.util.List.class).invoke(null, tokens);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Unexpected collection get result: " + result);
        }

        System.out.println("QinJvmTypedCollectionGetStrictSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
