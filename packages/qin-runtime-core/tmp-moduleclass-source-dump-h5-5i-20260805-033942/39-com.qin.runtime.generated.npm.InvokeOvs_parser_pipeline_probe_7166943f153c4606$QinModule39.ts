// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\subhuti\debug\SubhutiTraceDebuggerCore.ts
// moduleIndex: 39
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule39
const __qesm_m1_e___qin_collection_size__ = __qin_global__("__qesm_m1_e___qin_collection_size__");
const __qesm_m1_e___qin_collection_is_empty__ = __qin_global__("__qesm_m1_e___qin_collection_is_empty__");
const __qesm_m1_e___qin_collection_get__ = __qin_global__("__qesm_m1_e___qin_collection_get__");
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m36_e_com_subhuti_debug_RuleStackItem = __qin_global__("__qesm_m36_e_com_subhuti_debug_RuleStackItem");
const __qesm_m36_e_com_subhuti_debug_RuleStackItem$OrBranchInfo = __qin_global__("__qesm_m36_e_com_subhuti_debug_RuleStackItem$OrBranchInfo");
const __qesm_m37_e_com_subhuti_debug_RuleStats = __qin_global__("__qesm_m37_e_com_subhuti_debug_RuleStats");
const __qesm_m38_e_com_subhuti_debug_SubhutiTraceDebuggerBase = __qin_global__("__qesm_m38_e_com_subhuti_debug_SubhutiTraceDebuggerBase");
const __qesm_m39_e_com_subhuti_debug_SubhutiTraceDebuggerCore = __qin_global__("__qesm_m39_e_com_subhuti_debug_SubhutiTraceDebuggerCore");
const com_subhuti_debug_SubhutiTraceDebuggerBase = __qin_export_get__(__qesm_m38_e_com_subhuti_debug_SubhutiTraceDebuggerBase);
const SubhutiTraceDebuggerBase = __qin_export_get__(__qesm_m38_e_com_subhuti_debug_SubhutiTraceDebuggerBase);
const com_subhuti_debug_RuleStats = __qin_export_get__(__qesm_m37_e_com_subhuti_debug_RuleStats);
const RuleStats = __qin_export_get__(__qesm_m37_e_com_subhuti_debug_RuleStats);
const com_subhuti_debug_RuleStackItem = __qin_export_get__(__qesm_m36_e_com_subhuti_debug_RuleStackItem);
const RuleStackItem = __qin_export_get__(__qesm_m36_e_com_subhuti_debug_RuleStackItem);
const com_subhuti_debug_RuleStackItem$OrBranchInfo = __qin_export_get__(__qesm_m36_e_com_subhuti_debug_RuleStackItem$OrBranchInfo);
const OrBranchInfo = __qin_export_get__(__qesm_m36_e_com_subhuti_debug_RuleStackItem$OrBranchInfo);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
const __qin_collection_is_empty__ = __qin_export_get__(__qesm_m1_e___qin_collection_is_empty__);
const __qin_collection_get__ = __qin_export_get__(__qesm_m1_e___qin_collection_get__);
const __qin_collection_size__ = __qin_export_get__(__qesm_m1_e___qin_collection_size__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_subhuti_debug_SubhutiTraceDebuggerCore extends com_subhuti_debug_SubhutiTraceDebuggerBase {
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 0 && true) {
      super();
      this.__qin_constructor_com_subhuti_debug_SubhutiTraceDebuggerCore_0_0();
      return;
    }
    if (__qin_args.length === 1 && (__qin_args[0] === null || Array.isArray(__qin_args[0]) || __qin_instanceof__(__qin_args[0], __QinJavaUtilArrayList) || __qin_instanceof__(__qin_args[0], __QinJavaUtilUnmodifiableList))) {
      const tokens: any = __qin_args[0];
      super(tokens);
      this.__qin_constructor_com_subhuti_debug_SubhutiTraceDebuggerCore_1_1(tokens);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiTraceDebuggerCore/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_debug_SubhutiTraceDebuggerCore_0_0(): void {
    null;
  }
  __qin_constructor_com_subhuti_debug_SubhutiTraceDebuggerCore_1_1(tokens: __QinJavaUtilList): void {
    null;
  }
  onRuleEnter(ruleName: string, tokenIndex: number): number {
    let startTime: number = this.currentTimeMillis();
    let stat: com_subhuti_debug_RuleStats = this.getOrCreateStats(ruleName);
    {
      const __qin_typed_receiver_2982: com_subhuti_debug_RuleStats = stat;
      __qin_typed_receiver_2982.recordCall();
    }
    let ruleItem: com_subhuti_debug_RuleStackItem = com_subhuti_debug_RuleStackItem.forRule(ruleName, tokenIndex, startTime);
    if (this.__qin_field_openDebugLogCache) {
      let cacheKey: string = this.generateCacheKey(ruleItem);
      let cached: com_subhuti_debug_RuleStackItem = this.cacheGet(cacheKey);
      if (__qin_binary__("!=", cached, null)) {
        {
          const __qin_typed_receiver_2983: com_subhuti_debug_RuleStats = stat;
          __qin_typed_receiver_2983.recordCacheHit();
        }
        {
          const __qin_typed_receiver_2984: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
          __qin_typed_receiver_2984.restoreFromCacheAndPrint(cacheKey, this.getCurrentDisplayDepth(), false, true);
        }
        return startTime;
      }
      {
        const __qin_typed_receiver_2985: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
        __qin_typed_receiver_2985.cacheSet(cacheKey, ruleItem);
      }
    }
    let parent: com_subhuti_debug_RuleStackItem = this.getStackTop();
    if ((__qin_binary__("!=", parent, null) && parent.isRule())) {
      let childKey: string = this.generateCacheKey(ruleItem);
      parent.__qin_field_childs.add(childKey);
    }
    this.__qin_field_ruleStack.add(ruleItem);
    {
      const __qin_typed_receiver_2986: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
      __qin_typed_receiver_2986.printRuleEnter(ruleItem);
    }
    return startTime;
  }
  onRuleExit(ruleName: string, cacheHit: boolean, startTime: number): void {
    let endTime: number = this.currentTimeMillis();
    let elapsed: number = __qin_binary__("-", endTime, startTime);
    if ((!cacheHit)) {
      let stat: com_subhuti_debug_RuleStats = this.getOrCreateStats(ruleName);
      {
        const __qin_typed_receiver_2987: com_subhuti_debug_RuleStats = stat;
        __qin_typed_receiver_2987.recordExecution(elapsed);
      }
    }
    if ((!__qin_collection_is_empty__(this.__qin_field_ruleStack))) {
      let top: com_subhuti_debug_RuleStackItem = __qin_collection_get__(this.__qin_field_ruleStack, __qin_binary__("-", __qin_collection_size__(this.__qin_field_ruleStack), 1.0));
      if ((top.isRule() && __QinJavaLangString.equals(ruleName, top.__qin_field_ruleName))) {
        this.__qin_field_ruleStack.remove(__qin_binary__("-", __qin_collection_size__(this.__qin_field_ruleStack), 1.0));
        {
          const __qin_typed_receiver_2988: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
          __qin_typed_receiver_2988.printRuleExit(top, (!cacheHit && __qin_binary__(">", elapsed, 0.0)));
        }
      }
    }
    return null;
  }
  onTokenConsume(tokenIndex: number, tokenValue: string, tokenName: string, expectName: string, success: boolean): void {
    let tokenItem: com_subhuti_debug_RuleStackItem = com_subhuti_debug_RuleStackItem.forToken(tokenIndex, tokenValue, tokenName, expectName, success);
    if (this.__qin_field_openDebugLogCache) {
      let cacheKey: string = this.generateCacheKey(tokenItem);
      let cached: com_subhuti_debug_RuleStackItem = this.cacheGet(cacheKey);
      if (__qin_binary__("!=", cached, null)) {
        {
          const __qin_typed_receiver_2989: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
          __qin_typed_receiver_2989.restoreFromCacheAndPrint(cacheKey, this.getCurrentDisplayDepth(), false, true);
        }
        return null;
      }
      {
        const __qin_typed_receiver_2990: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
        __qin_typed_receiver_2990.cacheSet(cacheKey, tokenItem);
      }
      let parent: com_subhuti_debug_RuleStackItem = this.getStackTop();
      if ((__qin_binary__("!=", parent, null) && parent.isRule())) {
        parent.__qin_field_childs.add(cacheKey);
      }
    }
    this.__qin_field_ruleStack.add(tokenItem);
    {
      const __qin_typed_receiver_2991: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
      __qin_typed_receiver_2991.printTokenConsume(tokenItem);
    }
    this.__qin_field_ruleStack.remove(__qin_binary__("-", __qin_collection_size__(this.__qin_field_ruleStack), 1.0));
    return null;
  }
  onOrEnter(parentRuleName: string, tokenIndex: number): void {
    this.__qin_field_orCounter++;
    let orItem: com_subhuti_debug_RuleStackItem = com_subhuti_debug_RuleStackItem.forOrEntry(parentRuleName, tokenIndex, this.__qin_field_orCounter);
    this.__qin_field_ruleStack.add(orItem);
    {
      const __qin_typed_receiver_2992: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
      __qin_typed_receiver_2992.printOrEnter(orItem);
    }
    return null;
  }
  onOrExit(parentRuleName: string): void {
    for (let i: number = __qin_binary__("-", __qin_collection_size__(this.__qin_field_ruleStack), 1.0); __qin_binary__(">=", i, 0.0); i--) {
      let item: com_subhuti_debug_RuleStackItem = __qin_collection_get__(this.__qin_field_ruleStack, i);
      if ((__qin_binary__("!=", item.__qin_field_orBranchInfo, null) && item.__qin_field_orBranchInfo.__qin_field_isOrEntry)) {
        this.__qin_field_ruleStack.remove(i);
        {
          const __qin_typed_receiver_2993: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
          __qin_typed_receiver_2993.printOrExit(item);
        }
        break;
      }
    }
    return null;
  }
  onOrBranch(branchIndex: number, totalBranches: number, parentRuleName: string): void {
    let branchItem: com_subhuti_debug_RuleStackItem = com_subhuti_debug_RuleStackItem.forOrBranch(branchIndex, totalBranches, parentRuleName, this.getCurrentTokenIndex(), this.__qin_field_orCounter);
    this.__qin_field_ruleStack.add(branchItem);
    {
      const __qin_typed_receiver_2994: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
      __qin_typed_receiver_2994.printOrBranch(branchItem);
    }
    return null;
  }
  onOrBranchExit(parentRuleName: string, branchIndex: number): void {
    for (let i: number = __qin_binary__("-", __qin_collection_size__(this.__qin_field_ruleStack), 1.0); __qin_binary__(">=", i, 0.0); i--) {
      let item: com_subhuti_debug_RuleStackItem = __qin_collection_get__(this.__qin_field_ruleStack, i);
      if ((__qin_binary__("!=", item.__qin_field_orBranchInfo, null) && item.__qin_field_orBranchInfo.__qin_field_isOrBranch && __qin_binary__("==", item.__qin_field_orBranchInfo.__qin_field_branchIndex, branchIndex))) {
        this.__qin_field_ruleStack.remove(i);
        break;
      }
    }
    return null;
  }
  onBacktrack(fromTokenIndex: number, toTokenIndex: number): void {
    {
      const __qin_typed_receiver_2995: com_subhuti_debug_SubhutiTraceDebuggerCore = this;
      __qin_typed_receiver_2995.printBacktrack(fromTokenIndex, toTokenIndex);
    }
    return null;
  }
  getCurrentDisplayDepth(): number {
    let depth: number = 0.0;
    for (let i: number = 0.0; __qin_binary__("<", i, __qin_collection_size__(this.__qin_field_ruleStack)); i++) {
      let item: com_subhuti_debug_RuleStackItem = __qin_collection_get__(this.__qin_field_ruleStack, i);
      if (item.__qin_field_shouldBreakLine) {
        depth++;
      }
    }
    return depth;
  }
  getCurrentTokenIndex(): number {
    for (let i: number = __qin_binary__("-", __qin_collection_size__(this.__qin_field_ruleStack), 1.0); __qin_binary__(">=", i, 0.0); i--) {
      let item: com_subhuti_debug_RuleStackItem = __qin_collection_get__(this.__qin_field_ruleStack, i);
      if (item.isRule()) {
        return item.__qin_field_tokenIndex;
      }
    }
    return 0.0;
  }
}
const SubhutiTraceDebuggerCore = com_subhuti_debug_SubhutiTraceDebuggerCore;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m39_e_com_subhuti_debug_SubhutiTraceDebuggerCore = __qin_export_init__(__qesm_m39_e_com_subhuti_debug_SubhutiTraceDebuggerCore, com_subhuti_debug_SubhutiTraceDebuggerCore);