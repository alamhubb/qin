// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\expressions\TemplateLiteral.ts
// moduleIndex: 231
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule231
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
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m179_e_com_slime_ast_AstNodeType = __qin_global__("__qesm_m179_e_com_slime_ast_AstNodeType");
const __qesm_m181_e_com_slime_ast_SourceLocation = __qin_global__("__qesm_m181_e_com_slime_ast_SourceLocation");
const __qesm_m230_e_com_slime_ast_nodes_misc_TemplateElement = __qin_global__("__qesm_m230_e_com_slime_ast_nodes_misc_TemplateElement");
const __qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral = __qin_global__("__qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral");
const com_slime_ast_nodes_misc_TemplateElement = __qin_export_get__(__qesm_m230_e_com_slime_ast_nodes_misc_TemplateElement);
const TemplateElement = __qin_export_get__(__qesm_m230_e_com_slime_ast_nodes_misc_TemplateElement);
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
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_ast_nodes_expressions_TemplateLiteral {
  __qin_field_quasis: __QinJavaUtilList<com_slime_ast_nodes_misc_TemplateElement> | null = null as any;
  __qin_field_expressions: __QinJavaUtilList<com_slime_ast_Expression> | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 3 && (__qin_args[0] === null || Array.isArray(__qin_args[0]) || __qin_instanceof__(__qin_args[0], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[0], __QinJavaUtilUnmodifiableList)) && (__qin_args[1] === null || Array.isArray(__qin_args[1]) || __qin_instanceof__(__qin_args[1], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[1], __QinJavaUtilUnmodifiableList)) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SourceLocation))) {
      const quasis: any = __qin_args[0];
      const expressions: any = __qin_args[1];
      const location: any = __qin_args[2];
      this.__qin_constructor_com_slime_ast_nodes_expressions_TemplateLiteral_3_0(quasis, expressions, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: TemplateLiteral/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_expressions_TemplateLiteral_3_0(quasis: __QinJavaUtilList<com_slime_ast_nodes_misc_TemplateElement>, expressions: __QinJavaUtilList<com_slime_ast_Expression>, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_quasis = null;
    this.__qin_field_expressions = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_quasis = quasis;
      this.__qin_field_expressions = expressions;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_TEMPLATE_LITERAL;
  }
  quasis(): __QinJavaUtilList<com_slime_ast_nodes_misc_TemplateElement> {
    return this.__qin_field_quasis;
  }
  expressions(): __QinJavaUtilList<com_slime_ast_Expression> {
    return this.__qin_field_expressions;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_expressions_TemplateLiteral)) return false;
    const __qin_record_other: com_slime_ast_nodes_expressions_TemplateLiteral = other;
    return __qin_java_values_equal__(this.__qin_field_quasis, __qin_record_other.__qin_field_quasis)
      && __qin_java_values_equal__(this.__qin_field_expressions, __qin_record_other.__qin_field_expressions)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_quasis);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_expressions);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["TemplateLiteral[", "quasis=", this.__qin_field_quasis, ", ", "expressions=", this.__qin_field_expressions, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_expressions_TemplateLiteral.__qin_java_interfaces = ["com.slime.ast.Expression", "com.slime.ast.AstNode"];
const TemplateLiteral = com_slime_ast_nodes_expressions_TemplateLiteral;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral = __qin_export_init__(__qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral, com_slime_ast_nodes_expressions_TemplateLiteral);