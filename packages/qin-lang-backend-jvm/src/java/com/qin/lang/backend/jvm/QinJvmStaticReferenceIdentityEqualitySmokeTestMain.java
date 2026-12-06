package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java-style object identity equality lowers without
 * JavaEsmGlobal.__qin_binary__ on the strict JVM .class path.
 */
public final class QinJvmStaticReferenceIdentityEqualitySmokeTestMain {
    private QinJvmStaticReferenceIdentityEqualitySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedIdentityProbe {
                  equals(other: any): boolean {
                    if (this === other) return true
                    return false
                  }

                  differs(other: any): boolean {
                    return this !== other
                  }

                  looselyEquals(other: any): boolean {
                    return this == other
                  }

                  looselyDiffers(other: any): boolean {
                    return this != other
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("GeneratedIdentityProbe");
            Object left = defined.getDeclaredConstructor().newInstance();
            Object right = defined.getDeclaredConstructor().newInstance();
            Object sameResult = defined.getMethod("equals", Object.class).invoke(left, left);
            Object differentResult = defined.getMethod("equals", Object.class).invoke(left, right);
            Object nullResult = defined.getMethod("equals", Object.class).invoke(left, new Object[] { null });
            Object differsSameResult = defined.getMethod("differs", Object.class).invoke(left, left);
            Object differsDifferentResult = defined.getMethod("differs", Object.class).invoke(left, right);
            Object looseSameResult = defined.getMethod("looselyEquals", Object.class).invoke(left, left);
            Object looseDifferentResult = defined.getMethod("looselyEquals", Object.class).invoke(left, right);
            Object looseDiffersSameResult = defined.getMethod("looselyDiffers", Object.class).invoke(left, left);
            Object looseDiffersDifferentResult = defined.getMethod("looselyDiffers", Object.class).invoke(left, right);
            if (!Boolean.TRUE.equals(sameResult)
                    || !Boolean.FALSE.equals(differentResult)
                    || !Boolean.FALSE.equals(nullResult)
                    || !Boolean.FALSE.equals(differsSameResult)
                    || !Boolean.TRUE.equals(differsDifferentResult)
                    || !Boolean.TRUE.equals(looseSameResult)
                    || !Boolean.FALSE.equals(looseDifferentResult)
                    || !Boolean.FALSE.equals(looseDiffersSameResult)
                    || !Boolean.TRUE.equals(looseDiffersDifferentResult)) {
                throw new IllegalStateException("Unexpected identity equality results: "
                        + sameResult + ", " + differentResult + ", " + nullResult + ", "
                        + differsSameResult + ", " + differsDifferentResult + ", "
                        + looseSameResult + ", " + looseDifferentResult + ", "
                        + looseDiffersSameResult + ", " + looseDiffersDifferentResult);
            }
            System.out.println("QinJvmStaticReferenceIdentityEqualitySmokeTestMain passed.");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
