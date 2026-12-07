"""M4 Reproducible Benchmark Suite (Standard JVM + Optional JDK 25 AOT Cache)."""
import argparse
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
QIN = ROOT.parents[1]
JAR = ROOT / "build/qin-parser.jar"
IR = ROOT.parent / "qin-lang-ir/build/classes"
OVS_SAMPLE = QIN.parent / "balance-monitoring/app/BalanceRow.ovs"
BENCH_DIR = ROOT / "build/bench-suite"

BENCH_JAVA = r"""
import com.qin.parser.*;
import com.slime.chevrotain.*;
import com.slime.generator.SlimeGenerator;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public final class M4BenchSuiteMain {
    private static final class OvsProbe extends OvsParser {
        OvsProbe(String src) { super(src); }
        StableTokenInput.Vocabulary vocab() { return backend(true).vocabulary(); }
    }

    public static void main(String[] args) throws Exception {
        boolean coldOnly = args.length > 1 && "--cold-only".equals(args[1]);
        String src = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);

        long c0 = System.nanoTime();
        var p0 = new OvsProbe(src);
        var cst0 = p0.Program(OvsParser.SourceType.MODULE);
        long c1 = System.nanoTime();
        var ast0 = QinOvsCstToAst.convertFile(cst0);
        long c2 = System.nanoTime();
        String js0 = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT).generate(ast0);
        long c3 = System.nanoTime();
        System.out.printf("COLD  parse=%.2f ms | cstToAst=%.2f ms | codegen_js=%.2f ms | TOTAL=%.2f ms | cstNodes=%d | jsChars=%d%n",
                (c1 - c0) / 1e6, (c2 - c1) / 1e6, (c3 - c2) / 1e6, (c3 - c0) / 1e6,
                p0.getLastResult().stats().cstNodes(), js0.length());
        if (coldOnly) return;

        var vocab = p0.vocab();
        var gen = new com.qin.parser.generated.OvsParserProgramParser(vocab);
        var moduleParams = new SubhutiCstBuildSupport.Parameters(Map.of("sourceType", 1));
        var jsGen = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT);

        // Warmup 250 iterations
        for (int i = 0; i < 250; i++) {
            var flat = SlimeSourceInput.lexFlat(src, vocab);
            var cst = gen.parse(flat, moduleParams);
            var ast = QinOvsCstToAst.convertFile(cst);
            jsGen.generate(ast);
        }

        int N = 40;
        long[] lexFlatT = new long[N], parseFlatT = new long[N], astT = new long[N], jsT = new long[N], fullFlatT = new long[N];
        for (int i = 0; i < N; i++) {
            long t0 = System.nanoTime();
            var flat = SlimeSourceInput.lexFlat(src, vocab);
            long t1 = System.nanoTime();
            var cst = gen.parse(flat, moduleParams);
            long t2 = System.nanoTime();
            var ast = QinOvsCstToAst.convertFile(cst);
            long t3 = System.nanoTime();
            jsGen.generate(ast);
            long t4 = System.nanoTime();
            lexFlatT[i] = t1 - t0;
            parseFlatT[i] = t2 - t1;
            astT[i] = t3 - t2;
            jsT[i] = t4 - t3;
            fullFlatT[i] = t4 - t0;
        }
        Arrays.sort(lexFlatT); Arrays.sort(parseFlatT); Arrays.sort(astT); Arrays.sort(jsT); Arrays.sort(fullFlatT);
        double lf = lexFlatT[N / 2] / 1e6;
        double pf = parseFlatT[N / 2] / 1e6;
        double af = astT[N / 2] / 1e6;
        double jf = jsT[N / 2] / 1e6;
        double tf = fullFlatT[N / 2] / 1e6;
        System.out.printf("WARM_FLAT  lexFlat=%.3f ms | static_parse=%.3f ms | cstToAst(reused)=%.3f ms | codegen_js=%.3f ms | TOTAL=%.3f ms%n",
                lf, pf, af, jf, tf);

        // Multi-threaded throughput (1 vs 4 threads, 200 files)
        int totalFiles = 200;
        for (int threads : new int[]{1, 4}) {
            ExecutorService pool = Executors.newFixedThreadPool(threads);
            try {
                List<Future<?>> warm = new ArrayList<>();
                for (int t = 0; t < threads; t++) {
                    warm.add(pool.submit(() -> {
                        for (int k = 0; k < 15; k++) {
                            var c = new OvsParser(src).Program(OvsParser.SourceType.MODULE);
                            QinOvsCstToAst.convertFile(c);
                        }
                    }));
                }
                for (var f : warm) f.get();
                long s0 = System.nanoTime();
                List<Future<?>> futs = new ArrayList<>(totalFiles);
                for (int i = 0; i < totalFiles; i++) {
                    futs.add(pool.submit(() -> {
                        var c = new OvsParser(src).Program(OvsParser.SourceType.MODULE);
                        var a = QinOvsCstToAst.convertFile(c);
                        return new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT).generate(a).length();
                    }));
                }
                for (var f : futs) f.get();
                double wallMs = (System.nanoTime() - s0) / 1e6;
                System.out.printf("THROUGHPUT threads=%d | files=%d | wall=%.2f ms | rate=%.1f files/sec%n",
                        threads, totalFiles, wallMs, totalFiles / (wallMs / 1000.0));
            } finally {
                pool.shutdownNow();
            }
        }
    }
}
"""


def run(cmd, cwd, check=True):
    return subprocess.run([str(c) for c in cmd], cwd=cwd, check=check, text=True, capture_output=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--aot", action="store_true", help="Also benchmark JDK 25 AOT Cache cold start")
    args = parser.parse_args()

    BENCH_DIR.mkdir(parents=True, exist_ok=True)
    java_file = BENCH_DIR / "M4BenchSuiteMain.java"
    java_file.write_text(BENCH_JAVA, encoding="utf-8")
    cp = os.pathsep.join([str(JAR), str(IR)])
    full_cp = os.pathsep.join([str(BENCH_DIR), cp])
    run(["javac", "-encoding", "UTF-8", "--release", "25", "-cp", cp, "-d", BENCH_DIR, java_file], ROOT)

    print("=== STANDARD JVM ===")
    std = run(["java", "-Xmx1g", "-XX:-UseJVMCICompiler", "-cp", full_cp, "M4BenchSuiteMain", OVS_SAMPLE], ROOT)
    print(std.stdout.strip())

    if args.aot:
        aot_cache = BENCH_DIR / "qin-parser.aot"
        bench_jar = BENCH_DIR / "bench-suite.jar"
        ir_jar = BENCH_DIR / "qin-lang-ir-tmp.jar"
        for p in (aot_cache, bench_jar, ir_jar):
            if p.exists():
                p.unlink()
        run(["jar", "cf", bench_jar, "-C", BENCH_DIR, "M4BenchSuiteMain.class", "-C", BENCH_DIR, "M4BenchSuiteMain$OvsProbe.class"], ROOT)
        run(["jar", "cf", ir_jar, "-C", IR, "."], ROOT)
        aot_cp = os.pathsep.join([str(bench_jar), str(JAR), str(ir_jar)])
        print("\n=== JDK 25 AOT CACHE (JEP 514) ===")
        rec = run(["java", "-Xmx1g",
                   f"-XX:AOTCacheOutput={aot_cache}",
                   "-cp", aot_cp, "M4BenchSuiteMain", OVS_SAMPLE, "--cold-only"], ROOT, check=False)
        if rec.returncode == 0 and aot_cache.exists():
            aot_run = run(["java", "-Xmx1g",
                           f"-XX:AOTCache={aot_cache}",
                           "-cp", aot_cp, "M4BenchSuiteMain", OVS_SAMPLE, "--cold-only"], ROOT)
            print("AOT_CACHE_SIZE_MB=" + f"{aot_cache.stat().st_size / (1024 * 1024):.2f}")
            print("AOT_" + aot_run.stdout.strip())
        else:
            print("AOT skipped:", (rec.stdout + rec.stderr).strip()[:400])


if __name__ == "__main__":
    main()
