// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\lang\enum-init.js
// moduleIndex: 6
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule6
const __qesm_m6_e___qin_init_enum_value = __qin_global__("__qesm_m6_e___qin_init_enum_value");
function __qin_init_enum_value(value, name, ordinal) {
  const hostInit = globalThis.__qin_init_enum_value;
  if (typeof hostInit === "function" && hostInit !== __qin_init_enum_value) {
    return hostInit(value, name, ordinal);
  }
  Object.defineProperty(value, "__qinEnumName", {
    value: "" + name,
    configurable: true
  });
  Object.defineProperty(value, "__qinEnumOrdinal", {
    value: ordinal,
    configurable: true
  });
  const registry = globalThis.__qinGeneratedJavaEnumValues
    || Object.defineProperty(globalThis, "__qinGeneratedJavaEnumValues", {
      value: new WeakMap(),
      configurable: true
    }).__qinGeneratedJavaEnumValues;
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

const __qesm_init___qesm_m6_e___qin_init_enum_value = __qin_export_init__(__qesm_m6_e___qin_init_enum_value, __qin_init_enum_value);