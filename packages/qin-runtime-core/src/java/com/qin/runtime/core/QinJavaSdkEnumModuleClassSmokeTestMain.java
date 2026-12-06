package com.qin.runtime.core;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.runtime.JavaEsmGlobal;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class QinJavaSdkEnumModuleClassSmokeTestMain {
    private QinJavaSdkEnumModuleClassSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("qin.member.set.trace", "true");
        verifyDirectGeneratedEnumMemberSet();

        Path root = Files.createTempDirectory("qin-java-sdk-enum-module-class-");
        Path javaSdkRoot = root.resolve("node_modules").resolve("@qin").resolve("java-sdk-js");
        Files.createDirectories(javaSdkRoot.resolve("lang"));
        Files.writeString(
                javaSdkRoot.resolve("package.json"),
                """
                        {
                          "name": "@qin/java-sdk-js",
                          "type": "module",
                          "exports": {
                            ".": "./index.js",
                            "./lang/enum.js": "./lang/enum.js"
                          }
                        }
                        """,
                StandardCharsets.UTF_8);
        Files.writeString(
                javaSdkRoot.resolve("index.js"),
                """
                        export { __QinJavaLangEnum } from "./lang/enum.js";
                        export { __qin_init_enum_value } from "./lang/enum-init.js";
                        """,
                StandardCharsets.UTF_8);
        Files.writeString(
                javaSdkRoot.resolve("lang").resolve("enum.js"),
                Files.readString(
                        Path.of("packages/qin-language/generated/java-sdk-js/lang/enum.js"),
                        StandardCharsets.UTF_8),
                StandardCharsets.UTF_8);
        Files.writeString(
                javaSdkRoot.resolve("lang").resolve("enum-init.js"),
                Files.readString(
                        Path.of("packages/qin-language/generated/java-sdk-js/lang/enum-init.js"),
                        StandardCharsets.UTF_8),
                StandardCharsets.UTF_8);

        Path entry = root.resolve("entry.ts");
        Files.writeString(
                entry,
                """
                        import { __QinJavaLangEnum, __qin_init_enum_value } from "@qin/java-sdk-js";
                        const value = new __QinJavaLangEnum();
                        __qin_init_enum_value(value, "MODULE", 1);
                        value.name() + ":" + value.ordinal();
                        """,
                StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "com.qin.runtime.generated.JavaSdkEnumModuleClassSmoke");
        if (!"MODULE:1.0".equals(String.valueOf(result)) && !"MODULE:1".equals(String.valueOf(result))) {
            throw new IllegalStateException("Expected Java SDK enum module-class result, got: " + result);
        }
        System.out.println("QinJavaSdkEnumModuleClassSmokeTestMain OK");
    }

    private static void verifyDirectGeneratedEnumMemberSet() throws Exception {
        Path enumSource = Path.of("packages/qin-language/generated/java-sdk-js/lang/enum.js");
        QinIrProgram program = new QinFrontendLowerer().lowerSource(Files.readString(enumSource, StandardCharsets.UTF_8));
        Map<String, byte[]> classBytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJavaSdkEnumModuleClassSmokeTestMain.class.getClassLoader());
        Class<?> enumClass = loader.define("__QinJavaLangEnum", classBytes.get("__QinJavaLangEnum"));
        Object value = enumClass.getDeclaredConstructor().newInstance();
        JavaEsmGlobal.__qin_member_set__(value, "__qinEnumName", "MODULE");
        JavaEsmGlobal.__qin_member_set__(value, "__qinEnumOrdinal", 1);
        Object name = enumClass.getMethod("name").invoke(value);
        Object ordinal = enumClass.getMethod("ordinal").invoke(value);
        if (!"MODULE".equals(String.valueOf(name)) || !"1".equals(String.valueOf(ordinal))) {
            throw new IllegalStateException("Direct enum member set failed: " + name + ":" + ordinal);
        }
    }

    private static final class Loader extends ClassLoader {
        private final Map<String, Class<?>> defined = new LinkedHashMap<>();

        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            Class<?> existing = defined.get(binaryName);
            if (existing != null) {
                return existing;
            }
            Class<?> type = defineClass(binaryName, bytes, 0, bytes.length);
            defined.put(binaryName, type);
            return type;
        }
    }
}
