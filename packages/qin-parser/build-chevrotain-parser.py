"""Build the Qin/CSSTS/OVS/SubhutiJson static Java 25 parsers (100% Chevrotain-free)."""
import argparse
import contextlib
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parent
SLIME = ROOT.parents[2] / "slime"
JAVA_SLIME = SLIME / "java-slime"
FRONTEND = JAVA_SLIME / "slime-runtime-slime"
CANDIDATE = JAVA_SLIME / "slime-chevrotain-candidate"
CODEGEN_JAVA = JAVA_SLIME / "slime-codegen-java"
SOURCE = ROOT / "src/java/com/qin/parser"
JPA_PROPERTIES = SOURCE.parent / "semantic/QinJpaProperties.java"
SUBHUTI_JSON_GRAMMAR = ROOT.parent / "subhuti-json/grammar/com/qin/subhutijson/SubhutiJsonGrammarSource.java"
IR = ROOT.parent / "qin-lang-ir/build/classes"
JVM = ["-Xmx1g", "-XX:-UseJVMCICompiler", "-Dfile.encoding=UTF-8",
       "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8"]

sys.path.insert(0, str(CANDIDATE))
from verify_step04 import GRAMMAR_SUPPORT


def runtime_java_sources():
    sources = []
    # Core Slime & Subhuti runtime modules (pure Java, zero Chevrotain)
    for rel in (
        JAVA_SLIME / "subhuti-java/src/main/java/com/subhuti/struct",
        JAVA_SLIME / "subhuti-java/src/main/java/com/subhuti/lexer",
        JAVA_SLIME / "subhuti-java/src/main/java/com/subhuti/lookahead",
        JAVA_SLIME / "slime-token/src/main/java",
        JAVA_SLIME / "slime-ast/src/main/java",
        JAVA_SLIME / "slime-generator/src/main/java",
        JAVA_SLIME / "slime-parser/src/main/java/com/slime/parser/cstToAst",
        CODEGEN_JAVA / "src/runtime/java",
    ):
        for p in sorted(rel.rglob("*.java")):
            if p.name.endswith("SmokeTestMain.java") or p.name.endswith("TestMain.java"):
                continue
            if p.name in ("Lexer.java", "SimpleLexer.java"):
                continue
            sources.append(p)
    sources.extend([
        CANDIDATE / "src/public/java/com/slime/parser/SlimeParser.java",
        CANDIDATE / "src/public/java/com/slime/parser/SlimeJavascriptParser.java",
        CANDIDATE / "src/public/java/com/slime/parser/runtime/RuleParameters.java",
        CANDIDATE / "src/public/java/com/slime/parser/runtime/UnifiedParser.java",
        CANDIDATE / "src/main/java/com/slime/chevrotain/FlatTokenStream.java",
        CANDIDATE / "src/main/java/com/slime/chevrotain/FlatCstArena.java",
        CANDIDATE / "src/main/java/com/slime/chevrotain/LookaheadContext.java",
        CANDIDATE / "src/main/java/com/slime/chevrotain/JavascriptCallLookahead.java",
        CANDIDATE / "src/integration/java/com/slime/chevrotain/SlimeSourceInput.java",
        CANDIDATE / "src/integration/java/com/slime/chevrotain/validation/SlimeSyntaxValidation.java",
        CANDIDATE / "src/integration/java/com/slime/chevrotain/validation/SlimeValidationException.java",
        CANDIDATE / "src/integration/java/com/slime/chevrotain/validation/ArenaValidationSupport.java",
    ])
    return sorted(set(sources))


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def run(command, out, label):
    result = subprocess.run([str(item) for item in command], cwd=ROOT,
                            capture_output=True, creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0))
    (out / (label + ".log")).write_bytes(result.stdout + result.stderr)
    if result.returncode:
        raise RuntimeError(f"{label} failed, see {out / (label + '.log')}\n"
                           + (result.stdout + result.stderr).decode("utf-8", errors="replace")[-6000:])
    return result.stdout.decode("utf-8", errors="replace")


def classpath(*paths):
    return os.pathsep.join(str(path) for path in paths if path)


def compile_java(out, destination, sources, cp=""):
    destination.mkdir(parents=True, exist_ok=True)
    argfile = out / (destination.name + ".args")
    argfile.write_bytes("".join(f'"{path.as_posix()}"\n' for path in sources).encode("utf-8"))
    run(["javac", "-J-Xmx1g", "-encoding", "UTF-8", "--release", "25",
         "-cp", cp, "-d", destination, "@" + str(argfile)], out, destination.name + "-compile")


@contextlib.contextmanager
def build_lock(build_dir):
    build_dir.mkdir(parents=True, exist_ok=True)
    with (build_dir / "chevrotain-build.lock").open("a+b") as stream:
        if os.name == "nt":
            import msvcrt
            stream.seek(0)
            stream.write(b"0")
            stream.flush()
            stream.seek(0)
            while True:
                try:
                    msvcrt.locking(stream.fileno(), msvcrt.LK_NBLCK, 1)
                    break
                except OSError:
                    import time
                    time.sleep(0.2)
        else:
            import fcntl
            fcntl.flock(stream.fileno(), fcntl.LOCK_EX)
        try:
            yield
        finally:
            if os.name == "nt":
                stream.seek(0)
                msvcrt.locking(stream.fileno(), msvcrt.LK_UNLCK, 1)


def input_hashes():
    paths = {Path(__file__), ROOT / "qin.config.js", SUBHUTI_JSON_GRAMMAR, JPA_PROPERTIES}
    paths.update(runtime_java_sources())
    paths.update(GRAMMAR_SUPPORT)
    for folder, glob in [
        (SOURCE, "*.java"),
        (IR, "*.class"),
        (FRONTEND / "src/compiler/java", "*.java"),
        (FRONTEND / "tools", "*.py"),
        (CODEGEN_JAVA / "src/main/java", "*.java"),
        (CODEGEN_JAVA / "src/tool/java", "*.java"),
        (JAVA_SLIME / "slime-parser/src/main/java", "*.java"),
    ]:
        paths.update(folder.rglob(glob))
    versions = subprocess.run(["javac", "-version"], capture_output=True, check=True)
    return {
        "inputs": {str(path): digest(path) for path in sorted(paths)},
        "javac": (versions.stdout + versions.stderr).decode("utf-8", errors="replace").strip(),
        "zeroChevrotain": True,
    }


def cache_valid(build_dir, manifest):
    try:
        report = json.loads((build_dir / "chevrotain-runtime.json").read_bytes())
        return (report["manifest"] == manifest
                and report["backend"] == "JAVA_STATIC"
                and set(report["outputs"]) == {"qin-parser.jar", *(
                    str(path.relative_to(build_dir)) for path in (build_dir / "classes").rglob("*") if path.is_file())}
                and all(digest(build_dir / path) == sha for path, sha in report["outputs"].items()))
    except (OSError, ValueError, KeyError):
        return False


def facade(name, parent, fingerprint):
    initialize_backend = "backend(true);" if name == "OvsParser" else ""
    editor_entry = '''
    static com.slime.chevrotain.FlatTokenStream lexEditorFlat(String source) {
        return com.slime.chevrotain.SlimeSourceInput.lexFlat(source, Holder.VOCABULARY);
    }
    static com.slime.chevrotain.SubhutiCstBuildSupport.ParseResult parseEditorCst(com.slime.chevrotain.FlatTokenStream input) {
        return Editor.PARSER.get().parseRecovering(input,
            new com.slime.chevrotain.SubhutiCstBuildSupport.Parameters(java.util.Map.of("sourceType", 1)));
    }
    static com.slime.chevrotain.SubhutiCstBuildSupport.ParseResult parseEditorCst(String source) {
        return parseEditorCst(lexEditorFlat(source));
    }
    private static final class Editor {
        static final ThreadLocal<QinParserProgramParser> PARSER =
            ThreadLocal.withInitial(() -> new QinParserProgramParser(Holder.VOCABULARY, java.util.Map.of(), true));
    }
''' if name == "QinParser" else ""
    return f'''package com.qin.parser;
import com.qin.parser.generated.{name}ProgramParser;
public class {name} extends {parent} {{
    public static final String BACKEND_FINGERPRINT = "{fingerprint}";
    public {name}(String source) {{ super(source); {initialize_backend} }}
    @Override protected Backend backend(boolean parameterized) {{ return Holder.BACKEND.get(); }}
    private static final class Holder {{
        static final com.slime.chevrotain.StableTokenInput.Vocabulary VOCABULARY =
            loadVocabulary({name}.class, "/com/qin/parser/generated/{name}.tokens.tsv");
        static final ThreadLocal<Backend> BACKEND = ThreadLocal.withInitial(() -> {{
            var parser = new {name}ProgramParser(VOCABULARY);
            return new Backend(VOCABULARY, parser, parser::parse);
        }});
    }}
    public void QinModule(SourceType sourceType) {{ Program(sourceType); }}{editor_entry}
}}
'''


def json_facade(name, generated_name, parent, fingerprint):
    return f'''package com.qin.subhutijson;
import com.qin.subhutijson.generated.{generated_name};
import com.subhuti.struct.SubhutiCst;
public final class {name} extends {parent} {{
    public static final String BACKEND_FINGERPRINT = "{fingerprint}";
    public {name}(String source) {{ super(source); }}
    @Override protected Backend backend(boolean parameterized) {{ return Holder.BACKEND.get(); }}
    public SubhutiCst parseJsonDocument() {{ return Program(SourceType.MODULE); }}
    private static final class Holder {{
        static final com.slime.chevrotain.StableTokenInput.Vocabulary VOCABULARY =
            loadVocabulary({name}.class, "/com/qin/subhutijson/generated/{name}.tokens.tsv");
        static final ThreadLocal<Backend> BACKEND = ThreadLocal.withInitial(() -> {{
            var parser = new {generated_name}(VOCABULARY);
            return new Backend(VOCABULARY, parser, parser::parse);
        }});
    }}
}}
'''


def build(build_dir, manifest):
    out = Path(tempfile.mkdtemp(prefix="static-", dir=build_dir))
    print(f"QIN_STATIC_BUILD={out}", flush=True)

    # 1. Collect author grammar inventory (for AuthoringCompiler)
    inventory = out / "inventory"
    run([sys.executable, "-X", "utf8", FRONTEND / "tools/run.py", "--inventory", "--output", inventory],
        out, "inventory")
    author_classes = inventory / "classes"
    author_sources = [Path(line.strip('"')) for line in (inventory / "sources.txt").read_text(encoding="utf-8").splitlines()]
    authors = [path for path in author_sources if "slime-parser/src/main/java/com/slime/parser/" in path.as_posix()
               and "/cstToAst/" not in path.as_posix() and not path.name.endswith("StaticGrammar.java")]
    authors += [JAVA_SLIME / "subhuti-java/src/main/java/com/subhuti/lookahead/SubhutiTokenLookahead.java"]
    authors += [SOURCE / (name + ".java") for name in ("QinParser", "CssTsParser", "OvsParser")]
    authors += [SUBHUTI_JSON_GRAMMAR]
    authors_list = out / "authors.list"
    authors_list.write_bytes(("\n".join(path.as_posix() for path in authors) + "\n").encode("utf-8"))

    # 2. Compile AuthoringCompiler + GrammarIr support + standalone StaticParserGenerateMain
    compiler = out / "compiler"
    compile_java(out, compiler, sorted((FRONTEND / "src/compiler/java").rglob("*.java")), str(author_classes))
    support = out / "support"
    compile_java(out, support, GRAMMAR_SUPPORT)
    tools = out / "tools"
    compile_java(out, tools, [
        CODEGEN_JAVA / "src/main/java/com/slime/codegen/java/UnifiedStaticJavaEmitter.java",
        CODEGEN_JAVA / "src/tool/java/com/slime/codegen/java/StaticParserGenerateMain.java",
    ], str(support))

    # 3. Compile pure zero-Chevrotain runtime classes
    classes = out / "classes"
    compile_java(out, classes, runtime_java_sources())

    # 4. Generate & compile all 4 static parsers
    runtime_sources = out / "runtime-sources/com/qin/parser"
    runtime_sources.mkdir(parents=True)
    fingerprint = hashlib.sha256(json.dumps(manifest, sort_keys=True).encode("utf-8")).hexdigest()
    parser_specs = (
        ("QinParser", "com.slime.parser.SlimeParser", "com.qin.parser.QinParser",
         "Program(com.slime.parser.SlimeJavascriptParser.SourceType)", "com.qin.parser.generated", False),
        ("CssTsParser", "QinParser", "com.qin.parser.CssTsParser",
         "Program(com.slime.parser.SlimeJavascriptParser.SourceType)", "com.qin.parser.generated", False),
        ("OvsParser", "CssTsParser", "com.qin.parser.OvsParser",
         "Program(com.slime.parser.SlimeJavascriptParser.SourceType)", "com.qin.parser.generated", False),
        ("SubhutiJsonParser", "com.qin.parser.QinParser", "com.qin.subhutijson.SubhutiJsonGrammarSource",
         "JsonDocument", "com.qin.subhutijson.generated", True),
    )
    for name, parent, author, entry_rule, generated_package, is_json in parser_specs:
        module = out / (name + "Grammar.java")
        module_class = generated_package + "." + name + "Grammar"
        print(f"QIN_STATIC_GENERATING={name}", flush=True)
        run(["java", *JVM, "-cp", classpath(compiler, author_classes),
             "com.slime.runtime.slime.compiler.AuthoringCompiler", "--collect-unified-reachable", SLIME,
             authors_list, author_classes, author,
             entry_rule, module_class, module], out, name + "-author")
        module_classes = out / (name + "-module")
        compile_java(out, module_classes, [module], classpath(support, author_classes))
        parser_name = name + ("JsonDocumentParser" if is_json else "ProgramParser")
        resources = classes / Path(generated_package.replace(".", "/"))
        resources.mkdir(parents=True, exist_ok=True)
        final_source = out / "generated" / (parser_name + ".java")
        run(["java", *JVM, "-cp", classpath(tools, support, module_classes),
             "com.slime.codegen.java.StaticParserGenerateMain",
             module, module_class, generated_package, parser_name, final_source], out, name + "-static-generate")
        compile_java(out, classes, [final_source], str(classes))
        shutil.copyfile(Path(str(final_source) + ".tokens.tsv"), resources / (name + ".tokens.tsv"))
        if is_json:
            json_runtime_sources = out / "runtime-sources/com/qin/subhutijson"
            json_runtime_sources.mkdir(parents=True, exist_ok=True)
            (json_runtime_sources / (name + ".java")).write_bytes(
                json_facade(name, parser_name, parent, fingerprint).encode("utf-8"))
        else:
            (runtime_sources / (name + ".java")).write_bytes(
                facade(name, parent, fingerprint).encode("utf-8"))

    # 5. Compile Qin parser facade, editor parser, OVS/Program CST-to-AST
    runtime_names = ["QinParserFacade", "QinEditorParser", "QinParserWorkerMain", "QinJavaEntitySymbols",
                     "QinProgramCstToAst", "QinParsedSource", "QinParserRuntimeNames",
                     "CsstsAtomNames", "OvsSourceScopes", "QinOvsCstToAst"]
    for name in runtime_names:
        shutil.copyfile(SOURCE / (name + ".java"), runtime_sources / (name + ".java"))
    compile_java(out, classes, [
        *sorted((out / "runtime-sources").rglob("*.java")),
        JPA_PROPERTIES,
    ], classpath(classes, IR))

    # 6. Verify ZERO Chevrotain classes exist in output
    chevrotain_leaks = [p for p in classes.rglob("*.class") if "com/subhuti/chevrotain/" in p.as_posix()]
    if chevrotain_leaks:
        raise RuntimeError(f"Chevrotain classes leaked into static build: {chevrotain_leaks[:5]}")

    # 7. Run all 5 production smoke tests
    smoke_names = ["OvsParserJavaSmokeTestMain", "QinParserFacadeUnifiedEntrySmokeTestMain",
                   "QinEditorParserSmokeTestMain", "QinParserObjectDeclarationSmokeTestMain",
                   "QinParserDefaultLimitsTestMain"]
    test_classes = out / "test-classes"
    compile_java(out, test_classes, [SOURCE / (name + ".java") for name in smoke_names], classpath(classes, IR))
    for name in smoke_names:
        print(run(["java", *JVM, "-cp", classpath(test_classes, classes, IR), "com.qin.parser." + name],
                  out, name).strip(), flush=True)

    # 8. Publish JAR & classes atomically
    jar = out / "qin-parser.jar"
    with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as archive:
        for path in sorted(classes.rglob("*")):
            if path.is_file():
                archive.write(path, path.relative_to(classes).as_posix())
    target_classes = build_dir / "classes"
    if target_classes.exists():
        shutil.rmtree(target_classes)
    shutil.copytree(classes, target_classes)
    shutil.copyfile(jar, build_dir / "qin-parser.jar")
    outputs = {"qin-parser.jar": digest(build_dir / "qin-parser.jar"), **{
        str(path.relative_to(build_dir)): digest(path) for path in sorted(target_classes.rglob("*")) if path.is_file()}}
    (build_dir / "chevrotain-runtime.json").write_bytes((json.dumps({
        "backend": "JAVA_STATIC",
        "zeroChevrotain": True,
        "fingerprint": fingerprint,
        "manifest": manifest,
        "outputs": outputs,
    }, indent=2) + "\n").encode("utf-8"))
    print("QIN_PARSER_BUILD=PASSED backend=JAVA_STATIC zeroChevrotain=true", flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--no-cache", action="store_true")
    parser.add_argument("--build-dir", type=Path, default=ROOT / "build")
    parsed = parser.parse_args()
    build_dir = parsed.build_dir.resolve()
    with build_lock(build_dir):
        manifest = input_hashes()
        if not parsed.no_cache and cache_valid(build_dir, manifest):
            print("QIN_PARSER_CACHE=HIT backend=JAVA_STATIC zeroChevrotain=true", flush=True)
            return
        build(build_dir, manifest)


if __name__ == "__main__":
    main()
