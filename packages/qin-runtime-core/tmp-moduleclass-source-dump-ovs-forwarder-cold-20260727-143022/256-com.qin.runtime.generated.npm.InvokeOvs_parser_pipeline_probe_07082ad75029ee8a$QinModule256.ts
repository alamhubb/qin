// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\slime\ast\nodes\expressions\NewExpression.ts
// moduleIndex: 256
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule256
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
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m193_e_com_slime_ast_AstNodeType = __qin_global__("__qesm_m193_e_com_slime_ast_AstNodeType");
const __qesm_m195_e_com_slime_ast_SourceLocation = __qin_global__("__qesm_m195_e_com_slime_ast_SourceLocation");
const __qesm_m206_e_com_slime_ast_Expression = __qin_global__("__qesm_m206_e_com_slime_ast_Expression");
const __qesm_m256_e_com_slime_ast_nodes_expressions_NewExpression = __qin_global__("__qesm_m256_e_com_slime_ast_nodes_expressions_NewExpression");
const com_slime_ast_Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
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
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_ast_nodes_expressions_NewExpression {
  __qin_field_callee: com_slime_ast_Expression | null = null as any;
  __qin_field___qin_arguments: any = null as any;
  __qin_field_hasArguments: boolean | null = false as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 4 && (__qin_args[0] === null || __qin_java_implements(__qin_args[0], "com.slime.ast.Expression")) && (__qin_args[1] === null || Array.isArray(__qin_args[1]) || __qin_args[1] instanceof __QinJavaUtilArrayList || __qin_args[1] instanceof __QinJavaUtilUnmodifiableList) && typeof __qin_args[2] === "boolean" && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_slime_ast_SourceLocation) || __qin_args[3].__qinJavaRecordClass === com_slime_ast_SourceLocation.__qinJavaRecordClass)) {
      const callee: any = __qin_args[0];
      const __qin_arguments: any = __qin_args[1];
      const hasArguments: any = __qin_args[2];
      const location: any = __qin_args[3];
      this.__qin_constructor_com_slime_ast_nodes_expressions_NewExpression_4_0(callee, __qin_arguments, hasArguments, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: NewExpression/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_expressions_NewExpression_4_0(callee: com_slime_ast_Expression, __qin_arguments: any, hasArguments: boolean, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_callee = null;
    this.__qin_field___qin_arguments = null;
    this.__qin_field_hasArguments = false;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_callee = callee;
      this.__qin_field___qin_arguments = __qin_arguments;
      this.__qin_field_hasArguments = hasArguments;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): any {
    return com_slime_ast_AstNodeType.__qin_field_NEW_EXPRESSION;
  }
  callee(): any {
    return this.__qin_field_callee;
  }
  __qin_arguments(): any {
    return this.__qin_field___qin_arguments;
  }
  hasArguments(): any {
    return this.__qin_field_hasArguments;
  }
  location(): any {
    return this.__qin_field_location;
  }
  equals(other) {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_expressions_NewExpression)) return false;
    return __qin_java_values_equal__(this.__qin_field_callee, other.__qin_field_callee)
      && __qin_java_values_equal__(this.__qin_field___qin_arguments, other.__qin_field___qin_arguments)
      && __qin_java_values_equal__(this.__qin_field_hasArguments, other.__qin_field_hasArguments)
      && __qin_java_values_equal__(this.__qin_field_location, other.__qin_field_location);
  }
  hashCode() {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_callee);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field___qin_arguments);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_hasArguments);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString() {
    return ["NewExpression[", "callee=", this.__qin_field_callee, ", ", "arguments=", this.__qin_field___qin_arguments, ", ", "hasArguments=", this.__qin_field_hasArguments, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_expressions_NewExpression.__qin_java_interfaces = ["com.slime.ast.Expression", "com.slime.ast.AstNode"];
const NewExpression = com_slime_ast_nodes_expressions_NewExpression;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m256_e_com_slime_ast_nodes_expressions_NewExpression = __qin_export_init__(__qesm_m256_e_com_slime_ast_nodes_expressions_NewExpression, com_slime_ast_nodes_expressions_NewExpression);