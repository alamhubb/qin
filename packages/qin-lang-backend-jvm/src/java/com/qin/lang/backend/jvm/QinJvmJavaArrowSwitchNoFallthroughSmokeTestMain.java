package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

public final class QinJvmJavaArrowSwitchNoFallthroughSmokeTestMain {
    private QinJvmJavaArrowSwitchNoFallthroughSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                package com.example;

                class ArrowSwitchProbe {
                    String classify(String kind) {
                        String result = "other";
                        switch (kind) {
                            case "a" -> {
                                result = "a";
                            }
                            case "b" -> {
                                result = "b";
                            }
                            default -> {
                                result = "other";
                            }
                        }
                        return result;
                    }
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().get(0);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object a = defined.getDeclaredMethod("classify", String.class).invoke(instance, "a");
        Object b = defined.getDeclaredMethod("classify", String.class).invoke(instance, "b");
        Object other = defined.getDeclaredMethod("classify", String.class).invoke(instance, "x");
        if (!"a".equals(a) || !"b".equals(b) || !"other".equals(other)) {
            throw new IllegalStateException("Java switch rule fell through: " + a + ", " + b + ", " + other);
        }
        System.out.println("QinJvmJavaArrowSwitchNoFallthroughSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
