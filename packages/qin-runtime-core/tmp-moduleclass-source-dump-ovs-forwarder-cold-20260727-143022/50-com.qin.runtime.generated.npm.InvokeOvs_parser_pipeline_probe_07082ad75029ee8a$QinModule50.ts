// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\cache\CacheStats.ts
// moduleIndex: 50
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule50
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m16_e___QinJavaUtilConcurrentAtomicLong = __qin_global__("__qesm_m16_e___QinJavaUtilConcurrentAtomicLong");
const __qesm_m50_e_com_subhuti_cache_CacheStats = __qin_global__("__qesm_m50_e_com_subhuti_cache_CacheStats");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilConcurrentAtomicLong = __qin_export_get__(__qesm_m16_e___QinJavaUtilConcurrentAtomicLong);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const AtomicLong = __QinJavaUtilConcurrentAtomicLong;
class com_subhuti_cache_CacheStats {
  __qin_field_hits: __QinJavaUtilConcurrentAtomicLong | null = null as any;
  __qin_field_misses: __QinJavaUtilConcurrentAtomicLong | null = null as any;
  __qin_field_evictions: __QinJavaUtilConcurrentAtomicLong | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: CacheStats/" + __qin_args.length);
    }
    this.__qin_field_hits = new __QinJavaUtilConcurrentAtomicLong(0.0);
    this.__qin_field_misses = new __QinJavaUtilConcurrentAtomicLong(0.0);
    this.__qin_field_evictions = new __QinJavaUtilConcurrentAtomicLong(0.0);
  }
  recordHit(): any {
    this.__qin_field_hits.incrementAndGet();
    return null;
  }
  recordMiss(): any {
    this.__qin_field_misses.incrementAndGet();
    return null;
  }
  recordEviction(): any {
    this.__qin_field_evictions.incrementAndGet();
    return null;
  }
  getHits(): any {
    return this.__qin_field_hits.get();
  }
  getMisses(): any {
    return this.__qin_field_misses.get();
  }
  getEvictions(): any {
    return this.__qin_field_evictions.get();
  }
  getRequests(): any {
    return __qin_binary__("+", this.__qin_field_hits.get(), this.__qin_field_misses.get());
  }
  getHitRate(): any {
    let requests: any = this.getRequests();
    if (__qin_binary__("==", requests, 0.0)) {
      return 0.0;
    }
    return __qin_binary__("/", Number(this.__qin_field_hits.get()), requests);
  }
  getMissRate(): any {
    return __qin_binary__("-", 1.0, this.getHitRate());
  }
  reset(): any {
    this.__qin_field_hits.set(0.0);
    this.__qin_field_misses.set(0.0);
    this.__qin_field_evictions.set(0.0);
    return null;
  }
  getStatsReport(): any {
    return __QinJavaLangString.format("Cache Stats: requests=%d, hits=%d, misses=%d, hit_rate=%.2f%%, evictions=%d", this.getRequests(), this.__qin_field_hits.get(), this.__qin_field_misses.get(), __qin_binary__("*", this.getHitRate(), 100.0), this.__qin_field_evictions.get());
  }
  toString(): any {
    return this.getStatsReport();
  }
}
const CacheStats = com_subhuti_cache_CacheStats;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m50_e_com_subhuti_cache_CacheStats = __qin_export_init__(__qesm_m50_e_com_subhuti_cache_CacheStats, com_subhuti_cache_CacheStats);