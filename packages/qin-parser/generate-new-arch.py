"""Generate and verify Qin's new-architecture static parsers, editor artifacts, and Java 25 Content Mapper.

Supports target selection:
  --target java  (default, Plan A: Rolldown-style Java 25 single kernel + editor artifacts + Content Mapper)
  --target ts    (Plan B opt-in: standalone TypeScript parser + editor artifacts)
  --target all   (both Java 25 and standalone TypeScript parsers)
"""
import argparse
from pathlib import Path
import subprocess
import sys

QIN_PARSER = Path(__file__).resolve().parent
QIN_ROOT = QIN_PARSER.parents[1]
JAVA_SLIME = QIN_ROOT.parent / "slime" / "java-slime"

RUNTIME_SRC = JAVA_SLIME / "slime-runtime" / "src" / "main" / "java"
UNIFIED_IR_SRC = JAVA_SLIME / "slime-antlr-runtime" / "src" / "unified" / "java" / "com" / "slime" / "antlr" / "unified"
SUBHUTI_STRUCT_SRC = JAVA_SLIME / "subhuti-java" / "src" / "main" / "java" / "com" / "subhuti" / "struct"
JAVA_CODEGEN_SRC = JAVA_SLIME / "slime-codegen-java" / "src" / "main" / "java"
TS_CODEGEN_SRC = JAVA_SLIME / "slime-codegen-ts" / "src" / "main" / "java"
EDITOR_EXPORT_SRC = JAVA_SLIME / "slime-editor-export" / "src" / "main" / "java"
QIN_SRC = QIN_PARSER / "src" / "java" / "com" / "qin" / "parser"

OUT_CLASSES = QIN_PARSER / "build" / "new-arch-classes"
JSON_OUT = QIN_ROOT / "packages" / "subhuti-json" / "generated"
EDITOR_OUT = QIN_ROOT / "packages" / "qin-language" / "generated" / "editor"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--target",
        choices=("java", "ts", "all"),
        default="java",
        help="Backend target: java (default Plan A), ts (opt-in Plan B), or all",
    )
    args = parser.parse_args()

    OUT_CLASSES.mkdir(parents=True, exist_ok=True)
    sources = (
        [s for s in sorted(RUNTIME_SRC.rglob("*.java")) if "examples" not in s.parts]
        + sorted(UNIFIED_IR_SRC.glob("*.java"))
        + sorted(SUBHUTI_STRUCT_SRC.glob("*.java"))
        + sorted(JAVA_CODEGEN_SRC.rglob("*.java"))
        + sorted(TS_CODEGEN_SRC.rglob("*.java"))
        + sorted(EDITOR_EXPORT_SRC.rglob("*.java"))
        + [
            QIN_SRC / "QinStaticArchitectureGeneratorMain.java",
            QIN_SRC / "QinVirtualTsMapper.java",
            QIN_SRC / "QinContentMapperMain.java",
            QIN_SRC / "QinNewArchitectureSmokeTestMain.java",
        ]
    )
    cmd = ["javac", "--release", "25", "-encoding", "UTF-8", "-d", str(OUT_CLASSES)] + [str(s) for s in sources]
    r = subprocess.run(cmd, cwd=QIN_PARSER)
    if r.returncode != 0:
        sys.exit(r.returncode)

    r = subprocess.run(
        ["java", "-cp", str(OUT_CLASSES), "com.qin.parser.QinStaticArchitectureGeneratorMain",
         str(JSON_OUT), str(EDITOR_OUT), f"--target={args.target}"],
        cwd=QIN_PARSER,
    )
    if r.returncode != 0:
        sys.exit(r.returncode)

    if args.target in ("java", "all"):
        r = subprocess.run(
            ["java", "-cp", str(OUT_CLASSES), "com.qin.parser.QinNewArchitectureSmokeTestMain",
             str(JSON_OUT), str(EDITOR_OUT)],
            cwd=QIN_PARSER,
        )
        sys.exit(r.returncode)


if __name__ == "__main__":
    main()
