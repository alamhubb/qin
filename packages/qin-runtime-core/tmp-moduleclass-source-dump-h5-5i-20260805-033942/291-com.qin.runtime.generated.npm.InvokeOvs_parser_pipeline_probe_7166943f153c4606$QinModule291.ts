// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\typescript\TSEnumDeclaration.ts
// moduleIndex: 291
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule291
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
const __qesm_m185_e_com_slime_ast_nodes_expressions_Identifier = __qin_global__("__qesm_m185_e_com_slime_ast_nodes_expressions_Identifier");
const __qesm_m187_e_com_slime_ast_Declaration = __qin_global__("__qesm_m187_e_com_slime_ast_Declaration");
const __qesm_m291_e_com_slime_ast_nodes_typescript_TSEnumDeclaration = __qin_global__("__qesm_m291_e_com_slime_ast_nodes_typescript_TSEnumDeclaration");
const com_slime_ast_AstNodeType = __qin_export_get__(__qesm_m179_e_com_slime_ast_AstNodeType);
const AstNodeType = __qin_export_get__(__qesm_m179_e_com_slime_ast_AstNodeType);
const com_slime_ast_Declaration = __qin_export_get__(__qesm_m187_e_com_slime_ast_Declaration);
const Declaration = __qin_export_get__(__qesm_m187_e_com_slime_ast_Declaration);
const com_slime_ast_SourceLocation = __qin_export_get__(__qesm_m181_e_com_slime_ast_SourceLocation);
const SourceLocation = __qin_export_get__(__qesm_m181_e_com_slime_ast_SourceLocation);
const com_slime_ast_nodes_expressions_Identifier = __qin_export_get__(__qesm_m185_e_com_slime_ast_nodes_expressions_Identifier);
const Identifier = __qin_export_get__(__qesm_m185_e_com_slime_ast_nodes_expressions_Identifier);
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
class com_slime_ast_nodes_typescript_TSEnumDeclaration {
  __qin_field_id: com_slime_ast_nodes_expressions_Identifier | null = null as any;
  __qin_field_members: __QinJavaUtilList<com_slime_ast_nodes_typescript_TSEnumMember> | null = null as any;
  __qin_field_constEnum: boolean | null = false as any;
  __qin_field_declare: boolean | null = false as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 5 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_ast_nodes_expressions_Identifier)) && (__qin_args[1] === null || Array.isArray(__qin_args[1]) || __qin_instanceof__(__qin_args[1], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[1], __QinJavaUtilUnmodifiableList)) && typeof __qin_args[2] === "boolean" && typeof __qin_args[3] === "boolean" && (__qin_args[4] === null || __qin_instanceof__(__qin_args[4], com_slime_ast_SourceLocation))) {
      const id: any = __qin_args[0];
      const members: any = __qin_args[1];
      const constEnum: any = __qin_args[2];
      const declare: any = __qin_args[3];
      const location: any = __qin_args[4];
      this.__qin_constructor_com_slime_ast_nodes_typescript_TSEnumDeclaration_5_0(id, members, constEnum, declare, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: TSEnumDeclaration/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_typescript_TSEnumDeclaration_5_0(id: com_slime_ast_nodes_expressions_Identifier, members: __QinJavaUtilList<com_slime_ast_nodes_typescript_TSEnumMember>, constEnum: boolean, declare: boolean, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_id = null;
    this.__qin_field_members = null;
    this.__qin_field_constEnum = false;
    this.__qin_field_declare = false;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_id = id;
      this.__qin_field_members = members;
      this.__qin_field_constEnum = constEnum;
      this.__qin_field_declare = declare;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_TS_ENUM_DECLARATION;
  }
  id(): com_slime_ast_nodes_expressions_Identifier {
    return this.__qin_field_id;
  }
  members(): __QinJavaUtilList<com_slime_ast_nodes_typescript_TSEnumMember> {
    return this.__qin_field_members;
  }
  constEnum(): boolean {
    return this.__qin_field_constEnum;
  }
  declare(): boolean {
    return this.__qin_field_declare;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_typescript_TSEnumDeclaration)) return false;
    const __qin_record_other: com_slime_ast_nodes_typescript_TSEnumDeclaration = other;
    return __qin_java_values_equal__(this.__qin_field_id, __qin_record_other.__qin_field_id)
      && __qin_java_values_equal__(this.__qin_field_members, __qin_record_other.__qin_field_members)
      && __qin_java_values_equal__(this.__qin_field_constEnum, __qin_record_other.__qin_field_constEnum)
      && __qin_java_values_equal__(this.__qin_field_declare, __qin_record_other.__qin_field_declare)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_id);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_members);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_constEnum);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_declare);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["TSEnumDeclaration[", "id=", this.__qin_field_id, ", ", "members=", this.__qin_field_members, ", ", "constEnum=", this.__qin_field_constEnum, ", ", "declare=", this.__qin_field_declare, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_typescript_TSEnumDeclaration.__qin_java_interfaces = ["com.slime.ast.Declaration", "com.slime.ast.Statement", "com.slime.ast.AstNode"];
const TSEnumDeclaration = com_slime_ast_nodes_typescript_TSEnumDeclaration;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m291_e_com_slime_ast_nodes_typescript_TSEnumDeclaration = __qin_export_init__(__qesm_m291_e_com_slime_ast_nodes_typescript_TSEnumDeclaration, com_slime_ast_nodes_typescript_TSEnumDeclaration);