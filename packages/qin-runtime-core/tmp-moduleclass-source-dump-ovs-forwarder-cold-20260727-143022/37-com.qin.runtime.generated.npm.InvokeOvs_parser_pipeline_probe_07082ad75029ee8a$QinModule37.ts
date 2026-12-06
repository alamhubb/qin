// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\debug\RuleStats.ts
// moduleIndex: 37
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule37
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m37_e_com_subhuti_debug_RuleStats = __qin_global__("__qesm_m37_e_com_subhuti_debug_RuleStats");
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
class com_subhuti_debug_RuleStats {
  __qin_field_ruleName: string | null = null as any;
  __qin_field_totalCalls: number | null = 0 as any;
  __qin_field_actualExecutions: number | null = 0 as any;
  __qin_field_cacheHits: number | null = 0 as any;
  __qin_field_totalTime: number | null = 0 as any;
  __qin_field_executionTime: number | null = 0 as any;
  __qin_field_avgTime: number | null = 0 as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || typeof __qin_args[0] === "string")) {
      const ruleName: any = __qin_args[0];
      this.__qin_constructor_com_subhuti_debug_RuleStats_1_0(ruleName);
      return;
    }
    throw new Error("Unsupported Java constructor overload: RuleStats/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_debug_RuleStats_1_0(ruleName: string): void {
    this.__qin_field_ruleName = null;
    this.__qin_field_totalCalls = 0.0;
    this.__qin_field_actualExecutions = 0.0;
    this.__qin_field_cacheHits = 0.0;
    this.__qin_field_totalTime = 0.0;
    this.__qin_field_executionTime = 0.0;
    this.__qin_field_avgTime = 0.0;
    this.__qin_field_ruleName = ruleName;
  }
  recordCall(): any {
    this.__qin_field_totalCalls++;
    return null;
  }
  recordExecution(elapsedMs: number): any {
    this.__qin_field_actualExecutions++;
    this.__qin_field_executionTime += elapsedMs;
    this.__qin_field_totalTime += elapsedMs;
    this.__qin_field_avgTime = (__qin_binary__(">", this.__qin_field_actualExecutions, 0.0) ? __qin_binary__("/", this.__qin_field_executionTime, this.__qin_field_actualExecutions) : 0.0);
    return null;
  }
  recordCacheHit(): any {
    this.__qin_field_cacheHits++;
    return null;
  }
  getCacheHitRate(): any {
    return (__qin_binary__(">", this.__qin_field_totalCalls, 0.0) ? __qin_binary__("*", __qin_binary__("/", Number(this.__qin_field_cacheHits), this.__qin_field_totalCalls), 100.0) : 0.0);
  }
  toString(): any {
    return __QinJavaLangString.format("%s: %d次 | 执行%d次 | 耗时%.2fms | 缓存%.1f%%", this.__qin_field_ruleName, this.__qin_field_totalCalls, this.__qin_field_actualExecutions, this.__qin_field_executionTime, this.getCacheHitRate());
  }
}
const RuleStats = com_subhuti_debug_RuleStats;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m37_e_com_subhuti_debug_RuleStats = __qin_export_init__(__qesm_m37_e_com_subhuti_debug_RuleStats, com_subhuti_debug_RuleStats);