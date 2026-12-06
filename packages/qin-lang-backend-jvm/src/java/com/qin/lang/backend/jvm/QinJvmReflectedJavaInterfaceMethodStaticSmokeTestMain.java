package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Proves generated Java-interface metadata restores reflected abstract method
 * signatures into Qin IR, so interface-typed calls stay on static JVM dispatch.
 */
public final class QinJvmReflectedJavaInterfaceMethodStaticSmokeTestMain {
    private QinJvmReflectedJavaInterfaceMethodStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class java_util_function_Supplier {
                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length !== 0) {
                      throw new Error("Unsupported Java constructor arity: Supplier/" + __qin_args.length);
                    }
                  }
                }
                java_util_function_Supplier.__qin_java_interface = true;

                class SupplierConsumer {
                  read(supplier: java_util_function_Supplier): any {
                    return supplier.get();
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration supplierInterface = program.classDeclarations().stream()
                .filter(declaration -> "java_util_function_Supplier".equals(declaration.binaryName()))
                .findFirst()
                .orElseThrow();
        QinIrMethodDeclaration getMethod = supplierInterface.methods().stream()
                .filter(method -> "get".equals(method.name()) && method.parameters().isEmpty())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Reflected Supplier.get signature was not restored."));
        if (!getMethod.abstractMethod()) {
            throw new IllegalStateException("Reflected Supplier.get must remain an abstract interface signature.");
        }

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> contract = loader.define("java_util_function_Supplier", compiled.get("java_util_function_Supplier"));
        loader.define("SupplierConsumer", compiled.get("SupplierConsumer"));
        Method get = contract.getDeclaredMethod("get");
        if (get.getReturnType() != Object.class) {
            throw new IllegalStateException("Unexpected Supplier.get return type: " + get.getReturnType());
        }
        System.out.println("QinJvmReflectedJavaInterfaceMethodStaticSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
