// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\lang\enum-init.js
// moduleIndex: 5
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule5
const __qesm_m5_e___qin_init_enum_value = __qin_global__("__qesm_m5_e___qin_init_enum_value");
function __qin_init_enum_value(value, name, ordinal) {
  const hostInit = globalThis.__qin_init_enum_value;
  if (typeof hostInit === "function" && hostInit !== __qin_init_enum_value) {
    return hostInit(value, name, ordinal);
  }
  if (value == null) {
    return value;
  }
  value.__qinEnumName = "" + name;
  value.__qinEnumOrdinal = ordinal;
  let registry = globalThis.__qinGeneratedJavaEnumValues;
  if (registry == null) {
    registry = new WeakMap();
    globalThis.__qinGeneratedJavaEnumValues = registry;
  }
  const owner = __qin_generated_java_enum_class_owner__(value);
  const key = "" + name + "::" + ordinal;
  let ownerValues = registry.get(owner);
  if (ownerValues == null) {
    ownerValues = new Map();
    registry.set(owner, ownerValues);
  }
  if (ownerValues.has(key)) {
    return ownerValues.get(key);
  }
  ownerValues.set(key, value);
  return value;
}

function __qin_generated_java_enum_class_owner__(value) {
  if (value != null && typeof value.getClass === "function") {
    const runtimeClass = value.getClass();
    if (runtimeClass != null) return runtimeClass;
  }
  return value == null || value.constructor == null ? Object : value.constructor;
}

const __qesm_init___qesm_m5_e___qin_init_enum_value = __qin_export_init__(__qesm_m5_e___qin_init_enum_value, __qin_init_enum_value);