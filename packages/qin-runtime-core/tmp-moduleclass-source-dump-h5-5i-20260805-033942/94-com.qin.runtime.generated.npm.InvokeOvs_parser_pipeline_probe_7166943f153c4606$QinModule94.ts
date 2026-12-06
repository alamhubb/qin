// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\lexer\TokenFactory.ts
// moduleIndex: 94
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule94
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m20_e_com_subhuti_struct_LexerMode = __qin_global__("__qesm_m20_e_com_subhuti_struct_LexerMode");
const __qesm_m27_e_com_subhuti_struct_SubhutiCreateToken = __qin_global__("__qesm_m27_e_com_subhuti_struct_SubhutiCreateToken");
const __qesm_m27_e_com_subhuti_struct_SubhutiCreateToken$Builder = __qin_global__("__qesm_m27_e_com_subhuti_struct_SubhutiCreateToken$Builder");
const __qesm_m93_e_com_subhuti_lexer_RegexUtils = __qin_global__("__qesm_m93_e_com_subhuti_lexer_RegexUtils");
const __qesm_m94_e_com_subhuti_lexer_TokenFactory = __qin_global__("__qesm_m94_e_com_subhuti_lexer_TokenFactory");
const com_subhuti_struct_LexerMode = __qin_export_get__(__qesm_m20_e_com_subhuti_struct_LexerMode);
const LexerMode = __qin_export_get__(__qesm_m20_e_com_subhuti_struct_LexerMode);
const com_subhuti_struct_SubhutiCreateToken = __qin_export_get__(__qesm_m27_e_com_subhuti_struct_SubhutiCreateToken);
const SubhutiCreateToken = __qin_export_get__(__qesm_m27_e_com_subhuti_struct_SubhutiCreateToken);
const com_subhuti_struct_SubhutiCreateToken$Builder = __qin_export_get__(__qesm_m27_e_com_subhuti_struct_SubhutiCreateToken$Builder);
const com_subhuti_lexer_RegexUtils = __qin_export_get__(__qesm_m93_e_com_subhuti_lexer_RegexUtils);
const RegexUtils = __qin_export_get__(__qesm_m93_e_com_subhuti_lexer_RegexUtils);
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
class com_subhuti_lexer_TokenFactory {
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: TokenFactory/" + __qin_args.length);
    }
  }
  static createKeywordToken(...__qin_args: any[]): com_subhuti_struct_SubhutiCreateToken {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string")) return this.__qin_overload_createKeywordToken_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_LexerMode))) return this.__qin_overload_createKeywordToken_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
    throw new Error("Unsupported Java overload: createKeywordToken/" + __qin_args.length);
  }
  static __qin_overload_createKeywordToken_2_0(name: string, keyword: string): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createKeywordToken(name, keyword, null);
  }
  static __qin_overload_createKeywordToken_3_1(name: string, keyword: string, mode: com_subhuti_struct_LexerMode): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_struct_SubhutiCreateToken.builder().name(name).pattern(com_subhuti_lexer_RegexUtils.escapeRegex(keyword)).fixedValue(keyword).mode(mode).negativeLookahead("[a-zA-Z0-9_$]").build();
  }
  static createValueRegToken(...__qin_args: any[]): com_subhuti_struct_SubhutiCreateToken {
    if (__qin_args.length === 4 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || typeof __qin_args[2] === "string") && typeof __qin_args[3] === "boolean") return this.__qin_overload_createValueRegToken_4_0(__qin_args[0], __qin_args[1], __qin_args[2], __qin_args[3]);
    if (__qin_args.length === 5 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || typeof __qin_args[2] === "string") && typeof __qin_args[3] === "boolean" && (__qin_args[4] === null || __qin_instanceof__(__qin_args[4], com_subhuti_struct_LexerMode))) return this.__qin_overload_createValueRegToken_5_1(__qin_args[0], __qin_args[1], __qin_args[2], __qin_args[3], __qin_args[4]);
    throw new Error("Unsupported Java overload: createValueRegToken/" + __qin_args.length);
  }
  static __qin_overload_createValueRegToken_4_0(name: string, pattern: string, value: string, skip: boolean): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createValueRegToken(name, pattern, value, skip, null);
  }
  static __qin_overload_createValueRegToken_5_1(name: string, pattern: string, value: string, skip: boolean, mode: com_subhuti_struct_LexerMode): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_struct_SubhutiCreateToken.builder().name(name).pattern(pattern).fixedValue(value).skip(skip).mode(mode).build();
  }
  static createEmptyValueRegToken(...__qin_args: any[]): com_subhuti_struct_SubhutiCreateToken {
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_LexerMode))) return this.__qin_overload_createEmptyValueRegToken_3_0(__qin_args[0], __qin_args[1], __qin_args[2]);
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string")) return this.__qin_overload_createEmptyValueRegToken_2_1(__qin_args[0], __qin_args[1]);
    throw new Error("Unsupported Java overload: createEmptyValueRegToken/" + __qin_args.length);
  }
  static __qin_overload_createEmptyValueRegToken_3_0(name: string, pattern: string, mode: com_subhuti_struct_LexerMode): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_struct_SubhutiCreateToken.builder().name(name).pattern(pattern).mode(mode).build();
  }
  static __qin_overload_createEmptyValueRegToken_2_1(name: string, pattern: string): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createEmptyValueRegToken(name, pattern, null);
  }
  static createSkipToken(...__qin_args: any[]): com_subhuti_struct_SubhutiCreateToken {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string")) return this.__qin_overload_createSkipToken_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_LexerMode))) return this.__qin_overload_createSkipToken_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
    throw new Error("Unsupported Java overload: createSkipToken/" + __qin_args.length);
  }
  static __qin_overload_createSkipToken_2_0(name: string, pattern: string): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createSkipToken(name, pattern, null);
  }
  static __qin_overload_createSkipToken_3_1(name: string, pattern: string, mode: com_subhuti_struct_LexerMode): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_struct_SubhutiCreateToken.builder().name(name).pattern(pattern).skip(true).mode(mode).build();
  }
  static createOperatorToken(...__qin_args: any[]): com_subhuti_struct_SubhutiCreateToken {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string")) return this.__qin_overload_createOperatorToken_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_LexerMode))) return this.__qin_overload_createOperatorToken_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
    throw new Error("Unsupported Java overload: createOperatorToken/" + __qin_args.length);
  }
  static __qin_overload_createOperatorToken_2_0(name: string, operator: string): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createOperatorToken(name, operator, null);
  }
  static __qin_overload_createOperatorToken_3_1(name: string, operator: string, mode: com_subhuti_struct_LexerMode): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createValueRegToken(name, com_subhuti_lexer_RegexUtils.escapeRegex(operator), operator, false, mode);
  }
  static createPunctuationToken(...__qin_args: any[]): com_subhuti_struct_SubhutiCreateToken {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string")) return this.__qin_overload_createPunctuationToken_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 3 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string") && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_struct_LexerMode))) return this.__qin_overload_createPunctuationToken_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
    throw new Error("Unsupported Java overload: createPunctuationToken/" + __qin_args.length);
  }
  static __qin_overload_createPunctuationToken_2_0(name: string, punctuation: string): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createPunctuationToken(name, punctuation, null);
  }
  static __qin_overload_createPunctuationToken_3_1(name: string, punctuation: string, mode: com_subhuti_struct_LexerMode): com_subhuti_struct_SubhutiCreateToken {
    return com_subhuti_lexer_TokenFactory.createValueRegToken(name, com_subhuti_lexer_RegexUtils.escapeRegex(punctuation), punctuation, false, mode);
  }
}
const TokenFactory = com_subhuti_lexer_TokenFactory;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m94_e_com_subhuti_lexer_TokenFactory = __qin_export_init__(__qesm_m94_e_com_subhuti_lexer_TokenFactory, com_subhuti_lexer_TokenFactory);