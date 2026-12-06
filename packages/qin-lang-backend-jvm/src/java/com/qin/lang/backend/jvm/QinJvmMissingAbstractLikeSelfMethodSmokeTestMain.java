package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a local declaration class can dynamically dispatch a same-receiver
 * method that exists only on a subclass, matching TypeScript abstract-method
 * signature shapes that the current AST does not keep as concrete methods.
 */
public final class QinJvmMissingAbstractLikeSelfMethodSmokeTestMain {
    private QinJvmMissingAbstractLikeSelfMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class AbstractLikeBase {
                  protected abstract createValue(name: any): any

                  run(name: any): any {
                    const values: any = []
                    values.push(this.createValue(name))
                    return values[0]
                  }
                }

                class AbstractLikeImpl extends AbstractLikeBase {
                  createValue(name: any): any {
                    return "ok " + name
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("AbstractLikeBase", compiled.get("AbstractLikeBase"));
        Class<?> implementation = loader.define("AbstractLikeImpl", compiled.get("AbstractLikeImpl"));
        Object instance = implementation.getDeclaredConstructor().newInstance();
        Object result = implementation.getMethod("run", Object.class).invoke(instance, "qin");
        if (!"ok qin".equals(result)) {
            throw new IllegalStateException("Expected subclass method dynamic dispatch, got " + result);
        }

        System.out.println("QinJvmMissingAbstractLikeSelfMethodSmokeTestMain OK");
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
