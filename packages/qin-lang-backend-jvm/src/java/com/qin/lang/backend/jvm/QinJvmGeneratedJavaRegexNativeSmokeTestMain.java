package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;
import java.util.Map;

/**
 * Proves generated Java regex Pattern/Matcher wrappers can enter the JVM
 * native regex matcher hot path from declaration classes.
 */
public final class QinJvmGeneratedJavaRegexNativeSmokeTestMain {
    private QinJvmGeneratedJavaRegexNativeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaUtilRegexPattern {
                  __qin_field___source: string | null = null as any;
                  __qin_field___flags: number | null = null as any;
                  __qin_field___nativePattern: any = null as any;

                  constructor(source: string, flags: number) {
                    this.__qin_field___source = source
                    this.__qin_field___flags = flags
                    this.__qin_field___nativePattern = __qin_java_regex_pattern_compile__(source, flags)
                  }

                  static compile(source: string, flags: number): __QinJavaUtilRegexPattern {
                    return new __QinJavaUtilRegexPattern(source, flags)
                  }

                  matcher(input: string): __QinJavaUtilRegexMatcher {
                    return new __QinJavaUtilRegexMatcher(this.__qin_field___nativePattern, input)
                  }
                }

                class __QinJavaUtilRegexMatcher {
                  __qin_field_nativeMatcher: any = null as any;

                  constructor(nativePattern: any, input: string) {
                    this.__qin_field_nativeMatcher = __qin_java_regex_matcher__(nativePattern, input)
                  }

                  region(start: number, end: number): __QinJavaUtilRegexMatcher {
                    __qin_java_regex_matcher_region__(this.__qin_field_nativeMatcher, start, end)
                    return this
                  }

                  lookingAt(): boolean {
                    return __qin_java_regex_matcher_looking_at__(this.__qin_field_nativeMatcher)
                  }

                  group(index: number): any {
                    return __qin_java_regex_matcher_group__(this.__qin_field_nativeMatcher, index)
                  }
                }

                class GeneratedJavaRegexNativeProbe {
                  __qin_field_nativePattern: any = null as any;

                  constructor() {
                    this.__qin_field_nativePattern = __qin_java_regex_pattern_compile__("[a-z]+", 0)
                  }

                  test(): any {
                    const pattern: __QinJavaUtilRegexPattern = __QinJavaUtilRegexPattern.compile("[a-z]+")
                    const matcher: __QinJavaUtilRegexMatcher = pattern.matcher("abc123")
                    matcher.region(0, 6)
                    return matcher.lookingAt() + ":" + matcher.group()
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> defined = loader.loadClass("GeneratedJavaRegexNativeProbe");
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("test").invoke(instance);
        if (!"true:abc".equals(String.valueOf(result))) {
            throw new IllegalStateException("Unexpected generated Java regex native result: " + result);
        }
        System.out.println("QinJvmGeneratedJavaRegexNativeSmokeTestMain passed.");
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
