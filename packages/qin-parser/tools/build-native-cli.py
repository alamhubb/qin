"""Build and benchmark a standalone GraalVM 25 Native Image CLI for qin-parser."""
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

public final class QinNativeParserCliMain {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage: qin-parser-cli <file.ovs|.ts> [--js] [--editor]");
            System.exit(2);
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
        if (emitJs) {
            System.out.print(js);
        } else {
            System.out.printf("NATIVE_COMPILE parse=%.3f ms | cstToAst=%.3f ms | codegen_js=%.3f ms | total=%.3f ms | cstNodes=%d | jsChars=%d%n",
                    (t1 - t0) / 1e6, (t2 - t1) / 1e6, (t3 - t2) / 1e6, (t3 - t0) / 1e6,
                    p.getLastResult().stats().cstNodes(), js.length());
        }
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

    native_img = shutil.which("native-image") or "native-image.cmd"
    # Build standalone GraalVM 25 Native Image with embedded .tsv token catalogs
    res = run([
        native_img,
        "--no-fallback",
        "-O2",
        "-H:IncludeResources=.*\\.tsv$",
        "-cp", full_cp,
        "QinNativeParserCliMain",
        "-o", str(OUT_DIR / "qin-parser-cli"),
    ], ROOT, check=False)

    if res.returncode != 0 or not exe_path.exists():
        print("NATIVE_IMAGE_BUILD_FAILED", flush=True)
        sys.exit(res.returncode or 1)

    size_mb = exe_path.stat().st_size / (1024 * 1024)
    print(f"\nNATIVE_IMAGE_BUILT={exe_path} size={size_mb:.2f} MB", flush=True)

    # Measure real OS process cold start: JVM vs Native Image (3 runs each, report median)
    print("\n=== REAL OS PROCESS COLD-START BENCHMARK (BalanceRow.ovs -> JS) ===", flush=True)
    jvm_times = []
    for _ in range(3):
        t0 = time.perf_counter()
        out = subprocess.run(["java", "-Xmx1g", "-XX:-UseJVMCICompiler", "-cp", full_cp,
                              "QinNativeParserCliMain", str(OVS_SAMPLE)],
                             capture_output=True, text=True, check=True)
        jvm_times.append((time.perf_counter() - t0) * 1000.0)
        last_jvm = out.stdout.strip()

    native_times = []
    for _ in range(5):
        t0 = time.perf_counter()
        out = subprocess.run([str(exe_path), str(OVS_SAMPLE)],
                             capture_output=True, text=True, check=True)
        native_times.append((time.perf_counter() - t0) * 1000.0)
        last_native = out.stdout.strip()

    jvm_times.sort()
    native_times.sort()
    jvm_med = jvm_times[len(jvm_times) // 2]
    nat_med = native_times[len(native_times) // 2]
    print(f"JVM_PROCESS_MEDIAN    = {jvm_med:.2f} ms  ({last_jvm})", flush=True)
    print(f"NATIVE_PROCESS_MEDIAN = {nat_med:.2f} ms  ({last_native})", flush=True)
    print(f"NATIVE_COLD_SPEEDUP   = {jvm_med / nat_med:.2f}x faster", flush=True)

    # Verify editor/LSP mode in native binary too
    ed = subprocess.run([str(exe_path), str(OVS_SAMPLE), "--editor"], capture_output=True, text=True, check=True)
    print(ed.stdout.strip(), flush=True)


if __name__ == "__main__":
    main()
