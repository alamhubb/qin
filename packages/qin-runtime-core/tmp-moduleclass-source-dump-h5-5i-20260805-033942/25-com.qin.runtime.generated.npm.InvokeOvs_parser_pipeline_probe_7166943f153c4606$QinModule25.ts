// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\struct\SubhutiTokenLookahead.ts
// moduleIndex: 25
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule25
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
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m18_e___QinJavaUtilRegexPattern = __qin_global__("__qesm_m18_e___QinJavaUtilRegexPattern");
const __qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead = __qin_global__("__qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead");
const __qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead$Builder = __qin_global__("__qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead$Builder");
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
const __QinJavaUtilRegexPattern = __qin_export_get__(__qesm_m18_e___QinJavaUtilRegexPattern);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
const __qin_collection_is_empty__ = __qin_export_get__(__qesm_m1_e___qin_collection_is_empty__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const Pattern = __QinJavaUtilRegexPattern;
class com_subhuti_struct_SubhutiTokenLookahead {
  __qin_field_is: __QinJavaUtilRegexPattern | null = null as any;
  __qin_field_not: __QinJavaUtilRegexPattern | null = null as any;
  __qin_field___qin_in: __QinJavaUtilList<__QinJavaUtilRegexPattern> | null = null as any;
  __qin_field_notIn: __QinJavaUtilList<__QinJavaUtilRegexPattern> | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 4 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], __QinJavaUtilRegexPattern)) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], __QinJavaUtilRegexPattern)) && (__qin_args[2] === null || Array.isArray(__qin_args[2]) || __qin_instanceof__(__qin_args[2], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[2], __QinJavaUtilUnmodifiableList)) && (__qin_args[3] === null || Array.isArray(__qin_args[3]) || __qin_instanceof__(__qin_args[3], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[3], __QinJavaUtilUnmodifiableList))) {
      const is: any = __qin_args[0];
      const not: any = __qin_args[1];
      const __qin_in: any = __qin_args[2];
      const notIn: any = __qin_args[3];
      this.__qin_constructor_com_subhuti_struct_SubhutiTokenLookahead_4_0(is, not, __qin_in, notIn);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiTokenLookahead/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_struct_SubhutiTokenLookahead_4_0(is: __QinJavaUtilRegexPattern, not: __QinJavaUtilRegexPattern, __qin_in: __QinJavaUtilList<__QinJavaUtilRegexPattern>, notIn: __QinJavaUtilList<__QinJavaUtilRegexPattern>): void {
    this.__qin_field_is = null;
    this.__qin_field_not = null;
    this.__qin_field___qin_in = null;
    this.__qin_field_notIn = null;
    (() => {
      this.__qin_field_is = is;
      this.__qin_field_not = not;
      this.__qin_field___qin_in = __qin_in;
      this.__qin_field_notIn = notIn;
      return null;
    })();
  }
  hasConstraints(): boolean {
    return (__qin_binary__("!=", this.__qin_field_is, null) || __qin_binary__("!=", this.__qin_field_not, null) || (__qin_binary__("!=", this.__qin_field___qin_in, null) && !__qin_collection_is_empty__(this.__qin_field___qin_in)) || (__qin_binary__("!=", this.__qin_field_notIn, null) && !__qin_collection_is_empty__(this.__qin_field_notIn)));
  }
  static builder(): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    return new com_subhuti_struct_SubhutiTokenLookahead$Builder();
  }
  is(): __QinJavaUtilRegexPattern {
    return this.__qin_field_is;
  }
  not(): __QinJavaUtilRegexPattern {
    return this.__qin_field_not;
  }
  in(): __QinJavaUtilList<__QinJavaUtilRegexPattern> {
    return this.__qin_field___qin_in;
  }
  notIn(): __QinJavaUtilList<__QinJavaUtilRegexPattern> {
    return this.__qin_field_notIn;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_subhuti_struct_SubhutiTokenLookahead)) return false;
    const __qin_record_other: com_subhuti_struct_SubhutiTokenLookahead = other;
    return __qin_java_values_equal__(this.__qin_field_is, __qin_record_other.__qin_field_is)
      && __qin_java_values_equal__(this.__qin_field_not, __qin_record_other.__qin_field_not)
      && __qin_java_values_equal__(this.__qin_field___qin_in, __qin_record_other.__qin_field___qin_in)
      && __qin_java_values_equal__(this.__qin_field_notIn, __qin_record_other.__qin_field_notIn);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_is);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_not);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field___qin_in);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_notIn);
    return result;
  }
  toString(): string {
    return ["SubhutiTokenLookahead[", "is=", this.__qin_field_is, ", ", "not=", this.__qin_field_not, ", ", "in=", this.__qin_field___qin_in, ", ", "notIn=", this.__qin_field_notIn, "]"].join("");
  }
}
const SubhutiTokenLookahead = com_subhuti_struct_SubhutiTokenLookahead;
class com_subhuti_struct_SubhutiTokenLookahead$Builder {
  __qin_field_is: __QinJavaUtilRegexPattern | null = null as any;
  __qin_field_not: __QinJavaUtilRegexPattern | null = null as any;
  __qin_field___qin_in: __QinJavaUtilList<__QinJavaUtilRegexPattern> | null = null as any;
  __qin_field_notIn: __QinJavaUtilList<__QinJavaUtilRegexPattern> | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SubhutiTokenLookahead$Builder/" + __qin_args.length);
    }
    this.__qin_field_is = null;
    this.__qin_field_not = null;
    this.__qin_field___qin_in = null;
    this.__qin_field_notIn = null;
  }
  is(...__qin_args: any[]): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_is_1_0(__qin_args[0]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], __QinJavaUtilRegexPattern))) return this.__qin_overload_is_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: is/" + __qin_args.length);
  }
  __qin_overload_is_1_0(regex: string): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    this.__qin_field_is = __QinJavaUtilRegexPattern.compile(regex);
    return this;
  }
  __qin_overload_is_1_1(pattern: __QinJavaUtilRegexPattern): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    this.__qin_field_is = pattern;
    return this;
  }
  not(...__qin_args: any[]): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_not_1_0(__qin_args[0]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], __QinJavaUtilRegexPattern))) return this.__qin_overload_not_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: not/" + __qin_args.length);
  }
  __qin_overload_not_1_0(regex: string): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    this.__qin_field_not = __QinJavaUtilRegexPattern.compile(regex);
    return this;
  }
  __qin_overload_not_1_1(pattern: __QinJavaUtilRegexPattern): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    this.__qin_field_not = pattern;
    return this;
  }
  in(patterns: __QinJavaUtilList<__QinJavaUtilRegexPattern>): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    this.__qin_field___qin_in = patterns;
    return this;
  }
  notIn(patterns: __QinJavaUtilList<__QinJavaUtilRegexPattern>): com_subhuti_struct_SubhutiTokenLookahead$Builder {
    this.__qin_field_notIn = patterns;
    return this;
  }
  build(): com_subhuti_struct_SubhutiTokenLookahead {
    return new com_subhuti_struct_SubhutiTokenLookahead(this.__qin_field_is, this.__qin_field_not, this.__qin_field___qin_in, this.__qin_field_notIn);
  }
}
const SubhutiTokenLookahead$Builder = com_subhuti_struct_SubhutiTokenLookahead$Builder;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead = __qin_export_init__(__qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead, com_subhuti_struct_SubhutiTokenLookahead);
const __qesm_init___qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead$Builder = __qin_export_init__(__qesm_m25_e_com_subhuti_struct_SubhutiTokenLookahead$Builder, com_subhuti_struct_SubhutiTokenLookahead$Builder);