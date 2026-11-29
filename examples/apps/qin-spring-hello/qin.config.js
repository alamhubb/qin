export default {
    name: "qin-spring-hello",
    version: "0.1.0",
    entry: "src/server/Main.java",
    java: { sourceDir: "src/server" },
    dependencies: {
        "com.qin:qin-runtime-core": "0.1.0",
        "org.springframework.boot:spring-boot-starter-web": "4.0.6"
    }
}
