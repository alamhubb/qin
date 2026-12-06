// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\lexer\TokenCacheEntry.ts
// moduleIndex: 32
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule32
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m25_e_com_subhuti_struct_SubhutiMatchToken = __qin_global__("__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken");
const __qesm_m25_e_com_subhuti_struct_SubhutiMatchToken$Builder = __qin_global__("__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken$Builder");
const __qesm_m32_e_com_subhuti_lexer_TokenCacheEntry = __qin_global__("__qesm_m32_e_com_subhuti_lexer_TokenCacheEntry");
const com_subhuti_struct_SubhutiMatchToken = __qin_export_get__(__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken);
const SubhutiMatchToken = __qin_export_get__(__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken);
const com_subhuti_struct_SubhutiMatchToken$Builder = __qin_export_get__(__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken$Builder);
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
class com_subhuti_lexer_TokenCacheEntry {
  __qin_field_token: com_subhuti_struct_SubhutiMatchToken | null = null as any;
  __qin_field_nextCodeIndex: number | null = 0 as any;
  __qin_field_nextLine: number | null = 0 as any;
  __qin_field_nextColumn: number | null = 0 as any;
  __qin_field_tokenEndCodeIndex: number | null = 0 as any;
  __qin_field_lastTokenName: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 5 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_subhuti_struct_SubhutiMatchToken)) && typeof __qin_args[1] === "number" && typeof __qin_args[2] === "number" && typeof __qin_args[3] === "number" && (__qin_args[4] === null || typeof __qin_args[4] === "string")) {
      const token: any = __qin_args[0];
      const nextCodeIndex: any = __qin_args[1];
      const nextLine: any = __qin_args[2];
      const nextColumn: any = __qin_args[3];
      const lastTokenName: any = __qin_args[4];
      this.__qin_constructor_com_subhuti_lexer_TokenCacheEntry_5_0(token, nextCodeIndex, nextLine, nextColumn, lastTokenName);
      return;
    }
    if (__qin_args.length === 6 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_subhuti_struct_SubhutiMatchToken)) && typeof __qin_args[1] === "number" && typeof __qin_args[2] === "number" && typeof __qin_args[3] === "number" && (__qin_args[4] === null || typeof __qin_args[4] === "string") && typeof __qin_args[5] === "number") {
      const token: any = __qin_args[0];
      const nextCodeIndex: any = __qin_args[1];
      const nextLine: any = __qin_args[2];
      const nextColumn: any = __qin_args[3];
      const lastTokenName: any = __qin_args[4];
      const tokenEndCodeIndex: any = __qin_args[5];
      this.__qin_constructor_com_subhuti_lexer_TokenCacheEntry_6_1(token, nextCodeIndex, nextLine, nextColumn, lastTokenName, tokenEndCodeIndex);
      return;
    }
    throw new Error("Unsupported Java constructor overload: TokenCacheEntry/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_lexer_TokenCacheEntry_5_0(token: com_subhuti_struct_SubhutiMatchToken, nextCodeIndex: number, nextLine: number, nextColumn: number, lastTokenName: string): void {
    ((...__qin_delegate_args) => { if (__qin_delegate_args.length === 6 && (__qin_delegate_args[0] === null || __qin_instanceof__(__qin_delegate_args[0], com_subhuti_struct_SubhutiMatchToken)) && typeof __qin_delegate_args[1] === "number" && typeof __qin_delegate_args[2] === "number" && typeof __qin_delegate_args[3] === "number" && (__qin_delegate_args[4] === null || typeof __qin_delegate_args[4] === "string") && typeof __qin_delegate_args[5] === "number") { return this.__qin_constructor_com_subhuti_lexer_TokenCacheEntry_6_1(...__qin_delegate_args); } throw new Error("Unsupported Java constructor delegation: TokenCacheEntry/" + __qin_delegate_args.length); })(token, nextCodeIndex, nextLine, nextColumn, lastTokenName, nextCodeIndex);
  }
  __qin_constructor_com_subhuti_lexer_TokenCacheEntry_6_1(token: com_subhuti_struct_SubhutiMatchToken, nextCodeIndex: number, nextLine: number, nextColumn: number, lastTokenName: string, tokenEndCodeIndex: number): void {
    this.__qin_field_token = null;
    this.__qin_field_nextCodeIndex = 0;
    this.__qin_field_nextLine = 0;
    this.__qin_field_nextColumn = 0;
    this.__qin_field_tokenEndCodeIndex = 0;
    this.__qin_field_lastTokenName = null;
    this.__qin_field_token = token;
    this.__qin_field_nextCodeIndex = nextCodeIndex;
    this.__qin_field_nextLine = nextLine;
    this.__qin_field_nextColumn = nextColumn;
    this.__qin_field_lastTokenName = lastTokenName;
    this.__qin_field_tokenEndCodeIndex = tokenEndCodeIndex;
  }
  getToken(): any {
    return this.__qin_field_token;
  }
  getNextCodeIndex(): any {
    return this.__qin_field_nextCodeIndex;
  }
  getNextLine(): any {
    return this.__qin_field_nextLine;
  }
  getNextColumn(): any {
    return this.__qin_field_nextColumn;
  }
  getLastTokenName(): any {
    return this.__qin_field_lastTokenName;
  }
  getTokenEndCodeIndex(): any {
    return this.__qin_field_tokenEndCodeIndex;
  }
  toString(): any {
    return __QinJavaLangString.format("TokenCacheEntry(%s, next=%d:%d:%d)", this.__qin_field_token.getTokenName(), this.__qin_field_nextCodeIndex, this.__qin_field_nextLine, this.__qin_field_nextColumn);
  }
}
const TokenCacheEntry = com_subhuti_lexer_TokenCacheEntry;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m32_e_com_subhuti_lexer_TokenCacheEntry = __qin_export_init__(__qesm_m32_e_com_subhuti_lexer_TokenCacheEntry, com_subhuti_lexer_TokenCacheEntry);