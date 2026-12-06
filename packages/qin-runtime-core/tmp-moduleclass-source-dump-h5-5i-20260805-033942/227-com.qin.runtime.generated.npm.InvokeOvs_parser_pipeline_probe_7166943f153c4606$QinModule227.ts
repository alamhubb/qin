// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\statements\WithStatement.ts
// moduleIndex: 227
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule227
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
const __qesm_m179_e_com_slime_ast_AstNodeType = __qin_global__("__qesm_m179_e_com_slime_ast_AstNodeType");
const __qesm_m181_e_com_slime_ast_SourceLocation = __qin_global__("__qesm_m181_e_com_slime_ast_SourceLocation");
const __qesm_m192_e_com_slime_ast_Expression = __qin_global__("__qesm_m192_e_com_slime_ast_Expression");
const __qesm_m210_e_com_slime_ast_Statement = __qin_global__("__qesm_m210_e_com_slime_ast_Statement");
const __qesm_m227_e_com_slime_ast_nodes_statements_WithStatement = __qin_global__("__qesm_m227_e_com_slime_ast_nodes_statements_WithStatement");
const com_slime_ast_Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const com_slime_ast_Statement = __qin_export_get__(__qesm_m210_e_com_slime_ast_Statement);
const Statement = __qin_export_get__(__qesm_m210_e_com_slime_ast_Statement);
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
const __qin_java_implements = __qin_export_get__(__qesm_m1_e___qin_java_implements);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_ast_nodes_statements_WithStatement {
  __qin_field_object: com_slime_ast_Expression | null = null as any;
  __qin_field_body: com_slime_ast_Statement | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 3 && (__qin_args[0] === null || __qin_java_implements(__qin_args[0], "com.slime.ast.Expression")) && (__qin_args[1] === null || __qin_java_implements(__qin_args[1], "com.slime.ast.Statement")) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SourceLocation))) {
      const object: any = __qin_args[0];
      const body: any = __qin_args[1];
      const location: any = __qin_args[2];
      this.__qin_constructor_com_slime_ast_nodes_statements_WithStatement_3_0(object, body, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: WithStatement/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_statements_WithStatement_3_0(object: com_slime_ast_Expression, body: com_slime_ast_Statement, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_object = null;
    this.__qin_field_body = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_object = object;
      this.__qin_field_body = body;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_WITH_STATEMENT;
  }
  object(): com_slime_ast_Expression {
    return this.__qin_field_object;
  }
  body(): com_slime_ast_Statement {
    return this.__qin_field_body;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_statements_WithStatement)) return false;
    const __qin_record_other: com_slime_ast_nodes_statements_WithStatement = other;
    return __qin_java_values_equal__(this.__qin_field_object, __qin_record_other.__qin_field_object)
      && __qin_java_values_equal__(this.__qin_field_body, __qin_record_other.__qin_field_body)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_object);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_body);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["WithStatement[", "object=", this.__qin_field_object, ", ", "body=", this.__qin_field_body, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_statements_WithStatement.__qin_java_interfaces = ["com.slime.ast.Statement", "com.slime.ast.AstNode"];
const WithStatement = com_slime_ast_nodes_statements_WithStatement;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m227_e_com_slime_ast_nodes_statements_WithStatement = __qin_export_init__(__qesm_m227_e_com_slime_ast_nodes_statements_WithStatement, com_slime_ast_nodes_statements_WithStatement);