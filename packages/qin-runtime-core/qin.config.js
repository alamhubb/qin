export default {
    "name":  "com.qin:qin-runtime-core",
    "version":  "0.1.0",
    "description":  "Core runtime orchestration for Qin (JS syntax on Java runtime)",
    "entry":  "src/java/com/qin/runtime/core/QinRuntimeMain.java",
    "dependencies":  {
                         "com.qin:qin-parser": "0.1.0",
                         "com.qin:subhuti-json": "0.1.0",
                         "com.qin:qin-lang-frontend-adapter":  "0.1.0",
                         "com.qin:qin-lang-backend-jvm":  "0.1.0",
                         "com.qin:qin-lang-backend-js":  "0.1.0",
                         "com.qin:qin-lang-ir":  "0.1.0",
                         "com.qin:qin-lang-runtime":  "0.1.0",
                         "com.qin:qin-lang-module-policy":  "0.1.0",
                         "com.qin:qin-lang-module-resolver":  "0.1.0",
                         "com.qin:qin-lang-sema-esm":  "0.1.0",
                         "com.qin:qin-lang-lowering-jvm":  "0.1.0",
                         "com.qin:qin-lang-pipeline-cfa":  "0.1.0",
                         "org.springframework.boot:spring-boot-starter-webmvc":  "4.2.0",
                         "@vue/compiler-sfc":  "latest",
                         "vue":  "latest"
                     },
    "java":  {
                 "version":  "25",
                 "sourceDir":  "src/java",
                 "outputDir":  "build/classes",
                 "encoding":  "UTF-8",
                 "release":  "25",
                 "source":  "25",
                 "target":  "25"
             },
    "output":  {
                   "dir":  "build",
                   "jarName":  "qin-runtime-core.jar"
               }
}

