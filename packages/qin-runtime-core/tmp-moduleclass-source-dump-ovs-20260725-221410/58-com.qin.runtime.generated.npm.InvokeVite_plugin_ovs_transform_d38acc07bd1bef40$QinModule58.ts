// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\lookahead\SubhutiTokenLookahead.ts
// moduleIndex: 58
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule58
const __qesm_m2_e___qin_java_class_info__ = __qin_global__("__qesm_m2_e___qin_java_class_info__");
const __qesm_m2_e___qin_instanceof__ = __qin_global__("__qesm_m2_e___qin_instanceof__");
const __qesm_m2_e___qin_binary__ = __qin_global__("__qesm_m2_e___qin_binary__");
const __qesm_m2_e___qin_logical__ = __qin_global__("__qesm_m2_e___qin_logical__");
const __qesm_m2_e___qin_builtin_constructor__ = __qin_global__("__qesm_m2_e___qin_builtin_constructor__");
const __qesm_m2_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m2_e___qin_java_pattern_regexp__");
const __qesm_m16_e___QinJavaUtilArrayList = __qin_global__("__qesm_m16_e___QinJavaUtilArrayList");
const __qesm_m16_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m16_e___QinJavaUtilUnmodifiableList");
const __qesm_m26_e_com_subhuti_struct_SubhutiMatchToken = __qin_global__("__qesm_m26_e_com_subhuti_struct_SubhutiMatchToken");
const __qesm_m26_e_com_subhuti_struct_SubhutiMatchToken$Builder = __qin_global__("__qesm_m26_e_com_subhuti_struct_SubhutiMatchToken$Builder");
const __qesm_m58_e_com_subhuti_lookahead_SubhutiTokenLookahead = __qin_global__("__qesm_m58_e_com_subhuti_lookahead_SubhutiTokenLookahead");
const com_subhuti_struct_SubhutiMatchToken = __qin_export_get__(__qesm_m26_e_com_subhuti_struct_SubhutiMatchToken);
const SubhutiMatchToken = __qin_export_get__(__qesm_m26_e_com_subhuti_struct_SubhutiMatchToken);
const com_subhuti_struct_SubhutiMatchToken$Builder = __qin_export_get__(__qesm_m26_e_com_subhuti_struct_SubhutiMatchToken$Builder);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m2_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m2_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m2_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m2_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m2_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m2_e___qin_logical__);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m16_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m16_e___QinJavaUtilUnmodifiableList);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const ArrayList = __QinJavaUtilArrayList;
class com_subhuti_lookahead_SubhutiTokenLookahead {
  __qin_field__parseSuccess: boolean | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      const __qin_error = new Error();
      console.error("[SubhutiTokenLookahead/lookahead] unexpected ctor arity=", __qin_args.length, __qin_error.stack);
      throw new Error("Unsupported Java constructor arity: SubhutiTokenLookahead/" + __qin_args.length);
    }
    this.__qin_field__parseSuccess = true;
  }
  isParserFail(): any {
    return (!this.__qin_field__parseSuccess);
  }
  setParseFail(): any {
    this.__qin_field__parseSuccess = false;
    return null;
  }
  getCurToken(): any {
    return null;
  }
  peek(offset: number): any {
    return null;
  }
  LA(offset: number): any {
    return this.peek(offset);
  }
  peekSequence(count: number): any {
    let result: any = new __QinJavaUtilArrayList();
    for (let i: any = 1.0; __qin_binary__("<=", i, count); i++) {
      let token: any = this.peek(i);
      if (__qin_binary__("==", token, null)) {
        break;
      }
      result.add(token);
    }
    return result;
  }
  lookahead(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_lookahead_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_lookahead_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookahead/" + __qin_args.length);
  }
  __qin_overload_lookahead_2_0(tokenName: string, offset: number): any {
    return (__qin_binary__("!=", this.peek(offset), null) && __QinJavaLangString.equals(tokenName, this.peek(offset).getTokenName()));
  }
  __qin_overload_lookahead_1_1(tokenName: string): any {
    return this.lookahead(tokenName, 1.0);
  }
  lookaheadNot(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_lookaheadNot_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_lookaheadNot_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookaheadNot/" + __qin_args.length);
  }
  __qin_overload_lookaheadNot_2_0(tokenName: string, offset: number): any {
    return (__qin_binary__("!=", this.peek(offset), null) ? (!__QinJavaLangString.equals(tokenName, this.peek(offset).getTokenName())) : true);
  }
  __qin_overload_lookaheadNot_1_1(tokenName: string): any {
    return this.lookaheadNot(tokenName, 1.0);
  }
  lookaheadIn(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_lookaheadIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_lookaheadIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookaheadIn/" + __qin_args.length);
  }
  __qin_overload_lookaheadIn_2_0(tokenNames: string[], offset: number): any {
    let token: any = this.peek(offset);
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
  __qin_overload_lookaheadIn_1_1(tokenNames: string[]): any {
    return this.lookaheadIn(tokenNames, 1.0);
  }
  lookaheadNotIn(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_lookaheadNotIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_lookaheadNotIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: lookaheadNotIn/" + __qin_args.length);
  }
  __qin_overload_lookaheadNotIn_2_0(tokenNames: string[], offset: number): any {
    let token: any = this.peek(offset);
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
  __qin_overload_lookaheadNotIn_1_1(tokenNames: string[]): any {
    return this.lookaheadNotIn(tokenNames, 1.0);
  }
  lookaheadSequence(...tokenNames: string[]): any {
    let peeked: any = this.peekSequence(tokenNames.length);
    if (__qin_binary__("!=", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(peeked), tokenNames.length)) {
      return false;
    }
    for (let i: any = 0.0; __qin_binary__("<", i, tokenNames.length); i++) {
      if ((!__QinJavaLangString.equals(tokenNames[i], ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(peeked, i).getTokenName()))) {
        return false;
      }
    }
    return true;
  }
  lookaheadNotSequence(...tokenNames: string[]): any {
    return (!this.lookaheadSequence(...tokenNames));
  }
  lookaheadSequenceNoLT(...tokenNames: string[]): any {
    let peeked: any = this.peekSequence(tokenNames.length);
    if (__qin_binary__("!=", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(peeked), tokenNames.length)) {
      return false;
    }
    for (let i: any = 0.0; __qin_binary__("<", i, tokenNames.length); i++) {
      if ((!__QinJavaLangString.equals(tokenNames[i], ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(peeked, i).getTokenName()))) {
        return false;
      }
      if ((__qin_binary__(">", i, 0.0) && ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(peeked, i).hasLineBreakBefore())) {
        return false;
      }
    }
    return true;
  }
  lookaheadHasLineBreak(): any {
    return (__qin_binary__("!=", this.getCurToken(), null) && this.getCurToken().hasLineBreakBefore());
  }
  assertLookahead(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookahead_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_assertLookahead_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookahead/" + __qin_args.length);
  }
  __qin_overload_assertLookahead_2_0(tokenName: string, offset: number): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = this.lookahead(tokenName, offset);
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  __qin_overload_assertLookahead_1_1(tokenName: string): any {
    return this.assertLookahead(tokenName, 1.0);
  }
  assertLookaheadNot(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookaheadNot_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) return this.__qin_overload_assertLookaheadNot_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookaheadNot/" + __qin_args.length);
  }
  __qin_overload_assertLookaheadNot_2_0(tokenName: string, offset: number): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = this.lookaheadNot(tokenName, offset);
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  __qin_overload_assertLookaheadNot_1_1(tokenName: string): any {
    return this.assertLookaheadNot(tokenName, 1.0);
  }
  assertLookaheadIn(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookaheadIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_assertLookaheadIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookaheadIn/" + __qin_args.length);
  }
  __qin_overload_assertLookaheadIn_2_0(tokenNames: string[], offset: number): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = this.lookaheadIn(tokenNames, offset);
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  __qin_overload_assertLookaheadIn_1_1(tokenNames: string[]): any {
    return this.assertLookaheadIn(tokenNames, 1.0);
  }
  assertLookaheadNotIn(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && true && typeof __qin_args[1] === "number") return this.__qin_overload_assertLookaheadNotIn_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && true) return this.__qin_overload_assertLookaheadNotIn_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: assertLookaheadNotIn/" + __qin_args.length);
  }
  __qin_overload_assertLookaheadNotIn_2_0(tokenNames: string[], offset: number): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = this.lookaheadNotIn(tokenNames, offset);
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  __qin_overload_assertLookaheadNotIn_1_1(tokenNames: string[]): any {
    return this.assertLookaheadNotIn(tokenNames, 1.0);
  }
  assertLookaheadSequence(...tokenNames: string[]): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = this.lookaheadSequence(...tokenNames);
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  assertLookaheadNotSequence(...tokenNames: string[]): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = this.lookaheadNotSequence(...tokenNames);
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  assertLookaheadNotSequenceNoLT(...tokenNames: string[]): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = (!this.lookaheadSequenceNoLT(...tokenNames));
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  assertNoLineBreak(): any {
    if (this.isParserFail()) {
      return false;
    }
    let result: any = (!this.lookaheadHasLineBreak());
    if ((!result)) {
      this.setParseFail();
    }
    return result;
  }
  assertCondition(condition: boolean): any {
    if (this.isParserFail()) {
      return false;
    }
    if ((!condition)) {
      this.setParseFail();
    }
    return condition;
  }
  match(tokenName: string): any {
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

const __qesm_init___qesm_m58_e_com_subhuti_lookahead_SubhutiTokenLookahead = __qin_export_init__(__qesm_m58_e_com_subhuti_lookahead_SubhutiTokenLookahead, com_subhuti_lookahead_SubhutiTokenLookahead);