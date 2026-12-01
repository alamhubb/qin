export default {
    name: "com.qin:qin-pluginx",
    version: "0.1.0",
    description: "PluginX module selection for Qin application entry points",
    repositories: [
        { id: "maven-local", url: "m2Local" },
        { id: "central", url: "https://repo.maven.apache.org/maven2" }
    ],
    dependencies: {
        "io.pluginx:pluginx-core": "0.1.0-SNAPSHOT"
    },
    java: {
        version: "25",
        sourceDir: "src/java",
        outputDir: "build/classes",
        encoding: "UTF-8",
        release: "25"
    }
};
