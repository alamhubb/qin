package com.qin.pluginx;

import com.qin.runtime.core.QinHttpApp;
import com.qin.web.QinWeb;

/** Entry point for starting a Qin application with chained PluginX plugins. */
public final class PluginX {
    private PluginX() {
    }

    public static QinHttpApp run() {
        return QinWeb.run();
    }
}
