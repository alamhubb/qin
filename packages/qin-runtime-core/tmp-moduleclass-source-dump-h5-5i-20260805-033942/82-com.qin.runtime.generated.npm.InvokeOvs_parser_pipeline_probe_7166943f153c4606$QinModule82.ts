// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\parser\SubhutiBackData.ts
// moduleIndex: 82
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule82
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m12_e___qin_java_string_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_string_hash_code__");
const __qesm_m12_e___qin_java_identity_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_identity_hash_code__");
const __qesm_m12_e___qin_java_value_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_value_hash_code__");
const __qesm_m12_e___qin_java_values_equal__ = __qin_global__("__qesm_m12_e___qin_java_values_equal__");
const __qesm_m12_e___qin_java_hash_key__ = __qin_global__("__qesm_m12_e___qin_java_hash_key__");
const __qesm_m12_e___qin_java_hash_key_equals__ = __qin_global__("__qesm_m12_e___qin_java_hash_key_equals__");
const __qesm_m82_e_com_subhuti_parser_SubhutiBackData = __qin_global__("__qesm_m82_e_com_subhuti_parser_SubhutiBackData");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __qin_java_string_hash_code__ = __qin_export_get__(__qesm_m12_e___qin_java_string_hash_code__);
const __qin_java_identity_hash_code__ = __qin_export_get__(__qesm_m12_e___qin_java_identity_hash_code__);
const __qin_java_value_hash_code__ = __qin_export_get__(__qesm_m12_e___qin_java_value_hash_code__);
const __qin_java_values_equal__ = __qin_export_get__(__qesm_m12_e___qin_java_values_equal__);
const __qin_java_hash_key__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key__);
const __qin_java_hash_key_equals__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key_equals__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_subhuti_parser_SubhutiBackData {
  __qin_field_tokenCursor: number | null = 0 as any;
  __qin_field_codeIndex: number | null = 0 as any;
  __qin_field_codeLine: number | null = 0 as any;
  __qin_field_codeColumn: number | null = 0 as any;
  __qin_field_lastTokenName: string | null = null as any;
  __qin_field_curCstChildrenLength: number | null = 0 as any;
  __qin_field_parsedTokensLength: number | null = 0 as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 7 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "number" && typeof __qin_args[2] === "number" && typeof __qin_args[3] === "number" && (__qin_args[4] === null || typeof __qin_args[4] === "string") && typeof __qin_args[5] === "number" && typeof __qin_args[6] === "number") {
      const tokenCursor: any = __qin_args[0];
      const codeIndex: any = __qin_args[1];
      const codeLine: any = __qin_args[2];
      const codeColumn: any = __qin_args[3];
      const lastTokenName: any = __qin_args[4];
      const curCstChildrenLength: any = __qin_args[5];
      const parsedTokensLength: any = __qin_args[6];
      this.__qin_constructor_com_subhuti_parser_SubhutiBackData_7_0(tokenCursor, codeIndex, codeLine, codeColumn, lastTokenName, curCstChildrenLength, parsedTokensLength);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiBackData/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_parser_SubhutiBackData_7_0(tokenCursor: number, codeIndex: number, codeLine: number, codeColumn: number, lastTokenName: string, curCstChildrenLength: number, parsedTokensLength: number): void {
    this.__qin_field_tokenCursor = 0;
    this.__qin_field_codeIndex = 0;
    this.__qin_field_codeLine = 0;
    this.__qin_field_codeColumn = 0;
    this.__qin_field_lastTokenName = null;
    this.__qin_field_curCstChildrenLength = 0;
    this.__qin_field_parsedTokensLength = 0;
    (() => {
      this.__qin_field_tokenCursor = tokenCursor;
      this.__qin_field_codeIndex = codeIndex;
      this.__qin_field_codeLine = codeLine;
      this.__qin_field_codeColumn = codeColumn;
      this.__qin_field_lastTokenName = lastTokenName;
      this.__qin_field_curCstChildrenLength = curCstChildrenLength;
      this.__qin_field_parsedTokensLength = parsedTokensLength;
      return null;
    })();
  }
  static of(tokenCursor: number, codeIndex: number, codeLine: number, codeColumn: number, lastTokenName: string, curCstChildrenLength: number, parsedTokensLength: number): com_subhuti_parser_SubhutiBackData {
    return new com_subhuti_parser_SubhutiBackData(tokenCursor, codeIndex, codeLine, codeColumn, lastTokenName, curCstChildrenLength, parsedTokensLength);
  }
  tokenCursor(): number {
    return this.__qin_field_tokenCursor;
  }
  codeIndex(): number {
    return this.__qin_field_codeIndex;
  }
  codeLine(): number {
    return this.__qin_field_codeLine;
  }
  codeColumn(): number {
    return this.__qin_field_codeColumn;
  }
  lastTokenName(): string {
    return this.__qin_field_lastTokenName;
  }
  curCstChildrenLength(): number {
    return this.__qin_field_curCstChildrenLength;
  }
  parsedTokensLength(): number {
    return this.__qin_field_parsedTokensLength;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_subhuti_parser_SubhutiBackData)) return false;
    const __qin_record_other: com_subhuti_parser_SubhutiBackData = other;
    return __qin_java_values_equal__(this.__qin_field_tokenCursor, __qin_record_other.__qin_field_tokenCursor)
      && __qin_java_values_equal__(this.__qin_field_codeIndex, __qin_record_other.__qin_field_codeIndex)
      && __qin_java_values_equal__(this.__qin_field_codeLine, __qin_record_other.__qin_field_codeLine)
      && __qin_java_values_equal__(this.__qin_field_codeColumn, __qin_record_other.__qin_field_codeColumn)
      && __qin_java_values_equal__(this.__qin_field_lastTokenName, __qin_record_other.__qin_field_lastTokenName)
      && __qin_java_values_equal__(this.__qin_field_curCstChildrenLength, __qin_record_other.__qin_field_curCstChildrenLength)
      && __qin_java_values_equal__(this.__qin_field_parsedTokensLength, __qin_record_other.__qin_field_parsedTokensLength);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_tokenCursor);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_codeIndex);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_codeLine);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_codeColumn);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_lastTokenName);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_curCstChildrenLength);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_parsedTokensLength);
    return result;
  }
  toString(): string {
    return ["SubhutiBackData[", "tokenCursor=", this.__qin_field_tokenCursor, ", ", "codeIndex=", this.__qin_field_codeIndex, ", ", "codeLine=", this.__qin_field_codeLine, ", ", "codeColumn=", this.__qin_field_codeColumn, ", ", "lastTokenName=", this.__qin_field_lastTokenName, ", ", "curCstChildrenLength=", this.__qin_field_curCstChildrenLength, ", ", "parsedTokensLength=", this.__qin_field_parsedTokensLength, "]"].join("");
  }
}
const SubhutiBackData = com_subhuti_parser_SubhutiBackData;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m82_e_com_subhuti_parser_SubhutiBackData = __qin_export_init__(__qesm_m82_e_com_subhuti_parser_SubhutiBackData, com_subhuti_parser_SubhutiBackData);