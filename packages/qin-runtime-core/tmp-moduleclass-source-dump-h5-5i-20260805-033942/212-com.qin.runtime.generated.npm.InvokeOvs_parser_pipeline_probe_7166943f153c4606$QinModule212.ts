// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\statements\IfStatement.ts
// moduleIndex: 212
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule212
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
const __qesm_m212_e_com_slime_ast_nodes_statements_IfStatement = __qin_global__("__qesm_m212_e_com_slime_ast_nodes_statements_IfStatement");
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
class com_slime_ast_nodes_statements_IfStatement {
  __qin_field_test: com_slime_ast_Expression | null = null as any;
  __qin_field_consequent: com_slime_ast_Statement | null = null as any;
  __qin_field_alternate: com_slime_ast_Statement | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 4 && (__qin_args[0] === null || __qin_java_implements(__qin_args[0], "com.slime.ast.Expression")) && (__qin_args[1] === null || __qin_java_implements(__qin_args[1], "com.slime.ast.Statement")) && (__qin_args[2] === null || __qin_java_implements(__qin_args[2], "com.slime.ast.Statement")) && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_slime_ast_SourceLocation))) {
      const test: any = __qin_args[0];
      const consequent: any = __qin_args[1];
      const alternate: any = __qin_args[2];
      const location: any = __qin_args[3];
      this.__qin_constructor_com_slime_ast_nodes_statements_IfStatement_4_0(test, consequent, alternate, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: IfStatement/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_statements_IfStatement_4_0(test: com_slime_ast_Expression, consequent: com_slime_ast_Statement, alternate: com_slime_ast_Statement, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_test = null;
    this.__qin_field_consequent = null;
    this.__qin_field_alternate = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_test = test;
      this.__qin_field_consequent = consequent;
      this.__qin_field_alternate = alternate;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_IF_STATEMENT;
  }
  test(): com_slime_ast_Expression {
    return this.__qin_field_test;
  }
  consequent(): com_slime_ast_Statement {
    return this.__qin_field_consequent;
  }
  alternate(): com_slime_ast_Statement {
    return this.__qin_field_alternate;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_statements_IfStatement)) return false;
    const __qin_record_other: com_slime_ast_nodes_statements_IfStatement = other;
    return __qin_java_values_equal__(this.__qin_field_test, __qin_record_other.__qin_field_test)
      && __qin_java_values_equal__(this.__qin_field_consequent, __qin_record_other.__qin_field_consequent)
      && __qin_java_values_equal__(this.__qin_field_alternate, __qin_record_other.__qin_field_alternate)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_test);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_consequent);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_alternate);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["IfStatement[", "test=", this.__qin_field_test, ", ", "consequent=", this.__qin_field_consequent, ", ", "alternate=", this.__qin_field_alternate, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_statements_IfStatement.__qin_java_interfaces = ["com.slime.ast.Statement", "com.slime.ast.AstNode"];
const IfStatement = com_slime_ast_nodes_statements_IfStatement;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m212_e_com_slime_ast_nodes_statements_IfStatement = __qin_export_init__(__qesm_m212_e_com_slime_ast_nodes_statements_IfStatement, com_slime_ast_nodes_statements_IfStatement);