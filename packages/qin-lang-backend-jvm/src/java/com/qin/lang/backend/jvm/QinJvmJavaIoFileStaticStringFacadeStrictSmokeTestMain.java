package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves the Qin-owned java.io.File JS facade uses String(fileLike) instead
 * of dynamically calling getPath() on an Object-typed guarded receiver.
 */
public final class QinJvmJavaIoFileStaticStringFacadeStrictSmokeTestMain {
    private QinJvmJavaIoFileStaticStringFacadeStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                function __qin_java_io_file_join(parent: any, child: any): string {
                  const left = String(parent == null ? "" : parent)
                  const right = String(child == null ? "" : child)
                  return left.length === 0 ? right : left + "/" + right
                }

                function __qin_java_io_file_normalize(path: any): string {
                  return String(path == null ? "" : path)
                }

                class __QinJavaIoFile {
                  __path: string

                  constructor(pathOrParent: any, child: any) {
                    const parentPath = String(pathOrParent == null ? "" : pathOrParent)
                    this.__path = __qin_java_io_file_join(parentPath, child)
                    this.__path = __qin_java_io_file_normalize(this.__path)
                  }

                  getPath(): string {
                    return this.__path
                  }

                  equals(other: any): boolean {
                    return other instanceof __QinJavaIoFile && String(other) === String(this.__path)
                  }

                  toString(): string {
                    return this.__path
                  }
                }

                class JavaIoFileStaticStringProbe {
                  run(): string {
                    let parent: __QinJavaIoFile = new __QinJavaIoFile("root", "base")
                    let child: __QinJavaIoFile = new __QinJavaIoFile(parent, "leaf")
                    return child.getPath()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("JavaIoFileStaticStringProbe");
            Object probe = probeClass.getConstructor().newInstance();
            Object result = probeClass.getMethod("run").invoke(probe);
            if (!"root/base/leaf".equals(result)) {
                throw new IllegalStateException("Unexpected File facade path: " + result);
            }
            System.out.println("QinJvmJavaIoFileStaticStringFacadeStrictSmokeTestMain OK");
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
