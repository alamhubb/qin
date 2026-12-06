// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\parser\SubhutiTokenCache.ts
// moduleIndex: 60
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule60
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilHashMap = __qin_global__("__qesm_m15_e___QinJavaUtilHashMap");
const __qesm_m15_e___QinJavaUtilUnmodifiableMap = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableMap");
const __qesm_m15_e___QinJavaUtilArrays = __qin_global__("__qesm_m15_e___QinJavaUtilArrays");
const __qesm_m20_e_com_subhuti_struct_LexerMode = __qin_global__("__qesm_m20_e_com_subhuti_struct_LexerMode");
const __qesm_m32_e_com_subhuti_lexer_TokenCacheEntry = __qin_global__("__qesm_m32_e_com_subhuti_lexer_TokenCacheEntry");
const __qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey = __qin_global__("__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey");
const __qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey = __qin_global__("__qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey");
const __qesm_m60_e_com_subhuti_parser_SubhutiTokenCache = __qin_global__("__qesm_m60_e_com_subhuti_parser_SubhutiTokenCache");
const com_subhuti_lexer_TokenCacheEntry = __qin_export_get__(__qesm_m32_e_com_subhuti_lexer_TokenCacheEntry);
const TokenCacheEntry = __qin_export_get__(__qesm_m32_e_com_subhuti_lexer_TokenCacheEntry);
const com_subhuti_struct_LexerMode = __qin_export_get__(__qesm_m20_e_com_subhuti_struct_LexerMode);
const LexerMode = __qin_export_get__(__qesm_m20_e_com_subhuti_struct_LexerMode);
const com_subhuti_parser_SubhutiTokenCacheLookupKey = __qin_export_get__(__qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey);
const SubhutiTokenCacheLookupKey = __qin_export_get__(__qesm_m59_e_com_subhuti_parser_SubhutiTokenCacheLookupKey);
const com_subhuti_parser_SubhutiTokenCacheKey = __qin_export_get__(__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey);
const SubhutiTokenCacheKey = __qin_export_get__(__qesm_m58_e_com_subhuti_parser_SubhutiTokenCacheKey);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilHashMap = __qin_export_get__(__qesm_m15_e___QinJavaUtilHashMap);
const __QinJavaUtilUnmodifiableMap = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableMap);
const __QinJavaUtilArrays = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrays);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const HashMap = __QinJavaUtilHashMap;
const Arrays = __QinJavaUtilArrays;
class com_subhuti_parser_SubhutiTokenCache {
  __qin_field_sourceLength: number | null = 0 as any;
  __qin_field_directCanonicalModes: boolean | null = false as any;
  __qin_field_contextualEntries: __QinJavaUtilHashMap<com_subhuti_parser_SubhutiTokenCacheKey, com_subhuti_lexer_TokenCacheEntry> | null = null as any;
  __qin_field_contextualLookupKey: com_subhuti_parser_SubhutiTokenCacheLookupKey | null = null as any;
  __qin_field_defaultEntries: com_subhuti_lexer_TokenCacheEntry[] | null = null as any;
  __qin_field_templateTailEntries: com_subhuti_lexer_TokenCacheEntry[] | null = null as any;
  __qin_field_regexpEntries: com_subhuti_lexer_TokenCacheEntry[] | null = null as any;
  __qin_field_directEntryCount: number | null = 0 as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 2 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "boolean") {
      const sourceLength: any = __qin_args[0];
      const dependsOnPreviousTokenName: any = __qin_args[1];
      this.__qin_constructor_com_subhuti_parser_SubhutiTokenCache_2_0(sourceLength, dependsOnPreviousTokenName);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiTokenCache/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_parser_SubhutiTokenCache_2_0(sourceLength: number, dependsOnPreviousTokenName: boolean): void {
    this.__qin_field_sourceLength = 0;
    this.__qin_field_directCanonicalModes = false;
    this.__qin_field_contextualEntries = new __QinJavaUtilHashMap();
    this.__qin_field_contextualLookupKey = new com_subhuti_parser_SubhutiTokenCacheLookupKey();
    this.__qin_field_defaultEntries = null;
    this.__qin_field_templateTailEntries = null;
    this.__qin_field_regexpEntries = null;
    this.__qin_field_directEntryCount = 0;
    this.__qin_field_sourceLength = Math.max(0.0, sourceLength);
    this.__qin_field_directCanonicalModes = (!dependsOnPreviousTokenName);
  }
  get(index: number, mode: com_subhuti_struct_LexerMode, previousTokenName: string): com_subhuti_lexer_TokenCacheEntry {
    if (this.canUseDirectIndex(index)) {
      if ((__qin_binary__("==", mode, null) || com_subhuti_struct_LexerMode.__qin_field_DEFAULT_MODE.equals(mode))) {
        return (__qin_binary__("==", this.__qin_field_defaultEntries, null) ? null : this.__qin_field_defaultEntries[index]);
      }
      if (com_subhuti_struct_LexerMode.__qin_field_TEMPLATE_TAIL.equals(mode)) {
        return (__qin_binary__("==", this.__qin_field_templateTailEntries, null) ? null : this.__qin_field_templateTailEntries[index]);
      }
      if (com_subhuti_struct_LexerMode.__qin_field_REGEXP.equals(mode)) {
        return (__qin_binary__("==", this.__qin_field_regexpEntries, null) ? null : this.__qin_field_regexpEntries[index]);
      }
    }
    let contextualPreviousTokenName: string = (this.__qin_field_directCanonicalModes ? null : previousTokenName);
    return this.__qin_field_contextualEntries.get(this.__qin_field_contextualLookupKey.reset(index, mode, contextualPreviousTokenName));
  }
  put(...__qin_args: any[]): any {
    if (__qin_args.length === 4 && typeof __qin_args[0] === "number" && (__qin_args[1] === null || __qin_instanceof__(__qin_args[1], com_subhuti_struct_LexerMode)) && (__qin_args[2] === null || typeof __qin_args[2] === "string") && (__qin_args[3] === null || __qin_instanceof__(__qin_args[3], com_subhuti_lexer_TokenCacheEntry))) return this.__qin_overload_put_4_0(__qin_args[0], __qin_args[1], __qin_args[2], __qin_args[3]);
    if (__qin_args.length === 3 && true && typeof __qin_args[1] === "number" && (__qin_args[2] === null || __qin_instanceof__(__qin_args[2], com_subhuti_lexer_TokenCacheEntry))) return this.__qin_overload_put_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
    throw new Error("Unsupported Java overload: put/" + __qin_args.length);
  }
  __qin_overload_put_4_0(index: number, mode: com_subhuti_struct_LexerMode, previousTokenName: string, entry: com_subhuti_lexer_TokenCacheEntry): void {
    if (this.canUseDirectIndex(index)) {
      if ((__qin_binary__("==", mode, null) || com_subhuti_struct_LexerMode.__qin_field_DEFAULT_MODE.equals(mode))) {
        this.__qin_field_defaultEntries = this.put(this.__qin_field_defaultEntries, index, entry);
        return null;
      }
      if (com_subhuti_struct_LexerMode.__qin_field_TEMPLATE_TAIL.equals(mode)) {
        this.__qin_field_templateTailEntries = this.put(this.__qin_field_templateTailEntries, index, entry);
        return null;
      }
      if (com_subhuti_struct_LexerMode.__qin_field_REGEXP.equals(mode)) {
        this.__qin_field_regexpEntries = this.put(this.__qin_field_regexpEntries, index, entry);
        return null;
      }
    }
    let contextualPreviousTokenName: string = (this.__qin_field_directCanonicalModes ? null : previousTokenName);
    this.__qin_field_contextualEntries.put(new com_subhuti_parser_SubhutiTokenCacheKey(index, mode, contextualPreviousTokenName), entry);
    return null;
  }
  __qin_overload_put_3_1(entries: com_subhuti_lexer_TokenCacheEntry[], index: number, entry: com_subhuti_lexer_TokenCacheEntry): com_subhuti_lexer_TokenCacheEntry[] {
    let nextEntries: com_subhuti_lexer_TokenCacheEntry[] = entries;
    if (__qin_binary__("==", nextEntries, null)) {
      nextEntries = Array.from({ length: __qin_binary__("+", this.__qin_field_sourceLength, 1.0) }, () => null);
    }
    if ((__qin_binary__("==", nextEntries[index], null) && __qin_binary__("!=", entry, null))) {
      this.__qin_field_directEntryCount++;
    }
    nextEntries[index] = entry;
    return nextEntries;
  }
  isEmpty(): boolean {
    return (__qin_binary__("==", this.__qin_field_directEntryCount, 0.0) && this.__qin_field_contextualEntries.isEmpty());
  }
  clear(): void {
    com_subhuti_parser_SubhutiTokenCache.clear(this.__qin_field_defaultEntries);
    com_subhuti_parser_SubhutiTokenCache.clear(this.__qin_field_templateTailEntries);
    com_subhuti_parser_SubhutiTokenCache.clear(this.__qin_field_regexpEntries);
    this.__qin_field_directEntryCount = 0.0;
    this.__qin_field_contextualEntries.clear();
    return null;
  }
  canUseDirectIndex(index: number): boolean {
    return (this.__qin_field_directCanonicalModes && __qin_binary__(">=", index, 0.0) && __qin_binary__("<=", index, this.__qin_field_sourceLength));
  }
  static clear(entries: com_subhuti_lexer_TokenCacheEntry[]): void {
    if (__qin_binary__("!=", entries, null)) {
      __QinJavaUtilArrays.fill(entries, null);
    }
    return null;
  }
}
const SubhutiTokenCache = com_subhuti_parser_SubhutiTokenCache;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m60_e_com_subhuti_parser_SubhutiTokenCache = __qin_export_init__(__qesm_m60_e_com_subhuti_parser_SubhutiTokenCache, com_subhuti_parser_SubhutiTokenCache);