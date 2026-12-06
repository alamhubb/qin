// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\typescript\TSKeywordType.ts
// moduleIndex: 257
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule257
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
const __qesm_m179_e_com_slime_ast_AstNodeType = __qin_global__("__qesm_m179_e_com_slime_ast_AstNodeType");
const __qesm_m181_e_com_slime_ast_SourceLocation = __qin_global__("__qesm_m181_e_com_slime_ast_SourceLocation");
const __qesm_m182_e_com_slime_ast_AstNode = __qin_global__("__qesm_m182_e_com_slime_ast_AstNode");
const __qesm_m257_e_com_slime_ast_nodes_typescript_TSKeywordType = __qin_global__("__qesm_m257_e_com_slime_ast_nodes_typescript_TSKeywordType");
const com_slime_ast_AstNode = __qin_export_get__(__qesm_m182_e_com_slime_ast_AstNode);
const AstNode = __qin_export_get__(__qesm_m182_e_com_slime_ast_AstNode);
const com_slime_ast_AstNodeType = __qin_export_get__(__qesm_m179_e_com_slime_ast_AstNodeType);
const AstNodeType = __qin_export_get__(__qesm_m179_e_com_slime_ast_AstNodeType);
const com_slime_ast_SourceLocation = __qin_export_get__(__qesm_m181_e_com_slime_ast_SourceLocation);
const SourceLocation = __qin_export_get__(__qesm_m181_e_com_slime_ast_SourceLocation);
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
class com_slime_ast_nodes_typescript_TSKeywordType {
  __qin_field_keywordType: com_slime_ast_AstNodeType | null = null as any;
  __qin_field_keyword: string | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 3 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_ast_AstNodeType)) && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SourceLocation))) {
      const keywordType: any = __qin_args[0];
      const keyword: any = __qin_args[1];
      const location: any = __qin_args[2];
      this.__qin_constructor_com_slime_ast_nodes_typescript_TSKeywordType_3_0(keywordType, keyword, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: TSKeywordType/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_typescript_TSKeywordType_3_0(keywordType: com_slime_ast_AstNodeType, keyword: string, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_keywordType = null;
    this.__qin_field_keyword = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_keywordType = keywordType;
      this.__qin_field_keyword = keyword;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return this.__qin_field_keywordType;
  }
  keywordType(): com_slime_ast_AstNodeType {
    return this.__qin_field_keywordType;
  }
  keyword(): string {
    return this.__qin_field_keyword;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_typescript_TSKeywordType)) return false;
    const __qin_record_other: com_slime_ast_nodes_typescript_TSKeywordType = other;
    return __qin_java_values_equal__(this.__qin_field_keywordType, __qin_record_other.__qin_field_keywordType)
      && __qin_java_values_equal__(this.__qin_field_keyword, __qin_record_other.__qin_field_keyword)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_keywordType);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_keyword);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["TSKeywordType[", "keywordType=", this.__qin_field_keywordType, ", ", "keyword=", this.__qin_field_keyword, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_typescript_TSKeywordType.__qin_java_interfaces = ["com.slime.ast.AstNode"];
const TSKeywordType = com_slime_ast_nodes_typescript_TSKeywordType;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m257_e_com_slime_ast_nodes_typescript_TSKeywordType = __qin_export_init__(__qesm_m257_e_com_slime_ast_nodes_typescript_TSKeywordType, com_slime_ast_nodes_typescript_TSKeywordType);