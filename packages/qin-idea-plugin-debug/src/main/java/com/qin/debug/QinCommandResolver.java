package com.qin.debug;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.execution.configurations.PathEnvironmentVariableUtil;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.util.system.WindowsRegistry;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static com.qin.constants.QinConstants.QIN_CMD;

/**
 * Resolves the most appropriate Qin launcher for the current workspace.
 */
public final class QinCommandResolver {

    private QinCommandResolver() {
    }

    public static ProcessBuilder createProcessBuilder(String workingDirectory, String... args) {
        List<String> command = buildCommand(workingDirectory, args);
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(new File(workingDirectory));
        processBuilder.redirectErrorStream(true);
        return processBuilder;
    }

    public static GeneralCommandLine createGeneralCommandLine(String workingDirectory, String... args) {
        GeneralCommandLine commandLine = new GeneralCommandLine(buildCommand(workingDirectory, args));
        commandLine.setWorkDirectory(new File(workingDirectory));
        commandLine.setCharset(StandardCharsets.UTF_8);
        return commandLine;
    }

    public static GeneralCommandLine createFileCommandLine(String workingDirectory, String command, String file)
            throws ExecutionException {
        String launcher = findProjectLauncher(workingDirectory);
        if (launcher == null) {
            Path executable = PathEnvironmentVariableUtil.findFirst(QIN_CMD);
            if (executable == null && SystemInfo.isWindows) {
                executable = findLauncherOnWindowsUserPath();
            }
            launcher = executable == null ? null : executable.toAbsolutePath().toString();
        }
        if (launcher == null) {
            throw new ExecutionException("Qin CLI was not found. Add the directory containing the Qin launcher to PATH.");
        }
        var direct = new GeneralCommandLine(launcher, command, file)
                .withWorkDirectory(workingDirectory)
                .withCharset(StandardCharsets.UTF_8);
        String lowerName = launcher.toLowerCase(Locale.ROOT);
        if (!SystemInfo.isWindows || (!lowerName.endsWith(".bat") && !lowerName.endsWith(".cmd"))) {
            return direct;
        }
        String displayCommand = direct.getCommandLineString();
        // Starting the CMD expression with IF keeps CMD from stripping the launcher quotes.
        return new GeneralCommandLine("cmd.exe", "/d", "/v:off", "/c", "if", "defined", "QIN_IDEA_LAUNCHER",
                GeneralCommandLine.inescapableQuote("%QIN_IDEA_LAUNCHER%"),
                GeneralCommandLine.inescapableQuote("%QIN_IDEA_COMMAND%"),
                GeneralCommandLine.inescapableQuote("%QIN_IDEA_FILE%")) {
            @Override
            public @NotNull String getCommandLineString() {
                return displayCommand;
            }
        }
                .withEnvironment("QIN_IDEA_LAUNCHER", launcher)
                .withEnvironment("QIN_IDEA_COMMAND", command)
                .withEnvironment("QIN_IDEA_FILE", file)
                .withWorkDirectory(workingDirectory)
                .withCharset(StandardCharsets.UTF_8);
    }

    private static Path findLauncherOnWindowsUserPath() {
        // IDEA can inherit an older environment from its launcher even after a restart.
        try {
            String path = WindowsRegistry.getString(WindowsRegistry.Hive.CURRENT_USER, "Environment", "Path");
            return path == null ? null : PathEnvironmentVariableUtil.findFirst(QIN_CMD, path);
        } catch (WindowsRegistry.RegistryException unavailable) {
            return null;
        }
    }

    private static List<String> buildCommand(String workingDirectory, String... args) {
        String executable = resolveExecutable(workingDirectory);
        List<String> command = new ArrayList<>();
        if (SystemInfo.isWindows) {
            command.add("cmd");
            command.add("/c");
            command.add(executable);
        } else {
            command.add(executable);
        }

        command.addAll(Arrays.asList(args));
        return command;
    }

    private static String resolveExecutable(String workingDirectory) {
        String launcher = findProjectLauncher(workingDirectory);
        return launcher == null ? QIN_CMD : launcher;
    }

    private static String findProjectLauncher(String workingDirectory) {
        String launcher = SystemInfo.isWindows ? "qin.bat" : QIN_CMD;
        Path start = Paths.get(workingDirectory).toAbsolutePath().normalize();
        Path current = Files.isDirectory(start) ? start : start.getParent();

        while (current != null) {
            Path direct = current.resolve(launcher);
            if (isLauncher(direct)) {
                return direct.toString();
            }

            Path nested = current.resolve("qin").resolve(launcher);
            if (isLauncher(nested)) {
                return nested.toString();
            }

            current = current.getParent();
        }

        return null;
    }

    private static boolean isLauncher(Path path) {
        return Files.isRegularFile(path) && (SystemInfo.isWindows || Files.isExecutable(path));
    }
}
