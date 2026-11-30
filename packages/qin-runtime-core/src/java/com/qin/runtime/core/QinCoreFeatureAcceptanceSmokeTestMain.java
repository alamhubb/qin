package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Executes the documented core acceptance examples through emitted JVM classes. */
public final class QinCoreFeatureAcceptanceSmokeTestMain {
    private QinCoreFeatureAcceptanceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> cases = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : List.of(
                Map.entry("string-length", "\"hello\".length === 5"),
                Map.entry("string-slice", "\"hello\".slice(1, 4) === \"ell\""),
                Map.entry("string-includes", "\"hello\".includes(\"ell\") && !\"hello\".includes(\"xx\")"),
                Map.entry("string-startsWith", "\"hello\".startsWith(\"he\")"),
                Map.entry("string-endsWith", "\"hello\".endsWith(\"lo\")"),
                Map.entry("string-split", "\"a,b\".split(\",\").length === 2"),
                Map.entry("string-replace", "\"aab\".replace(\"a\", \"x\") === \"xab\""),
                Map.entry("string-case", "\"aB\".toUpperCase() === \"AB\" && \"aB\".toLowerCase() === \"ab\""),
                Map.entry("array-push-pop", "(() => { const a = [1]; return a.push(2) === 2 && a.pop() === 2 && a.length === 1; })()"),
                Map.entry("array-slice", "[1,2,3].slice(1).join(\",\") === \"2,3\""),
                Map.entry("array-map", "[1,2].map(x => x + 1).join(\",\") === \"2,3\""),
                Map.entry("array-filter", "[1,2,3].filter(x => x > 1).join(\",\") === \"2,3\""),
                Map.entry("array-find", "[1,2].find(x => x === 2) === 2"),
                Map.entry("array-some", "[1,2].some(x => x > 1) && ![1,2].some(x => x > 3)"),
                Map.entry("array-every", "[1,2].every(x => x > 0) && ![1,2].every(x => x > 1)"),
                Map.entry("array-reduce", "[1,2,3].reduce((a,b) => a+b, 0) === 6"),
                Map.entry("array-forof", "(() => { let sum=0; for (const n of [1,2,3]) sum += n; return sum === 6; })()"),
                Map.entry("map-basic", "(() => { const m=new Map(); m.set(\"x\",1); return m.size === 1 && m.has(\"x\") && m.get(\"x\") === 1 && m.delete(\"x\") && m.size === 0; })()"),
                Map.entry("map-forof", "(() => { const m=new Map([[\"a\",1],[\"b\",2]]); let sum=0; for (const [k,v] of m) sum += v; return sum === 3; })()"),
                Map.entry("set-basic", "(() => { const s=new Set([1]); s.add(2); return s.size === 2 && s.has(2) && s.delete(2) && s.size === 1; })()"),
                Map.entry("json-basic", "JSON.parse(JSON.stringify({ n: 42, empty: null })).n === 42"),
                Map.entry("math-basic", "Math.abs(-2) === 2 && Math.floor(1.8) === 1 && Math.ceil(1.2) === 2 && Math.max(1,2) === 2 && Math.min(1,2) === 1 && Math.round(1.6) === 2 && Math.sqrt(9) === 3 && Math.pow(2,3) === 8"),
                Map.entry("regex-test", "/a+/i.test(\"AA\")"),
                Map.entry("regex-exec", "/a(b)/.exec(\"ab\")[1] === \"b\""),
                Map.entry("regex-replace", "\"a1b2\".replace(/(\\d)/g, \"[$1]\") === \"a[1]b[2]\""),
                Map.entry("error-catch", "(() => { try { throw new Error(\"expected\"); } catch (e) { return e.message === \"expected\"; } })()"),
                Map.entry("array-empty-pop", "[].pop() === null"),
                Map.entry("array-empty-find", "[].find(x => true) === null"),
                Map.entry("array-empty-every", "[].every(x => false)"),
                Map.entry("array-empty-some", "![].some(x => true)"),
                Map.entry("array-empty-reduce", "[].reduce((a,b) => a+b, 42) === 42"),
                Map.entry("array-rest", "((...values) => values.reduce((a,b) => a+b, 0))(1,2,3) === 6"),
                Map.entry("array-spread", "[0,...[1,2],3].join(\",\") === \"0,1,2,3\""),
                Map.entry("object-spread", "({a:1,...{b:2}}).b === 2"),
                Map.entry("array-destructure", "(() => { const [a,b,...rest] = [1,2,3,4]; return a === 1 && b === 2 && rest.length === 2; })()"),
                Map.entry("object-destructure", "(() => { const {a: x,b=9} = {a:1}; return x === 1 && b === 9; })()"),
                Map.entry("function-default", "((x=42) => x)() === 42"),
                Map.entry("function-closure", "(() => { let n=1; const f=() => ++n; return f() === 2 && f() === 3; })()"),
                Map.entry("control-if", "(() => { let n=0; if (true) n=1; else n=2; return n===1; })()"),
                Map.entry("control-for", "(() => { let n=0; for (let i=0;i<4;i++) { if (i===1) continue; if (i===3) break; n+=i; } return n===2; })()"),
                Map.entry("control-while", "(() => { let n=0; while(n<3) n++; return n===3; })()"),
                Map.entry("control-switch", "(() => { const n=2; switch(n) { case 1: return false; case 2: return true; default: return false; } })()"),
                Map.entry("control-finally", "(() => { let n=0; try { throw new Error(\"x\"); } catch(e) { n=1; } finally { n+=2; } return n===3; })()"),
                Map.entry("null-coalesce", "(null ?? 42) === 42 && (0 ?? 42) === 0 && (false ?? true) === false"),
                Map.entry("null-optional-call", "(() => { const x=null; return x?.f() === null; })()"),
                Map.entry("number-strict-equality", "1 === 1 && 1 !== \"1\""),
                Map.entry("string-template", "`value ${42}` === \"value 42\""),
                Map.entry("regex-optional-match", "\"abc\".match(/(b)/)[1] === \"b\""),
                Map.entry("math-trunc", "Math.trunc(-1.8) === -1"),
                Map.entry("math-round-negative", "Math.round(-1.5) === -1"),
                Map.entry("error-finally-return", "(() => { try { return 42; } finally { const x=1; } })() === 42"))) {
            cases.put(entry.getKey(), entry.getValue());
        }
        Path root = Files.createTempDirectory("qin-core-feature-acceptance-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, "export const result = [\n" + String.join(",\n", cases.values()) + "\n];\n");
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinCoreAcceptance", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output");
        }
        Object result;
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinCoreFeatureAcceptanceSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        if (!(result instanceof List<?> values) || values.size() != cases.size()) {
            throw new IllegalStateException("Unexpected acceptance results: " + result);
        }
        int index = 0;
        for (String name : cases.keySet()) {
            if (!Boolean.TRUE.equals(values.get(index++))) {
                throw new IllegalStateException("Acceptance case failed: " + name);
            }
        }
        System.out.println("QinCoreFeatureAcceptanceSmokeTestMain passed " + cases.size() + " cases.");
    }
}
