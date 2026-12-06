// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\lookahead\SubhutiTokenLookahead.ts
// moduleIndex: 57
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule57
const __qesm_m1_e___qin_collection_size__ = __qin_global__("__qesm_m1_e___qin_collection_size__");
const __qesm_m1_e___qin_collection_get__ = __qin_global__("__qesm_m1_e___qin_collection_get__");
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m22_e_com_subhuti_struct_SubhutiMatchToken = __qin_global__("__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken");
const __qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder = __qin_global__("__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder");
const __qesm_m57_e_com_subhuti_lookahead_SubhutiTokenLookahead = __qin_global__("__qesm_m57_e_com_subhuti_lookahead_SubhutiTokenLookahead");
const com_subhuti_struct_SubhutiMatchToken = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken);
const SubhutiMatchToken = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken);
const com_subhuti_struct_SubhutiMatchToken$Builder = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
const __qin_collection_size__ = __qin_export_get__(__qesm_m1_e___qin_collection_size__);
const __qin_collection_get__ = __qin_export_get__(__qesm_m1_e___qin_collection_get__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const ArrayList = __QinJavaUtilArrayList;
class com_subhuti_lookahead_SubhutiTokenLookahead {
  __qin_field__parseSuccess: boolean | null = false as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SubhutiTokenLookahead/" + __qin_args.length);
    }
    this.__qin_field__parseSuccess = true;
  }
  isParserFail(): boolean {
    return (!this.__qin_field__parseSuccess);
  }
  setParseFail(): void {
    this.__qin_field__parseSuccess = false;
    return null;
  }
  getCurToken(): com_subhuti_struct_SubhutiMatchToken {
    return null;
  }
  peek(offset: number): com_subhuti_struct_SubhutiMatchToken {
    return null;
  }
  LA(offset: number): com_subhuti_struct_SubhutiMatchToken {
    return this.peek(offset);
  }
  peekSequence(count: number): __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken> {
    let result: __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken> = new __QinJavaUtilArrayList();
    for (let i: number = 1.0; __qin_binary__("<=", i, count); i++) {
      let token: com_subhuti_struct_SubhutiMatchToken = this.peek(i);
      if (__qin_binary__("==", token, null)) {
        break;
      }
      result.add(token);
    }
    return result;
  }
  lookahead(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_lookahead_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_lookahead_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookahead/" + __qin_args.length);
  }
  __qin_overload_lookahead_2_0(tokenName: string, offset: number): boolean {
    return (__qin_binary__("!=", this.peek(offset), null) && __QinJavaLangString.equals(tokenName, this.peek(offset).getTokenName()));
  }
  __qin_overload_lookahead_1_1(tokenName: string): boolean {
    return this.lookahead(tokenName, 1.0);
  }
  lookaheadNot(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_lookaheadNot_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_lookaheadNot_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookaheadNot/" + __qin_args.length);
  }
  __qin_overload_lookaheadNot_2_0(tokenName: string, offset: number): boolean {
    return (__qin_binary__("!=", this.peek(offset), null) ? (!__QinJavaLangString.equals(tokenName, this.peek(offset).getTokenName())) : true);
  }
  __qin_overload_lookaheadNot_1_1(tokenName: string): boolean {
    return this.lookaheadNot(tokenName, 1.0);
  }
  lookaheadIn(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_lookaheadIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_lookaheadIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookaheadIn/" + __qin_args.length);
  }
  __qin_overload_lookaheadIn_2_0(tokenNames: string[], offset: number): boolean {
    let token: com_subhuti_struct_SubhutiMatchToken = this.peek(offset);
    if (__qin_binary__("==", token, null)) {
      return false;
    }
    for (const name of tokenNames) {
      if (__QinJavaLangString.equals(name, token.getTokenName())) {
        return true;
      }
    }
    return false;
  }
  __qin_overload_lookaheadIn_1_1(tokenNames: string[]): boolean {
    return this.lookaheadIn(tokenNames, 1.0);
  }
  lookaheadNotIn(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_lookaheadNotIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_lookaheadNotIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookaheadNotIn/" + __qin_args.length);
  }
  __qin_overload_lookaheadNotIn_2_0(tokenNames: string[], offset: number): boolean {
    let token: com_subhuti_struct_SubhutiMatchToken = this.peek(offset);
    if (__qin_binary__("==", token, null)) {
      return true;
    }
    for (const name of tokenNames) {
      if (__QinJavaLangString.equals(name, token.getTokenName())) {
        return false;
      }
    }
    return true;
  }
  __qin_overload_lookaheadNotIn_1_1(tokenNames: string[]): boolean {
    return this.lookaheadNotIn(tokenNames, 1.0);
  }
  lookaheadSequence(...tokenNames: string[]): boolean {
    let peeked: __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken> = this.peekSequence(tokenNames.length);
    if (__qin_binary__("!=", __qin_collection_size__(peeked), tokenNames.length)) {
      return false;
    }
    for (let i: number = 0.0; __qin_binary__("<", i, tokenNames.length); i++) {
      if ((!__QinJavaLangString.equals(tokenNames[i], __qin_collection_get__(peeked, i).getTokenName()))) {
        return false;
      }
    }
    return true;
  }
  lookaheadNotSequence(...tokenNames: string[]): boolean {
    return (!this.lookaheadSequence(...tokenNames));
  }
  lookaheadSequenceNoLT(...tokenNames: string[]): boolean {
    let peeked: __QinJavaUtilList<com_subhuti_struct_SubhutiMatchToken> = this.peekSequence(tokenNames.length);
    if (__qin_binary__("!=", __qin_collection_size__(peeked), tokenNames.length)) {
      return false;
    }
    for (let i: number = 0.0; __qin_binary__("<", i, tokenNames.length); i++) {
      if ((!__QinJavaLangString.equals(tokenNames[i], __qin_collection_get__(peeked, i).getTokenName()))) {
        return false;
      }
      if ((__qin_binary__(">", i, 0.0) && __qin_collection_get__(peeked, i).hasLineBreakBefore())) {
        return false;
      }
    }
    return true;
  }
  lookaheadHasLineBreak(): boolean {
    return (__qin_binary__("!=", this.getCurToken(), null) && this.getCurToken().hasLineBreakBefore());
  }
  assertLookahead(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookahead_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_assertLookahead_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookahead/" + __qin_args.length);
  }
  __qin_overload_assertLookahead_2_0(tokenName: string, offset: number): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = this.lookahead(tokenName, offset);
    if ((!result)) {
      {
        const __qin_typed_receiver_1: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_1.setParseFail();
      }
    }
    return result;
  }
  __qin_overload_assertLookahead_1_1(tokenName: string): boolean {
    return this.assertLookahead(tokenName, 1.0);
  }
  assertLookaheadNot(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookaheadNot_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_assertLookaheadNot_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookaheadNot/" + __qin_args.length);
  }
  __qin_overload_assertLookaheadNot_2_0(tokenName: string, offset: number): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = this.lookaheadNot(tokenName, offset);
    if ((!result)) {
      {
        const __qin_typed_receiver_2: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_2.setParseFail();
      }
    }
    return result;
  }
  __qin_overload_assertLookaheadNot_1_1(tokenName: string): boolean {
    return this.assertLookaheadNot(tokenName, 1.0);
  }
  assertLookaheadIn(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookaheadIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_assertLookaheadIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookaheadIn/" + __qin_args.length);
  }
  __qin_overload_assertLookaheadIn_2_0(tokenNames: string[], offset: number): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = this.lookaheadIn(tokenNames, offset);
    if ((!result)) {
      {
        const __qin_typed_receiver_3: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_3.setParseFail();
      }
    }
    return result;
  }
  __qin_overload_assertLookaheadIn_1_1(tokenNames: string[]): boolean {
    return this.assertLookaheadIn(tokenNames, 1.0);
  }
  assertLookaheadNotIn(...__qin_args: any[]): boolean {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookaheadNotIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_assertLookaheadNotIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookaheadNotIn/" + __qin_args.length);
  }
  __qin_overload_assertLookaheadNotIn_2_0(tokenNames: string[], offset: number): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = this.lookaheadNotIn(tokenNames, offset);
    if ((!result)) {
      {
        const __qin_typed_receiver_4: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_4.setParseFail();
      }
    }
    return result;
  }
  __qin_overload_assertLookaheadNotIn_1_1(tokenNames: string[]): boolean {
    return this.assertLookaheadNotIn(tokenNames, 1.0);
  }
  assertLookaheadSequence(...tokenNames: string[]): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = this.lookaheadSequence(...tokenNames);
    if ((!result)) {
      {
        const __qin_typed_receiver_5: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_5.setParseFail();
      }
    }
    return result;
  }
  assertLookaheadNotSequence(...tokenNames: string[]): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = this.lookaheadNotSequence(...tokenNames);
    if ((!result)) {
      {
        const __qin_typed_receiver_6: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_6.setParseFail();
      }
    }
    return result;
  }
  assertLookaheadNotSequenceNoLT(...tokenNames: string[]): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = (!this.lookaheadSequenceNoLT(...tokenNames));
    if ((!result)) {
      {
        const __qin_typed_receiver_7: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_7.setParseFail();
      }
    }
    return result;
  }
  assertNoLineBreak(): boolean {
    if (this.isParserFail()) {
      return false;
    }
    let result: boolean = (!this.lookaheadHasLineBreak());
    if ((!result)) {
      {
        const __qin_typed_receiver_8: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_8.setParseFail();
      }
    }
    return result;
  }
  assertCondition(condition: boolean): boolean {
    if (this.isParserFail()) {
      return false;
    }
    if ((!condition)) {
      {
        const __qin_typed_receiver_9: com_subhuti_lookahead_SubhutiTokenLookahead = this;
        __qin_typed_receiver_9.setParseFail();
      }
    }
    return condition;
  }
  match(tokenName: string): boolean {
    return (__qin_binary__("!=", this.getCurToken(), null) && __QinJavaLangString.equals(tokenName, this.getCurToken().getTokenName()));
  }
}
const SubhutiTokenLookahead = com_subhuti_lookahead_SubhutiTokenLookahead;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m57_e_com_subhuti_lookahead_SubhutiTokenLookahead = __qin_export_init__(__qesm_m57_e_com_subhuti_lookahead_SubhutiTokenLookahead, com_subhuti_lookahead_SubhutiTokenLookahead);