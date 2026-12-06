// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\struct\SubhutiSourceLocation.ts
// moduleIndex: 28
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule28
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m21_e_com_subhuti_struct_SubhutiPosition = __qin_global__("__qesm_m21_e_com_subhuti_struct_SubhutiPosition");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder");
const com_subhuti_struct_SubhutiPosition = __qin_export_get__(__qesm_m21_e_com_subhuti_struct_SubhutiPosition);
const SubhutiPosition = __qin_export_get__(__qesm_m21_e_com_subhuti_struct_SubhutiPosition);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_subhuti_struct_SubhutiSourceLocation {
  __qin_field_type: string | null = null as any;
  __qin_field_value: string | null = null as any;
  __qin_field_newLine: boolean | null = null as any;
  __qin_field_start: com_subhuti_struct_SubhutiPosition | null = null as any;
  __qin_field_end: com_subhuti_struct_SubhutiPosition | null = null as any;
  __qin_field_filename: string | null = null as any;
  __qin_field_identifierName: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 7 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || typeof __qin_args[2] === "boolean") && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_subhuti_struct_SubhutiPosition)) && (__qin_args[4] === null || __qin_instanceof__(__qin_args[4], com_subhuti_struct_SubhutiPosition)) && (__qin_args[5] === null || typeof __qin_args[5] === "string") && (__qin_args[6] === null || typeof __qin_args[6] === "string")) {
      const type: any = __qin_args[0];
      const value: any = __qin_args[1];
      const newLine: any = __qin_args[2];
      const start: any = __qin_args[3];
      const end: any = __qin_args[4];
      const filename: any = __qin_args[5];
      const identifierName: any = __qin_args[6];
      this.__qin_constructor_com_subhuti_struct_SubhutiSourceLocation_7_0(type, value, newLine, start, end, filename, identifierName);
      return;
    }
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_subhuti_struct_SubhutiPosition)) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_SubhutiPosition))) {
      const type: any = __qin_args[0];
      const start: any = __qin_args[1];
      const end: any = __qin_args[2];
      this.__qin_constructor_com_subhuti_struct_SubhutiSourceLocation_3_1(type, start, end);
      return;
    }
    if (__qin_args.length === 4 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_SubhutiPosition)) && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_subhuti_struct_SubhutiPosition))) {
      const type: any = __qin_args[0];
      const value: any = __qin_args[1];
      const start: any = __qin_args[2];
      const end: any = __qin_args[3];
      this.__qin_constructor_com_subhuti_struct_SubhutiSourceLocation_4_2(type, value, start, end);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiSourceLocation/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_struct_SubhutiSourceLocation_7_0(type: string, value: string, newLine: boolean | null, start: com_subhuti_struct_SubhutiPosition, end: com_subhuti_struct_SubhutiPosition, filename: string, identifierName: string): void {
    this.__qin_field_type = null;
    this.__qin_field_value = null;
    this.__qin_field_newLine = null;
    this.__qin_field_start = null;
    this.__qin_field_end = null;
    this.__qin_field_filename = null;
    this.__qin_field_identifierName = null;
    this.__qin_field_type = type;
    this.__qin_field_value = value;
    this.__qin_field_newLine = newLine;
    this.__qin_field_start = start;
    this.__qin_field_end = end;
    this.__qin_field_filename = filename;
    this.__qin_field_identifierName = identifierName;
  }
  __qin_constructor_com_subhuti_struct_SubhutiSourceLocation_3_1(type: string, start: com_subhuti_struct_SubhutiPosition, end: com_subhuti_struct_SubhutiPosition): void {
    ((...__qin_delegate_args) => { if (__qin_delegate_args.length === 7 && (__qin_delegate_args[0] === null || typeof __qin_delegate_args[0] === "string") && (__qin_delegate_args[1] === null || typeof __qin_delegate_args[1] === "string") && (__qin_delegate_args[2] === null || typeof __qin_delegate_args[2] === "boolean") && (__qin_delegate_args[3] === null || __qin_instanceof__(__qin_delegate_args[3], com_subhuti_struct_SubhutiPosition)) && (__qin_delegate_args[4] === null || __qin_instanceof__(__qin_delegate_args[4], com_subhuti_struct_SubhutiPosition)) && (__qin_delegate_args[5] === null || typeof __qin_delegate_args[5] === "string") && (__qin_delegate_args[6] === null || typeof __qin_delegate_args[6] === "string")) { return this.__qin_constructor_com_subhuti_struct_SubhutiSourceLocation_7_0(...__qin_delegate_args); } throw new Error("Unsupported Java constructor delegation: SubhutiSourceLocation/" + __qin_delegate_args.length); })(type, null, null, start, end, null, null);
  }
  __qin_constructor_com_subhuti_struct_SubhutiSourceLocation_4_2(type: string, value: string, start: com_subhuti_struct_SubhutiPosition, end: com_subhuti_struct_SubhutiPosition): void {
    ((...__qin_delegate_args) => { if (__qin_delegate_args.length === 7 && (__qin_delegate_args[0] === null || typeof __qin_delegate_args[0] === "string") && (__qin_delegate_args[1] === null || typeof __qin_delegate_args[1] === "string") && (__qin_delegate_args[2] === null || typeof __qin_delegate_args[2] === "boolean") && (__qin_delegate_args[3] === null || __qin_instanceof__(__qin_delegate_args[3], com_subhuti_struct_SubhutiPosition)) && (__qin_delegate_args[4] === null || __qin_instanceof__(__qin_delegate_args[4], com_subhuti_struct_SubhutiPosition)) && (__qin_delegate_args[5] === null || typeof __qin_delegate_args[5] === "string") && (__qin_delegate_args[6] === null || typeof __qin_delegate_args[6] === "string")) { return this.__qin_constructor_com_subhuti_struct_SubhutiSourceLocation_7_0(...__qin_delegate_args); } throw new Error("Unsupported Java constructor delegation: SubhutiSourceLocation/" + __qin_delegate_args.length); })(type, value, null, start, end, null, null);
  }
  getType(): string {
    return this.__qin_field_type;
  }
  getValue(): string {
    return this.__qin_field_value;
  }
  getNewLine(): boolean | null {
    return this.__qin_field_newLine;
  }
  getStart(): com_subhuti_struct_SubhutiPosition {
    return this.__qin_field_start;
  }
  getEnd(): com_subhuti_struct_SubhutiPosition {
    return this.__qin_field_end;
  }
  getFilename(): string {
    return this.__qin_field_filename;
  }
  getIdentifierName(): string {
    return this.__qin_field_identifierName;
  }
  static of(...__qin_args: any[]): com_subhuti_struct_SubhutiSourceLocation {
    if (__qin_args.length === 2 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_subhuti_struct_SubhutiPosition)) && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_subhuti_struct_SubhutiPosition))) return this.__qin_overload_of_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_subhuti_struct_SubhutiPosition)) && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_SubhutiPosition))) return this.__qin_overload_of_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
    throw new Error("Unsupported Java overload: of/" + __qin_args.length);
  }
  static __qin_overload_of_2_0(start: com_subhuti_struct_SubhutiPosition, end: com_subhuti_struct_SubhutiPosition): com_subhuti_struct_SubhutiSourceLocation {
    return new com_subhuti_struct_SubhutiSourceLocation(null, start, end);
  }
  static __qin_overload_of_3_1(type: string, start: com_subhuti_struct_SubhutiPosition, end: com_subhuti_struct_SubhutiPosition): com_subhuti_struct_SubhutiSourceLocation {
    return new com_subhuti_struct_SubhutiSourceLocation(type, start, end);
  }
  static ofWithValue(type: string, value: string, start: com_subhuti_struct_SubhutiPosition, end: com_subhuti_struct_SubhutiPosition): com_subhuti_struct_SubhutiSourceLocation {
    return new com_subhuti_struct_SubhutiSourceLocation(type, value, start, end);
  }
  merge(other: com_subhuti_struct_SubhutiSourceLocation): com_subhuti_struct_SubhutiSourceLocation {
    return new com_subhuti_struct_SubhutiSourceLocation(this.__qin_field_type, (__qin_binary__("<=", this.__qin_field_start.getIndex(), other.__qin_field_start.getIndex()) ? this.__qin_field_start : other.__qin_field_start), (__qin_binary__(">=", this.__qin_field_end.getIndex(), other.__qin_field_end.getIndex()) ? this.__qin_field_end : other.__qin_field_end));
  }
  static builder(): com_subhuti_struct_SubhutiSourceLocation$Builder {
    return new com_subhuti_struct_SubhutiSourceLocation$Builder();
  }
  start(): com_subhuti_struct_SubhutiPosition {
    return this.__qin_field_start;
  }
  end(): com_subhuti_struct_SubhutiPosition {
    return this.__qin_field_end;
  }
  toString(): string {
    if ((__qin_binary__("!=", this.__qin_field_start, null) && __qin_binary__("!=", this.__qin_field_end, null))) {
      return __QinJavaLangString.format("[%s - %s]", this.__qin_field_start, this.__qin_field_end);
    }
    return "SubhutiSourceLocation{}";
  }
}
const SubhutiSourceLocation = com_subhuti_struct_SubhutiSourceLocation;
class com_subhuti_struct_SubhutiSourceLocation$Builder {
  __qin_field_type: string | null = null as any;
  __qin_field_value: string | null = null as any;
  __qin_field_newLine: boolean | null = null as any;
  __qin_field_start: com_subhuti_struct_SubhutiPosition | null = null as any;
  __qin_field_end: com_subhuti_struct_SubhutiPosition | null = null as any;
  __qin_field_filename: string | null = null as any;
  __qin_field_identifierName: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SubhutiSourceLocation$Builder/" + __qin_args.length);
    }
    this.__qin_field_type = null;
    this.__qin_field_value = null;
    this.__qin_field_newLine = null;
    this.__qin_field_start = null;
    this.__qin_field_end = null;
    this.__qin_field_filename = null;
    this.__qin_field_identifierName = null;
  }
  type(type: string): com_subhuti_struct_SubhutiSourceLocation$Builder {
    this.__qin_field_type = type;
    return this;
  }
  value(value: string): com_subhuti_struct_SubhutiSourceLocation$Builder {
    this.__qin_field_value = value;
    return this;
  }
  newLine(newLine: boolean | null): com_subhuti_struct_SubhutiSourceLocation$Builder {
    this.__qin_field_newLine = newLine;
    return this;
  }
  start(start: com_subhuti_struct_SubhutiPosition): com_subhuti_struct_SubhutiSourceLocation$Builder {
    this.__qin_field_start = start;
    return this;
  }
  end(end: com_subhuti_struct_SubhutiPosition): com_subhuti_struct_SubhutiSourceLocation$Builder {
    this.__qin_field_end = end;
    return this;
  }
  filename(filename: string): com_subhuti_struct_SubhutiSourceLocation$Builder {
    this.__qin_field_filename = filename;
    return this;
  }
  identifierName(identifierName: string): com_subhuti_struct_SubhutiSourceLocation$Builder {
    this.__qin_field_identifierName = identifierName;
    return this;
  }
  build(): com_subhuti_struct_SubhutiSourceLocation {
    return new com_subhuti_struct_SubhutiSourceLocation(this.__qin_field_type, this.__qin_field_value, this.__qin_field_newLine, this.__qin_field_start, this.__qin_field_end, this.__qin_field_filename, this.__qin_field_identifierName);
  }
}
const SubhutiSourceLocation$Builder = com_subhuti_struct_SubhutiSourceLocation$Builder;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation = __qin_export_init__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation, com_subhuti_struct_SubhutiSourceLocation);
const __qesm_init___qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_export_init__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder, com_subhuti_struct_SubhutiSourceLocation$Builder);