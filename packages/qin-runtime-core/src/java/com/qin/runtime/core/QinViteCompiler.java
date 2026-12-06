package com.qin.runtime.core;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.qin.lang.module.policy.QinImportParser;
import com.qin.lang.module.policy.QinImportPolicyChecker;
import com.qin.lang.sema.esm.QinEsmModuleBindings;
import com.qin.lang.sema.esm.QinSourceSyntaxValidator;
import com.qin.parser.QinParserFacade;
import com.slime.ast.nodes.misc.Program;
import com.slime.generator.SlimeGenerator;
import com.slime.generator.SlimeGenerator.MappedCode;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Pattern;

/** Source-to-ESM compiler boundary used by Vite. Application modules are never evaluated here. */
final class QinViteCompiler {
    private static final Gson JSON = new Gson();
    private static final Pattern ATOM_ARGUMENTS = Pattern.compile("cssts\\.merge\\(([^)]*)\\)");

    record QinModule(MappedCode code, QinEsmModuleBindings bindings, List<Path> dependencies) {}

    static QinModule compileQinModule(Path projectRoot, Path file, String source, SlimeGenerator.OutputLanguage target)
            throws java.io.IOException {
        Program program = new QinParserFacade().parseProgram(source);
        new QinSourceSyntaxValidator().validateFrontend(file, program);
        var lowered = QinFrontendSuspension.lower(projectRoot, file, program);
        Program emitted = target == SlimeGenerator.OutputLanguage.JAVASCRIPT
                ? QinFrontendNullValues.lower(lowered.program()) : lowered.program();
        return new QinModule(new SlimeGenerator(target).generateWithMappings(emitted),
                QinEsmModuleBindings.fromProgram(program), lowered.dependencies());
    }

    static JsonObject compile(Path projectRoot, Path file, String source) throws Exception {
        String controllerClient = QinFrontendEsmService.springControllerClient(projectRoot, file, source);
        if (controllerClient != null || QinFrontendEsmService.isServerControllerModule(file, source)) {
            JsonObject result = new JsonObject();
            result.addProperty("code", controllerClient == null
                    ? QinFrontendEsmService.renderQinWebRpcControllerClient(source) : controllerClient);
            result.add("map", com.google.gson.JsonNull.INSTANCE);
            return result;
        }
        if (QinFrontendEsmService.isUnifiedAppEntry(projectRoot, file, source)) {
            source = QinFrontendEsmService.frontendSourceFromUnifiedAppEntry(source);
        }
        new QinImportPolicyChecker().validate(projectRoot, new QinImportParser().parse(file, source));
        String config = Files.isRegularFile(projectRoot.resolve("qin.config.js"))
                ? Files.readString(projectRoot.resolve("qin.config.js"), StandardCharsets.UTF_8) : "";
        String name = file.getFileName().toString();
        MappedCode generated;
        QinEsmModuleBindings bindings;
        List<Path> dependencies = List.of();
        String css = "";
        String atoms = "export const csstsAtom = {}; export default csstsAtom;";
        if (name.endsWith(".ovs")) {
            var result = QinOvsJavaCompiler.compile(source,
                    QinCsstsJavaCompiler.parseOvsProjectOptions(config), true);
            generated = result.mappedCode();
            bindings = result.moduleBindings();
            css = result.css();
            atoms = result.atomModule();
            var layout = result.moduleLayout();
            if (layout.defaultExportOffset() >= 0) {
                int offset = layout.defaultExportOffset();
                generated = new QinEsmSourceMap.Builder()
                        .append(generated, 0, offset).append("const __qinDefaultComponent = ")
                        .append(generated, offset + "export default ".length(), generated.code().length())
                        .append("\nexport default __qinDefaultComponent.__vueComponent || __qinDefaultComponent;\n").build();
            } else if (!layout.hasExports() && layout.expressionStart() >= 0) {
                generated = new QinEsmSourceMap.Builder()
                        .append(generated, 0, layout.expressionStart())
                        .append(generated, layout.expressionEnd(), generated.code().length())
                        .append("\nconst __qinDefaultComponent = defineOvsComponent(() => (")
                        .append(generated, layout.expressionStart(), layout.expressionEnd() - 1)
                        .append("));\nexport default __qinDefaultComponent.__vueComponent || __qinDefaultComponent;\n").build();
            }
        } else if (name.endsWith(".cssts")) {
            var result = QinCsstsJavaCompiler.compile(source, config, true);
            generated = result.mappedCode();
            bindings = result.moduleBindings();
            css = result.css();
            atoms = result.atomModule();
        } else {
            var result = compileQinModule(projectRoot, file, source, SlimeGenerator.OutputLanguage.JAVASCRIPT);
            generated = result.code();
            bindings = result.bindings();
            dependencies = result.dependencies();
        }
        StringBuilder prelude = new StringBuilder();
        if (name.endsWith(".ovs") || name.endsWith(".cssts")) {
            String normalized = file.toAbsolutePath().toString().replace('\\', '/');
            generated = QinFrontendEsmService.rewriteMappedSpecifiers(generated, specifier -> switch (specifier) {
                case "virtual:cssts.css" -> normalized + "?qin-style.css";
                case "virtual:csstsAtom" -> normalized + "?qin-atoms.js";
                default -> specifier;
            });
            prelude.append("import ").append(JSON.toJson(normalized + "?qin-style.css")).append(";\n");
            if (!hasBinding(bindings, "csstsAtom")) {
                prelude.append("import { csstsAtom } from ").append(JSON.toJson(normalized + "?qin-atoms.js")).append(";\n");
            }
            if (!hasBinding(bindings, "cssts")) prelude.append("import { cssts } from 'cssts-ts';\n");
            if (name.endsWith(".ovs")) {
                for (String symbol : java.util.List.of("$OvsHtmlTag", "defineOvsComponent", "defineReactiveExpression", "$qinDecorateExport")) {
                    if (generated.code().contains(symbol) && !hasBinding(bindings, symbol)) {
                        prelude.append("import { ").append(symbol).append(" } from 'ovsjs';\n");
                    }
                }
            }
            var names = new LinkedHashSet<String>();
            var matcher = ATOM_ARGUMENTS.matcher(generated.code());
            while (matcher.find()) {
                for (String part : matcher.group(1).split(",")) {
                    String atom = part.trim();
                    if (atom.matches("[A-Za-z_$][\\w$]*") && !hasBinding(bindings, atom)) names.add(atom);
                }
            }
            if (!names.isEmpty()) prelude.append("const { ").append(String.join(", ", names)).append(" } = csstsAtom;\n");
        }
        generated = new QinEsmSourceMap.Builder().append(prelude.toString()).append(generated).build();
        JsonObject result = new JsonObject();
        result.addProperty("code", generated.code());
        result.add("map", JsonParser.parseString(QinEsmSourceMap.encode(generated, file.toString(), source)));
        result.addProperty("css", css);
        result.addProperty("atoms", atoms);
        result.add("qinDependencies", JSON.toJsonTree(dependencies.stream()
                .map(path -> path.toString().replace('\\', '/')).toList()));
        return result;
    }

    private static boolean hasBinding(QinEsmModuleBindings bindings, String name) {
        return bindings.imports().stream().anyMatch(binding -> name.equals(binding.localName()));
    }
}
