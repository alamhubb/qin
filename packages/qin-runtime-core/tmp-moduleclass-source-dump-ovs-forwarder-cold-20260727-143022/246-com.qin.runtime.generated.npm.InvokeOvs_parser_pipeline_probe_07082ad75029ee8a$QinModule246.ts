// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\slime\ast\nodes\expressions\TaggedTemplateExpression.ts
// moduleIndex: 246
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule246
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_java_implements = __qin_global__("__qesm_m1_e___qin_java_implements");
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
const __qesm_m193_e_com_slime_ast_AstNodeType = __qin_global__("__qesm_m193_e_com_slime_ast_AstNodeType");
const __qesm_m195_e_com_slime_ast_SourceLocation = __qin_global__("__qesm_m195_e_com_slime_ast_SourceLocation");
const __qesm_m206_e_com_slime_ast_Expression = __qin_global__("__qesm_m206_e_com_slime_ast_Expression");
const __qesm_m245_e_com_slime_ast_nodes_expressions_TemplateLiteral = __qin_global__("__qesm_m245_e_com_slime_ast_nodes_expressions_TemplateLiteral");
const __qesm_m246_e_com_slime_ast_nodes_expressions_TaggedTemplateExpression = __qin_global__("__qesm_m246_e_com_slime_ast_nodes_expressions_TaggedTemplateExpression");
const com_slime_ast_Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
const com_slime_ast_nodes_expressions_TemplateLiteral = __qin_export_get__(__qesm_m245_e_com_slime_ast_nodes_expressions_TemplateLiteral);
const TemplateLiteral = __qin_export_get__(__qesm_m245_e_com_slime_ast_nodes_expressions_TemplateLiteral);
const com_slime_ast_SourceLocation = __qin_export_get__(__qesm_m195_e_com_slime_ast_SourceLocation);
const SourceLocation = __qin_export_get__(__qesm_m195_e_com_slime_ast_SourceLocation);
const com_slime_ast_AstNodeType = __qin_export_get__(__qesm_m193_e_com_slime_ast_AstNodeType);
const AstNodeType = __qin_export_get__(__qesm_m193_e_com_slime_ast_AstNodeType);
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
const __qin_java_implements = __qin_export_get__(__qesm_m1_e___qin_java_implements);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_ast_nodes_expressions_TaggedTemplateExpression {
  __qin_field_tag: com_slime_ast_Expression | null = null as any;
  __qin_field_quasi: com_slime_ast_nodes_expressions_TemplateLiteral | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 3 && (__qin_args[0] === null || __qin_java_implements(__qin_args[0], "com.slime.ast.Expression")) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_slime_ast_nodes_expressions_TemplateLiteral) || __qin_args[1].__qinJavaRecordClass === com_slime_ast_nodes_expressions_TemplateLiteral.__qinJavaRecordClass) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SourceLocation) || __qin_args[2].__qinJavaRecordClass === com_slime_ast_SourceLocation.__qinJavaRecordClass)) {
      const tag: any = __qin_args[0];
      const quasi: any = __qin_args[1];
      const location: any = __qin_args[2];
      this.__qin_constructor_com_slime_ast_nodes_expressions_TaggedTemplateExpression_3_0(tag, quasi, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: TaggedTemplateExpression/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_expressions_TaggedTemplateExpression_3_0(tag: com_slime_ast_Expression, quasi: com_slime_ast_nodes_expressions_TemplateLiteral, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_tag = null;
    this.__qin_field_quasi = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_tag = tag;
      this.__qin_field_quasi = quasi;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): any {
    return com_slime_ast_AstNodeType.__qin_field_TAGGED_TEMPLATE_EXPRESSION;
  }
  tag(): any {
    return this.__qin_field_tag;
  }
  quasi(): any {
    return this.__qin_field_quasi;
  }
  location(): any {
    return this.__qin_field_location;
  }
  equals(other) {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_expressions_TaggedTemplateExpression)) return false;
    return __qin_java_values_equal__(this.__qin_field_tag, other.__qin_field_tag)
      && __qin_java_values_equal__(this.__qin_field_quasi, other.__qin_field_quasi)
      && __qin_java_values_equal__(this.__qin_field_location, other.__qin_field_location);
  }
  hashCode() {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_tag);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_quasi);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString() {
    return ["TaggedTemplateExpression[", "tag=", this.__qin_field_tag, ", ", "quasi=", this.__qin_field_quasi, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_expressions_TaggedTemplateExpression.__qin_java_interfaces = ["com.slime.ast.Expression", "com.slime.ast.AstNode"];
const TaggedTemplateExpression = com_slime_ast_nodes_expressions_TaggedTemplateExpression;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m246_e_com_slime_ast_nodes_expressions_TaggedTemplateExpression = __qin_export_init__(__qesm_m246_e_com_slime_ast_nodes_expressions_TaggedTemplateExpression, com_slime_ast_nodes_expressions_TaggedTemplateExpression);