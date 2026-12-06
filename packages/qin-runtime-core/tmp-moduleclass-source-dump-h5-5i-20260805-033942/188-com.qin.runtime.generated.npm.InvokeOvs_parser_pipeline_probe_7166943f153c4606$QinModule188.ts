// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\expressions\Literal.ts
// moduleIndex: 188
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule188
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
const __qesm_m18_e___QinJavaUtilRegexPattern = __qin_global__("__qesm_m18_e___QinJavaUtilRegexPattern");
const __qesm_m179_e_com_slime_ast_AstNodeType = __qin_global__("__qesm_m179_e_com_slime_ast_AstNodeType");
const __qesm_m181_e_com_slime_ast_SourceLocation = __qin_global__("__qesm_m181_e_com_slime_ast_SourceLocation");
const __qesm_m188_e_com_slime_ast_nodes_expressions_Literal = __qin_global__("__qesm_m188_e_com_slime_ast_nodes_expressions_Literal");
const __qesm_m188_e_com_slime_ast_nodes_expressions_Literal$BigintValue = __qin_global__("__qesm_m188_e_com_slime_ast_nodes_expressions_Literal$BigintValue");
const com_slime_ast_SourceLocation = __qin_export_get__(__qesm_m181_e_com_slime_ast_SourceLocation);
const SourceLocation = __qin_export_get__(__qesm_m181_e_com_slime_ast_SourceLocation);
const com_slime_ast_AstNodeType = __qin_export_get__(__qesm_m179_e_com_slime_ast_AstNodeType);
const AstNodeType = __qin_export_get__(__qesm_m179_e_com_slime_ast_AstNodeType);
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
const __QinJavaUtilRegexPattern = __qin_export_get__(__qesm_m18_e___QinJavaUtilRegexPattern);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_ast_nodes_expressions_Literal {
  __qin_field_value: any = null as any;
  __qin_field_raw: string | null = null as any;
  __qin_field_regex: __QinJavaUtilRegexPattern | null = null as any;
  __qin_field_bigint: com_slime_ast_nodes_expressions_Literal$BigintValue | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 5 && (__qin_args[0] === null || typeof __qin_args[0] !== "undefined") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], __QinJavaUtilRegexPattern)) && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_slime_ast_nodes_expressions_Literal$BigintValue)) && (__qin_args[4] === null || __qin_instanceof__(__qin_args[4], com_slime_ast_SourceLocation))) {
      const value: any = __qin_args[0];
      const raw: any = __qin_args[1];
      const regex: any = __qin_args[2];
      const bigint: any = __qin_args[3];
      const location: any = __qin_args[4];
      this.__qin_constructor_com_slime_ast_nodes_expressions_Literal_5_0(value, raw, regex, bigint, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: Literal/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_expressions_Literal_5_0(value: any, raw: string, regex: __QinJavaUtilRegexPattern, bigint: com_slime_ast_nodes_expressions_Literal$BigintValue, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_value = null;
    this.__qin_field_raw = null;
    this.__qin_field_regex = null;
    this.__qin_field_bigint = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_value = value;
      this.__qin_field_raw = raw;
      this.__qin_field_regex = regex;
      this.__qin_field_bigint = bigint;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_LITERAL;
  }
  static string(value: string, loc: com_slime_ast_SourceLocation): com_slime_ast_nodes_expressions_Literal {
    return new com_slime_ast_nodes_expressions_Literal(value, ("\"" + value + "\""), null, null, loc);
  }
  static number(value: number, loc: com_slime_ast_SourceLocation): com_slime_ast_nodes_expressions_Literal {
    return new com_slime_ast_nodes_expressions_Literal(value, __QinJavaLangString.valueOf(value), null, null, loc);
  }
  static bool(value: boolean, loc: com_slime_ast_SourceLocation): com_slime_ast_nodes_expressions_Literal {
    return new com_slime_ast_nodes_expressions_Literal(value, __QinJavaLangString.valueOf(value), null, null, loc);
  }
  static nullLiteral(loc: com_slime_ast_SourceLocation): com_slime_ast_nodes_expressions_Literal {
    return new com_slime_ast_nodes_expressions_Literal(null, "null", null, null, loc);
  }
  value(): any {
    return this.__qin_field_value;
  }
  raw(): string {
    return this.__qin_field_raw;
  }
  regex(): __QinJavaUtilRegexPattern {
    return this.__qin_field_regex;
  }
  bigint(): com_slime_ast_nodes_expressions_Literal$BigintValue {
    return this.__qin_field_bigint;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_expressions_Literal)) return false;
    const __qin_record_other: com_slime_ast_nodes_expressions_Literal = other;
    return __qin_java_values_equal__(this.__qin_field_value, __qin_record_other.__qin_field_value)
      && __qin_java_values_equal__(this.__qin_field_raw, __qin_record_other.__qin_field_raw)
      && __qin_java_values_equal__(this.__qin_field_regex, __qin_record_other.__qin_field_regex)
      && __qin_java_values_equal__(this.__qin_field_bigint, __qin_record_other.__qin_field_bigint)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_value);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_raw);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_regex);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_bigint);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["Literal[", "value=", this.__qin_field_value, ", ", "raw=", this.__qin_field_raw, ", ", "regex=", this.__qin_field_regex, ", ", "bigint=", this.__qin_field_bigint, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_expressions_Literal.__qin_java_interfaces = ["com.slime.ast.Expression", "com.slime.ast.AstNode"];
const Literal = com_slime_ast_nodes_expressions_Literal;
class com_slime_ast_nodes_expressions_Literal$BigintValue {
  __qin_field_value: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) {
      const value: any = __qin_args[0];
      this.__qin_constructor_com_slime_ast_nodes_expressions_Literal$BigintValue_1_0(value);
      return;
    }
    throw new Error("Unsupported Java constructor overload: Literal$BigintValue/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_expressions_Literal$BigintValue_1_0(value: string): void {
    this.__qin_field_value = null;
    (() => {
      this.__qin_field_value = value;
      return null;
    })();
  }
  value(): string {
    return this.__qin_field_value;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_expressions_Literal$BigintValue)) return false;
    const __qin_record_other: com_slime_ast_nodes_expressions_Literal$BigintValue = other;
    return __qin_java_values_equal__(this.__qin_field_value, __qin_record_other.__qin_field_value);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_value);
    return result;
  }
  toString(): string {
    return ["Literal$BigintValue[", "value=", this.__qin_field_value, "]"].join("");
  }
}
const Literal$BigintValue = com_slime_ast_nodes_expressions_Literal$BigintValue;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m188_e_com_slime_ast_nodes_expressions_Literal = __qin_export_init__(__qesm_m188_e_com_slime_ast_nodes_expressions_Literal, com_slime_ast_nodes_expressions_Literal);
const __qesm_init___qesm_m188_e_com_slime_ast_nodes_expressions_Literal$BigintValue = __qin_export_init__(__qesm_m188_e_com_slime_ast_nodes_expressions_Literal$BigintValue, com_slime_ast_nodes_expressions_Literal$BigintValue);