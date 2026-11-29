export default {
    name: "qin-web-unified",
    version: "0.1.0",
    port: 19329,
    frontend: { srcDir: "app", entry: "main.qin", staticDir: "app" },
    backend: { sourceDir: "main", entry: "main/main.qin" },
    dependencies: {
        "com.qin:qin-runtime-core": "0.1.0",
        "com.qin:qin-web": "0.1.0"
    }
}
