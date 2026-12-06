// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\struct\LexerMode.ts
// moduleIndex: 20
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule20
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilObjects = __qin_global__("__qesm_m15_e___QinJavaUtilObjects");
const __qesm_m20_e_com_subhuti_struct_LexerMode = __qin_global__("__qesm_m20_e_com_subhuti_struct_LexerMode");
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
class com_subhuti_struct_LexerMode {
  __qin_field_name: string | null = null as any;
  __qin_field_hashCode: number | null = 0 as any;
  static __qin_field_DEFAULT_MODE: com_subhuti_struct_LexerMode | null = null as any;
  static __qin_field_TEMPLATE_TAIL: com_subhuti_struct_LexerMode | null = null as any;
  static __qin_field_REGEXP: com_subhuti_struct_LexerMode | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) {
      const name: any = __qin_args[0];
      this.__qin_constructor_com_subhuti_struct_LexerMode_1_0(name);
      return;
    }
    throw new Error("Unsupported Java constructor overload: LexerMode/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_struct_LexerMode_1_0(name: string): void {
    this.__qin_field_name = null;
    this.__qin_field_hashCode = 0;
    this.__qin_field_name = (__qin_binary__("!=", name, null) ? name : "");
    this.__qin_field_hashCode = __qin_binary__("+", 31.0, __QinJavaLangString.hashCode(this.__qin_field_name));
  }
  static create(name: string): com_subhuti_struct_LexerMode {
    return new com_subhuti_struct_LexerMode(name);
  }
  getName(): string {
    return this.__qin_field_name;
  }
  isDefault(): boolean {
    return __QinJavaLangString.isEmpty(this.__qin_field_name);
  }
  equals(obj: any): boolean {
    if (__qin_binary__("==", this, obj)) {
      return true;
    }
    if ((__qin_binary__("==", obj, null) || __qin_binary__("!=", this.getClass(), obj.getClass()))) {
      return false;
    }
    let other: com_subhuti_struct_LexerMode = (obj as com_subhuti_struct_LexerMode);
    return __QinJavaUtilObjects.equals(this.__qin_field_name, other.__qin_field_name);
  }
  hashCode(): number {
    return this.__qin_field_hashCode;
  }
  toString(): string {
    if (this.isDefault()) {
      return "LexerMode(default)";
    }
    return ("LexerMode(" + this.__qin_field_name + ")");
  }
}
const LexerMode = com_subhuti_struct_LexerMode;
com_subhuti_struct_LexerMode.__qin_field_DEFAULT_MODE = com_subhuti_struct_LexerMode.create("");
com_subhuti_struct_LexerMode.__qin_field_TEMPLATE_TAIL = com_subhuti_struct_LexerMode.create("templateTail");
com_subhuti_struct_LexerMode.__qin_field_REGEXP = com_subhuti_struct_LexerMode.create("regexp");

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m20_e_com_subhuti_struct_LexerMode = __qin_export_init__(__qesm_m20_e_com_subhuti_struct_LexerMode, com_subhuti_struct_LexerMode);