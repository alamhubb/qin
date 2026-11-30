package com.qin.runtime.core;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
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
                Map.entry("function-expression-and-hoisting", "(() => { var value=0; if (true) { var value=1; } const f=function named(x=value){return x+2;}; const arrow=x=>x*2; let outer=0; { const outer=4; value+=outer; } return f()===7 && f(null)===7 && arrow(value)===10 && outer===0; })()"),
                Map.entry("function-declaration-hoisting", "(() => { const value=declared(2); function declared(x){return x+1;} return value===3; })()"),
                Map.entry("function-loop-closure", "(() => { const fs=[]; for (let i=0;i<3;i++) fs.push(()=>i); return fs.map(f=>f()).join(\",\")===\"0,1,2\"; })()"),
                Map.entry("control-do-while-once", "(() => { let n=0; do { n++; } while(false); return n===1; })()"),
                Map.entry("control-switch-fallthrough", "(() => { let n=0; switch(1) { case 1: n++; case 2: n+=2; break; default: n=-1; } return n===3; })()"),
                Map.entry("control-ternary-short-circuit", "(() => { let n=0; const side=()=>++n; const a=true?42:side(); const b=false&&side(); const c=true||side(); return a===42 && b===false && c===true && n===0; })()"),
                Map.entry("number-arithmetic", "(10 - 2 * 3) / 2 === 2 && 5 % 2 === 1 && 2 ** 3 === 8 && 2 < 3 && 3 >= 3"),
                Map.entry("function-no-implicit-result", "(() => { const f=()=>{ [1].push(2); }; return f() === null; })()"),
                Map.entry("null-coalesce", "(null ?? 42) === 42 && (0 ?? 42) === 0 && (false ?? true) === false"),
                Map.entry("null-optional-call", "(() => { const x=null; return x?.f() === null; })()"),
                Map.entry("function-null-chain-index", "(() => { let hits=0; const key=()=>{hits++; return \"x\";}; const empty=null; return empty?.[key()].value === null && hits===0; })()"),
                Map.entry("function-null-chain-call", "(() => { let hits=0; const arg=()=>{hits++; return 1;}; const empty=null; return empty?.method(arg()).value === null && hits===0; })()"),
                Map.entry("function-optional-callable", "(() => { let hits=0; const arg=()=>{hits++; return 1;}; const fn=null; const box={fn}; return fn?.(arg()) === null && box.fn?.(arg()).value === null && hits===0; })()"),
                Map.entry("function-normal-call-order", "(() => { let trace=\"\"; const box={n:3,add(n){return this.n+n;}}; const receiver=()=>{trace+=\"r\";return box;}; const key=()=>{trace+=\"k\";return \"add\";}; const arg=()=>{trace+=\"a\";return 2;}; return receiver()[key()](arg())===5 && trace===\"rka\"; })()"),
                Map.entry("number-strict-equality", "1 === 1 && 1 !== \"1\""),
                Map.entry("string-template", "`value ${42}` === \"value 42\""),
                Map.entry("regex-optional-match", "\"abc\".match(/(b)/)[1] === \"b\""),
                Map.entry("math-trunc", "Math.trunc(-1.8) === -1"),
                Map.entry("math-round-negative", "Math.round(-1.5) === -1"),
                Map.entry("error-finally-return", "(() => { try { return 42; } finally { const x=1; } })() === 42"),
                Map.entry("string-length-utf16", "\"a😀\".length === 3 && \"\".length === 0"),
                Map.entry("string-slice-bounds", "\"hello\".slice(-4,-1) === \"ell\" && \"hello\".slice(4,2) === \"\" && \"hello\".slice(99) === \"\""),
                Map.entry("string-includes-offset", "\"hello\".includes(\"ell\", 1) && !\"hello\".includes(\"ell\",2) && \"hello\".includes(\"\",50)"),
                Map.entry("string-start-end-positions", "\"hello\".startsWith(\"ell\",1) && \"hello\".endsWith(\"el\",3) && !\"hello\".endsWith(\"el\",5)"),
                Map.entry("string-split-limit", "\"a,b,c\".split(\",\",2).join(\":\") === \"a:b\" && \"a,b\".split(\",\",1)[0] === \"a\""),
                Map.entry("string-split-empty", "\"\".split(\",\").length === 1 && \"a,\".split(\",\").length === 2 && \"a,b\".split(\",\",0).length === 0"),
                Map.entry("string-split-empty-separator", "\"abc\".split(\"\").join(\":\") === \"a:b:c\" && \"abc\".split().length === 1"),
                Map.entry("string-replace-miss", "\"aab\".replace(\"z\",\"x\") === \"aab\" && \"\".replace(\"\",\"x\") === \"x\""),
                Map.entry("array-push-empty", "(() => { const a=[]; return a.push() === 0 && a.push(0,false,null) === 3 && a.pop() === null && a.length === 2; })()"),
                Map.entry("array-slice-negative", "[1,2,3].slice(-2,-1).join(\",\") === \"2\" && [1,2].slice(9).length === 0"),
                Map.entry("array-slice-copy", "(() => { const a=[1]; const b=a.slice(); b[0]=2; return a[0] === 1 && b[0] === 2; })()"),
                Map.entry("array-map-index-source", "[2,3].map((value,index,source) => value + index + source.length).join(\",\") === \"4,6\""),
                Map.entry("array-map-empty", "[].map(x => x).length === 0"),
                Map.entry("array-filter-truth", "[0,1,2].filter(x => x).join(\",\") === \"1,2\" && [].filter(x => true).length === 0"),
                Map.entry("array-find-missing", "[1,2].find(x => x === 8) === null && [0].find(x => true) === 0"),
                Map.entry("array-some-short-circuit", "(() => { let calls=0; const found=[1,2,3].some(n => { calls++; return n===2; }); return found && calls===2; })()"),
                Map.entry("array-every-short-circuit", "(() => { let calls=0; const result=[1,2,3].every(n => { calls++; return n<2; }); return !result && calls===2; })()"),
                Map.entry("array-reduce-without-initial", "[1,2,3].reduce((a,b) => a+b) === 6"),
                Map.entry("array-reduce-empty-rejected", "(() => { try { [].reduce((a,b) => a+b); return false; } catch (error) { return error.message.includes(\"empty array\"); } })()"),
                Map.entry("array-map-callback-rejected", "(() => { try { [1].map(null); return false; } catch (error) { return error.message.includes(\"callback\"); } })()"),
                Map.entry("map-missing-and-null", "(() => { const m=new Map(); m.set(\"n\",null); return m.has(\"n\") && m.get(\"n\") === null && m.get(\"missing\") === null && !m.has(\"missing\") && !m.delete(\"missing\") && m.delete(\"n\") && m.size===0; })()"),
                Map.entry("map-update-order", "(() => { const m=new Map([[\"a\",1],[\"b\",2]]); return m.set(\"a\",3) === m && m.keys().join(\",\") === \"a,b\" && m.values().join(\",\") === \"3,2\"; })()"),
                Map.entry("map-object-identity", "(() => { const m=new Map(); const a={n:1}; m.set(a,2); return m.get(a) === 2 && m.get({n:1}) === null; })()"),
                Map.entry("set-empty-and-duplicate", "(() => { const s=new Set(); return s.size===0 && !s.delete(0) && s.add(0)===s && s.add(0)===s && s.has(0) && s.size===1; })()"),
                Map.entry("set-same-value-zero", "(() => { const nan=Math.sqrt(-1); const s=new Set([nan,nan,-0,0]); return s.size===2 && s.has(nan) && s.has(0) && 1/[...s][1] === 1/0 && s.delete(-0) && !s.has(0); })()"),
                Map.entry("map-same-value-zero", "(() => { const nan=Math.sqrt(-1); const m=new Map([[-0,1],[0,2],[nan,3],[nan,4]]); return m.size===2 && m.get(-0)===2 && m.get(nan)===4 && 1/m.keys()[0] === 1/0; })()"),
                Map.entry("set-forof-order", "(() => { const s=new Set([2,1,2]); let text=\"\"; for (const x of s) text+=x; return text===\"21\"; })()"),
                Map.entry("json-scalars-and-array", "JSON.parse(\"null\") === null && JSON.parse(\"false\") === false && JSON.parse(\"[null,2]\")[0] === null && JSON.stringify([null,2]) === \"[null,2]\""),
                Map.entry("json-parse-rejected", "(() => { try { JSON.parse(\"[1]x\"); return false; } catch (error) { return error.message.includes(\"trailing\"); } })()"),
                Map.entry("json-cycle-rejected", "(() => { const a={}; a.self=a; try { JSON.stringify(a); return false; } catch (error) { return error.message.includes(\"circular\"); } })()"),
                Map.entry("json-nonfinite", "JSON.stringify([1/0, Math.sqrt(-1)]) === \"[null,null]\""),
                Map.entry("math-round-special", "1 / Math.round(-0.1) === -1 / 0 && Math.round(1/0) === 1/0 && Number.isNaN(Math.round(Math.sqrt(-1)))"),
                Map.entry("math-large-round", "Math.round(1e20) === 1e20 && Math.round(0.49999999999999994) === 0"),
                Map.entry("math-variadic", "Math.min(4,-2,7) === -2 && Math.max(2,9,1) === 9 && Math.min(3) === 3 && Math.max(6) === 6 && Math.min() === 1/0 && Math.max() === -1/0"),
                Map.entry("math-transcendental", "Math.sin(0) === 0 && Math.cos(0) === 1 && Math.tan(0) === 0 && Math.exp(0) === 1 && Math.log(1) === 0"),
                Map.entry("math-random-range", "(() => { const x = Math.random(); return x >= 0 && x < 1; })()"),
                Map.entry("math-invalid-rejected", "(() => { try { Math.sqrt(\"no\"); return false; } catch (error) { return error.message.includes(\"numeric value\"); } })()"),
                Map.entry("error-kinds", "(() => { try { throw new RangeError(\"bounds\"); } catch (error) { return error.name === \"RangeError\" && error.message === \"bounds\"; } })()"),
                Map.entry("statement-class-numeric-power", "new Control().power() === 512"),
                Map.entry("statement-class-control-flow", "new Control().compute() === 28"),
                Map.entry("statement-class-finally-loops", "new Control().loopFinally() === 23"),
                Map.entry("statement-class-finally-nested-loop", "new Control().innerLoopFinally() === 11"),
                Map.entry("statement-class-finally-throw", "new Control().catchRethrowFinally() === 21"),
                Map.entry("statement-class-finally-return", "new Control().nestedFinallyReturn() === 21"),
                Map.entry("statement-class-finally-return-override", "new Control().overrideReturn() === 5"),
                Map.entry("statement-class-finally-throw-once", "new Control().finallyThrowsOnce() === 1"),
                Map.entry("statement-class-qin-error", "new Control().error() === \"TypeError: bad\""),
                Map.entry("statement-class-java-error", "new Control().javaError() === \"java-message\""),
                Map.entry("statement-class-throw-value", "(() => { const control=new Control(); const value={x:1}; return control.thrown(value) === value && control.thrown(null) === null; })()"),
                Map.entry("console-basic", "(() => { console.log(\"qin-stdout\", 7); console.debug(\"qin-debug\"); console.info(\"qin-info\"); console.warn(\"qin-warning\", null); console.error(\"qin-error\"); return true; })()"))) {
            cases.put(entry.getKey(), entry.getValue());
        }
        Path root = Files.createTempDirectory("qin-core-feature-acceptance-");
        Path entry = root.resolve("main.qin");
        String declarations = """
                import { IllegalArgumentException } from "java:java.lang";
                class Control {
                    power(): number {
                        return 2 ** 3 ** 2;
                    }

                    compute(): number {
                        let total: number = 0;
                        for (let i: number = 0; i < 6; i++) {
                            if (i === 1) continue;
                            if (i === 4) break;
                            total += i;
                        }
                        for (const n of [2, 4]) { total += n; }
                        let n: number = 0;
                        while (n < 2) { n++; }
                        do { total += n; } while (false);
                        switch (total) {
                            case 13: total += 1;
                            case 14: total += 2; break;
                            default: total = -100;
                        }
                        try { throw new Error("planned"); }
                        catch (error) { if (error.message === "planned") total += 4; }
                        finally { total += 8; }
                        return total;
                    }

                    loopFinally(): number {
                        let total: number = 0;
                        for (let i: number = 0; i < 5; i++) {
                            try {
                                if (i === 1) continue;
                                if (i === 2) break;
                                total += 20;
                            } finally {
                                total++;
                            }
                        }
                        return total;
                    }

                    innerLoopFinally(): number {
                        let total: number = 0;
                        try {
                            for (let i: number = 0; i < 3; i++) {
                                if (i === 1) continue;
                                if (i === 2) break;
                                total++;
                            }
                        } finally {
                            total += 10;
                        }
                        return total;
                    }

                    catchRethrowFinally(): number {
                        let trace: number = 0;
                        try {
                            try { throw 1; }
                            catch (error) { throw 2; }
                            finally { trace = trace * 10 + 2; }
                        } catch (error) {
                            if (error === 2) trace = trace * 10 + 1;
                        }
                        return trace;
                    }

                    nestedFinallyReturn(): number {
                        let trace: number = 0;
                        try {
                            try { return 1; }
                            finally { trace = trace * 10 + 2; }
                        } finally {
                            trace = trace * 10 + 1;
                            return trace;
                        }
                    }

                    overrideReturn(): number {
                        try { return 2; }
                        finally { return 5; }
                    }

                    finallyThrowsOnce(): number {
                        let count: number = 0;
                        try {
                            try { return 2; }
                            catch (error) { count += 100; }
                            finally { count++; throw new Error("cleanup"); }
                        } catch (error) {
                            if (error.message === "cleanup") return count;
                        }
                        return -1;
                    }

                    error(): string {
                        try { throw new TypeError("bad"); }
                        catch (error) { return error.name + ": " + error.message; }
                    }

                    javaError(): string {
                        try { throw new IllegalArgumentException("java-message"); }
                        catch (error) { return error.getMessage(); }
                    }

                    thrown(value: any): any {
                        try { throw value; }
                        catch (error) { return error; }
                    }
                }
                """;
        Files.writeString(entry, declarations + "export const result = [\n"
                + String.join(",\n", cases.values()) + "\n];\n");
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinCoreAcceptance", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output");
        }
        Object result;
        var stdout = new ByteArrayOutputStream();
        var stderr = new ByteArrayOutputStream();
        PrintStream previousOut = System.out;
        PrintStream previousErr = System.err;
        try (var capturedOut = new PrintStream(stdout, true, StandardCharsets.UTF_8);
                var capturedErr = new PrintStream(stderr, true, StandardCharsets.UTF_8);
                URLClassLoader loader = new URLClassLoader(
                        new URL[] {request.classOutputDir().toUri().toURL()},
                        QinCoreFeatureAcceptanceSmokeTestMain.class.getClassLoader())) {
            System.setOut(capturedOut);
            System.setErr(capturedErr);
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        } finally {
            System.setOut(previousOut);
            System.setErr(previousErr);
        }
        String output = stdout.toString(StandardCharsets.UTF_8);
        String errors = stderr.toString(StandardCharsets.UTF_8);
        if (!output.contains("qin-stdout 7") || !output.contains("qin-debug") || !output.contains("qin-info")
                || !errors.contains("qin-warning null") || !errors.contains("qin-error")) {
            throw new IllegalStateException("Unexpected console output: stdout=" + output + ", stderr=" + errors);
        }
        if (!(result instanceof List<?> values) || values.size() != cases.size()) {
            throw new IllegalStateException("Unexpected acceptance results: " + result);
        }
        List<String> names = List.copyOf(cases.keySet());
        List<String> failed = java.util.stream.IntStream.range(0, values.size())
                .filter(index -> !Boolean.TRUE.equals(values.get(index)))
                .mapToObj(names::get).toList();
        if (!failed.isEmpty()) {
            throw new IllegalStateException("Acceptance cases failed: " + failed);
        }
        System.out.println("QinCoreFeatureAcceptanceSmokeTestMain passed " + cases.size() + " cases.");
    }
}
