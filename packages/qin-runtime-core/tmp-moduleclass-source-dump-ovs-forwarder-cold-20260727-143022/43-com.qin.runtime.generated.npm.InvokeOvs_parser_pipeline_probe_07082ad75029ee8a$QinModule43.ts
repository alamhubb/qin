// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\tooling\subhuti-rule-cache.js
// moduleIndex: 43
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule43
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m12_e___qin_java_hash_key__ = __qin_global__("__qesm_m12_e___qin_java_hash_key__");
const __qesm_m12_e___qin_java_hash_key_equals__ = __qin_global__("__qesm_m12_e___qin_java_hash_key_equals__");
const __qesm_m43_e___qin_subhuti_identity_rule_cache_id = __qin_global__("__qesm_m43_e___qin_subhuti_identity_rule_cache_id");
const __qesm_m43_e___qin_subhuti_value_rule_cache_id = __qin_global__("__qesm_m43_e___qin_subhuti_value_rule_cache_id");
const __qesm_m43_e___qin_subhuti_rule_cache_key = __qin_global__("__qesm_m43_e___qin_subhuti_rule_cache_key");
const __qesm_m43_e___qin_subhuti_next_rule_cache_id = __qin_global__("__qesm_m43_e___qin_subhuti_next_rule_cache_id");
const __qesm_m43_e___qin_subhuti_rule_cache_identity_ids = __qin_global__("__qesm_m43_e___qin_subhuti_rule_cache_identity_ids");
const __qesm_m43_e___qin_subhuti_rule_cache_value_buckets = __qin_global__("__qesm_m43_e___qin_subhuti_rule_cache_value_buckets");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_hash_key__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key__);
const __qin_java_hash_key_equals__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key_equals__);
let __qin_subhuti_next_rule_cache_id = 1;
const __qesm_init___qesm_m43_e___qin_subhuti_next_rule_cache_id = __qin_export_init__(__qesm_m43_e___qin_subhuti_next_rule_cache_id, __qin_subhuti_next_rule_cache_id);

const __qin_subhuti_rule_cache_identity_ids = new Map();
const __qesm_init___qesm_m43_e___qin_subhuti_rule_cache_identity_ids = __qin_export_init__(__qesm_m43_e___qin_subhuti_rule_cache_identity_ids, __qin_subhuti_rule_cache_identity_ids);

const __qin_subhuti_rule_cache_value_buckets = new Map();
const __qesm_init___qesm_m43_e___qin_subhuti_rule_cache_value_buckets = __qin_export_init__(__qesm_m43_e___qin_subhuti_rule_cache_value_buckets, __qin_subhuti_rule_cache_value_buckets);

function __qin_subhuti_identity_rule_cache_id(value) {
  if (!__qin_subhuti_rule_cache_identity_ids.has(value)) {
    __qin_subhuti_rule_cache_identity_ids.set(value, __qin_subhuti_next_rule_cache_id++);
  }
  return __qin_subhuti_rule_cache_identity_ids.get(value);
}
function __qin_subhuti_value_rule_cache_id(value) {
  const hash = __qin_java_hash_key__(value);
  let bucket = __qin_subhuti_rule_cache_value_buckets.get(hash);
  if (bucket == null) {
    bucket = [];
    __qin_subhuti_rule_cache_value_buckets.set(hash, bucket);
  }
  for (const entry of bucket) {
    if (__qin_java_hash_key_equals__(entry.value, value)) {
      return entry.id;
    }
  }
  const id = __qin_subhuti_next_rule_cache_id++;
  bucket.push({ value, id });
  return id;
}
function __qin_subhuti_rule_cache_key(args) {
  if (args == null || args.length === 0) return "";
  const format = (value) => {
    if (value == null) return "null";
    const type = typeof value;
    if (type === "string") return value;
    if (type === "number" || type === "boolean" || type === "bigint") return "" + value;
    if (Array.isArray(value)) return "[" + value.map(format).join(", ") + "]";
    if (type === "object" || type === "function") {
      if (typeof value.hashCode === "function" || typeof value.equals === "function") {
        return type + "#value:" + __qin_subhuti_value_rule_cache_id(value);
      }
      return type + "#identity:" + __qin_subhuti_identity_rule_cache_id(value);
    }
    return "" + value;
  };
  const parts = [];
  for (let i = 0; i < args.length; i++) {
    parts.push(format(args[i]));
  }
  return "[" + parts.join(", ") + "]";
}

const __qesm_init___qesm_m43_e___qin_subhuti_identity_rule_cache_id = __qin_export_init__(__qesm_m43_e___qin_subhuti_identity_rule_cache_id, __qin_subhuti_identity_rule_cache_id);
const __qesm_init___qesm_m43_e___qin_subhuti_value_rule_cache_id = __qin_export_init__(__qesm_m43_e___qin_subhuti_value_rule_cache_id, __qin_subhuti_value_rule_cache_id);
const __qesm_init___qesm_m43_e___qin_subhuti_rule_cache_key = __qin_export_init__(__qesm_m43_e___qin_subhuti_rule_cache_key, __qin_subhuti_rule_cache_key);