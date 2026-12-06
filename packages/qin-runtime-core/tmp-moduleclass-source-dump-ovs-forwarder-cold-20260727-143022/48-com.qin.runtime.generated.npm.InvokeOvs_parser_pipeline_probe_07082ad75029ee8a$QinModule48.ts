// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\debug\SubhutiDebugUtils.ts
// moduleIndex: 48
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule48
const __qesm_m1_e___qin_java_functional = __qin_global__("__qesm_m1_e___qin_java_functional");
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m3_e___QinJavaLangInteger = __qin_global__("__qesm_m3_e___QinJavaLangInteger");
const __qesm_m7_e___QinJavaLangStringBuilder = __qin_global__("__qesm_m7_e___QinJavaLangStringBuilder");
const __qesm_m12_e___qin_java_values_equal__ = __qin_global__("__qesm_m12_e___qin_java_values_equal__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m15_e___QinJavaUtilHashMap = __qin_global__("__qesm_m15_e___QinJavaUtilHashMap");
const __qesm_m15_e___QinJavaUtilUnmodifiableMap = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableMap");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils = __qin_global__("__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils");
const __qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult = __qin_global__("__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult");
const __qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$StructureError = __qin_global__("__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$StructureError");
const __qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$CstStatistics = __qin_global__("__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$CstStatistics");
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaLangInteger = __qin_export_get__(__qesm_m3_e___QinJavaLangInteger);
const __QinJavaLangStringBuilder = __qin_export_get__(__qesm_m7_e___QinJavaLangStringBuilder);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
const __qin_java_values_equal__ = __qin_export_get__(__qesm_m12_e___qin_java_values_equal__);
const __QinJavaUtilHashMap = __qin_export_get__(__qesm_m15_e___QinJavaUtilHashMap);
const __QinJavaUtilUnmodifiableMap = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableMap);
const __qin_java_functional = __qin_export_get__(__qesm_m1_e___qin_java_functional);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const ArrayList = __QinJavaUtilArrayList;
const Integer = __QinJavaLangInteger;
const StringBuilder = __QinJavaLangStringBuilder;
const LinkedHashMap = __QinJavaUtilHashMap;
class com_subhuti_debug_SubhutiDebugUtils {
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SubhutiDebugUtils/" + __qin_args.length);
    }
  }
  static collectTokens(node: com_subhuti_struct_SubhutiCst): any {
    let values: any = new __QinJavaUtilArrayList();
    if (__qin_binary__("==", node, null)) {
      return values;
    }
    if ((__qin_binary__("!=", node.getValue(), null) && (__qin_binary__("==", node.getChildren(), null) || ((__qin_collection) => __qin_collection == null ? true : (Array.isArray(__qin_collection) ? __qin_collection.length === 0 : __qin_collection.isEmpty()))(node.getChildren())))) {
      values.add(node.getValue());
    }
    if (__qin_binary__("!=", node.getChildren(), null)) {
      for (const child of node.getChildren()) {
        values.addAll(com_subhuti_debug_SubhutiDebugUtils.collectTokens(child));
      }
    }
    return values;
  }
  static validateTokenCompleteness(cst: com_subhuti_struct_SubhutiCst, inputTokens: any): any {
    let cstTokens: any = com_subhuti_debug_SubhutiDebugUtils.collectTokens(cst);
    let missing: any = new __QinJavaUtilArrayList();
    for (let i: any = 0.0; __qin_binary__("<", i, ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(inputTokens)); i++) {
      if ((__qin_binary__(">=", i, ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(cstTokens)) || !__qin_java_values_equal__(((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(inputTokens, i), ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(cstTokens, i)))) {
        missing.add(((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(inputTokens, i));
      }
    }
    let complete: any = (((__qin_collection) => __qin_collection == null ? true : (Array.isArray(__qin_collection) ? __qin_collection.length === 0 : __qin_collection.isEmpty()))(missing) && __qin_binary__("==", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(inputTokens), ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(cstTokens)));
    return new com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult(complete, ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(inputTokens), ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(cstTokens), inputTokens, cstTokens, missing);
  }
  static validateStructure(...__qin_args: any[]): any {
    if (__qin_args.length === 2 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_subhuti_struct_SubhutiCst)) && (__qin_args[1] === null || typeof __qin_args[1] === "string")) return this.__qin_overload_validateStructure_2_0(__qin_args[0], __qin_args[1]);
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_subhuti_struct_SubhutiCst))) return this.__qin_overload_validateStructure_1_1(__qin_args[0]);
    throw new Error("Unsupported Java overload: validateStructure/" + __qin_args.length);
  }
  static __qin_overload_validateStructure_2_0(node: com_subhuti_struct_SubhutiCst, path: string): any {
    let currentPath: any = (__qin_binary__("==", path, null) ? "root" : path);
    let errors: any = new __QinJavaUtilArrayList();
    if (__qin_binary__("==", node, null)) {
      errors.add(new com_subhuti_debug_SubhutiDebugUtils$StructureError(currentPath, "Node is null"));
      return errors;
    }
    if ((__qin_binary__("==", node.getName(), null) && __qin_binary__("==", node.getValue(), null))) {
      errors.add(new com_subhuti_debug_SubhutiDebugUtils$StructureError(currentPath, "Node has neither name nor value"));
    }
    if (__qin_binary__("!=", node.getChildren(), null)) {
      for (let i: any = 0.0; __qin_binary__("<", i, ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(node.getChildren())); i++) {
        let child: any = ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(node.getChildren(), i);
        let childPath: any = (currentPath + ".children[" + i + "]");
        if (__qin_binary__("==", child, null)) {
          errors.add(new com_subhuti_debug_SubhutiDebugUtils$StructureError(childPath, "Child is null"));
          continue;
        }
        errors.addAll(com_subhuti_debug_SubhutiDebugUtils.validateStructure(child, childPath));
      }
    }
    if ((__qin_binary__("!=", node.getValue(), null) && __qin_binary__("!=", node.getChildren(), null) && !((__qin_collection) => __qin_collection == null ? true : (Array.isArray(__qin_collection) ? __qin_collection.length === 0 : __qin_collection.isEmpty()))(node.getChildren()))) {
      errors.add(new com_subhuti_debug_SubhutiDebugUtils$StructureError(path, "Leaf node has both value and non-empty children"));
    }
    return errors;
  }
  static __qin_overload_validateStructure_1_1(node: com_subhuti_struct_SubhutiCst): any {
    return com_subhuti_debug_SubhutiDebugUtils.validateStructure(node, "root");
  }
  static getCstStatistics(node: com_subhuti_struct_SubhutiCst): any {
    let stats: any = new com_subhuti_debug_SubhutiDebugUtils$CstStatistics();
    com_subhuti_debug_SubhutiDebugUtils.traverseForStats(node, 0.0, stats);
    return stats;
  }
  static traverseForStats(node: com_subhuti_struct_SubhutiCst, depth: number, stats: com_subhuti_debug_SubhutiDebugUtils$CstStatistics): any {
    if (__qin_binary__("==", node, null)) {
      return null;
    }
    stats.__qin_field_totalNodes = __qin_binary__("+", stats.__qin_field_totalNodes, 1.0);
    stats.__qin_field_maxDepth = Math.max(stats.__qin_field_maxDepth, depth);
    if (__qin_binary__("!=", node.getName(), null)) {
      stats.__qin_field_nodeTypes.merge(node.getName(), 1.0, ((...__qin_args) => { const __qin_method = __QinJavaLangInteger.sum; if (typeof __qin_method === "function") { return __qin_method.apply(__QinJavaLangInteger, __qin_args); } const __qin_receiver = __qin_args[0]; return __qin_receiver.sum(...__qin_args.slice(1)); }));
    }
    if ((__qin_binary__("==", node.getChildren(), null) || ((__qin_collection) => __qin_collection == null ? true : (Array.isArray(__qin_collection) ? __qin_collection.length === 0 : __qin_collection.isEmpty()))(node.getChildren()))) {
      stats.__qin_field_leafNodes = __qin_binary__("+", stats.__qin_field_leafNodes, 1.0);
    } else {
      for (const child of node.getChildren()) {
        com_subhuti_debug_SubhutiDebugUtils.traverseForStats(child, __qin_binary__("+", depth, 1.0), stats);
      }
    }
    return null;
  }
  static formatCst(...__qin_args: any[]): any {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_subhuti_struct_SubhutiCst))) return this.__qin_overload_formatCst_1_0(__qin_args[0]);
    if (__qin_args.length === 3 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_subhuti_struct_SubhutiCst)) && (__qin_args[1] === null || typeof __qin_args[1] === "string") && typeof __qin_args[2] === "boolean") return this.__qin_overload_formatCst_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
    throw new Error("Unsupported Java overload: formatCst/" + __qin_args.length);
  }
  static __qin_overload_formatCst_1_0(cst: com_subhuti_struct_SubhutiCst): any {
    return com_subhuti_debug_SubhutiDebugUtils.formatCst(cst, "", true);
  }
  static __qin_overload_formatCst_3_1(cst: com_subhuti_struct_SubhutiCst, prefix: string, isLast: boolean): any {
    if (__qin_binary__("==", cst, null)) {
      return "";
    }
    let sb: any = new __QinJavaLangStringBuilder();
    let connector: any = (isLast ? "└─" : "├─");
    sb.append(com_subhuti_debug_SubhutiDebugUtils.formatNode(cst, prefix, connector)).append("\n");
    if ((__qin_binary__("!=", cst.getChildren(), null) && !((__qin_collection) => __qin_collection == null ? true : (Array.isArray(__qin_collection) ? __qin_collection.length === 0 : __qin_collection.isEmpty()))(cst.getChildren()))) {
      let childPrefix: any = __qin_binary__("+", prefix, (isLast ? "   " : "│  "));
      for (let i: any = 0.0; __qin_binary__("<", i, ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(cst.getChildren())); i++) {
        let isLastChild: any = __qin_binary__("==", i, __qin_binary__("-", ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(cst.getChildren()), 1.0));
        sb.append(com_subhuti_debug_SubhutiDebugUtils.formatCst(((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(cst.getChildren(), i), childPrefix, isLastChild));
      }
    }
    return sb.toString();
  }
  static formatNode(cst: com_subhuti_struct_SubhutiCst, prefix: string, connector: string): any {
    let isToken: any = __qin_binary__("!=", cst.getValue(), null);
    if (isToken) {
      let value: any = com_subhuti_debug_SubhutiDebugUtils.formatTokenValue(cst.getValue());
      let location: any = (__qin_binary__("!=", cst.getLocation(), null) ? com_subhuti_debug_SubhutiDebugUtils.formatLocation(cst.getLocation()) : "");
      return (__qin_binary__("+", __qin_binary__("+", prefix, connector), cst.getName()) + ": \"" + value + "\" " + location);
    } else {
      return __qin_binary__("+", __qin_binary__("+", prefix, connector), cst.getName());
    }
    return null;
  }
  static formatTokenValue(value: string): any {
    if (__qin_binary__("==", value, null)) {
      return "";
    }
    return value.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
  }
  static formatLocation(loc: any): any {
    if (__qin_binary__("==", loc, null)) {
      return "";
    }
    return String(loc);
  }
}
const SubhutiDebugUtils = com_subhuti_debug_SubhutiDebugUtils;
class com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult {
  __qin_field_complete: boolean | null = false as any;
  __qin_field_inputCount: number | null = 0 as any;
  __qin_field_cstCount: number | null = 0 as any;
  __qin_field_inputTokens: any = null as any;
  __qin_field_cstTokens: any = null as any;
  __qin_field_missing: any = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 6 && typeof __qin_args[0] === "boolean" && typeof __qin_args[1] === "number" && typeof __qin_args[2] === "number" && (__qin_args[3] === null || Array.isArray(__qin_args[3]) || __qin_args[3] instanceof __QinJavaUtilArrayList || __qin_args[3] instanceof __QinJavaUtilUnmodifiableList) && (__qin_args[4] === null || Array.isArray(__qin_args[4]) || __qin_args[4] instanceof __QinJavaUtilArrayList || __qin_args[4] instanceof __QinJavaUtilUnmodifiableList) && (__qin_args[5] === null || Array.isArray(__qin_args[5]) || __qin_args[5] instanceof __QinJavaUtilArrayList || __qin_args[5] instanceof __QinJavaUtilUnmodifiableList)) {
      const complete: any = __qin_args[0];
      const inputCount: any = __qin_args[1];
      const cstCount: any = __qin_args[2];
      const inputTokens: any = __qin_args[3];
      const cstTokens: any = __qin_args[4];
      const missing: any = __qin_args[5];
      this.__qin_constructor_com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult_6_0(complete, inputCount, cstCount, inputTokens, cstTokens, missing);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiDebugUtils$TokenValidationResult/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult_6_0(complete: boolean, inputCount: number, cstCount: number, inputTokens: any, cstTokens: any, missing: any): void {
    this.__qin_field_complete = false;
    this.__qin_field_inputCount = 0;
    this.__qin_field_cstCount = 0;
    this.__qin_field_inputTokens = null;
    this.__qin_field_cstTokens = null;
    this.__qin_field_missing = null;
    this.__qin_field_complete = complete;
    this.__qin_field_inputCount = inputCount;
    this.__qin_field_cstCount = cstCount;
    this.__qin_field_inputTokens = inputTokens;
    this.__qin_field_cstTokens = cstTokens;
    this.__qin_field_missing = missing;
  }
  toString(): any {
    if (this.__qin_field_complete) {
      return ("✅ Token 完整 (" + this.__qin_field_cstCount + "/" + this.__qin_field_inputCount + ")");
    } else {
      return ("❌ Token 不完整，缺失: " + this.__qin_field_missing);
    }
    return null;
  }
}
const SubhutiDebugUtils$TokenValidationResult = com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult;
class com_subhuti_debug_SubhutiDebugUtils$StructureError {
  __qin_field_path: string | null = null as any;
  __qin_field_issue: string | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 2 && (__qin_args[0] === null || typeof __qin_args[0] === "string") && (__qin_args[1] === null || typeof __qin_args[1] === "string")) {
      const path: any = __qin_args[0];
      const issue: any = __qin_args[1];
      this.__qin_constructor_com_subhuti_debug_SubhutiDebugUtils$StructureError_2_0(path, issue);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SubhutiDebugUtils$StructureError/" + __qin_args.length);
  }
  __qin_constructor_com_subhuti_debug_SubhutiDebugUtils$StructureError_2_0(path: string, issue: string): void {
    this.__qin_field_path = null;
    this.__qin_field_issue = null;
    this.__qin_field_path = path;
    this.__qin_field_issue = issue;
  }
  toString(): any {
    return (this.__qin_field_path + ": " + this.__qin_field_issue);
  }
}
const SubhutiDebugUtils$StructureError = com_subhuti_debug_SubhutiDebugUtils$StructureError;
class com_subhuti_debug_SubhutiDebugUtils$CstStatistics {
  __qin_field_totalNodes: number | null = 0 as any;
  __qin_field_leafNodes: number | null = 0 as any;
  __qin_field_maxDepth: number | null = 0 as any;
  __qin_field_nodeTypes: any = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SubhutiDebugUtils$CstStatistics/" + __qin_args.length);
    }
    this.__qin_field_totalNodes = 0.0;
    this.__qin_field_leafNodes = 0.0;
    this.__qin_field_maxDepth = 0.0;
    this.__qin_field_nodeTypes = new __QinJavaUtilHashMap();
  }
  toString(): any {
    let sb: any = new __QinJavaLangStringBuilder();
    sb.append("总节点数: ").append(this.__qin_field_totalNodes).append("\n");
    sb.append("叶子节点: ").append(this.__qin_field_leafNodes).append("\n");
    sb.append("最大深度: ").append(this.__qin_field_maxDepth).append("\n");
    sb.append("节点类型: ").append(this.__qin_field_nodeTypes.size()).append(" 种\n");
    sb.append("类型分布:\n");
    this.__qin_field_nodeTypes.forEach(__qin_java_functional((name, count) => {
      return sb.append("  ").append(name).append(": ").append(count).append("\n");
    }));
    return sb.toString();
  }
}
const SubhutiDebugUtils$CstStatistics = com_subhuti_debug_SubhutiDebugUtils$CstStatistics;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils = __qin_export_init__(__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils, com_subhuti_debug_SubhutiDebugUtils);
const __qesm_init___qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult = __qin_export_init__(__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult, com_subhuti_debug_SubhutiDebugUtils$TokenValidationResult);
const __qesm_init___qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$StructureError = __qin_export_init__(__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$StructureError, com_subhuti_debug_SubhutiDebugUtils$StructureError);
const __qesm_init___qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$CstStatistics = __qin_export_init__(__qesm_m48_e_com_subhuti_debug_SubhutiDebugUtils$CstStatistics, com_subhuti_debug_SubhutiDebugUtils$CstStatistics);