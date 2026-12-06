package com.qin.lang.frontend.adapter;

import java.lang.reflect.Method;

public final class QinSlimeFrontendAdapterReservedPackageCanonicalSmokeTestMain {
    private QinSlimeFrontendAdapterReservedPackageCanonicalSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Method method = QinSlimeFrontendAdapter.class.getDeclaredMethod("canonicalJavaBinaryName", String.class);
        method.setAccessible(true);
        String owner = "com_slime_parser_class__SlimeClassStaticGrammar";
        Object result = method.invoke(null, owner);
        if (!owner.equals(result)) {
            throw new AssertionError("reserved package owner must stay flattened, got " + result);
        }
        String javaCollisionOwner = "com_slime_parser_module_SlimeModuleParser";
        Object collisionResult = method.invoke(null, javaCollisionOwner);
        if (!javaCollisionOwner.equals(collisionResult)) {
            throw new AssertionError("generated owner colliding with Java classpath must stay flattened, got "
                    + collisionResult);
        }
        System.out.println("QinSlimeFrontendAdapterReservedPackageCanonicalSmokeTestMain OK");
    }
}
