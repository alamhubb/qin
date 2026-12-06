"""Exercise cache admission without mutating installed parser artifacts."""
import argparse
import importlib.util
import json
from pathlib import Path
import tempfile

spec = importlib.util.spec_from_file_location("qin_chevrotain_build", Path(__file__).with_name("build-chevrotain-parser.py"))
builder = importlib.util.module_from_spec(spec)
spec.loader.exec_module(builder)
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--build-dir", type=Path, default=Path(__file__).with_name("build"))
build_dir = parser.parse_args().build_dir.resolve()
manifest = builder.input_hashes()
assert builder.cache_valid(build_dir, manifest), "Build the current parser before running this proof"
proof_dir = Path(tempfile.mkdtemp(prefix="cache-proof-", dir=build_dir))
classes = proof_dir / "classes"
classes.mkdir()
sample = classes / "Sample.class"
sample.write_bytes(b"original")
jar = proof_dir / "qin-parser.jar"
jar.write_bytes(b"jar")
report = {"backend": "JAVA_CHEVROTAIN", "manifest": manifest,
          "outputs": {str(path.relative_to(proof_dir)): builder.digest(path) for path in (sample, jar)}}
(proof_dir / "chevrotain-runtime.json").write_bytes(json.dumps(report).encode("utf-8"))
assert builder.cache_valid(proof_dir, manifest)
sample.write_bytes(b"changed")
assert not builder.cache_valid(proof_dir, manifest)
sample.unlink()
assert not builder.cache_valid(proof_dir, manifest)
sample.write_bytes(b"original")
extra = classes / "Unexpected.class"
extra.write_bytes(b"extra")
assert not builder.cache_valid(proof_dir, manifest)
extra.unlink()
assert not builder.cache_valid(proof_dir, {**manifest, "javac": "changed"})
assert not builder.cache_valid(proof_dir, {**manifest, "publicParser": "changed"})
assert builder.cache_valid(proof_dir, manifest)
print(f"QIN_CACHE_PROOF_OK cases=8 evidence={proof_dir}")
