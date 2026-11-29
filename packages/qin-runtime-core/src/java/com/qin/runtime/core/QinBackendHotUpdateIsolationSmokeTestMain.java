package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinBackendHotUpdateIsolationSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-backend-hot-isolation-");
        Path entry = root.resolve("app/main.qin");
        Files.createDirectories(entry.getParent());
        Files.writeString(root.resolve("qin.config.js"), """
                import vue from '@vitejs/plugin-vue';
                export default { plugins: [vue()] };
                """, StandardCharsets.UTF_8);
        Files.writeString(entry, "export const ready = true;", StandardCharsets.UTF_8);
        QinFrontendEsmService service = QinFrontendEsmService.create(root, entry);
        if (!service.collectViteHotUpdateMessages(List.of(root.resolve("main/service.qin"))).isEmpty()) {
            throw new AssertionError("Backend source reached the frontend hot update hooks");
        }
        System.out.println("QinBackendHotUpdateIsolationSmokeTestMain passed");
    }
}
