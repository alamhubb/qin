package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinDeclarationStaticIifeElseIfReturnSmokeTestMain {
    private QinDeclarationStaticIifeElseIfReturnSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-declaration-static-iife-else-if-return-");
        Files.writeString(root.resolve("qin.config.js"),
                "{ \"name\": \"qin-declaration-static-iife-else-if-return\" }\n",
                StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                class StaticIifeElseIfReturn {
                  static mustConsume(kind: string): boolean {
                    return (() => {
                      const discriminant = kind;
                      if (discriminant === "consume") {
                        return true;
                      }
                      else if (discriminant === "call") {
                        return false;
                      }
                      return null;
                    })();
                  }
                }

                const consume = StaticIifeElseIfReturn.mustConsume("consume");
                const call = StaticIifeElseIfReturn.mustConsume("call");
                ({
                  consume,
                  call
                });
                """, "declaration_static_iife_else_if_return");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        require(Boolean.TRUE.equals(map.get("consume")),
                "IIFE else-if return chain must preserve the first return branch: " + map);
        require(Boolean.FALSE.equals(map.get("call")),
                "IIFE else-if return chain must preserve nested alternate return branch: " + map);

        System.out.println("QinDeclarationStaticIifeElseIfReturnSmokeTestMain OK " + map);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
