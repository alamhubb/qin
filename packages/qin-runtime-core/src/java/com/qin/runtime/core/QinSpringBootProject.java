package com.qin.runtime.core;

import com.qin.parser.QinParserFacade;
import com.slime.ast.nodes.expressions.CallExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.misc.ImportSpecifier;
import com.slime.ast.nodes.modules.ImportDeclaration;
import com.slime.ast.nodes.statements.ExpressionStatement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.lang.model.SourceVersion;

/** Resolves the application source set and the package of its Spring Boot primary source. */
record QinSpringBootProject(String packageName, List<Path> componentSources) {
    private static final Pattern JAVA_PACKAGE = Pattern.compile("(?m)^\\s*package\\s+([\\w.$]+)\\s*;");

    static QinSpringBootProject fromEntry(Path root, Path entry) throws IOException {
        String source = Files.readString(entry, StandardCharsets.UTF_8);
        if (!source.contains("QinWeb") && !source.contains("PluginX")) {
            return null;
        }
        var program = new QinParserFacade().parseProgram(source);
        var imports = program.body().stream()
                .filter(ImportDeclaration.class::isInstance).map(ImportDeclaration.class::cast)
                .filter(declaration -> !declaration.typeOnly()
                        && ("java:com.qin.web".equals(declaration.source().value())
                        || "java:com.qin.pluginx".equals(declaration.source().value())))
                .flatMap(declaration -> declaration.specifiers().stream())
                .filter(ImportSpecifier.class::isInstance).map(ImportSpecifier.class::cast)
                .filter(specifier -> !specifier.typeOnly()
                        && ("QinWeb".equals(specifier.imported().name())
                        || "PluginX".equals(specifier.imported().name())))
                .map(specifier -> specifier.local().name()).toList();
        boolean bootEntry = program.body().stream().anyMatch(statement ->
                statement instanceof ExpressionStatement expression
                        && isQinWebRunChain(expression.expression(), imports));
        if (!bootEntry) {
            return null;
        }
        List<Path> sources = new ArrayList<>();
        for (Path directory : List.of(root.resolve("src/main"), root.resolve("main"), entry.getParent())
                .stream().distinct().toList()) {
            if (Files.isDirectory(directory)) {
                boolean includesOtherSourceSets = directory.equals(root) || directory.equals(root.resolve("src"));
                try (var files = includesOtherSourceSets ? Files.list(directory) : Files.walk(directory)) {
                    files.filter(Files::isRegularFile)
                            .filter(file -> !root.relativize(file).startsWith("node_modules"))
                            .filter(file -> file.toString().endsWith(".qin") || file.toString().endsWith(".java"))
                            .forEach(sources::add);
                }
            }
        }
        sources = sources.stream().distinct().sorted().toList();
        return new QinSpringBootProject(inferPackage(root, sources), sources.stream()
                .filter(file -> !file.equals(entry) && file.toString().endsWith(".qin")).toList());
    }

    private static boolean isQinWebRunChain(Object node, List<String> imports) {
        if (!(node instanceof CallExpression call)
                || !(call.callee() instanceof MemberExpression member)
                || member.computed() || member.optional()
                || !(member.property() instanceof Identifier method)) {
            return false;
        }
        if (member.object() instanceof Identifier owner && imports.contains(owner.name())
                && method.name().equals("run") && call.arguments().isEmpty()) {
            return true;
        }
        return isQinWebRunChain(member.object(), imports);
    }

    private static String inferPackage(Path root, List<Path> sources) throws IOException {
        String common = null;
        for (Path java : sources.stream().filter(file -> file.toString().endsWith(".java")).toList()) {
            var declaration = JAVA_PACKAGE.matcher(Files.readString(java, StandardCharsets.UTF_8));
            if (!declaration.find()) {
                continue;
            }
            String name = declaration.group(1);
            if (common == null) {
                common = name;
            } else {
                while (!common.isEmpty() && !name.equals(common) && !name.startsWith(common + ".")) {
                    int separator = common.lastIndexOf('.');
                    common = separator < 0 ? "" : common.substring(0, separator);
                }
            }
        }
        if (common != null && !common.isEmpty()) {
            return common;
        }
        String name = root.getFileName().toString().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
        return "qin.application." + (SourceVersion.isName(name) ? name : "app_" + name);
    }

    String configurationClass() {
        return packageName + ".QinBootConfiguration";
    }

    Path writeConfiguration(Path output) throws IOException {
        Path source = output.resolve("__qin_boot_sources")
                .resolve(configurationClass().replace('.', '/') + ".java");
        Files.createDirectories(source.getParent());
        Files.writeString(source, """
                package %s;

                @org.springframework.boot.autoconfigure.SpringBootApplication
                public class QinBootConfiguration {}
                """.formatted(packageName), StandardCharsets.UTF_8);
        return source;
    }
}
