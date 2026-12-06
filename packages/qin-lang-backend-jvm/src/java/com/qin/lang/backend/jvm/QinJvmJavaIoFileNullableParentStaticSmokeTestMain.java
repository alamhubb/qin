package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves nullable generated facade methods keep their concrete class return
 * type so callers can make static method calls after a null guard.
 */
public final class QinJvmJavaIoFileNullableParentStaticSmokeTestMain {
    private QinJvmJavaIoFileNullableParentStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaIoFile {
                  __path: string

                  constructor(path: any) {
                    this.__path = String(path == null ? "" : path)
                  }

                  getParentFile() {
                    if (String(this.__path) === "") {
                      return null
                    }
                    return new __QinJavaIoFile("parent")
                  }

                  getPath() {
                    return this.__path
                  }
                }

                class __QinJavaNioFilePath {
                  __path: string

                  constructor(path: any) {
                    this.__path = String(path == null ? "" : path)
                  }

                  getParent() {
                    const __qin_parent = new __QinJavaIoFile(this.__path).getParentFile()
                    return __qin_parent == null ? null : new __QinJavaNioFilePath(__qin_parent.getPath())
                  }

                  toString() {
                    return this.__path
                  }
                }

                class FileParentProbe {
                  run(): string {
                    return new __QinJavaNioFilePath("child").getParent().toString()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("FileParentProbe");
            Object probe = probeClass.getConstructor().newInstance();
            Object result = probeClass.getMethod("run").invoke(probe);
            if (!"parent".equals(result)) {
                throw new IllegalStateException("Unexpected parent path: " + result);
            }
            System.out.println("QinJvmJavaIoFileNullableParentStaticSmokeTestMain OK");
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
