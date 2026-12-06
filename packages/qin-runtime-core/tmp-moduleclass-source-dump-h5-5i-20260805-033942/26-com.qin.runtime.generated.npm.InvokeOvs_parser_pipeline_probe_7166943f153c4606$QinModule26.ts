// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\struct\SubhutiTokenContextConstraint.ts
// moduleIndex: 26
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule26
const __qesm_m1_e___qin_collection_is_empty__ = __qin_global__("__qesm_m1_e___qin_collection_is_empty__");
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
const __qesm_m15_e___QinJavaUtilHashSet = __qin_global__("__qesm_m15_e___QinJavaUtilHashSet");
const __qesm_m15_e___QinJavaUtilTreeSet = __qin_global__("__qesm_m15_e___QinJavaUtilTreeSet");
const __qesm_m15_e___QinJavaUtilUnmodifiableSet = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableSet");
const __qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint = __qin_global__("__qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint");
const __qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint$Builder = __qin_global__("__qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint$Builder");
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
const __QinJavaUtilHashSet = __qin_export_get__(__qesm_m15_e___QinJavaUtilHashSet);
const __QinJavaUtilTreeSet = __qin_export_get__(__qesm_m15_e___QinJavaUtilTreeSet);
const __QinJavaUtilUnmodifiableSet = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableSet);
const __qin_collection_is_empty__ = __qin_export_get__(__qesm_m1_e___qin_collection_is_empty__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_subhuti_struct_SubhutiTokenContextConstraint {
  __qin_field_onlyAfter: __QinJavaUtilSet<string> | null = null as any;
  __qin_field_notAfter: __QinJavaUtilSet<string> | null = null as any;
  __qin_field_onlyAtStart: boolean | null = false as any;
  __qin_field_onlyAtLineStart: boolean | null = false as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 4 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], __QinJavaUtilHashSet) || __qin_instanceof__(__qin_args[0], __QinJavaUtilTreeSet) || __qin_instanceof__(__qin_args[0], __QinJavaUtilUnmodifiableSet)) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], __QinJavaUtilHashSet) || __qin_instanceof__(__qin_args[1], __QinJavaUtilTreeSet) || __qin_instanceof__(__qin_args[1], __QinJavaUtilUnmodifiableSet)) && typeof __qin_args[2] === "boolean" && typeof __qin_args[3] === "boolean") {
      const onlyAfter: any = __qin_args[0];
      const notAfter: any = __qin_args[1];
      const onlyAtStart: any = __qin_args[2];
      const onlyAtLineStart: any = __qin_args[3];
      this.__qin_constructor_com_subhuti_struct_SubhutiTokenContextConstraint_4_0(onlyAfter, notAfter, onlyAtStart, onlyAtLineStart);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiTokenContextConstraint/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_struct_SubhutiTokenContextConstraint_4_0(onlyAfter: __QinJavaUtilSet<string>, notAfter: __QinJavaUtilSet<string>, onlyAtStart: boolean, onlyAtLineStart: boolean): void {
    this.__qin_field_onlyAfter = null;
    this.__qin_field_notAfter = null;
    this.__qin_field_onlyAtStart = false;
    this.__qin_field_onlyAtLineStart = false;
    this.__qin_field_onlyAfter = onlyAfter;
    this.__qin_field_notAfter = notAfter;
    this.__qin_field_onlyAtStart = onlyAtStart;
    this.__qin_field_onlyAtLineStart = onlyAtLineStart;
  }
  hasConstraints(): boolean {
    return ((__qin_binary__("!=", this.__qin_field_onlyAfter, null) && !__qin_collection_is_empty__(this.__qin_field_onlyAfter)) || (__qin_binary__("!=", this.__qin_field_notAfter, null) && !__qin_collection_is_empty__(this.__qin_field_notAfter)) || this.__qin_field_onlyAtStart || this.__qin_field_onlyAtLineStart);
  }
  static builder(): com_subhuti_struct_SubhutiTokenContextConstraint$Builder {
    return new com_subhuti_struct_SubhutiTokenContextConstraint$Builder();
  }
  onlyAfter(): __QinJavaUtilSet<string> {
    return this.__qin_field_onlyAfter;
  }
  notAfter(): __QinJavaUtilSet<string> {
    return this.__qin_field_notAfter;
  }
  onlyAtStart(): boolean {
    return this.__qin_field_onlyAtStart;
  }
  onlyAtLineStart(): boolean {
    return this.__qin_field_onlyAtLineStart;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_subhuti_struct_SubhutiTokenContextConstraint)) return false;
    const __qin_record_other: com_subhuti_struct_SubhutiTokenContextConstraint = other;
    return __qin_java_values_equal__(this.__qin_field_onlyAfter, __qin_record_other.__qin_field_onlyAfter)
      && __qin_java_values_equal__(this.__qin_field_notAfter, __qin_record_other.__qin_field_notAfter)
      && __qin_java_values_equal__(this.__qin_field_onlyAtStart, __qin_record_other.__qin_field_onlyAtStart)
      && __qin_java_values_equal__(this.__qin_field_onlyAtLineStart, __qin_record_other.__qin_field_onlyAtLineStart);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_onlyAfter);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_notAfter);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_onlyAtStart);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_onlyAtLineStart);
    return result;
  }
  toString(): string {
    return ["SubhutiTokenContextConstraint[", "onlyAfter=", this.__qin_field_onlyAfter, ", ", "notAfter=", this.__qin_field_notAfter, ", ", "onlyAtStart=", this.__qin_field_onlyAtStart, ", ", "onlyAtLineStart=", this.__qin_field_onlyAtLineStart, "]"].join("");
  }
}
const SubhutiTokenContextConstraint = com_subhuti_struct_SubhutiTokenContextConstraint;
class com_subhuti_struct_SubhutiTokenContextConstraint$Builder {
  __qin_field_onlyAfter: __QinJavaUtilSet<string> | null = null as any;
  __qin_field_notAfter: __QinJavaUtilSet<string> | null = null as any;
  __qin_field_onlyAtStart: boolean | null = false as any;
  __qin_field_onlyAtLineStart: boolean | null = false as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SubhutiTokenContextConstraint$Builder/" + __qin_args.length);
    }
    this.__qin_field_onlyAfter = null;
    this.__qin_field_notAfter = null;
    this.__qin_field_onlyAtStart = false;
    this.__qin_field_onlyAtLineStart = false;
  }
  onlyAfter(tokenNames: __QinJavaUtilSet<string>): com_subhuti_struct_SubhutiTokenContextConstraint$Builder {
    this.__qin_field_onlyAfter = tokenNames;
    return this;
  }
  notAfter(tokenNames: __QinJavaUtilSet<string>): com_subhuti_struct_SubhutiTokenContextConstraint$Builder {
    this.__qin_field_notAfter = tokenNames;
    return this;
  }
  onlyAtStart(value: boolean): com_subhuti_struct_SubhutiTokenContextConstraint$Builder {
    this.__qin_field_onlyAtStart = value;
    return this;
  }
  onlyAtLineStart(value: boolean): com_subhuti_struct_SubhutiTokenContextConstraint$Builder {
    this.__qin_field_onlyAtLineStart = value;
    return this;
  }
  build(): com_subhuti_struct_SubhutiTokenContextConstraint {
    return new com_subhuti_struct_SubhutiTokenContextConstraint(this.__qin_field_onlyAfter, this.__qin_field_notAfter, this.__qin_field_onlyAtStart, this.__qin_field_onlyAtLineStart);
  }
}
const SubhutiTokenContextConstraint$Builder = com_subhuti_struct_SubhutiTokenContextConstraint$Builder;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint = __qin_export_init__(__qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint, com_subhuti_struct_SubhutiTokenContextConstraint);
const __qesm_init___qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint$Builder = __qin_export_init__(__qesm_m26_e_com_subhuti_struct_SubhutiTokenContextConstraint$Builder, com_subhuti_struct_SubhutiTokenContextConstraint$Builder);