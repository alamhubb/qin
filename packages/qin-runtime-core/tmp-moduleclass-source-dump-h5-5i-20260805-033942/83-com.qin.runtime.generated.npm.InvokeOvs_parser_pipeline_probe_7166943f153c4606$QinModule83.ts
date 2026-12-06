// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\parser\SubhutiRecoveryDiagnostic.ts
// moduleIndex: 83
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule83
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
const __qesm_m21_e_com_subhuti_struct_SubhutiPosition = __qin_global__("__qesm_m21_e_com_subhuti_struct_SubhutiPosition");
const __qesm_m83_e_com_subhuti_parser_SubhutiRecoveryDiagnostic = __qin_global__("__qesm_m83_e_com_subhuti_parser_SubhutiRecoveryDiagnostic");
const com_subhuti_struct_SubhutiPosition = __qin_export_get__(__qesm_m21_e_com_subhuti_struct_SubhutiPosition);
const SubhutiPosition = __qin_export_get__(__qesm_m21_e_com_subhuti_struct_SubhutiPosition);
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
class com_subhuti_parser_SubhutiRecoveryDiagnostic {
  __qin_field_message: string | null = null as any;
  __qin_field_start: com_subhuti_struct_SubhutiPosition | null = null as any;
  __qin_field_end: com_subhuti_struct_SubhutiPosition | null = null as any;
  __qin_field_tokenName: string | null = null as any;
  __qin_field_tokenValue: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 5 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_subhuti_struct_SubhutiPosition)) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_SubhutiPosition)) && (__qin_args[3] === null || typeof __qin_args[3] === "string") && (__qin_args[4] === null || typeof __qin_args[4] === "string")) {
      const message: any = __qin_args[0];
      const start: any = __qin_args[1];
      const end: any = __qin_args[2];
      const tokenName: any = __qin_args[3];
      const tokenValue: any = __qin_args[4];
      this.__qin_constructor_com_subhuti_parser_SubhutiRecoveryDiagnostic_5_0(message, start, end, tokenName, tokenValue);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiRecoveryDiagnostic/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_parser_SubhutiRecoveryDiagnostic_5_0(message: string, start: com_subhuti_struct_SubhutiPosition, end: com_subhuti_struct_SubhutiPosition, tokenName: string, tokenValue: string): void {
    this.__qin_field_message = null;
    this.__qin_field_start = null;
    this.__qin_field_end = null;
    this.__qin_field_tokenName = null;
    this.__qin_field_tokenValue = null;
    (() => {
      this.__qin_field_message = message;
      this.__qin_field_start = start;
      this.__qin_field_end = end;
      this.__qin_field_tokenName = tokenName;
      this.__qin_field_tokenValue = tokenValue;
      return null;
    })();
  }
  line(): number {
    return (__qin_binary__("!=", this.__qin_field_start, null) ? this.__qin_field_start.line() : 1.0);
  }
  column(): number {
    return (__qin_binary__("!=", this.__qin_field_start, null) ? this.__qin_field_start.column() : 1.0);
  }
  offset(): number {
    return (__qin_binary__("!=", this.__qin_field_start, null) ? this.__qin_field_start.index() : 0.0);
  }
  message(): string {
    return this.__qin_field_message;
  }
  start(): com_subhuti_struct_SubhutiPosition {
    return this.__qin_field_start;
  }
  end(): com_subhuti_struct_SubhutiPosition {
    return this.__qin_field_end;
  }
  tokenName(): string {
    return this.__qin_field_tokenName;
  }
  tokenValue(): string {
    return this.__qin_field_tokenValue;
  }
  equals(other: any): boolean {
    if (this === other) return true;
    if (!__qin_instanceof__(other, com_subhuti_parser_SubhutiRecoveryDiagnostic)) return false;
    const __qin_record_other: com_subhuti_parser_SubhutiRecoveryDiagnostic = other;
    return __qin_java_values_equal__(this.__qin_field_message, __qin_record_other.__qin_field_message)
      && __qin_java_values_equal__(this.__qin_field_start, __qin_record_other.__qin_field_start)
      && __qin_java_values_equal__(this.__qin_field_end, __qin_record_other.__qin_field_end)
      && __qin_java_values_equal__(this.__qin_field_tokenName, __qin_record_other.__qin_field_tokenName)
      && __qin_java_values_equal__(this.__qin_field_tokenValue, __qin_record_other.__qin_field_tokenValue);
  }
  hashCode(): number {
    let result = 1;
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_message);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_start);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_end);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_tokenName);
    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_tokenValue);
    return result;
  }
  toString(): string {
    return ["SubhutiRecoveryDiagnostic[", "message=", this.__qin_field_message, ", ", "start=", this.__qin_field_start, ", ", "end=", this.__qin_field_end, ", ", "tokenName=", this.__qin_field_tokenName, ", ", "tokenValue=", this.__qin_field_tokenValue, "]"].join("");
  }
}
const SubhutiRecoveryDiagnostic = com_subhuti_parser_SubhutiRecoveryDiagnostic;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m83_e_com_subhuti_parser_SubhutiRecoveryDiagnostic = __qin_export_init__(__qesm_m83_e_com_subhuti_parser_SubhutiRecoveryDiagnostic, com_subhuti_parser_SubhutiRecoveryDiagnostic);