"""Build and benchmark the default GraalVM 25 Native Image CLI for qin-parser."""
import os
from pathlib import Path
import shutil
import subprocess
import sys
import time

ROOT = Path(__file__).resolve().parents[1]
QIN = ROOT.parents[1]
JAR = ROOT / "build/qin-parser.jar"
IR = ROOT.parent / "qin-lang-ir/build/classes"
OVS_SAMPLE = QIN.parent / "balance-monitoring/app/BalanceRow.ovs"
OUT_DIR = ROOT / "build/native"

CLI_JAVA = r'''
import com.qin.parser.*;
import com.slime.generator.SlimeGenerator;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public final class QinNativeParserCliMain {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage: qin-parser-cli <file.ovs|.ts> [--js] [--editor]");
            System.err.println("       qin-parser-cli --batch <outDir> [--threads=4] <file1> <file2> ...");
            System.exit(2);
        }
        if ("--batch".equals(args[0])) {
            runBatch(args);
            return;
        }
        String file = args[0];
        boolean emitJs = false;
        boolean editor = false;
        for (int i = 1; i < args.length; i++) {
            if ("--js".equals(args[i])) emitJs = true;
            else if ("--editor".equals(args[i])) editor = true;
        }
        String src = Files.readString(Path.of(file), StandardCharsets.UTF_8);
        long t0 = System.nanoTime();
        if (editor) {
            var arena = QinEditorParser.parseArena(src);
            long t1 = System.nanoTime();
            System.out.printf("NATIVE_EDITOR nodes=%d diags=%d elapsed=%.3f ms%n",
                    arena.nodeCount(), arena.diagnostics().size(), (t1 - t0) / 1e6);
            return;
        }
        boolean isOvs = file.endsWith(".ovs");
        if (isOvs) {
            var p = new OvsParser(src);
            var cst = p.Program(OvsParser.SourceType.MODULE);
            if (cst == null || p.isParserFail()) {
                System.err.println("PARSE_FAILED: " + p.getDiagnostics());
                System.exit(1);
            }
            long t1 = System.nanoTime();
            var ast = QinOvsCstToAst.convertFile(cst);
            long t2 = System.nanoTime();
            String js = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT).generate(ast);
            long t3 = System.nanoTime();
            if (emitJs) System.out.print(js);
            else System.out.printf("NATIVE_COMPILE parse=%.3f ms | cstToAst=%.3f ms | codegen_js=%.3f ms | total=%.3f ms | cstNodes=%d | jsChars=%d%n",
                    (t1 - t0) / 1e6, (t2 - t1) / 1e6, (t3 - t2) / 1e6, (t3 - t0) / 1e6,
                    p.getLastResult().stats().cstNodes(), js.length());
        } else {
            var p = new QinParser(src);
            var cst = p.Program(QinParser.SourceType.MODULE);
            if (cst == null || p.isParserFail()) {
                System.err.println("PARSE_FAILED: " + p.getDiagnostics());
                System.exit(1);
            }
            long t1 = System.nanoTime();
            var ast = new QinParserFacade().createProgramAst(cst);
            long t2 = System.nanoTime();
            String js = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT).generate(ast);
            long t3 = System.nanoTime();
            if (emitJs) System.out.print(js);
            else System.out.printf("NATIVE_COMPILE parse=%.3f ms | cstToAst=%.3f ms | codegen_js=%.3f ms | total=%.3f ms | cstNodes=%d | jsChars=%d%n",
                    (t1 - t0) / 1e6, (t2 - t1) / 1e6, (t3 - t2) / 1e6, (t3 - t0) / 1e6,
                    p.getLastResult().stats().cstNodes(), js.length());
        }
    }

    private static void runBatch(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: qin-parser-cli --batch <outDir> [--threads=4] <file1> ...");
            System.exit(2);
        }
        Path outDir = Path.of(args[1]);
        Files.createDirectories(outDir);
        int threads = Math.min(4, Math.max(1, Runtime.getRuntime().availableProcessors()));
        List<Path> files = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            if (args[i].startsWith("--threads=")) {
                threads = Math.max(1, Integer.parseInt(args[i].substring("--threads=".length())));
            } else if (args[i].startsWith("@")) {
                for (String line : Files.readAllLines(Path.of(args[i].substring(1)), StandardCharsets.UTF_8)) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) files.add(Path.of(trimmed));
                }
            } else {
                files.add(Path.of(args[i]));
            }
        }

        long t0 = System.nanoTime();
        if (files.size() > 1 && threads > 1) {
            // LPT (Largest Processing Time first) scheduling to eliminate multi-core tail latency.
            Map<Path, Long> sizes = new HashMap<>(files.size() * 2);
            for (Path f : files) {
                long sz = 0L;
                try { sz = Files.size(f); } catch (Exception ignored) { }
                sizes.put(f, sz);
            }
            files.sort((a, b) -> Long.compare(sizes.getOrDefault(b, 0L), sizes.getOrDefault(a, 0L)));
        }
        var facade = new QinParserFacade();
        List<String> failures = Collections.synchronizedList(new ArrayList<>());
        var outChars = new java.util.concurrent.atomic.AtomicLong();
        var okCount = new java.util.concurrent.atomic.AtomicInteger();
        var parseNs = new java.util.concurrent.atomic.AtomicLong();
        var astNs = new java.util.concurrent.atomic.AtomicLong();
        var emitNs = new java.util.concurrent.atomic.AtomicLong();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futs = new ArrayList<>(files.size());
            for (Path file : files) {
                futs.add(pool.submit(() -> {
                    try {
                        String src = Files.readString(file, StandardCharsets.UTF_8);
                        String name = file.getFileName().toString();
                        String js;
                        long s0 = System.nanoTime();
                        if (name.endsWith(".ovs")) {
                            var p = new OvsParser(src);
                            var cst = p.Program(OvsParser.SourceType.MODULE);
                            if (cst == null || p.isParserFail()) {
                                failures.add(name + ": " + p.getDiagnostics());
                                return;
                            }
                            long s1 = System.nanoTime();
                            var ast = QinOvsCstToAst.convertFile(cst);
                            long s2 = System.nanoTime();
                            js = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT).generate(ast);
                            long s3 = System.nanoTime();
                            parseNs.addAndGet(s1 - s0);
                            astNs.addAndGet(s2 - s1);
                            emitNs.addAndGet(s3 - s2);
                        } else {
                            var p = new QinParser(src);
                            var cst = p.Program(QinParser.SourceType.MODULE);
                            if (cst == null || p.isParserFail()) {
                                failures.add(name + ": " + p.getDiagnostics());
                                return;
                            }
                            long s1 = System.nanoTime();
                            var ast = facade.createProgramAst(cst);
                            long s2 = System.nanoTime();
                            js = new SlimeGenerator(SlimeGenerator.OutputLanguage.JAVASCRIPT).generate(ast);
                            long s3 = System.nanoTime();
                            parseNs.addAndGet(s1 - s0);
                            astNs.addAndGet(s2 - s1);
                            emitNs.addAndGet(s3 - s2);
                        }
                        String outName = name.replaceFirst("\\.(ts|ovs|qin)$", ".js");
                        Files.writeString(outDir.resolve(outName), js, StandardCharsets.UTF_8);
                        outChars.addAndGet(js.length());
                        okCount.incrementAndGet();
                    } catch (Throwable ex) {
                        failures.add(file.getFileName() + ": " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
                    }
                }));
            }
            for (var f : futs) f.get();
        } finally {
            pool.shutdownNow();
        }
        double totalMs = (System.nanoTime() - t0) / 1e6;
        System.out.printf("NATIVE_BATCH threads=%d | ok=%d/%d | outChars=%d | elapsed=%.2f ms (cpu: parse=%.1fms ast=%.1fms emit=%.1fms)%n",
                threads, okCount.get(), files.size(), outChars.get(), totalMs,
                parseNs.get() / 1e6, astNs.get() / 1e6, emitNs.get() / 1e6);
        for (String fail : failures) {
            System.out.println("FAIL " + fail);
        }
        if (!failures.isEmpty()) System.exit(1);
    }
}
'''


def run(cmd, cwd, check=True):
    print(f"+ {' '.join(str(c) for c in cmd)}", flush=True)
    return subprocess.run([str(c) for c in cmd], cwd=cwd, check=check)


def main():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    classes = OUT_DIR / "classes"
    classes.mkdir(parents=True, exist_ok=True)
    java_file = OUT_DIR / "QinNativeParserCliMain.java"
    java_file.write_text(CLI_JAVA, encoding="utf-8")

    cp = os.pathsep.join([str(JAR), str(IR)])
    run(["javac", "-encoding", "UTF-8", "--release", "25", "-cp", cp, "-d", classes, java_file], ROOT)

    exe_name = "qin-parser-cli.exe" if os.name == "nt" else "qin-parser-cli"
    exe_path = OUT_DIR / exe_name
    full_cp = os.pathsep.join([str(classes), cp])

    use_pgo = "--no-pgo" not in sys.argv
    native_img = shutil.which("native-image") or "native-image.cmd"
    base_flags = [
        native_img,
        "--no-fallback",
        "-O2",
        "-R:MaxHeapSize=2g",
        "-H:IncludeResources=.*\\.tsv$",
        "-cp", full_cp,
        "QinNativeParserCliMain",
    ]

    if use_pgo:
        inst_base = OUT_DIR / "qin-parser-cli-inst"
        inst_exe = OUT_DIR / ("qin-parser-cli-inst.exe" if os.name == "nt" else "qin-parser-cli-inst")
        iprof = OUT_DIR / "qin-parser-cli.iprof"
        if iprof.exists():
            iprof.unlink()
        print("PGO_STAGE_1=INSTRUMENT", flush=True)
        res_inst = run(base_flags + ["--pgo-instrument", "-o", str(inst_base)], ROOT, check=False)
        if res_inst.returncode != 0 or not inst_exe.exists():
            print("PGO_INSTRUMENT_FAILED", flush=True)
            sys.exit(res_inst.returncode or 1)

        print("PGO_STAGE_2=COLLECT_PROFILE", flush=True)
        pgo_out = OUT_DIR / "pgo-train-out"
        pgo_out.mkdir(parents=True, exist_ok=True)
        train_files = []
        for train_root in (
            QIN / "packages/qin-language/qin-language-server/src",
            QIN.parent / "chevrotain-upstream/packages/chevrotain/src",
        ):
            if train_root.exists():
                for p in sorted(train_root.rglob("*.ts")):
                    if not p.name.endswith(".d.ts"):
                        train_files.append(p)
        flist = OUT_DIR / "pgo-train-files.txt"
        flist.write_text("\n".join(str(p) for p in train_files), encoding="utf-8")

        # Train both OVS compile, Editor Arena, and multi-file TS batch paths.
        if OVS_SAMPLE.exists():
            run([str(inst_exe), f"-XX:ProfilesDumpFile={iprof}", str(OVS_SAMPLE)], ROOT, check=False)
            run([str(inst_exe), f"-XX:ProfilesDumpFile={iprof}", str(OVS_SAMPLE), "--editor"], ROOT, check=False)
        if train_files:
            run([str(inst_exe), f"-XX:ProfilesDumpFile={iprof}", "--batch", str(pgo_out), "--threads=4", f"@{flist}"], ROOT, check=True)
        if not iprof.exists():
            print("PGO_PROFILE_MISSING", flush=True)
            sys.exit(1)

        print(f"PGO_STAGE_3=OPTIMIZE profile={iprof} size={iprof.stat().st_size} bytes", flush=True)
        res = run(base_flags + [f"--pgo={iprof}", "-o", str(OUT_DIR / "qin-parser-cli")], ROOT, check=False)
    else:
        res = run(base_flags + ["-o", str(OUT_DIR / "qin-parser-cli")], ROOT, check=False)

    if res.returncode != 0 or not exe_path.exists():
        print("NATIVE_IMAGE_BUILD_FAILED", flush=True)
        sys.exit(res.returncode or 1)

    size_mb = exe_path.stat().st_size / (1024 * 1024)
    print(f"\nNATIVE_IMAGE_BUILT={exe_path} size={size_mb:.2f} MB", flush=True)

    # Single-file cold start check
    t0 = time.perf_counter()
    out = subprocess.run([str(exe_path), str(OVS_SAMPLE)], capture_output=True, text=True, check=True)
    wall = (time.perf_counter() - t0) * 1000.0
    print(f"NATIVE_SINGLE_PROCESS={wall:.2f} ms ({out.stdout.strip()})", flush=True)


if __name__ == "__main__":
    main()
