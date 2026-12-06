// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\error\ErrorPosition.ts
// moduleIndex: 53
// className: com.qin.runtime.generated.npm.InvokeCsstsCompilerProbe$QinModule53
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
const __qesm_m53_e_com_subhuti_error_ErrorPosition = __qin_global__("__qesm_m53_e_com_subhuti_error_ErrorPosition");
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
class com_subhuti_error_ErrorPosition {
  __qin_field_tokenIndex: number | null = null as any;
  __qin_field_line: number | null = null as any;
  __qin_field_column: number | null = null as any;
  __qin_field_offset: number | null = null as any;
  __qin_field_sourceLine: string | null = null as any;
  __qin_field_ruleStackDepth: number | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 6 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "number" && typeof __qin_args[2] === "number" && typeof __qin_args[3] === "number" && (__qin_args[4] === null || typeof __qin_args[4] === "string") && typeof __qin_args[5] === "number") {
      const tokenIndex: any = __qin_args[0];
      const line: any = __qin_args[1];
      const column: any = __qin_args[2];
      const offset: any = __qin_args[3];
      const sourceLine: any = __qin_args[4];
      const ruleStackDepth: any = __qin_args[5];
      this.__qin_constructor_com_subhuti_error_ErrorPosition_6_0(tokenIndex, line, column, offset, sourceLine, ruleStackDepth);
      return;
    }
    throw new Error("Unsupported Java constructor overload: ErrorPosition/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_error_ErrorPosition_6_0(tokenIndex: number, line: number, column: number, offset: number, sourceLine: string, ruleStackDepth: number): void {
    this.__qin_field_tokenIndex = null;
    this.__qin_field_line = null;
    this.__qin_field_column = null;
    this.__qin_field_offset = null;
    this.__qin_field_sourceLine = null;
    this.__qin_field_ruleStackDepth = null;
    (() => {
      this.__qin_field_tokenIndex = tokenIndex;
      this.__qin_field_line = line;
      this.__qin_field_column = column;
      this.__qin_field_offset = offset;
      this.__qin_field_sourceLine = sourceLine;
      this.__qin_field_ruleStackDepth = ruleStackDepth;
      return null;
    })();
  }
  static of(tokenIndex: number, line: number, column: number): any {
    return new com_subhuti_error_ErrorPosition(tokenIndex, line, column, __qin_binary__("-", 0.0, 1.0), null, 0.0);
  }
  static full(tokenIndex: number, line: number, column: number, offset: number, sourceLine: string, ruleStackDepth: number): any {
    return new com_subhuti_error_ErrorPosition(tokenIndex, line, column, offset, sourceLine, ruleStackDepth);
  }
  format(): any {
    if (__qin_binary__("!=", this.__qin_field_sourceLine, null)) {
      return __QinJavaLangString.format("line %d, column %d (token #%d)", this.__qin_field_line, this.__qin_field_column, this.__qin_field_tokenIndex);
    }
    return __QinJavaLangString.format("line %d, column %d", this.__qin_field_line, this.__qin_field_column);
  }
  tokenIndex(): any {
    return this.__qin_field_tokenIndex;
  }
  line(): any {
    return this.__qin_field_line;
  }
  column(): any {
    return this.__qin_field_column;
  }
  offset(): any {
    return this.__qin_field_offset;
  }
  sourceLine(): any {
    return this.__qin_field_sourceLine;
  }
  ruleStackDepth(): any {
    return this.__qin_field_ruleStackDepth;
  }
  equals(other) {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_subhuti_error_ErrorPosition)) return false;
    return __qin_java_values_equal__(this.__qin_field_tokenIndex, other.__qin_field_tokenIndex)
      && __qin_java_values_equal__(this.__qin_field_line, other.__qin_field_line)
      && __qin_java_values_equal__(this.__qin_field_column, other.__qin_field_column)
      && __qin_java_values_equal__(this.__qin_field_offset, other.__qin_field_offset)
      && __qin_java_values_equal__(this.__qin_field_sourceLine, other.__qin_field_sourceLine)
      && __qin_java_values_equal__(this.__qin_field_ruleStackDepth, other.__qin_field_ruleStackDepth);
  }
  hashCode() {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_tokenIndex);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_line);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_column);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_offset);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_sourceLine);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_ruleStackDepth);
    return result;
  }
  toString() {
    return ["ErrorPosition[", "tokenIndex=", this.__qin_field_tokenIndex, ", ", "line=", this.__qin_field_line, ", ", "column=", this.__qin_field_column, ", ", "offset=", this.__qin_field_offset, ", ", "sourceLine=", this.__qin_field_sourceLine, ", ", "ruleStackDepth=", this.__qin_field_ruleStackDepth, "]"].join("");
  }
}
const ErrorPosition = com_subhuti_error_ErrorPosition;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m53_e_com_subhuti_error_ErrorPosition = __qin_export_init__(__qesm_m53_e_com_subhuti_error_ErrorPosition, com_subhuti_error_ErrorPosition);