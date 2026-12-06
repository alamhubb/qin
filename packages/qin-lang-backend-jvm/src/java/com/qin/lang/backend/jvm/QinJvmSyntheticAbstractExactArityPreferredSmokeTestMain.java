package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves synthetic abstract this-method signatures prefer exact arity over
 * broader varargs candidates from deeper subclasses.
 */
public final class QinJvmSyntheticAbstractExactArityPreferredSmokeTestMain {
    private QinJvmSyntheticAbstractExactArityPreferredSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class BaseParser {
                  run(): string {
                    return this.hook()
                  }
                }

                class ExactParser extends BaseParser {
                  hook(): string {
                    return "exact"
                  }
                }

                class RestParser extends BaseParser {
                  hook(...args: any[]): any {
                    return "rest"
                  }
                }

                class Probe {
                  run(): string {
                    let parser: ExactParser = new ExactParser()
                    return parser.run()
                  }
                }

                class WrapperBase {
                  run(): any {
                    return this.body()
                  }
                }

                class NearWrapper extends WrapperBase {
                  body(...args: any[]): string {
                    return "near"
                  }
                }

                class FarWrapper extends NearWrapper {
                  body(...args: any[]): any {
                    return "far"
                  }
                }

                class WrapperProbe {
                  run(): any {
                    let parser: NearWrapper = new NearWrapper()
                    return parser.run()
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> probeClass = loader.loadClass("Probe");
        Object probe = probeClass.getConstructor().newInstance();
        Object result = probeClass.getMethod("run").invoke(probe);
        if (!"exact".equals(result)) {
            throw new IllegalStateException("Unexpected exact-arity synthetic dispatch result: " + result);
        }
        Class<?> wrapperProbeClass = loader.loadClass("WrapperProbe");
        Object wrapperProbe = wrapperProbeClass.getConstructor().newInstance();
        Object wrapperResult = wrapperProbeClass.getMethod("run").invoke(wrapperProbe);
        if (!"near".equals(wrapperResult)) {
            throw new IllegalStateException("Unexpected nearest-subtype synthetic dispatch result: " + wrapperResult);
        }
        System.out.println("QinJvmSyntheticAbstractExactArityPreferredSmokeTestMain OK");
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
