// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\util\hash.js
// moduleIndex: 12
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule12
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m12_e___qin_java_string_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_string_hash_code__");
const __qesm_m12_e___qin_java_identity_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_identity_hash_code__");
const __qesm_m12_e___qin_java_value_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_value_hash_code__");
const __qesm_m12_e___qin_java_values_equal__ = __qin_global__("__qesm_m12_e___qin_java_values_equal__");
const __qesm_m12_e___qin_java_hash_key__ = __qin_global__("__qesm_m12_e___qin_java_hash_key__");
const __qesm_m12_e___qin_java_hash_key_equals__ = __qin_global__("__qesm_m12_e___qin_java_hash_key_equals__");
const __qesm_m12_e___qin_java_hash_identity_ids__ = __qin_global__("__qesm_m12_e___qin_java_hash_identity_ids__");
const __qesm_m12_e___qin_java_hash_identity_next__ = __qin_global__("__qesm_m12_e___qin_java_hash_identity_next__");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_hash_identity_ids__ = new Map();
const __qesm_init___qesm_m12_e___qin_java_hash_identity_ids__ = __qin_export_init__(__qesm_m12_e___qin_java_hash_identity_ids__, __qin_java_hash_identity_ids__);

let __qin_java_hash_identity_next__ = 1;
const __qesm_init___qesm_m12_e___qin_java_hash_identity_next__ = __qin_export_init__(__qesm_m12_e___qin_java_hash_identity_next__, __qin_java_hash_identity_next__);

function __qin_java_string_hash_code__(value) {
  let hash = 0;
  for (let index = 0; index < value.length; index++) {
    hash = hash * 31 + value.charCodeAt(index);
  }
  return hash;
}
function __qin_java_identity_hash_code__(value) {
  if (!__qin_java_hash_identity_ids__.has(value)) {
    __qin_java_hash_identity_ids__.set(value, __qin_java_hash_identity_next__++);
  }
  return __qin_java_hash_identity_ids__.get(value);
}
function __qin_java_value_hash_code__(value) {
  if (value == null) {
    return 0;
  }
  const valueType = typeof value;
  if (valueType === "string") {
    return __qin_java_string_hash_code__(value);
  }
  if (valueType === "boolean") {
    return value ? 1231 : 1237;
  }
  if (valueType === "number") {
    return value;
  }
  if (valueType === "object" || valueType === "function") {
    if (typeof value.hashCode === "function") {
      return value.hashCode();
    }
    return __qin_java_identity_hash_code__(value);
  }
  return __qin_java_string_hash_code__(String(value));
}
function __qin_java_values_equal__(left, right) {
  if (left === right || (left !== left && right !== right)) {
    return true;
  }
  if (left == null || right == null) {
    return false;
  }
  if ((typeof left === "object" || typeof left === "function")
      && typeof left.equals === "function") {
    return left.equals(right) === true;
  }
  return false;
}
function __qin_java_hash_key__(key) {
  return "hash:" + String(__qin_java_value_hash_code__(key));
}
function __qin_java_hash_key_equals__(left, right) {
  return __qin_java_values_equal__(left, right);
}

const __qesm_init___qesm_m12_e___qin_java_string_hash_code__ = __qin_export_init__(__qesm_m12_e___qin_java_string_hash_code__, __qin_java_string_hash_code__);
const __qesm_init___qesm_m12_e___qin_java_identity_hash_code__ = __qin_export_init__(__qesm_m12_e___qin_java_identity_hash_code__, __qin_java_identity_hash_code__);
const __qesm_init___qesm_m12_e___qin_java_value_hash_code__ = __qin_export_init__(__qesm_m12_e___qin_java_value_hash_code__, __qin_java_value_hash_code__);
const __qesm_init___qesm_m12_e___qin_java_values_equal__ = __qin_export_init__(__qesm_m12_e___qin_java_values_equal__, __qin_java_values_equal__);
const __qesm_init___qesm_m12_e___qin_java_hash_key__ = __qin_export_init__(__qesm_m12_e___qin_java_hash_key__, __qin_java_hash_key__);
const __qesm_init___qesm_m12_e___qin_java_hash_key_equals__ = __qin_export_init__(__qesm_m12_e___qin_java_hash_key_equals__, __qin_java_hash_key_equals__);