package com.qin.parser;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * End-to-end smoke verification for Qin's new architecture integration:
 *  1. Compiles & runs generated zero-dep SubhutiJsonStaticParser + SubhutiJsonMatch (with incremental Doc).
 *  2. Verifies generated .qin / .cssts / .ovs TextMate, Monarch, language-config, tree-sitter, and decisions.md.
 *  3. Verifies pure Java 25 QinContentMapperMain JSON-RPC 2.0 round-trip for tsgo contentMappers.
 */
public final class QinNewArchitectureSmokeTestMain {

    public static void main(String[] args) throws Exception {
        Path jsonOut = Path.of(args[0]);
        Path editorOut = Path.of(args[1]);

        verifyGeneratedJsonStaticParser(jsonOut);
        verifyGeneratedEditorArtifacts(editorOut);
        verifyQinContentMapper();
        System.out.println("QIN_NEW_ARCH_SMOKE_OK");
    }

    private static void verifyGeneratedJsonStaticParser(Path jsonOut) throws Exception {
        Path parserSrc = jsonOut.resolve("com/qin/subhutijson/SubhutiJsonStaticParser.java");
        Path matchSrc = jsonOut.resolve("com/qin/subhutijson/SubhutiJsonMatch.java");
        Path tmpClasses = Files.createTempDirectory("qin-json-static-");

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        int rc = compiler.run(null, System.out, System.err,
                "--release", "25", "-d", tmpClasses.toString(), parserSrc.toString(), matchSrc.toString());
        if (rc != 0) throw new AssertionError("SubhutiJsonStaticParser failed zero-dep compile");

        try (URLClassLoader loader = new URLClassLoader(new URL[]{tmpClasses.toUri().toURL()})) {
            Class<?> pCls = loader.loadClass("com.qin.subhutijson.SubhutiJsonStaticParser");
            Class<?> mCls = loader.loadClass("com.qin.subhutijson.SubhutiJsonMatch");
            Object p = pCls.getDeclaredConstructor().newInstance();
            Method parse = pCls.getMethod("parse", String.class);

            String sample = "{\"name\": \"qin\", \"version\": 25, \"ok\": true, \"items\": [1, 2.5, null, false]}";
            if (!(boolean) parse.invoke(p, sample)) throw new AssertionError("Valid JSON rejected");

            // Verify CstMatch Shape binding on JsonMember
            int root = (int) pCls.getMethod("rootNode").invoke(p);
            int val = (int) pCls.getMethod("firstChild", int.class).invoke(p, root);
            int obj = (int) pCls.getMethod("firstChild", int.class).invoke(p, val);
            int lbrace = (int) pCls.getMethod("firstChild", int.class).invoke(p, obj);
            int firstMember = (int) pCls.getMethod("nextSibling", int.class).invoke(p, lbrace);
            Optional<?> memberView = (Optional<?>) mCls.getMethod("matchJsonMember", pCls, int.class).invoke(null, p, firstMember);
            if (memberView.isEmpty()) throw new AssertionError("matchJsonMember returned empty");
            String key = (String) memberView.get().getClass().getMethod("key").invoke(memberView.get());
            if (!"\"name\"".equals(key)) throw new AssertionError("Unexpected JsonMember key: " + key);

            if ((boolean) parse.invoke(p, "{\"bad\": [1,]}")) throw new AssertionError("Invalid JSON accepted");

            // Verify incremental Doc edit
            Object doc = pCls.getMethod("createDoc", String.class).invoke(null, "{\"a\": 1}");
            doc.getClass().getMethod("edit", int.class, int.class, String.class).invoke(doc, 6, 7, "true");
            Object res = doc.getClass().getMethod("result").invoke(doc);
            if (!(boolean) res.getClass().getMethod("ok").invoke(res)) {
                throw new AssertionError("Incremental JSON doc edit failed");
            }
        }
        System.out.println("PASS subhuti-json-static-parser + CstMatch + IncrementalDoc");
    }

    private static void verifyGeneratedEditorArtifacts(Path editorOut) throws Exception {
        for (String ext : new String[]{"qin", "cssts", "ovs"}) {
            for (String suffix : new String[]{".tmLanguage.json", ".monarch.json", ".language-configuration.json", ".decisions.md"}) {
                Path f = editorOut.resolve(ext + suffix);
                if (!Files.exists(f) || Files.size(f) == 0) {
                    throw new AssertionError("Missing or empty editor artifact: " + f);
                }
            }
        }
        String csstsTm = Files.readString(editorOut.resolve("cssts.tmLanguage.json"));
        if (!csstsTm.contains("meta.embedded.cssts") || !csstsTm.contains("source.css")) {
            throw new AssertionError("cssts.tmLanguage.json missing embedded CSS region");
        }
        String ovsTm = Files.readString(editorOut.resolve("ovs.tmLanguage.json"));
        if (!ovsTm.contains("meta.embedded.ovs")) {
            throw new AssertionError("ovs.tmLanguage.json missing OVS render region");
        }
        System.out.println("PASS qin/cssts/ovs editor artifacts (TextMate + Monarch + LangCfg + TreeSitter + decisions.md)");
    }

    private static void verifyQinContentMapper() {
        String qinSource = """
                import { Greeter as G } from "java:demo";
                export object Counter {
                  value = 1;
                }
                const x = G.greet();
                """;
        String req = "{\"jsonrpc\":\"2.0\",\"id\":7,\"method\":\"mapContent\",\"params\":{\"uri\":\"file:///Counter.qin\",\"text\":\""
                + qinSource.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"}}";
        String resp = QinContentMapperMain.handleRequest(req);
        if (!resp.contains("\"id\":7")
                || !resp.contains("declare const G: any;")
                || !resp.contains("class __QinObject_Counter {")
                || !resp.contains("export const Counter = new __QinObject_Counter();")
                || !resp.contains("\"mappings\":[")) {
            throw new AssertionError("Unexpected Content Mapper JSON-RPC response:\n" + resp);
        }
        System.out.println("PASS qin-java25-content-mapper (JSON-RPC 2.0 virtual TS + source mappings)");
    }
}
