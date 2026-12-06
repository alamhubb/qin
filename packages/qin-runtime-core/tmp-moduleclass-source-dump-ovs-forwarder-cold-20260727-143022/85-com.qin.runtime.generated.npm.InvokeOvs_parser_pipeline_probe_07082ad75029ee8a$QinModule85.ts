// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\parser\SubhutiRuleCacheKey.ts
// moduleIndex: 85
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule85
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m3_e___QinJavaLangLong = __qin_global__("__qesm_m3_e___QinJavaLangLong");
const __qesm_m12_e___qin_java_value_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_value_hash_code__");
const __qesm_m15_e___QinJavaUtilObjects = __qin_global__("__qesm_m15_e___QinJavaUtilObjects");
const __qesm_m22_e_com_subhuti_struct_LexerMode = __qin_global__("__qesm_m22_e_com_subhuti_struct_LexerMode");
const __qesm_m85_e_com_subhuti_parser_SubhutiRuleCacheKey = __qin_global__("__qesm_m85_e_com_subhuti_parser_SubhutiRuleCacheKey");
const com_subhuti_struct_LexerMode = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_LexerMode);
const LexerMode = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_LexerMode);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaLangLong = __qin_export_get__(__qesm_m3_e___QinJavaLangLong);
const __qin_java_value_hash_code__ = __qin_export_get__(__qesm_m12_e___qin_java_value_hash_code__);
const __QinJavaUtilObjects = __qin_export_get__(__qesm_m15_e___QinJavaUtilObjects);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const Long = __QinJavaLangLong;
const Objects = __QinJavaUtilObjects;
class com_subhuti_parser_SubhutiRuleCacheKey {
  __qin_field_ruleName: string | null = null as any;
  __qin_field_cacheKeyExtra: any = null as any;
  __qin_field_cursorStamp: number | null = 0 as any;
  __qin_field_mode: com_subhuti_struct_LexerMode | null = null as any;
  __qin_field_lastTokenName: string | null = null as any;
  __qin_field_hashCode: number | null = 0 as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 5 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] !== "undefined") && typeof __qin_args[2] === "number" && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_subhuti_struct_LexerMode)) && (__qin_args[4] === null || typeof __qin_args[4] === "string")) {
      const ruleName: any = __qin_args[0];
      const cacheKeyExtra: any = __qin_args[1];
      const cursorStamp: any = __qin_args[2];
      const mode: any = __qin_args[3];
      const lastTokenName: any = __qin_args[4];
      this.__qin_constructor_com_subhuti_parser_SubhutiRuleCacheKey_5_0(ruleName, cacheKeyExtra, cursorStamp, mode, lastTokenName);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiRuleCacheKey/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_parser_SubhutiRuleCacheKey_5_0(ruleName: string, cacheKeyExtra: any, cursorStamp: number, mode: com_subhuti_struct_LexerMode, lastTokenName: string): void {
    this.__qin_field_ruleName = null;
    this.__qin_field_cacheKeyExtra = null;
    this.__qin_field_cursorStamp = 0;
    this.__qin_field_mode = null;
    this.__qin_field_lastTokenName = null;
    this.__qin_field_hashCode = 0;
    this.__qin_field_ruleName = ruleName;
    this.__qin_field_cacheKeyExtra = (__qin_binary__("==", cacheKeyExtra, null) ? "" : cacheKeyExtra);
    this.__qin_field_cursorStamp = cursorStamp;
    this.__qin_field_mode = mode;
    this.__qin_field_lastTokenName = lastTokenName;
    let hash: any = (__qin_binary__("==", ruleName, null) ? 0.0 : __QinJavaLangString.hashCode(ruleName));
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), __qin_java_value_hash_code__(this.__qin_field_cacheKeyExtra));
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), ((__qin_long_hash_input) => { const __qin_long_hash_number = Number(__qin_long_hash_input); return (__qin_long_hash_number ^ Math.trunc(__qin_long_hash_number / 4294967296)) | 0; })(cursorStamp));
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), (__qin_binary__("==", mode, null) ? 0.0 : mode.hashCode()));
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), (__qin_binary__("==", lastTokenName, null) ? 0.0 : __QinJavaLangString.hashCode(lastTokenName)));
    this.__qin_field_hashCode = hash;
  }
  equals(other: any): any {
    let that: any = null;
    if (__qin_binary__("==", this, other)) {
      return true;
    }
    if ((!(() => { const __qin_pattern_value = other; return __qin_instanceof__(__qin_pattern_value, com_subhuti_parser_SubhutiRuleCacheKey) && (that = __qin_pattern_value, true); })())) {
      return false;
    }
    return (__qin_binary__("==", this.__qin_field_cursorStamp, that.__qin_field_cursorStamp) && __QinJavaUtilObjects.equals(this.__qin_field_ruleName, that.__qin_field_ruleName) && __QinJavaUtilObjects.equals(this.__qin_field_cacheKeyExtra, that.__qin_field_cacheKeyExtra) && __qin_binary__("==", this.__qin_field_mode, that.__qin_field_mode) && __QinJavaUtilObjects.equals(this.__qin_field_lastTokenName, that.__qin_field_lastTokenName));
  }
  hashCode(): any {
    return this.__qin_field_hashCode;
  }
}
const SubhutiRuleCacheKey = com_subhuti_parser_SubhutiRuleCacheKey;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m85_e_com_subhuti_parser_SubhutiRuleCacheKey = __qin_export_init__(__qesm_m85_e_com_subhuti_parser_SubhutiRuleCacheKey, com_subhuti_parser_SubhutiRuleCacheKey);