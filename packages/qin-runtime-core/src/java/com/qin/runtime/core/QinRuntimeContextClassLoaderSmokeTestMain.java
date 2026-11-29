package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;

/** Object-method function models must resolve module fields in their own generation. */
public final class QinRuntimeContextClassLoaderSmokeTestMain {
    public static void main(String[] args) throws Exception {
        String property = "qin.runtime.jsRunStackBytes";
        String previous = System.getProperty(property);
        Thread thread = Thread.currentThread();
        ClassLoader previousLoader = thread.getContextClassLoader();
        ClassLoader callerLoader = new ClassLoader(previousLoader) {};
        try {
            thread.setContextClassLoader(callerLoader);
            for (String stackBytes : new String[] { "1048576", "0" }) {
                System.setProperty(property, stackBytes);
                Path root = Files.createTempDirectory("qin-module-context-");
                Files.writeString(root.resolve("qin.config.js"), "export default { name: 'module-context' };");
                Path source = root.resolve("main.qin");
                for (int value : new int[] { 23, 42 }) {
                    Files.writeString(source, "const value = " + value + "; const service = { read() { return value; } }; service.read();");
                    Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                            source, root, "qin.test.ContextModule", "context-loader", root);
                    if (!(result instanceof Number number) || number.intValue() != value) {
                        throw new AssertionError("Wrong module generation result " + result);
                    }
                    if (thread.getContextClassLoader() != callerLoader) {
                        throw new AssertionError("Runtime changed the caller context loader");
                    }
                }
            }
        } finally {
            thread.setContextClassLoader(previousLoader);
            if (previous == null) System.clearProperty(property);
            else System.setProperty(property, previous);
        }
        System.out.println("QinRuntimeContextClassLoaderSmokeTestMain passed: runtime thread, current thread, generation identity, caller restoration");
    }
}
