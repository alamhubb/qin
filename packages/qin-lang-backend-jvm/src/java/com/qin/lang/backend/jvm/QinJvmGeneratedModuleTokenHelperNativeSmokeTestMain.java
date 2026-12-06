package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;
import java.util.Map;

/**
 * Proves generated module-level token helper calls used inside declaration
 * classes lower to JVM native helpers instead of interpreted top-level JS
 * functions.
 */
public final class QinJvmGeneratedModuleTokenHelperNativeSmokeTestMain {
    private QinJvmGeneratedModuleTokenHelperNativeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                function tokenNameOf(token: any): string {
                  if (!token) return ''
                  if (typeof token.getTokenName === 'function') return token.getTokenName()
                  if (typeof token.tokenName === 'function') return token.tokenName()
                  return token.tokenName || token.name || ''
                }

                function tokenValueOf(token: any): string {
                  if (!token) return ''
                  if (typeof token.getTokenValue === 'function') return token.getTokenValue()
                  if (typeof token.value === 'function') return token.value()
                  return token.tokenValue || token.value || ''
                }

                function tokenHasLineBreakBefore(token: any): boolean {
                  if (!token) return false
                  if (typeof token.hasLineBreakBefore === 'function') return !!token.hasLineBreakBefore()
                  return !!token.lineBreakBefore
                }

                class GeneratedTokenProbeToken {
                  __qin_field_tokenName: string | null = null as any;
                  __qin_field_tokenValue: string | null = null as any;
                  __qin_field_lineBreakBefore: boolean | null = null as any;

                  constructor(tokenName: string, tokenValue: string, lineBreakBefore: boolean) {
                    this.__qin_field_tokenName = tokenName
                    this.__qin_field_tokenValue = tokenValue
                    this.__qin_field_lineBreakBefore = lineBreakBefore
                  }

                  getTokenName(): string {
                    return this.__qin_field_tokenName
                  }

                  getTokenValue(): string {
                    return this.__qin_field_tokenValue
                  }

                  hasLineBreakBefore(): boolean {
                    return this.__qin_field_lineBreakBefore
                  }
                }

                class GeneratedModuleTokenHelperNativeProbe {
                  test(): any {
                    const token = new GeneratedTokenProbeToken("IdentifierName", "demo", true)
                    return tokenNameOf(token) + ":" + tokenValueOf(token) + ":" + tokenHasLineBreakBefore(token)
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> defined = loader.loadClass("GeneratedModuleTokenHelperNativeProbe");
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("test").invoke(instance);
        if (!"IdentifierName:demo:true".equals(result)) {
            throw new IllegalStateException("Unexpected generated token helper result: " + result);
        }
        System.out.println("QinJvmGeneratedModuleTokenHelperNativeSmokeTestMain passed.");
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
