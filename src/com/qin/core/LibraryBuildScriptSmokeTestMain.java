package com.qin.core;

import com.qin.types.QinConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class LibraryBuildScriptSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-library-build-");
        if (LibraryBuildScript.configured(new QinConfig("ordinary", "1.0.0"))) {
            throw new AssertionError("Ordinary Java compilation must use the Java compiler");
        }
        Files.writeString(root.resolve("qin.config.js"), """
                export default { name: "smoke", version: "1.0.0", type: "library",
                  scripts: { build: "echo compiled > marker.txt" } }
                """);
        var config = new ConfigLoader(root.toString()).load();
        if (!LibraryBuildScript.configured(config)) throw new AssertionError("Library build was missed");
        LibraryBuildScript.run(config, root);
        if (!Files.readString(root.resolve("marker.txt")).contains("compiled")) {
            throw new AssertionError("Build script ran outside its library directory");
        }
        Files.writeString(root.resolve("qin.config.js"), """
                export default { name: "smoke", version: "1.0.0", type: "library",
                  scripts: { build: "exit 7" } }
                """);
        try {
            LibraryBuildScript.run(new ConfigLoader(root.toString()).load(), root);
            throw new AssertionError("Failed build script was accepted");
        } catch (IOException expected) {
            if (!expected.getMessage().contains("exit code 7")) throw expected;
        }
        System.out.println("LIBRARY_BUILD_SCRIPT_PROOF_OK checks=4");
    }
}
