package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a superclass method can update a this-field that is supplied by a
 * subclass/runtime receiver shape, e.g. abstract TS fields erased from the
 * current class declaration surface.
 */
public final class QinJvmMissingAbstractLikeFieldUpdateSmokeTestMain {
    private QinJvmMissingAbstractLikeFieldUpdateSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class AbstractLikeFieldBase {
                  protected abstract counter: number

                  bump(): any {
                    this.counter++
                    return this.counter
                  }
                }

                class AbstractLikeFieldImpl extends AbstractLikeFieldBase {
                  counter: number = 1
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("AbstractLikeFieldBase", compiled.get("AbstractLikeFieldBase"));
        Class<?> implementation = loader.define("AbstractLikeFieldImpl", compiled.get("AbstractLikeFieldImpl"));
        Object instance = implementation.getDeclaredConstructor().newInstance();
        Object result = implementation.getMethod("bump").invoke(instance);
        if (!(result instanceof Number number) || number.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected subclass field dynamic update to return 2, got " + result);
        }

        System.out.println("QinJvmMissingAbstractLikeFieldUpdateSmokeTestMain OK");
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
