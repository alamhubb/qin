// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\lexer\LexerState.ts
// moduleIndex: 31
// className: com.qin.runtime.generated.npm.InvokeCsstsCompilerProbe$QinModule31
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m31_e_com_subhuti_lexer_LexerState = __qin_global__("__qesm_m31_e_com_subhuti_lexer_LexerState");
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
class com_subhuti_lexer_LexerState {
  __qin_field_position: number | null = null as any;
  __qin_field_rowNum: number | null = null as any;
  __qin_field_columnNum: number | null = null as any;
  __qin_field_lastTokenRowNum: number | null = null as any;
  __qin_field_lastTokenName: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 5 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "number" && typeof __qin_args[2] === "number" && typeof __qin_args[3] === "number" && (__qin_args[4] === null || typeof __qin_args[4] === "string")) {
      const position: any = __qin_args[0];
      const rowNum: any = __qin_args[1];
      const columnNum: any = __qin_args[2];
      const lastTokenRowNum: any = __qin_args[3];
      const lastTokenName: any = __qin_args[4];
      this.__qin_constructor_com_subhuti_lexer_LexerState_5_0(position, rowNum, columnNum, lastTokenRowNum, lastTokenName);
      return;
    }
    throw new Error("Unsupported Java constructor overload: LexerState/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_lexer_LexerState_5_0(position: number, rowNum: number, columnNum: number, lastTokenRowNum: number, lastTokenName: string): void {
    this.__qin_field_position = null;
    this.__qin_field_rowNum = null;
    this.__qin_field_columnNum = null;
    this.__qin_field_lastTokenRowNum = null;
    this.__qin_field_lastTokenName = null;
    this.__qin_field_position = position;
    this.__qin_field_rowNum = rowNum;
    this.__qin_field_columnNum = columnNum;
    this.__qin_field_lastTokenRowNum = lastTokenRowNum;
    this.__qin_field_lastTokenName = lastTokenName;
  }
  static initial(): any {
    return new com_subhuti_lexer_LexerState(0.0, 1.0, 1.0, 1.0, null);
  }
  getPosition(): any {
    return this.__qin_field_position;
  }
  getRowNum(): any {
    return this.__qin_field_rowNum;
  }
  getColumnNum(): any {
    return this.__qin_field_columnNum;
  }
  getLastTokenRowNum(): any {
    return this.__qin_field_lastTokenRowNum;
  }
  getLastTokenName(): any {
    return this.__qin_field_lastTokenName;
  }
  toString(): any {
    return __QinJavaLangString.format("LexerState(pos=%d, line=%d, col=%d)", this.__qin_field_position, this.__qin_field_rowNum, this.__qin_field_columnNum);
  }
}
const LexerState = com_subhuti_lexer_LexerState;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m31_e_com_subhuti_lexer_LexerState = __qin_export_init__(__qesm_m31_e_com_subhuti_lexer_LexerState, com_subhuti_lexer_LexerState);