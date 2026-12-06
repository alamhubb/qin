// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\parser\SubhutiTokenCacheLookupKey.ts
// moduleIndex: 59
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule59
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilObjects = __qin_global__("__qesm_m15_e___QinJavaUtilObjects");
const __qesm_m20_e_com_subhuti_struct_LexerMode = __qin_global__("__qesm_m20_e_com_subhuti_struct_LexerMode");
const __qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey = __qin_global__("__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey");
const __qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey = __qin_global__("__qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey");
const com_subhuti_struct_LexerMode = __qin_export_get__(__qesm_m20_e_com_subhuti_struct_LexerMode);
const LexerMode = __qin_export_get__(__qesm_m20_e_com_subhuti_struct_LexerMode);
const com_subhuti_parser_SubhutiTokenCacheKey = __qin_export_get__(__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey);
const SubhutiTokenCacheKey = __qin_export_get__(__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilObjects = __qin_export_get__(__qesm_m15_e___QinJavaUtilObjects);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_subhuti_parser_SubhutiTokenCacheLookupKey {
  __qin_field_index: number | null = 0 as any;
  __qin_field_mode: com_subhuti_struct_LexerMode | null = null as any;
  __qin_field_previousTokenName: string | null = null as any;
  __qin_field_hashCode: number | null = 0 as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SubhutiTokenCacheLookupKey/" + __qin_args.length);
    }
    this.__qin_field_index = 0;
    this.__qin_field_mode = com_subhuti_struct_LexerMode.__qin_field_DEFAULT_MODE;
    this.__qin_field_previousTokenName = null;
    this.__qin_field_hashCode = 0;
  }
  reset(index: number, mode: com_subhuti_struct_LexerMode, previousTokenName: string): com_subhuti_parser_SubhutiTokenCacheLookupKey {
    this.__qin_field_index = index;
    this.__qin_field_mode = (__qin_binary__("==", mode, null) ? com_subhuti_struct_LexerMode.__qin_field_DEFAULT_MODE : mode);
    this.__qin_field_previousTokenName = previousTokenName;
    let hash: number = index;
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), this.__qin_field_mode.hashCode());
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), (__qin_binary__("==", previousTokenName, null) ? 0.0 : __QinJavaLangString.hashCode(previousTokenName)));
    this.__qin_field_hashCode = hash;
    return this;
  }
  equals(other: any): boolean {
    let key: com_subhuti_parser_SubhutiTokenCacheKey = null as any;
    let that: com_subhuti_parser_SubhutiTokenCacheLookupKey = null as any;
    if ((__qin_instanceof__(other, com_subhuti_parser_SubhutiTokenCacheKey) && (key = other, true))) {
      const __qin_pattern_key = key;
      let key: com_subhuti_parser_SubhutiTokenCacheKey = __qin_pattern_key as any;
      return key.matches(this.__qin_field_index, this.__qin_field_mode, this.__qin_field_previousTokenName);
    }
    if ((!(__qin_instanceof__(other, com_subhuti_parser_SubhutiTokenCacheLookupKey) && (that = other, true)))) {
      return false;
    }
    return (__qin_binary__("==", this.__qin_field_index, that.__qin_field_index) && __qin_binary__("==", this.__qin_field_mode, that.__qin_field_mode) && __QinJavaUtilObjects.equals(this.__qin_field_previousTokenName, that.__qin_field_previousTokenName));
  }
  hashCode(): number {
    return this.__qin_field_hashCode;
  }
}
const SubhutiTokenCacheLookupKey = com_subhuti_parser_SubhutiTokenCacheLookupKey;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey = __qin_export_init__(__qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey, com_subhuti_parser_SubhutiTokenCacheLookupKey);