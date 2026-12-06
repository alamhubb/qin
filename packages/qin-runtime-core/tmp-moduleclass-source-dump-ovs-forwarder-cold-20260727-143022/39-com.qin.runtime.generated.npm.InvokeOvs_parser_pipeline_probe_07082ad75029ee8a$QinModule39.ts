// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\debug\SubhutiTraceDebuggerCore.ts
// moduleIndex: 39
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule39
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
    if (__qin_args.length === 1 && (__qin_args[0] === null || Array.isArray(__qin_args[0]) || __qin_args[0] instanceof __QinJavaUtilArrayList || __qin_args[0] instanceof __QinJavaUtilUnmodifiableList)) {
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
  __qin_constructor_com_subhuti_debug_SubhutiTraceDebuggerCore_1_1(tokens: any): void {
    null;
  }
  onRuleEnter(ruleName: string, tokenIndex: number): any {
    let startTime: any = this.currentTimeMillis();
    let stat: any = this.getOrCreateStats(ruleName);
    stat.recordCall();
    let ruleItem: any = com_subhuti_debug_RuleStackItem.forRule(ruleName, tokenIndex, startTime);
    if (this.__qin_field_openDebugLogCache) {
      let cacheKey: any = this.generateCacheKey(ruleItem);
      let cached: any = this.cacheGet(cacheKey);
      if (__qin_binary__("!=", cached, null)) {
        stat.recordCacheHit();
        this.restoreFromCacheAndPrint(cacheKey, this.getCurrentDisplayDepth(), false, true);
        return startTime;
      }
      this.cacheSet(cacheKey, ruleItem);
    }
    let parent: any = this.getStackTop();
    if ((__qin_binary__("!=", parent, null) && parent.isRule())) {
      let childKey: any = this.generateCacheKey(ruleItem);
      parent.__qin_field_childs.add(childKey);
    }
    this.__qin_field_ruleStack.add(ruleItem);
    this.printRuleEnter(ruleItem);
    return startTime;
  }
  onRuleExit(ruleName: string, cacheHit: boolean, startTime: number): any {
    let endTime: any = this.currentTimeMillis();
    let elapsed: any = __qin_binary__("-", endTime, startTime);
    if ((!cacheHit)) {
      let stat: any = this.getOrCreateStats(ruleName);
      stat.recordExecution(elapsed);
    }
    if ((!((__qin_collection) => __qin_collection == null ? true : (Array.isArray(__qin_collection) ? __qin_collection.length === 0 : __qin_collection.isEmpty()))(this.__qin_field_ruleStack))) {
      let top: any = ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(this.__qin_field_ruleStack, __qin_binary__("-", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(this.__qin_field_ruleStack), 1.0));
      if ((top.isRule() && __QinJavaLangString.equals(ruleName, top.__qin_field_ruleName))) {
        this.__qin_field_ruleStack.remove(__qin_binary__("-", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(this.__qin_field_ruleStack), 1.0));
        this.printRuleExit(top, (!cacheHit && __qin_binary__(">", elapsed, 0.0)));
      }
    }
    return null;
  }
  onTokenConsume(tokenIndex: number, tokenValue: string, tokenName: string, expectName: string, success: boolean): any {
    let tokenItem: any = com_subhuti_debug_RuleStackItem.forToken(tokenIndex, tokenValue, tokenName, expectName, success);
    if (this.__qin_field_openDebugLogCache) {
      let cacheKey: any = this.generateCacheKey(tokenItem);
      let cached: any = this.cacheGet(cacheKey);
      if (__qin_binary__("!=", cached, null)) {
        this.restoreFromCacheAndPrint(cacheKey, this.getCurrentDisplayDepth(), false, true);
        return null;
      }
      this.cacheSet(cacheKey, tokenItem);
      let parent: any = this.getStackTop();
      if ((__qin_binary__("!=", parent, null) && parent.isRule())) {
        parent.__qin_field_childs.add(cacheKey);
      }
    }
    this.__qin_field_ruleStack.add(tokenItem);
    this.printTokenConsume(tokenItem);
    this.__qin_field_ruleStack.remove(__qin_binary__("-", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(this.__qin_field_ruleStack), 1.0));
    return null;
  }
  onOrEnter(parentRuleName: string, tokenIndex: number): any {
    this.__qin_field_orCounter++;
    let orItem: any = new com_subhuti_debug_RuleStackItem();
    orItem.__qin_field_ruleName = (parentRuleName + "(Or)");
    orItem.__qin_field_tokenIndex = tokenIndex;
    orItem.__qin_field_orBranchInfo = new com_subhuti_debug_RuleStackItem$OrBranchInfo();
    orItem.__qin_field_orBranchInfo.__qin_field_orIndex = this.__qin_field_orCounter;
    orItem.__qin_field_orBranchInfo.__qin_field_isOrEntry = true;
    orItem.__qin_field_childs = new __QinJavaUtilArrayList();
    this.__qin_field_ruleStack.add(orItem);
    this.printOrEnter(orItem);
    return null;
  }
  onOrExit(parentRuleName: string): any {
    for (let i: any = __qin_binary__("-", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(this.__qin_field_ruleStack), 1.0); __qin_binary__(">=", i, 0.0); i--) {
      let item: any = ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(this.__qin_field_ruleStack, i);
      if ((__qin_binary__("!=", item.__qin_field_orBranchInfo, null) && item.__qin_field_orBranchInfo.__qin_field_isOrEntry)) {
        this.__qin_field_ruleStack.remove(i);
        this.printOrExit(item);
        break;
      }
    }
    return null;
  }
  onOrBranch(branchIndex: number, totalBranches: number, parentRuleName: string): any {
    let branchItem: any = new com_subhuti_debug_RuleStackItem();
    branchItem.__qin_field_ruleName = ("[Branch #" + branchIndex + "](" + parentRuleName + ")");
    branchItem.__qin_field_tokenIndex = this.getCurrentTokenIndex();
    branchItem.__qin_field_orBranchInfo = new com_subhuti_debug_RuleStackItem$OrBranchInfo();
    branchItem.__qin_field_orBranchInfo.__qin_field_branchIndex = branchIndex;
    branchItem.__qin_field_orBranchInfo.__qin_field_totalBranches = totalBranches;
    branchItem.__qin_field_orBranchInfo.__qin_field_isOrBranch = true;
    branchItem.__qin_field_childs = new __QinJavaUtilArrayList();
    this.__qin_field_ruleStack.add(branchItem);
    this.printOrBranch(branchItem);
    return null;
  }
  onOrBranchExit(parentRuleName: string, branchIndex: number): any {
    for (let i: any = __qin_binary__("-", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(this.__qin_field_ruleStack), 1.0); __qin_binary__(">=", i, 0.0); i--) {
      let item: any = ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(this.__qin_field_ruleStack, i);
      if ((__qin_binary__("!=", item.__qin_field_orBranchInfo, null) && item.__qin_field_orBranchInfo.__qin_field_isOrBranch && __qin_binary__("==", item.__qin_field_orBranchInfo.__qin_field_branchIndex, branchIndex))) {
        this.__qin_field_ruleStack.remove(i);
        break;
      }
    }
    return null;
  }
  onBacktrack(fromTokenIndex: number, toTokenIndex: number): any {
    this.printBacktrack(fromTokenIndex, toTokenIndex);
    return null;
  }
  getCurrentDisplayDepth(): any {
    let depth: any = 0.0;
    for (const item of this.__qin_field_ruleStack) {
      if (item.__qin_field_shouldBreakLine) {
        depth++;
      }
    }
    return depth;
  }
  getCurrentTokenIndex(): any {
    for (let i: any = __qin_binary__("-", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(this.__qin_field_ruleStack), 1.0); __qin_binary__(">=", i, 0.0); i--) {
      let item: any = ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(this.__qin_field_ruleStack, i);
      if (item.isRule()) {
        return item.__qin_field_tokenIndex;
      }
    }
    return 0.0;
  }
  printRuleEnter(item: com_subhuti_debug_RuleStackItem): any {
    throw new Error("Abstract Java method is not implemented: printRuleEnter");
  }
  printRuleExit(item: com_subhuti_debug_RuleStackItem, showTime: boolean): any {
    throw new Error("Abstract Java method is not implemented: printRuleExit");
  }
  printTokenConsume(item: com_subhuti_debug_RuleStackItem): any {
    throw new Error("Abstract Java method is not implemented: printTokenConsume");
  }
  printOrEnter(item: com_subhuti_debug_RuleStackItem): any {
    throw new Error("Abstract Java method is not implemented: printOrEnter");
  }
  printOrExit(item: com_subhuti_debug_RuleStackItem): any {
    throw new Error("Abstract Java method is not implemented: printOrExit");
  }
  printOrBranch(item: com_subhuti_debug_RuleStackItem): any {
    throw new Error("Abstract Java method is not implemented: printOrBranch");
  }
  printBacktrack(fromTokenIndex: number, toTokenIndex: number): any {
    throw new Error("Abstract Java method is not implemented: printBacktrack");
  }
  restoreFromCacheAndPrint(cacheKey: string, displayDepth: number, orBranchNeedNewLine: boolean, isRoot: boolean): any {
    throw new Error("Abstract Java method is not implemented: restoreFromCacheAndPrint");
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