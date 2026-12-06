package com.qin.core;

import com.qin.constants.QinConstants;
import com.qin.types.QinConfig;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Honors the same library scripts.build contract during dependency compilation. */
final class LibraryBuildScript {
    private LibraryBuildScript() { }

    static boolean configured(QinConfig config) {
        return "library".equals(config.type()) && config.scripts().containsKey("build");
    }

    static void run(QinConfig config, Path root) throws IOException, InterruptedException {
        String script = config.scripts().get("build");
        if (script == null || script.isBlank()) {
            throw new IllegalArgumentException("Library scripts.build must contain a command");
        }
        List<String> command = QinConstants.isWindows()
                ? List.of("cmd", "/d", "/c", script)
                : List.of("sh", "-c", script);
        Process process = new ProcessBuilder(command).directory(root.toFile()).inheritIO().start();
        int exitCode = ChildProcessSupport.waitFor(process, "library build " + config.name());
        if (exitCode != 0) {
            throw new IOException("Library build failed for " + config.name() + " with exit code " + exitCode);
        }
    }
}
