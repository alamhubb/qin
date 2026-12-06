package com.qin.lang.runtime;

/** Proves generated static overload calls bind to fixed overload implementations. */
public final class JavaEsmGeneratedStaticOverloadBridgeSmokeTestMain {
    private JavaEsmGeneratedStaticOverloadBridgeSmokeTestMain() {
    }

    public static void main(String[] args) {
        Object result = JavaEsmGlobal.__qin_call_method__(
                GeneratedTokenFactory.class,
                "createRegToken",
                "Name",
                "[a-z]+");
        if (!"Name:[a-z]+".equals(result)) {
            throw new IllegalStateException("Unexpected overload bridge result: " + result);
        }
        System.out.println("JavaEsmGeneratedStaticOverloadBridgeSmokeTestMain OK");
    }

    public static final class GeneratedTokenFactory {
        private GeneratedTokenFactory() {
        }

        public static Object createRegToken(Object... args) {
            throw new Error("Unsupported Java overload: createRegToken/" + args.length);
        }

        public static String __qin_overload_createRegToken_2_0(String name, String pattern) {
            return name + ":" + pattern;
        }
    }
}
