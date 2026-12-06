// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\debug\ConsoleLogWriter.ts
// moduleIndex: 41
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule41
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m2_e___QinJavaLangSystem = __qin_global__("__qesm_m2_e___QinJavaLangSystem");
const __qesm_m41_e_com_subhuti_debug_ConsoleLogWriter = __qin_global__("__qesm_m41_e_com_subhuti_debug_ConsoleLogWriter");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaLangSystem = __qin_export_get__(__qesm_m2_e___QinJavaLangSystem);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const System = __QinJavaLangSystem;
class com_subhuti_debug_ConsoleLogWriter {
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: ConsoleLogWriter/" + __qin_args.length);
    }
  }
  write(message: string): any {
    __QinJavaLangSystem.out.println(message);
    return null;
  }
  close(): any {
    return null;
  }
}
com_subhuti_debug_ConsoleLogWriter.__qin_java_interfaces = ["com.subhuti.debug.LogWriter"];
const ConsoleLogWriter = com_subhuti_debug_ConsoleLogWriter;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m41_e_com_subhuti_debug_ConsoleLogWriter = __qin_export_init__(__qesm_m41_e_com_subhuti_debug_ConsoleLogWriter, com_subhuti_debug_ConsoleLogWriter);