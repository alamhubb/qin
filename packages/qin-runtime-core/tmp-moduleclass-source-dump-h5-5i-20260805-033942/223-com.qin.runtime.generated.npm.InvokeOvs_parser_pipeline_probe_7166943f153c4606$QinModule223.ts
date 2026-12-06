// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\statements\TryStatement.ts
// moduleIndex: 223
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule223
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
const __qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement = __qin_global__("__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement");
const __qesm_m222_e_com_slime_ast_nodes_misc_CatchClause = __qin_global__("__qesm_m222_e_com_slime_ast_nodes_misc_CatchClause");
const __qesm_m223_e_com_slime_ast_nodes_statements_TryStatement = __qin_global__("__qesm_m223_e_com_slime_ast_nodes_statements_TryStatement");
const com_slime_ast_nodes_misc_CatchClause = __qin_export_get__(__qesm_m222_e_com_slime_ast_nodes_misc_CatchClause);
const CatchClause = __qin_export_get__(__qesm_m222_e_com_slime_ast_nodes_misc_CatchClause);
const com_slime_ast_nodes_statements_BlockStatement = __qin_export_get__(__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement);
const BlockStatement = __qin_export_get__(__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement);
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
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_ast_nodes_statements_TryStatement {
  __qin_field_block: com_slime_ast_nodes_statements_BlockStatement | null = null as any;
  __qin_field_handler: com_slime_ast_nodes_misc_CatchClause | null = null as any;
  __qin_field_finalizer: com_slime_ast_nodes_statements_BlockStatement | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 4 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_ast_nodes_statements_BlockStatement)) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_slime_ast_nodes_misc_CatchClause)) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_nodes_statements_BlockStatement)) && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_slime_ast_SourceLocation))) {
      const block: any = __qin_args[0];
      const handler: any = __qin_args[1];
      const finalizer: any = __qin_args[2];
      const location: any = __qin_args[3];
      this.__qin_constructor_com_slime_ast_nodes_statements_TryStatement_4_0(block, handler, finalizer, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: TryStatement/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_statements_TryStatement_4_0(block: com_slime_ast_nodes_statements_BlockStatement, handler: com_slime_ast_nodes_misc_CatchClause, finalizer: com_slime_ast_nodes_statements_BlockStatement, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_block = null;
    this.__qin_field_handler = null;
    this.__qin_field_finalizer = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_block = block;
      this.__qin_field_handler = handler;
      this.__qin_field_finalizer = finalizer;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_TRY_STATEMENT;
  }
  block(): com_slime_ast_nodes_statements_BlockStatement {
    return this.__qin_field_block;
  }
  handler(): com_slime_ast_nodes_misc_CatchClause {
    return this.__qin_field_handler;
  }
  finalizer(): com_slime_ast_nodes_statements_BlockStatement {
    return this.__qin_field_finalizer;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_statements_TryStatement)) return false;
    const __qin_record_other: com_slime_ast_nodes_statements_TryStatement = other;
    return __qin_java_values_equal__(this.__qin_field_block, __qin_record_other.__qin_field_block)
      && __qin_java_values_equal__(this.__qin_field_handler, __qin_record_other.__qin_field_handler)
      && __qin_java_values_equal__(this.__qin_field_finalizer, __qin_record_other.__qin_field_finalizer)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_block);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_handler);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_finalizer);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["TryStatement[", "block=", this.__qin_field_block, ", ", "handler=", this.__qin_field_handler, ", ", "finalizer=", this.__qin_field_finalizer, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_statements_TryStatement.__qin_java_interfaces = ["com.slime.ast.Statement", "com.slime.ast.AstNode"];
const TryStatement = com_slime_ast_nodes_statements_TryStatement;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m223_e_com_slime_ast_nodes_statements_TryStatement = __qin_export_init__(__qesm_m223_e_com_slime_ast_nodes_statements_TryStatement, com_slime_ast_nodes_statements_TryStatement);