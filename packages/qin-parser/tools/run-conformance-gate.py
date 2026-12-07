"""M4 Industry-Grade Conformance & Parity Gate for Slime + Qin Static Parser."""
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
QIN = ROOT.parents[1]
SLIME = QIN.parent / "slime"
JAVA_SLIME = SLIME / "java-slime"
JAR = ROOT / "build/qin-parser.jar"
IR = ROOT.parent / "qin-lang-ir/build/classes"
OVS_SAMPLE = QIN.parent / "balance-monitoring/app/BalanceRow.ovs"
GATE_DIR = ROOT / "build/conformance-gate"

GATE_JAVA = r'''
import com.qin.parser.*;
import com.slime.chevrotain.*;
import com.slime.generator.SlimeGenerator;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

public final class M4ConformanceGateMain {
    private static final class OvsProbe extends OvsParser {
        OvsProbe(String src) { super(src); }
        StableTokenInput.Vocabulary vocab() { return backend(true).vocabulary(); }
    }

    public static void main(String[] args) throws Exception {
        Path ovsPath = Path.of(args[0]);
        String ovsSrc = Files.readString(ovsPath, StandardCharsets.UTF_8);

        // 1. M1: lexFlat vs legacy lex 100% token-for-token parity
        var probe = new OvsProbe(ovsSrc);
        var vocab = probe.vocab();
        verifyLexParity("BalanceRow.ovs", ovsSrc, vocab);
        verifyLexParity("templates+regex+comments", """
                // header comment
                /* multi
                   line */
                const re = /foo\\/[a-z]+/gi;
                const tpl = `hello ${a + `nested ${b}`}\nworld`;
                for (const x of items) /abc/.test(x);
                export const ok = (a && b) ?? c;
                """, vocab);
        System.out.println("GATE_1_LEX_FLAT_PARITY=PASSED");

        // 2. M2: Transparent expression elision + AST/JS output equivalence
        var flatStream = SlimeSourceInput.lexFlat(ovsSrc, vocab);
        var gen = new com.qin.parser.generated.OvsParserProgramParser(vocab);
        var moduleParams = new SubhutiCstBuildSupport.Parameters(Map.of("sourceType", 1));
        var cstFromFlat = gen.parse(flatStream, moduleParams);
        var cstFromPublic = probe.Program(OvsParser.SourceType.MODULE);
        if (cstFromPublic == null || probe.isParserFail()) {
            throw new AssertionError("OvsParser failed: " + probe.getDiagnostics());
        }
        String jsFlat = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT)
                .generate(QinOvsCstToAst.convertFile(cstFromFlat));
        String jsPub = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT)
                .generate(QinOvsCstToAst.convertFile(cstFromPublic));
        if (!jsFlat.equals(jsPub)) {
            throw new AssertionError("Flat vs Public generated JS mismatch!");
        }
        String jsHash = sha256(jsPub);
        int nodeCount = probe.getLastResult().stats().cstNodes();
        System.out.printf("GATE_2_AST_JS_EQUIV=PASSED cstNodes=%d jsChars=%d jsSha256=%s%n",
                nodeCount, jsPub.length(), jsHash);

        // 3. M3: FlatCstArena + LSP / Error Recovery preservation
        var arenaBroken = QinEditorParser.parseArena("const a = foo(1, 2\nexport const b = 3;");
        if (arenaBroken.nodeCount() <= 0 || !arenaBroken.hasErrors()) {
            throw new AssertionError("Expected recovery diagnostics for broken syntax");
        }
        var projected = arenaBroken.toSubhutiCst();
        if (projected == null || !projected.toTreeString().contains("b")) {
            throw new AssertionError("Expected recovered declaration 'b' in projected CST");
        }
        var arenaMember = QinEditorParser.parseArena("const x = obj.\nconst y = 1;");
        boolean sawIncomplete = arenaMember.diagnostics().stream()
                .anyMatch(d -> "INCOMPLETE_MEMBER".equals(d.code()));
        if (!sawIncomplete && !arenaMember.hasErrors()) {
            throw new AssertionError("Expected incomplete member or syntax diagnostic");
        }
        System.out.printf("GATE_3_ARENA_LSP_RECOVERY=PASSED brokenNodes=%d brokenDiags=%d%n",
                arenaBroken.nodeCount(), arenaBroken.diagnostics().size());

        // 4. Concurrency + ResourceLimits stress gate
        boolean cancelHit = false, nodeHit = false, depthHit = false;
        try {
            gen.parse(flatStream, moduleParams, new SubhutiCstBuildSupport.ResourceLimits(
                    Long.MAX_VALUE, () -> true, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE));
        } catch (SubhutiCstBuildSupport.ResourceLimitException ex) {
            cancelHit = ex.kind() == SubhutiCstBuildSupport.ResourceKind.CANCELLED;
        }
        try {
            gen.parse(flatStream, moduleParams, new SubhutiCstBuildSupport.ResourceLimits(
                    Long.MAX_VALUE, () -> false, Integer.MAX_VALUE, Integer.MAX_VALUE, 10));
        } catch (SubhutiCstBuildSupport.ResourceLimitException ex) {
            nodeHit = ex.kind() == SubhutiCstBuildSupport.ResourceKind.NODES;
        }
        try {
            gen.parse(flatStream, moduleParams, new SubhutiCstBuildSupport.ResourceLimits(
                    Long.MAX_VALUE, () -> false, 5, Integer.MAX_VALUE, Integer.MAX_VALUE));
        } catch (SubhutiCstBuildSupport.ResourceLimitException ex) {
            depthHit = ex.kind() == SubhutiCstBuildSupport.ResourceKind.DEPTH;
        }
        if (!cancelHit || !nodeHit || !depthHit) {
            throw new AssertionError("ResourceLimits failed");
        }

        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            List<Future<String>> futs = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                futs.add(pool.submit(() -> {
                    var p = new OvsParser(ovsSrc);
                    var c = p.Program(OvsParser.SourceType.MODULE);
                    if (c == null || p.isParserFail()) throw new AssertionError("Concurrent parse failed");
                    var ast = QinOvsCstToAst.convertFile(c);
                    return sha256(new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT).generate(ast));
                }));
            }
            for (var f : futs) {
                if (!jsHash.equals(f.get())) throw new AssertionError("Concurrent JS hash mismatch!");
            }
        } finally {
            pool.shutdownNow();
        }
        System.out.println("GATE_4_CONCURRENCY_LIMITS=PASSED threads=4 tasks=40");
        System.out.println("M4_CONFORMANCE_GATE=ALL_PASSED");
    }

    private static void verifyLexParity(String label, String src, StableTokenInput.Vocabulary vocab) {
        var legacy = SlimeSourceInput.lex(src, vocab).tokens();
        var flat = SlimeSourceInput.lexFlat(src, vocab).toStableTokenInput().tokens();
        if (legacy.size() != flat.size()) {
            throw new AssertionError(label + ": token count mismatch legacy=" + legacy.size() + " flat=" + flat.size());
        }
        for (int i = 0; i < legacy.size(); i++) {
            var a = legacy.get(i);
            var b = flat.get(i);
            if (!a.equals(b)) {
                throw new AssertionError(label + ": token[" + i + "] mismatch\n  legacy=" + a + "\n  flat=  " + b);
            }
        }
    }

    private static String sha256(String s) throws Exception {
        var md = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(md.digest(s.getBytes(StandardCharsets.UTF_8)));
    }
}
'''


def run(cmd, cwd):
    print(f"+ {' '.join(str(c) for c in cmd)}", flush=True)
    res = subprocess.run([str(c) for c in cmd], cwd=cwd, check=False)
    if res.returncode != 0:
        sys.exit(res.returncode)


def main():
    if "--with-runtime-proof" in sys.argv:
        run([sys.executable, "-X", "utf8", "tools/run.py", "--verify"], JAVA_SLIME / "slime-runtime")
    run([sys.executable, "-X", "utf8", "tools/run.py"], JAVA_SLIME / "slime-codegen-java")
    run([sys.executable, "-X", "utf8", "build-chevrotain-parser.py"], ROOT)

    GATE_DIR.mkdir(parents=True, exist_ok=True)
    java_file = GATE_DIR / "M4ConformanceGateMain.java"
    java_file.write_text(GATE_JAVA, encoding="utf-8")
    cp = os.pathsep.join([str(JAR), str(IR)])
    run(["javac", "-encoding", "UTF-8", "--release", "25", "-cp", cp, "-d", GATE_DIR, java_file], ROOT)
    run(["java", "-Xmx1g", "-XX:-UseJVMCICompiler", "-cp", os.pathsep.join([str(GATE_DIR), cp]),
         "M4ConformanceGateMain", OVS_SAMPLE], ROOT)


if __name__ == "__main__":
    main()
