// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\debug\RuleStackItem.ts
// moduleIndex: 36
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule36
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
const ArrayList = __QinJavaUtilArrayList;
class com_subhuti_debug_RuleStackItem {
  __qin_field_ruleName: string | null = null as any;
  __qin_field_tokenName: string | null = null as any;
  __qin_field_tokenValue: string | null = null as any;
  __qin_field_tokenExpectName: string | null = null as any;
  __qin_field_tokenSuccess: boolean | null = null as any;
  __qin_field_tokenIndex: number | null = 0 as any;
  __qin_field_startTime: number | null = 0 as any;
  __qin_field_outputted: boolean | null = false as any;
  __qin_field_shouldBreakLine: boolean | null = false as any;
  __qin_field_displayDepth: number | null = 0 as any;
  __qin_field_isManuallyAdded: boolean | null = false as any;
  __qin_field_orBranchInfo: com_subhuti_debug_RuleStackItem$OrBranchInfo | null = null as any;
  __qin_field_childs: any = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 0 && true) {
      this.__qin_constructor_com_subhuti_debug_RuleStackItem_0_0();
      return;
    }
    throw new Error("Unsupported Java constructor overload: RuleStackItem/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_debug_RuleStackItem_0_0(): void {
    this.__qin_field_ruleName = null;
    this.__qin_field_tokenName = null;
    this.__qin_field_tokenValue = null;
    this.__qin_field_tokenExpectName = null;
    this.__qin_field_tokenSuccess = null;
    this.__qin_field_tokenIndex = 0.0;
    this.__qin_field_startTime = 0.0;
    this.__qin_field_outputted = false;
    this.__qin_field_shouldBreakLine = false;
    this.__qin_field_displayDepth = 0.0;
    this.__qin_field_isManuallyAdded = false;
    this.__qin_field_orBranchInfo = null;
    this.__qin_field_childs = new __QinJavaUtilArrayList();
    null;
  }
  static forRule(ruleName: string, tokenIndex: number, startTime: number): any {
    let item: any = new com_subhuti_debug_RuleStackItem();
    item.__qin_field_ruleName = ruleName;
    item.__qin_field_tokenIndex = tokenIndex;
    item.__qin_field_startTime = startTime;
    item.__qin_field_childs = new __QinJavaUtilArrayList();
    return item;
  }
  static forToken(tokenIndex: number, tokenValue: string, tokenName: string, expectName: string, success: boolean): any {
    let item: any = new com_subhuti_debug_RuleStackItem();
    item.__qin_field_tokenIndex = tokenIndex;
    item.__qin_field_tokenValue = tokenValue;
    item.__qin_field_tokenName = tokenName;
    item.__qin_field_tokenExpectName = expectName;
    item.__qin_field_tokenSuccess = success;
    item.__qin_field_shouldBreakLine = true;
    return item;
  }
  deepClone(): any {
    let clone: any = new com_subhuti_debug_RuleStackItem();
    clone.__qin_field_ruleName = this.__qin_field_ruleName;
    clone.__qin_field_tokenName = this.__qin_field_tokenName;
    clone.__qin_field_tokenValue = this.__qin_field_tokenValue;
    clone.__qin_field_tokenExpectName = this.__qin_field_tokenExpectName;
    clone.__qin_field_tokenSuccess = this.__qin_field_tokenSuccess;
    clone.__qin_field_tokenIndex = this.__qin_field_tokenIndex;
    clone.__qin_field_startTime = this.__qin_field_startTime;
    clone.__qin_field_outputted = this.__qin_field_outputted;
    clone.__qin_field_shouldBreakLine = this.__qin_field_shouldBreakLine;
    clone.__qin_field_displayDepth = this.__qin_field_displayDepth;
    clone.__qin_field_isManuallyAdded = this.__qin_field_isManuallyAdded;
    clone.__qin_field_childs = new __QinJavaUtilArrayList(this.__qin_field_childs);
    if (__qin_binary__("!=", this.__qin_field_orBranchInfo, null)) {
      clone.__qin_field_orBranchInfo = this.__qin_field_orBranchInfo.deepClone();
    }
    return clone;
  }
  isRule(): any {
    return __qin_binary__("!=", this.__qin_field_ruleName, null);
  }
  isToken(): any {
    return (__qin_binary__("!=", this.__qin_field_tokenExpectName, null) || __qin_binary__("!=", this.__qin_field_tokenName, null));
  }
  toString(): any {
    if (this.isToken()) {
      let status: any = ((__qin_binary__("!=", this.__qin_field_tokenSuccess, null) && this.__qin_field_tokenSuccess) ? "✓" : "✗");
      return __QinJavaLangString.format("Token[%d] %s %s <%s>", this.__qin_field_tokenIndex, status, this.__qin_field_tokenValue, this.__qin_field_tokenName);
    } else {
      return __QinJavaLangString.format("Rule[%s] @%d", this.__qin_field_ruleName, this.__qin_field_tokenIndex);
    }
    return null;
  }
}
const RuleStackItem = com_subhuti_debug_RuleStackItem;
class com_subhuti_debug_RuleStackItem$OrBranchInfo {
  __qin_field_orIndex: number | null = 0 as any;
  __qin_field_branchIndex: number | null = 0 as any;
  __qin_field_totalBranches: number | null = 0 as any;
  __qin_field_isOrEntry: boolean | null = false as any;
  __qin_field_isOrBranch: boolean | null = false as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 0 && true) {
      this.__qin_constructor_com_subhuti_debug_RuleStackItem$OrBranchInfo_0_0();
      return;
    }
    throw new Error("Unsupported Java constructor overload: RuleStackItem$OrBranchInfo/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_debug_RuleStackItem$OrBranchInfo_0_0(): void {
    this.__qin_field_orIndex = 0;
    this.__qin_field_branchIndex = 0;
    this.__qin_field_totalBranches = 0;
    this.__qin_field_isOrEntry = false;
    this.__qin_field_isOrBranch = false;
    null;
  }
  deepClone(): any {
    let clone: any = new com_subhuti_debug_RuleStackItem$OrBranchInfo();
    clone.__qin_field_orIndex = this.__qin_field_orIndex;
    clone.__qin_field_branchIndex = this.__qin_field_branchIndex;
    clone.__qin_field_totalBranches = this.__qin_field_totalBranches;
    clone.__qin_field_isOrEntry = this.__qin_field_isOrEntry;
    clone.__qin_field_isOrBranch = this.__qin_field_isOrBranch;
    return clone;
  }
  toString(): any {
    return __QinJavaLangString.format("Or[%d] Branch[%d/%d]", this.__qin_field_orIndex, this.__qin_field_branchIndex, this.__qin_field_totalBranches);
  }
}
const RuleStackItem$OrBranchInfo = com_subhuti_debug_RuleStackItem$OrBranchInfo;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m36_e_com_subhuti_debug_RuleStackItem = __qin_export_init__(__qesm_m36_e_com_subhuti_debug_RuleStackItem, com_subhuti_debug_RuleStackItem);
const __qesm_init___qesm_m36_e_com_subhuti_debug_RuleStackItem$OrBranchInfo = __qin_export_init__(__qesm_m36_e_com_subhuti_debug_RuleStackItem$OrBranchInfo, com_subhuti_debug_RuleStackItem$OrBranchInfo);