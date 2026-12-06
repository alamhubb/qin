// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\parser\SubhutiTokenCacheKey.ts
// moduleIndex: 58
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule58
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilObjects = __qin_global__("__qesm_m15_e___QinJavaUtilObjects");
const __qesm_m22_e_com_subhuti_struct_LexerMode = __qin_global__("__qesm_m22_e_com_subhuti_struct_LexerMode");
const __qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey = __qin_global__("__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey");
const com_subhuti_struct_LexerMode = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_LexerMode);
const LexerMode = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_LexerMode);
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
const Objects = __QinJavaUtilObjects;
class com_subhuti_parser_SubhutiTokenCacheKey {
  __qin_field_index: number | null = 0 as any;
  __qin_field_mode: com_subhuti_struct_LexerMode | null = null as any;
  __qin_field_previousTokenName: string | null = null as any;
  __qin_field_hashCode: number | null = 0 as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 3 && typeof __qin_args[0] === "number" && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_subhuti_struct_LexerMode)) && (__qin_args[2] === null || typeof __qin_args[2] === "string")) {
      const index: any = __qin_args[0];
      const mode: any = __qin_args[1];
      const previousTokenName: any = __qin_args[2];
      this.__qin_constructor_com_subhuti_parser_SubhutiTokenCacheKey_3_0(index, mode, previousTokenName);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiTokenCacheKey/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_parser_SubhutiTokenCacheKey_3_0(index: number, mode: com_subhuti_struct_LexerMode, previousTokenName: string): void {
    this.__qin_field_index = 0;
    this.__qin_field_mode = null;
    this.__qin_field_previousTokenName = null;
    this.__qin_field_hashCode = 0;
    this.__qin_field_index = index;
    this.__qin_field_mode = (__qin_binary__("==", mode, null) ? com_subhuti_struct_LexerMode.__qin_field_DEFAULT_MODE : mode);
    this.__qin_field_previousTokenName = previousTokenName;
    let hash: any = index;
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), this.__qin_field_mode.hashCode());
    hash = __qin_binary__("+", __qin_binary__("*", 31.0, hash), (__qin_binary__("==", previousTokenName, null) ? 0.0 : __QinJavaLangString.hashCode(previousTokenName)));
    this.__qin_field_hashCode = hash;
  }
  equals(other: any): any {
    let that: any = null;
    if (__qin_binary__("==", this, other)) {
      return true;
    }
    if ((!(() => { const __qin_pattern_value = other; return __qin_instanceof__(__qin_pattern_value, com_subhuti_parser_SubhutiTokenCacheKey) && (that = __qin_pattern_value, true); })())) {
      return false;
    }
    return (__qin_binary__("==", this.__qin_field_index, that.__qin_field_index) && __qin_binary__("==", this.__qin_field_mode, that.__qin_field_mode) && __QinJavaUtilObjects.equals(this.__qin_field_previousTokenName, that.__qin_field_previousTokenName));
  }
  hashCode(): any {
    return this.__qin_field_hashCode;
  }
  matches(index: number, mode: com_subhuti_struct_LexerMode, previousTokenName: string): any {
    return (__qin_binary__("==", this.__qin_field_index, index) && __qin_binary__("==", this.__qin_field_mode, (__qin_binary__("==", mode, null) ? com_subhuti_struct_LexerMode.__qin_field_DEFAULT_MODE : mode)) && __QinJavaUtilObjects.equals(this.__qin_field_previousTokenName, previousTokenName));
  }
}
const SubhutiTokenCacheKey = com_subhuti_parser_SubhutiTokenCacheKey;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey = __qin_export_init__(__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey, com_subhuti_parser_SubhutiTokenCacheKey);