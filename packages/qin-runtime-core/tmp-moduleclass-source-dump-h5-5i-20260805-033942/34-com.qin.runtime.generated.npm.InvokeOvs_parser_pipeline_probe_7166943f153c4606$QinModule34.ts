// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\parser\ParseRecordNode.ts
// moduleIndex: 34
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule34
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m22_e_com_subhuti_struct_SubhutiMatchToken = __qin_global__("__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken");
const __qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder = __qin_global__("__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder");
const __qesm_m34_e_com_subhuti_parser_ParseRecordNode = __qin_global__("__qesm_m34_e_com_subhuti_parser_ParseRecordNode");
const com_subhuti_struct_SubhutiMatchToken = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken);
const SubhutiMatchToken = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken);
const com_subhuti_struct_SubhutiMatchToken$Builder = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_subhuti_parser_ParseRecordNode {
  __qin_field_name: string | null = null as any;
  __qin_field_children: __QinJavaUtilList<com_subhuti_parser_ParseRecordNode> | null = null as any;
  __qin_field_startTokenIndex: number | null = 0 as any;
  __qin_field_endTokenIndex: number | null = 0 as any;
  __qin_field_token: com_subhuti_struct_SubhutiMatchToken | null = null as any;
  __qin_field_value: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 0 && true) {
      this.__qin_constructor_com_subhuti_parser_ParseRecordNode_0_0();
      return;
    }
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) {
      const name: any = __qin_args[0];
      this.__qin_constructor_com_subhuti_parser_ParseRecordNode_1_1(name);
      return;
    }
    throw new Error("Unsupported Java constructor overload: ParseRecordNode/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_parser_ParseRecordNode_0_0(): void {
    this.__qin_field_name = null;
    this.__qin_field_children = null;
    this.__qin_field_startTokenIndex = 0;
    this.__qin_field_endTokenIndex = 0;
    this.__qin_field_token = null;
    this.__qin_field_value = null;
    this.__qin_field_children = new __QinJavaUtilArrayList();
  }
  __qin_constructor_com_subhuti_parser_ParseRecordNode_1_1(name: string): void {
    this.__qin_field_name = null;
    this.__qin_field_children = null;
    this.__qin_field_startTokenIndex = 0;
    this.__qin_field_endTokenIndex = 0;
    this.__qin_field_token = null;
    this.__qin_field_value = null;
    this.__qin_field_name = name;
    this.__qin_field_children = new __QinJavaUtilArrayList();
  }
  getName(): string {
    return this.__qin_field_name;
  }
  setName(name: string): void {
    this.__qin_field_name = name;
    return null;
  }
  getChildren(): __QinJavaUtilList<com_subhuti_parser_ParseRecordNode> {
    return this.__qin_field_children;
  }
  setChildren(children: __QinJavaUtilList<com_subhuti_parser_ParseRecordNode>): void {
    this.__qin_field_children = children;
    return null;
  }
  getStartTokenIndex(): number {
    return this.__qin_field_startTokenIndex;
  }
  setStartTokenIndex(startTokenIndex: number): void {
    this.__qin_field_startTokenIndex = startTokenIndex;
    return null;
  }
  getEndTokenIndex(): number {
    return this.__qin_field_endTokenIndex;
  }
  setEndTokenIndex(endTokenIndex: number): void {
    this.__qin_field_endTokenIndex = endTokenIndex;
    return null;
  }
  getToken(): com_subhuti_struct_SubhutiMatchToken {
    return this.__qin_field_token;
  }
  setToken(token: com_subhuti_struct_SubhutiMatchToken): void {
    this.__qin_field_token = token;
    return null;
  }
  getValue(): string {
    return this.__qin_field_value;
  }
  setValue(value: string): void {
    this.__qin_field_value = value;
    return null;
  }
}
const ParseRecordNode = com_subhuti_parser_ParseRecordNode;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m34_e_com_subhuti_parser_ParseRecordNode = __qin_export_init__(__qesm_m34_e_com_subhuti_parser_ParseRecordNode, com_subhuti_parser_ParseRecordNode);