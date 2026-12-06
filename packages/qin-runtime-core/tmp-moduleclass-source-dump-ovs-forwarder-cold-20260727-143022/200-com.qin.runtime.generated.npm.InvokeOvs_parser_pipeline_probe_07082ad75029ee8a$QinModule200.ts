// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\slime\ast\nodes\misc\ExportSpecifier.ts
// moduleIndex: 200
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule200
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
const __qesm_m193_e_com_slime_ast_AstNodeType = __qin_global__("__qesm_m193_e_com_slime_ast_AstNodeType");
const __qesm_m195_e_com_slime_ast_SourceLocation = __qin_global__("__qesm_m195_e_com_slime_ast_SourceLocation");
const __qesm_m197_e_com_slime_ast_SyntaxToken = __qin_global__("__qesm_m197_e_com_slime_ast_SyntaxToken");
const __qesm_m199_e_com_slime_ast_nodes_expressions_Identifier = __qin_global__("__qesm_m199_e_com_slime_ast_nodes_expressions_Identifier");
const __qesm_m200_e_com_slime_ast_nodes_misc_ExportSpecifier = __qin_global__("__qesm_m200_e_com_slime_ast_nodes_misc_ExportSpecifier");
const com_slime_ast_nodes_expressions_Identifier = __qin_export_get__(__qesm_m199_e_com_slime_ast_nodes_expressions_Identifier);
const Identifier = __qin_export_get__(__qesm_m199_e_com_slime_ast_nodes_expressions_Identifier);
const com_slime_ast_SyntaxToken = __qin_export_get__(__qesm_m197_e_com_slime_ast_SyntaxToken);
const SyntaxToken = __qin_export_get__(__qesm_m197_e_com_slime_ast_SyntaxToken);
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
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_ast_nodes_misc_ExportSpecifier {
  __qin_field_local: com_slime_ast_nodes_expressions_Identifier | null = null as any;
  __qin_field_exported: com_slime_ast_nodes_expressions_Identifier | null = null as any;
  __qin_field_asToken: com_slime_ast_SyntaxToken | null = null as any;
  __qin_field_typeOnly: boolean | null = false as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 4 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_ast_nodes_expressions_Identifier) || __qin_args[0].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_slime_ast_nodes_expressions_Identifier) || __qin_args[1].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SyntaxToken) || __qin_args[2].__qinJavaRecordClass === com_slime_ast_SyntaxToken.__qinJavaRecordClass) && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_slime_ast_SourceLocation) || __qin_args[3].__qinJavaRecordClass === com_slime_ast_SourceLocation.__qinJavaRecordClass)) {
      const local: any = __qin_args[0];
      const exported: any = __qin_args[1];
      const asToken: any = __qin_args[2];
      const location: any = __qin_args[3];
      this.__qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_4_0(local, exported, asToken, location);
      return;
    }
    if (__qin_args.length === 3 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_ast_nodes_expressions_Identifier) || __qin_args[0].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_slime_ast_nodes_expressions_Identifier) || __qin_args[1].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SourceLocation) || __qin_args[2].__qinJavaRecordClass === com_slime_ast_SourceLocation.__qinJavaRecordClass)) {
      const local: any = __qin_args[0];
      const exported: any = __qin_args[1];
      const location: any = __qin_args[2];
      this.__qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_3_1(local, exported, location);
      return;
    }
    if (__qin_args.length === 5 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_ast_nodes_expressions_Identifier) || __qin_args[0].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_slime_ast_nodes_expressions_Identifier) || __qin_args[1].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_slime_ast_SyntaxToken) || __qin_args[2].__qinJavaRecordClass === com_slime_ast_SyntaxToken.__qinJavaRecordClass) && typeof __qin_args[3] === "boolean" && (__qin_args[4] === null || __qin_instanceof__(__qin_args[4], com_slime_ast_SourceLocation) || __qin_args[4].__qinJavaRecordClass === com_slime_ast_SourceLocation.__qinJavaRecordClass)) {
      const local: any = __qin_args[0];
      const exported: any = __qin_args[1];
      const asToken: any = __qin_args[2];
      const typeOnly: any = __qin_args[3];
      const location: any = __qin_args[4];
      this.__qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_5_2(local, exported, asToken, typeOnly, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: ExportSpecifier/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_4_0(local: com_slime_ast_nodes_expressions_Identifier, exported: com_slime_ast_nodes_expressions_Identifier, asToken: com_slime_ast_SyntaxToken, location: com_slime_ast_SourceLocation): void {
    ((...__qin_delegate_args) => { if (__qin_delegate_args.length === 5 && (__qin_delegate_args[0] === null || __qin_instanceof__(__qin_delegate_args[0], com_slime_ast_nodes_expressions_Identifier) || __qin_delegate_args[0].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_delegate_args[1] === null || __qin_instanceof__(__qin_delegate_args[1], com_slime_ast_nodes_expressions_Identifier) || __qin_delegate_args[1].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_delegate_args[2] === null || __qin_instanceof__(__qin_delegate_args[2], com_slime_ast_SyntaxToken) || __qin_delegate_args[2].__qinJavaRecordClass === com_slime_ast_SyntaxToken.__qinJavaRecordClass) && typeof __qin_delegate_args[3] === "boolean" && (__qin_delegate_args[4] === null || __qin_instanceof__(__qin_delegate_args[4], com_slime_ast_SourceLocation) || __qin_delegate_args[4].__qinJavaRecordClass === com_slime_ast_SourceLocation.__qinJavaRecordClass)) { return this.__qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_5_2(...__qin_delegate_args); } throw new Error("Unsupported Java constructor delegation: ExportSpecifier/" + __qin_delegate_args.length); })(local, exported, asToken, false, location);
  }
  __qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_3_1(local: com_slime_ast_nodes_expressions_Identifier, exported: com_slime_ast_nodes_expressions_Identifier, location: com_slime_ast_SourceLocation): void {
    ((...__qin_delegate_args) => { if (__qin_delegate_args.length === 5 && (__qin_delegate_args[0] === null || __qin_instanceof__(__qin_delegate_args[0], com_slime_ast_nodes_expressions_Identifier) || __qin_delegate_args[0].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_delegate_args[1] === null || __qin_instanceof__(__qin_delegate_args[1], com_slime_ast_nodes_expressions_Identifier) || __qin_delegate_args[1].__qinJavaRecordClass === com_slime_ast_nodes_expressions_Identifier.__qinJavaRecordClass) && (__qin_delegate_args[2] === null || __qin_instanceof__(__qin_delegate_args[2], com_slime_ast_SyntaxToken) || __qin_delegate_args[2].__qinJavaRecordClass === com_slime_ast_SyntaxToken.__qinJavaRecordClass) && typeof __qin_delegate_args[3] === "boolean" && (__qin_delegate_args[4] === null || __qin_instanceof__(__qin_delegate_args[4], com_slime_ast_SourceLocation) || __qin_delegate_args[4].__qinJavaRecordClass === com_slime_ast_SourceLocation.__qinJavaRecordClass)) { return this.__qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_5_2(...__qin_delegate_args); } throw new Error("Unsupported Java constructor delegation: ExportSpecifier/" + __qin_delegate_args.length); })(local, exported, null, false, location);
  }
  __qin_constructor_com_slime_ast_nodes_misc_ExportSpecifier_5_2(local: com_slime_ast_nodes_expressions_Identifier, exported: com_slime_ast_nodes_expressions_Identifier, asToken: com_slime_ast_SyntaxToken, typeOnly: boolean, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_local = null;
    this.__qin_field_exported = null;
    this.__qin_field_asToken = null;
    this.__qin_field_typeOnly = false;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_local = local;
      this.__qin_field_exported = exported;
      this.__qin_field_asToken = asToken;
      this.__qin_field_typeOnly = typeOnly;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): any {
    return com_slime_ast_AstNodeType.__qin_field_EXPORT_SPECIFIER;
  }
  local(): any {
    return this.__qin_field_local;
  }
  exported(): any {
    return this.__qin_field_exported;
  }
  asToken(): any {
    return this.__qin_field_asToken;
  }
  typeOnly(): any {
    return this.__qin_field_typeOnly;
  }
  location(): any {
    return this.__qin_field_location;
  }
  equals(other) {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_misc_ExportSpecifier)) return false;
    return __qin_java_values_equal__(this.__qin_field_local, other.__qin_field_local)
      && __qin_java_values_equal__(this.__qin_field_exported, other.__qin_field_exported)
      && __qin_java_values_equal__(this.__qin_field_asToken, other.__qin_field_asToken)
      && __qin_java_values_equal__(this.__qin_field_typeOnly, other.__qin_field_typeOnly)
      && __qin_java_values_equal__(this.__qin_field_location, other.__qin_field_location);
  }
  hashCode() {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_local);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_exported);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_asToken);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_typeOnly);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString() {
    return ["ExportSpecifier[", "local=", this.__qin_field_local, ", ", "exported=", this.__qin_field_exported, ", ", "asToken=", this.__qin_field_asToken, ", ", "typeOnly=", this.__qin_field_typeOnly, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_misc_ExportSpecifier.__qin_java_interfaces = ["com.slime.ast.Misc", "com.slime.ast.AstNode"];
const ExportSpecifier = com_slime_ast_nodes_misc_ExportSpecifier;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m200_e_com_slime_ast_nodes_misc_ExportSpecifier = __qin_export_init__(__qesm_m200_e_com_slime_ast_nodes_misc_ExportSpecifier, com_slime_ast_nodes_misc_ExportSpecifier);