// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\struct\SubhutiPosition.ts
// moduleIndex: 21
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule21
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m21_e_com_subhuti_struct_SubhutiPosition = __qin_global__("__qesm_m21_e_com_subhuti_struct_SubhutiPosition");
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
class com_subhuti_struct_SubhutiPosition {
  __qin_field_line: number | null = 0 as any;
  __qin_field_column: number | null = 0 as any;
  __qin_field_index: number | null = 0 as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 3 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "number" && typeof __qin_args[2] === "number") {
      const line: any = __qin_args[0];
      const column: any = __qin_args[1];
      const index: any = __qin_args[2];
      this.__qin_constructor_com_subhuti_struct_SubhutiPosition_3_0(line, column, index);
      return;
    }
    if (__qin_args.length === 2 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "number") {
      const line: any = __qin_args[0];
      const column: any = __qin_args[1];
      this.__qin_constructor_com_subhuti_struct_SubhutiPosition_2_1(line, column);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiPosition/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_struct_SubhutiPosition_3_0(line: number, column: number, index: number): void {
    this.__qin_field_line = 0;
    this.__qin_field_column = 0;
    this.__qin_field_index = 0;
    this.__qin_field_line = line;
    this.__qin_field_column = column;
    this.__qin_field_index = index;
  }
  __qin_constructor_com_subhuti_struct_SubhutiPosition_2_1(line: number, column: number): void {
    ((...__qin_delegate_args) => { if (__qin_delegate_args.length === 3 && typeof __qin_delegate_args[0] === "number" && typeof __qin_delegate_args[1] === "number" && typeof __qin_delegate_args[2] === "number") { return this.__qin_constructor_com_subhuti_struct_SubhutiPosition_3_0(...__qin_delegate_args); } throw new Error("Unsupported Java constructor delegation: SubhutiPosition/" + __qin_delegate_args.length); })(line, column, 0.0);
  }
  getLine(): number {
    return this.__qin_field_line;
  }
  getColumn(): number {
    return this.__qin_field_column;
  }
  getIndex(): number {
    return this.__qin_field_index;
  }
  line(): number {
    return this.__qin_field_line;
  }
  column(): number {
    return this.__qin_field_column;
  }
  index(): number {
    return this.__qin_field_index;
  }
  static of(line: number, column: number, index: number): com_subhuti_struct_SubhutiPosition {
    return new com_subhuti_struct_SubhutiPosition(line, column, index);
  }
  static start(): com_subhuti_struct_SubhutiPosition {
    return new com_subhuti_struct_SubhutiPosition(1.0, 1.0, 0.0);
  }
  advance(...__qin_args: any[]): com_subhuti_struct_SubhutiPosition {
    if (__qin_args.length === 1 && typeof __qin_args[0] === "number") return this.__qin_overload_advance_1_0(__qin_args[0]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_advance_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: advance/" + __qin_args.length);
  }
  __qin_overload_advance_1_0(ch: number): com_subhuti_struct_SubhutiPosition {
    if ((__qin_binary__("==", ch, "\n") || __qin_binary__("==", ch, "\r") || __qin_binary__("==", ch, " ") || __qin_binary__("==", ch, " "))) {
      return new com_subhuti_struct_SubhutiPosition(__qin_binary__("+", this.__qin_field_line, 1.0), 1.0, __qin_binary__("+", this.__qin_field_index, 1.0));
    }
    return new com_subhuti_struct_SubhutiPosition(this.__qin_field_line, __qin_binary__("+", this.__qin_field_column, 1.0), __qin_binary__("+", this.__qin_field_index, 1.0));
  }
  __qin_overload_advance_1_1(text: string): com_subhuti_struct_SubhutiPosition {
    let pos: com_subhuti_struct_SubhutiPosition = this;
    let i: number = 0.0;
    while (__qin_binary__("<", i, __QinJavaLangString.length(text))) {
      let ch: number = __QinJavaLangString.charAt(text, i);
      if (__qin_binary__("==", ch, "\r")) {
        pos = pos.advance("\r");
        if ((__qin_binary__("<", __qin_binary__("+", i, 1.0), __QinJavaLangString.length(text)) && __qin_binary__("==", __QinJavaLangString.charAt(text, __qin_binary__("+", i, 1.0)), "\n"))) {
          i += 2.0;
          continue;
        }
      } else {
        if ((__qin_binary__("==", ch, "\n") || __qin_binary__("==", ch, " ") || __qin_binary__("==", ch, " "))) {
          pos = pos.advance(ch);
        } else {
          pos = pos.advance(ch);
        }
      }
      i++;
    }
    return pos;
  }
  toString(): string {
    return __QinJavaLangString.format("%d:%d", this.__qin_field_line, this.__qin_field_column);
  }
  equals(obj: any): boolean {
    if (__qin_binary__("==", this, obj)) {
      return true;
    }
    if ((__qin_binary__("==", obj, null) || __qin_binary__("!=", this.getClass(), obj.getClass()))) {
      return false;
    }
    let that: com_subhuti_struct_SubhutiPosition = (obj as com_subhuti_struct_SubhutiPosition);
    return (__qin_binary__("==", this.__qin_field_line, that.__qin_field_line) && __qin_binary__("==", this.__qin_field_column, that.__qin_field_column) && __qin_binary__("==", this.__qin_field_index, that.__qin_field_index));
  }
  hashCode(): number {
    return __qin_binary__("+", __qin_binary__("*", 31.0, __qin_binary__("+", __qin_binary__("*", 31.0, this.__qin_field_line), this.__qin_field_column)), this.__qin_field_index);
  }
}
const SubhutiPosition = com_subhuti_struct_SubhutiPosition;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m21_e_com_subhuti_struct_SubhutiPosition = __qin_export_init__(__qesm_m21_e_com_subhuti_struct_SubhutiPosition, com_subhuti_struct_SubhutiPosition);