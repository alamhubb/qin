// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\error\SubhutiErrorTypes.ts
// moduleIndex: 52
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule52
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m4_e___QinJavaLangEnum = __qin_global__("__qesm_m4_e___QinJavaLangEnum");
const __qesm_m5_e___qin_init_enum_value = __qin_global__("__qesm_m5_e___qin_init_enum_value");
const __qesm_m52_e_com_subhuti_error_SubhutiErrorTypes = __qin_global__("__qesm_m52_e_com_subhuti_error_SubhutiErrorTypes");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaLangEnum = __qin_export_get__(__qesm_m4_e___QinJavaLangEnum);
const __qin_init_enum_value = __qin_export_get__(__qesm_m5_e___qin_init_enum_value);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const java_lang_Enum = __QinJavaLangEnum;
class com_subhuti_error_SubhutiErrorTypes extends java_lang_Enum {
  static __qin_field_TOKEN_MISMATCH: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_UNEXPECTED_EOF: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_LEFT_RECURSION: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_LOOP_DETECTED: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_OR_BRANCH_SHADOWING: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_RULE_NOT_FOUND: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_INVALID_INPUT: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_SYNTAX_ERROR: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  static __qin_field_INTERNAL_ERROR: com_subhuti_error_SubhutiErrorTypes | null = null as any;
  __qin_field_description: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) {
      const description: any = __qin_args[0];
      super();
      this.__qin_constructor_com_subhuti_error_SubhutiErrorTypes_1_0(description);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiErrorTypes/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_error_SubhutiErrorTypes_1_0(description: string): void {
    this.__qin_field_description = null;
    this.__qin_field_description = description;
  }
  getDescription(): any {
    return this.__qin_field_description;
  }
  toString(): any {
    return this.__qin_field_description;
  }
}
const SubhutiErrorTypes = com_subhuti_error_SubhutiErrorTypes;
com_subhuti_error_SubhutiErrorTypes.__qin_field_TOKEN_MISMATCH = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Token mismatch"), "TOKEN_MISMATCH", 0);
com_subhuti_error_SubhutiErrorTypes.__qin_field_UNEXPECTED_EOF = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Unexpected end of file"), "UNEXPECTED_EOF", 1);
com_subhuti_error_SubhutiErrorTypes.__qin_field_LEFT_RECURSION = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Left recursion detected"), "LEFT_RECURSION", 2);
com_subhuti_error_SubhutiErrorTypes.__qin_field_LOOP_DETECTED = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Infinite loop detected"), "LOOP_DETECTED", 3);
com_subhuti_error_SubhutiErrorTypes.__qin_field_OR_BRANCH_SHADOWING = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Or branch shadowing"), "OR_BRANCH_SHADOWING", 4);
com_subhuti_error_SubhutiErrorTypes.__qin_field_RULE_NOT_FOUND = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Rule not found"), "RULE_NOT_FOUND", 5);
com_subhuti_error_SubhutiErrorTypes.__qin_field_INVALID_INPUT = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Invalid input"), "INVALID_INPUT", 6);
com_subhuti_error_SubhutiErrorTypes.__qin_field_SYNTAX_ERROR = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Syntax error"), "SYNTAX_ERROR", 7);
com_subhuti_error_SubhutiErrorTypes.__qin_field_INTERNAL_ERROR = __qin_init_enum_value(new com_subhuti_error_SubhutiErrorTypes("Internal parser error"), "INTERNAL_ERROR", 8);

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m52_e_com_subhuti_error_SubhutiErrorTypes = __qin_export_init__(__qesm_m52_e_com_subhuti_error_SubhutiErrorTypes, com_subhuti_error_SubhutiErrorTypes);