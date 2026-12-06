// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\security\digest.js
// moduleIndex: 9
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule9
const __qesm_m9_e___QinJavaSecurityMessageDigest = __qin_global__("__qesm_m9_e___QinJavaSecurityMessageDigest");
const __qesm_m9_e___QinJavaUtilHexFormat = __qin_global__("__qesm_m9_e___QinJavaUtilHexFormat");
var createHash = __qin_global__("createHash");
function __qin_digest_bytes(value) {
  if (value == null) return new Uint8Array();
  if (value instanceof Uint8Array) return value;
  if (Array.isArray(value)) return Uint8Array.from(value.map((item) => Number(item) & 0xff));
  if (typeof value === "number") return Uint8Array.from([value & 0xff]);
  if (typeof value === "string") return new TextEncoder().encode(value);
  if (value.buffer instanceof ArrayBuffer) {
    return new Uint8Array(value.buffer, value.byteOffset || 0, value.byteLength);
  }
  return new TextEncoder().encode(String(value));
}

class __QinJavaSecurityMessageDigestRuntime {
  constructor(algorithm) {
    this.__algorithm = __QinJavaSecurityMessageDigestRuntime.__normalize(algorithm);
    this.__chunks = [];
  }
  static __normalize(algorithm) {
    const name = String(algorithm == null ? "" : algorithm).toUpperCase();
    if (name === "SHA-256" || name === "SHA256") return "sha256";
    throw new Error("NoSuchAlgorithmException: " + algorithm);
  }
  static getInstance(algorithm) {
    return new __QinJavaSecurityMessageDigestRuntime(algorithm);
  }
  update(value) {
    this.__chunks.push(__qin_digest_bytes(value));
  }
  digest(value) {
    if (arguments.length > 0) this.update(value);
    const hash = createHash(this.__algorithm);
    for (const chunk of this.__chunks) hash.update(Buffer.from(chunk));
    this.__chunks = [];
    return new Uint8Array(hash.digest());
  }
}
const __QinJavaSecurityMessageDigest = __QinJavaSecurityMessageDigestRuntime;
const __qesm_init___qesm_m9_e___QinJavaSecurityMessageDigest = __qin_export_init__(__qesm_m9_e___QinJavaSecurityMessageDigest, __QinJavaSecurityMessageDigest);

const __QinJavaUtilHexFormat = {
  of() {
    return {
      formatHex(bytes) {
        return Array.from(__qin_digest_bytes(bytes))
          .map((byte) => byte.toString(16).padStart(2, "0"))
          .join("");
      }
    };
  }
};
const __qesm_init___qesm_m9_e___QinJavaUtilHexFormat = __qin_export_init__(__qesm_m9_e___QinJavaUtilHexFormat, __QinJavaUtilHexFormat);