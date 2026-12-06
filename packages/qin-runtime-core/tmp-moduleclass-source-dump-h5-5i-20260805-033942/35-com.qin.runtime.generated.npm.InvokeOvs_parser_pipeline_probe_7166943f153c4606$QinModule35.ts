// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\cache\SubhutiPackratCacheResult.ts
// moduleIndex: 35
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule35
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m34_e_com_subhuti_parser_ParseRecordNode = __qin_global__("__qesm_m34_e_com_subhuti_parser_ParseRecordNode");
const __qesm_m35_e_com_subhuti_cache_SubhutiPackratCacheResult = __qin_global__("__qesm_m35_e_com_subhuti_cache_SubhutiPackratCacheResult");
const com_subhuti_parser_ParseRecordNode = __qin_export_get__(__qesm_m34_e_com_subhuti_parser_ParseRecordNode);
const ParseRecordNode = __qin_export_get__(__qesm_m34_e_com_subhuti_parser_ParseRecordNode);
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
class com_subhuti_cache_SubhutiPackratCacheResult {
  __qin_field_endTokenIndex: number | null = 0 as any;
  __qin_field_cst: any = null as any;
  __qin_field_parseSuccess: boolean | null = false as any;
  __qin_field_recordNode: com_subhuti_parser_ParseRecordNode | null = null as any;
  __qin_field_parsedTokens: __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken> | null = null as any;
  __qin_field_endCodeIndex: number | null = 0 as any;
  __qin_field_endLine: number | null = 0 as any;
  __qin_field_endColumn: number | null = 0 as any;
  __qin_field_lastTokenName: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 5 && typeof __qin_args[0] === "number" && (__qin_args[1] === null || typeof __qin_args[1] !== "undefined") && typeof __qin_args[2] === "boolean" && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_subhuti_parser_ParseRecordNode)) && (__qin_args[4] === null || Array.isArray(__qin_args[4]) || __qin_instanceof__(__qin_args[4], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[4], __QinJavaUtilUnmodifiableList))) {
      const endTokenIndex: any = __qin_args[0];
      const cst: any = __qin_args[1];
      const parseSuccess: any = __qin_args[2];
      const recordNode: any = __qin_args[3];
      const parsedTokens: any = __qin_args[4];
      this.__qin_constructor_com_subhuti_cache_SubhutiPackratCacheResult_5_0(endTokenIndex, cst, parseSuccess, recordNode, parsedTokens);
      return;
    }
    if (__qin_args.length === 9 && typeof __qin_args[0] === "number" && (__qin_args[1] === null || typeof __qin_args[1] !== "undefined") && typeof __qin_args[2] === "boolean" && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_subhuti_parser_ParseRecordNode)) && (__qin_args[4] === null || Array.isArray(__qin_args[4]) || __qin_instanceof__(__qin_args[4], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[4], __QinJavaUtilUnmodifiableList)) && typeof __qin_args[5] === "number" && typeof __qin_args[6] === "number" && typeof __qin_args[7] === "number" && (__qin_args[8] === null || typeof __qin_args[8] === "string")) {
      const endTokenIndex: any = __qin_args[0];
      const cst: any = __qin_args[1];
      const parseSuccess: any = __qin_args[2];
      const recordNode: any = __qin_args[3];
      const parsedTokens: any = __qin_args[4];
      const endCodeIndex: any = __qin_args[5];
      const endLine: any = __qin_args[6];
      const endColumn: any = __qin_args[7];
      const lastTokenName: any = __qin_args[8];
      this.__qin_constructor_com_subhuti_cache_SubhutiPackratCacheResult_9_1(endTokenIndex, cst, parseSuccess, recordNode, parsedTokens, endCodeIndex, endLine, endColumn, lastTokenName);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiPackratCacheResult/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_cache_SubhutiPackratCacheResult_5_0(endTokenIndex: number, cst: any, parseSuccess: boolean, recordNode: com_subhuti_parser_ParseRecordNode, parsedTokens: __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken>): void {
    ((...__qin_delegate_args) => { if (__qin_delegate_args.length === 9 && typeof __qin_delegate_args[0] === "number" && (__qin_delegate_args[1] === null || typeof __qin_delegate_args[1] !== "undefined") && typeof __qin_delegate_args[2] === "boolean" && (__qin_delegate_args[3] === null || __qin_instanceof__(__qin_delegate_args[3], com_subhuti_parser_ParseRecordNode)) && (__qin_delegate_args[4] === null || Array.isArray(__qin_delegate_args[4]) || __qin_instanceof__(__qin_delegate_args[4], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_delegate_args[4], __QinJavaUtilUnmodifiableList)) && typeof __qin_delegate_args[5] === "number" && typeof __qin_delegate_args[6] === "number" && typeof __qin_delegate_args[7] === "number" && (__qin_delegate_args[8] === null || typeof __qin_delegate_args[8] === "string")) { return this.__qin_constructor_com_subhuti_cache_SubhutiPackratCacheResult_9_1(...__qin_delegate_args); } throw new Error("Unsupported Java constructor delegation: SubhutiPackratCacheResult/" + __qin_delegate_args.length); })(endTokenIndex, cst, parseSuccess, recordNode, parsedTokens, __qin_binary__("-", 0.0, 1.0), __qin_binary__("-", 0.0, 1.0), __qin_binary__("-", 0.0, 1.0), null);
  }
  __qin_constructor_com_subhuti_cache_SubhutiPackratCacheResult_9_1(endTokenIndex: number, cst: any, parseSuccess: boolean, recordNode: com_subhuti_parser_ParseRecordNode, parsedTokens: __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken>, endCodeIndex: number, endLine: number, endColumn: number, lastTokenName: string): void {
    this.__qin_field_endTokenIndex = 0;
    this.__qin_field_cst = null;
    this.__qin_field_parseSuccess = false;
    this.__qin_field_recordNode = null;
    this.__qin_field_parsedTokens = null;
    this.__qin_field_endCodeIndex = 0;
    this.__qin_field_endLine = 0;
    this.__qin_field_endColumn = 0;
    this.__qin_field_lastTokenName = null;
    this.__qin_field_endTokenIndex = endTokenIndex;
    this.__qin_field_cst = cst;
    this.__qin_field_parseSuccess = parseSuccess;
    this.__qin_field_recordNode = recordNode;
    this.__qin_field_parsedTokens = parsedTokens;
    this.__qin_field_endCodeIndex = endCodeIndex;
    this.__qin_field_endLine = endLine;
    this.__qin_field_endColumn = endColumn;
    this.__qin_field_lastTokenName = lastTokenName;
  }
  getEndTokenIndex(): number {
    return this.__qin_field_endTokenIndex;
  }
  getCst(): any {
    return this.__qin_field_cst;
  }
  isParseSuccess(): boolean {
    return this.__qin_field_parseSuccess;
  }
  getRecordNode(): com_subhuti_parser_ParseRecordNode {
    return this.__qin_field_recordNode;
  }
  getParsedTokens(): __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken> {
    return this.__qin_field_parsedTokens;
  }
  getEndCodeIndex(): number {
    return this.__qin_field_endCodeIndex;
  }
  getEndLine(): number {
    return this.__qin_field_endLine;
  }
  getEndColumn(): number {
    return this.__qin_field_endColumn;
  }
  getLastTokenName(): string {
    return this.__qin_field_lastTokenName;
  }
}
const SubhutiPackratCacheResult = com_subhuti_cache_SubhutiPackratCacheResult;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m35_e_com_subhuti_cache_SubhutiPackratCacheResult = __qin_export_init__(__qesm_m35_e_com_subhuti_cache_SubhutiPackratCacheResult, com_subhuti_cache_SubhutiPackratCacheResult);