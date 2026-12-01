package com.qin.pluginx;

import io.pluginx.core.PluginXDataSupport;
import io.pluginx.core.PluginXModuleDescriptor;
import io.pluginx.core.PluginXModuleGraph;
import io.pluginx.core.PluginXModuleState;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Applies the selected PluginX modules to a Qin application before it starts. */
public final class QinPluginX {
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final String version;

    private QinPluginX(String version) {
        this.version = Objects.requireNonNull(version, "version");
    }

    public static QinPluginX create(String version) {
        return new QinPluginX(version);
    }

    public QinPluginX use(String id, List<String> dependencies, Runnable activate) {
        var descriptor = new PluginXModuleDescriptor(id, id, version, PluginXModuleState.BUNDLED,
                PluginXDataSupport.NONE, List.copyOf(dependencies), List.of());
        var module = new Module(descriptor, Objects.requireNonNull(activate, "activate"));
        if (modules.putIfAbsent(id, module) != null) {
            throw new IllegalStateException("Duplicate PluginX module ID '" + id + "'.");
        }
        return this;
    }

    public void load(String setting, List<String> defaults) {
        List<String> roots = setting == null ? defaults : Arrays.stream(setting.split(","))
                .map(String::strip)
                .filter(id -> !id.isEmpty())
                .toList();
        var graph = new PluginXModuleGraph(modules.values().stream().map(Module::descriptor).toList());
        for (PluginXModuleDescriptor module : graph.resolve(roots)) {
            modules.get(module.id()).activate().run();
        }
    }

    private record Module(PluginXModuleDescriptor descriptor, Runnable activate) {}
}
