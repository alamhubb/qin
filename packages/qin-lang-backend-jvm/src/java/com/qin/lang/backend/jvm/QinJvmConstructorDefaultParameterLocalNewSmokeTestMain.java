package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves constructor default parameters run inside generated local classes when
 * a static local constructor call pads omitted trailing arguments.
 */
public final class QinJvmConstructorDefaultParameterLocalNewSmokeTestMain {
    private QinJvmConstructorDefaultParameterLocalNewSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class TokenConsumer {
                  parser: any

                  setParser(parser: any): boolean {
                    this.parser = parser
                    return true
                  }
                }

                class Options {
                  tokenConsumer: TokenConsumer

                  constructor(tokenConsumer: TokenConsumer = new TokenConsumer()) {
                    this.tokenConsumer = tokenConsumer
                  }
                }

                class Parser {
                  tokenConsumer: TokenConsumer

                  constructor(options: Options | null = null) {
                    const effectiveOptions: Options = options == null ? new Options() : options
                    const consumer: TokenConsumer = effectiveOptions.tokenConsumer
                    consumer.setParser(this)
                    this.tokenConsumer = consumer
                  }

                  ok(): boolean {
                    return this.tokenConsumer != null
                  }
                }

                class ConstructorDefaultParameterProbe {
                  run(): boolean {
                    const parser: Parser = new Parser()
                    return parser.ok()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("ConstructorDefaultParameterProbe");
            Object probe = probeClass.getConstructor().newInstance();
            Object result = probeClass.getMethod("run").invoke(probe);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected constructor default parameter result: " + result);
            }
            System.out.println("QinJvmConstructorDefaultParameterLocalNewSmokeTestMain passed.");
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
