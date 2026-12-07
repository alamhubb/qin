"""Default Native Image runner for qin-parser CLI.

POLICY:
  - Default runtime is ALWAYS GraalVM 25 Native Image (`build/native/qin-parser-cli.exe`).
  - NEVER silently fall back to JVM.
  - Switching to JVM requires explicit user notice and two consecutive confirmations:
    both `--jvm-confirmed-twice` AND `QIN_PARSER_JVM_CONFIRMED_TWICE=1`.
"""
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
EXE_NAME = "qin-parser-cli.exe" if os.name == "nt" else "qin-parser-cli"
NATIVE_EXE = ROOT / "build/native" / EXE_NAME
JAR = ROOT / "build/qin-parser.jar"
IR = ROOT.parent / "qin-lang-ir/build/classes"
NATIVE_CLASSES = ROOT / "build/native/classes"


def main():
    args = sys.argv[1:]
    if "--jvm-confirmed-twice" in args:
        if os.environ.get("QIN_PARSER_JVM_CONFIRMED_TWICE") != "1":
            print(
                "ERROR: Switching from Native Image to JVM is blocked by policy.\n"
                "Requires explicit user notice, two consecutive confirmations, "
                "and BOTH --jvm-confirmed-twice AND QIN_PARSER_JVM_CONFIRMED_TWICE=1.",
                file=sys.stderr,
            )
            sys.exit(2)
        forwarded = [a for a in args if a != "--jvm-confirmed-twice"]
        cp = os.pathsep.join([str(NATIVE_CLASSES), str(JAR), str(IR)])
        sys.exit(subprocess.run(["java", "-Xmx1g", "-cp", cp, "QinNativeParserCliMain", *forwarded]).returncode)

    if not NATIVE_EXE.is_file():
        print(f"Native Image binary not found at {NATIVE_EXE}. Building Native Image (no JVM fallback)...", flush=True)
        build_res = subprocess.run([sys.executable, "-X", "utf8", str(ROOT / "tools/build-native-cli.py")])
        if build_res.returncode != 0:
            sys.exit(build_res.returncode)

    sys.exit(subprocess.run([str(NATIVE_EXE), *args]).returncode)


if __name__ == "__main__":
    main()
