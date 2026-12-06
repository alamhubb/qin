// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\ast\nodes\misc\Property.ts
// moduleIndex: 199
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule199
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
const __qesm_m182_e_com_slime_ast_AstNode = __qin_global__("__qesm_m182_e_com_slime_ast_AstNode");
const __qesm_m199_e_com_slime_ast_nodes_misc_Property = __qin_global__("__qesm_m199_e_com_slime_ast_nodes_misc_Property");
const com_slime_ast_AstNode = __qin_export_get__(__qesm_m182_e_com_slime_ast_AstNode);
const AstNode = __qin_export_get__(__qesm_m182_e_com_slime_ast_AstNode);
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
class com_slime_ast_nodes_misc_Property {
  __qin_field_key: com_slime_ast_AstNode | null = null as any;
  __qin_field_value: com_slime_ast_AstNode | null = null as any;
  __qin_field_kind: string | null = null as any;
  __qin_field_method: boolean | null = false as any;
  __qin_field_shorthand: boolean | null = false as any;
  __qin_field_computed: boolean | null = false as any;
  __qin_field_location: com_slime_ast_SourceLocation | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 7 && (__qin_args[0] === null || __qin_java_implements(__qin_args[0], "com.slime.ast.AstNode")) && (__qin_args[1] === null || __qin_java_implements(__qin_args[1], "com.slime.ast.AstNode")) && (__qin_args[2] === null || typeof __qin_args[2] === "string") && typeof __qin_args[3] === "boolean" && typeof __qin_args[4] === "boolean" && typeof __qin_args[5] === "boolean" && (__qin_args[6] === null || __qin_instanceof__(__qin_args[6], com_slime_ast_SourceLocation))) {
      const key: any = __qin_args[0];
      const value: any = __qin_args[1];
      const kind: any = __qin_args[2];
      const method: any = __qin_args[3];
      const shorthand: any = __qin_args[4];
      const computed: any = __qin_args[5];
      const location: any = __qin_args[6];
      this.__qin_constructor_com_slime_ast_nodes_misc_Property_7_0(key, value, kind, method, shorthand, computed, location);
      return;
    }
    throw new Error("Unsupported Java constructor overload: Property/" + __qin_args.length);
  }
  __qin_constructor_com_slime_ast_nodes_misc_Property_7_0(key: com_slime_ast_AstNode, value: com_slime_ast_AstNode, kind: string, method: boolean, shorthand: boolean, computed: boolean, location: com_slime_ast_SourceLocation): void {
    this.__qin_field_key = null;
    this.__qin_field_value = null;
    this.__qin_field_kind = null;
    this.__qin_field_method = false;
    this.__qin_field_shorthand = false;
    this.__qin_field_computed = false;
    this.__qin_field_location = null;
    (() => {
      this.__qin_field_key = key;
      this.__qin_field_value = value;
      this.__qin_field_kind = kind;
      this.__qin_field_method = method;
      this.__qin_field_shorthand = shorthand;
      this.__qin_field_computed = computed;
      this.__qin_field_location = location;
      return null;
    })();
  }
  type(): com_slime_ast_AstNodeType {
    return com_slime_ast_AstNodeType.__qin_field_PROPERTY;
  }
  key(): com_slime_ast_AstNode {
    return this.__qin_field_key;
  }
  value(): com_slime_ast_AstNode {
    return this.__qin_field_value;
  }
  kind(): string {
    return this.__qin_field_kind;
  }
  method(): boolean {
    return this.__qin_field_method;
  }
  shorthand(): boolean {
    return this.__qin_field_shorthand;
  }
  computed(): boolean {
    return this.__qin_field_computed;
  }
  location(): com_slime_ast_SourceLocation {
    return this.__qin_field_location;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_slime_ast_nodes_misc_Property)) return false;
    const __qin_record_other: com_slime_ast_nodes_misc_Property = other;
    return __qin_java_values_equal__(this.__qin_field_key, __qin_record_other.__qin_field_key)
      && __qin_java_values_equal__(this.__qin_field_value, __qin_record_other.__qin_field_value)
      && __qin_java_values_equal__(this.__qin_field_kind, __qin_record_other.__qin_field_kind)
      && __qin_java_values_equal__(this.__qin_field_method, __qin_record_other.__qin_field_method)
      && __qin_java_values_equal__(this.__qin_field_shorthand, __qin_record_other.__qin_field_shorthand)
      && __qin_java_values_equal__(this.__qin_field_computed, __qin_record_other.__qin_field_computed)
      && __qin_java_values_equal__(this.__qin_field_location, __qin_record_other.__qin_field_location);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_key);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_value);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_kind);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_method);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_shorthand);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_computed);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_location);
    return result;
  }
  toString(): string {
    return ["Property[", "key=", this.__qin_field_key, ", ", "value=", this.__qin_field_value, ", ", "kind=", this.__qin_field_kind, ", ", "method=", this.__qin_field_method, ", ", "shorthand=", this.__qin_field_shorthand, ", ", "computed=", this.__qin_field_computed, ", ", "location=", this.__qin_field_location, "]"].join("");
  }
}
com_slime_ast_nodes_misc_Property.__qin_java_interfaces = ["com.slime.ast.Misc", "com.slime.ast.AstNode"];
const Property = com_slime_ast_nodes_misc_Property;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m199_e_com_slime_ast_nodes_misc_Property = __qin_export_init__(__qesm_m199_e_com_slime_ast_nodes_misc_Property, com_slime_ast_nodes_misc_Property);