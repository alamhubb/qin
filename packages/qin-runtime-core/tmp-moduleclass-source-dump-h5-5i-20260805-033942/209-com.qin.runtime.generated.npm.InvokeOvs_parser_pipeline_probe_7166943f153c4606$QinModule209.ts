// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\declarations\VariableDeclaration.ts
// moduleIndex: 209
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule209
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
const __qesm_m208_e_com_slime_ast_nodes_misc_VariableDeclarator = __qin_global__("__qesm_m208_e_com_slime_ast_nodes_misc_VariableDeclarator");
const __qesm_m209_e_com_slime_ast_nodes_declarations_VariableDeclaration = __qin_global__("__qesm_m209_e_com_slime_ast_nodes_declarations_VariableDeclaration");
const com_slime_ast_nodes_misc_VariableDeclarator = __qin_export_get__(__qesm_m208_e_com_slime_ast_nodes_misc_VariableDeclarator);
const VariableDeclarator = __qin_export_get__(__qesm_m208_e_com_slime_ast_nodes_misc_VariableDeclarator);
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
class com_slime_ast_nodes_declarations_VariableDeclaration {
  __qin_field_kind: string | null = null as any;
  __qin_field_declarations: __QinJavaUtilList<com_slime_ast_nodes_misc_VariableDeclarator> | null = null as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || Array.isArray(__qin_args[1]) || __qin_instanceof__(__qin_args[1], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[1], __QinJavaUtilUnmodifiableList)) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SourceLocation))) {
      const kind: any = __qin_args[0];
      const declarations: any = __qin_args[1];
      const location: any = __qin_args[2];
      this.__qin_constructor_com_slime_ast_nodes_declarations_VariableDeclaration_3_0(kind, declarations, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: VariableDeclaration/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_declarations_VariableDeclaration_3_0(kind: string, declarations: __QinJavaUtilList<com_slime_ast_nodes_misc_VariableDeclarator>, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_kind = null;
    this.__qin_field_declarations = null;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_kind = kind;
      this.__qin_field_declarations = declarations;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_VARIABLE_DECLARATION;
  }
  kind(): string {
    return this.__qin_field_kind;
  }
  declarations(): __QinJavaUtilList<com_slime_ast_nodes_misc_VariableDeclarator> {
    return this.__qin_field_declarations;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_declarations_VariableDeclaration)) return false;
    const __qin_record_other: com_slime_ast_nodes_declarations_VariableDeclaration = other;
    return __qin_java_values_equal__(this.__qin_field_kind, __qin_record_other.__qin_field_kind)
      && __qin_java_values_equal__(this.__qin_field_declarations, __qin_record_other.__qin_field_declarations)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_kind);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_declarations);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["VariableDeclaration[", "kind=", this.__qin_field_kind, ", ", "declarations=", this.__qin_field_declarations, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_declarations_VariableDeclaration.__qin_java_interfaces = ["com.slime.ast.Declaration", "com.slime.ast.Statement", "com.slime.ast.AstNode"];
const VariableDeclaration = com_slime_ast_nodes_declarations_VariableDeclaration;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m209_e_com_slime_ast_nodes_declarations_VariableDeclaration = __qin_export_init__(__qesm_m209_e_com_slime_ast_nodes_declarations_VariableDeclaration, com_slime_ast_nodes_declarations_VariableDeclaration);