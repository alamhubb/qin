// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\subhuti\debug\ProjectRootFinder.ts
// moduleIndex: 47
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule47
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m2_e___QinJavaLangSystem = __qin_global__("__qesm_m2_e___QinJavaLangSystem");
const __qesm_m10_e___QinJavaTimeFormatDateTimeFormatter = __qin_global__("__qesm_m10_e___QinJavaTimeFormatDateTimeFormatter");
const __qesm_m10_e___QinJavaTimeLocalDateTime = __qin_global__("__qesm_m10_e___QinJavaTimeLocalDateTime");
const __qesm_m42_e___QinJavaIoFile = __qin_global__("__qesm_m42_e___QinJavaIoFile");
const __qesm_m47_e_com_subhuti_debug_ProjectRootFinder = __qin_global__("__qesm_m47_e_com_subhuti_debug_ProjectRootFinder");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaLangSystem = __qin_export_get__(__qesm_m2_e___QinJavaLangSystem);
const __QinJavaTimeLocalDateTime = __qin_export_get__(__qesm_m10_e___QinJavaTimeLocalDateTime);
const __QinJavaTimeFormatDateTimeFormatter = __qin_export_get__(__qesm_m10_e___QinJavaTimeFormatDateTimeFormatter);
const __QinJavaIoFile = __qin_export_get__(__qesm_m42_e___QinJavaIoFile);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const File = __QinJavaIoFile;
const System = __QinJavaLangSystem;
const LocalDateTime = __QinJavaTimeLocalDateTime;
const DateTimeFormatter = __QinJavaTimeFormatDateTimeFormatter;
class com_subhuti_debug_ProjectRootFinder {
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: ProjectRootFinder/" + __qin_args.length);
    }
  }
  static findProjectRoot(): any {
    let currentDir: any = new __QinJavaIoFile(__QinJavaLangSystem.getProperty("user.dir"));
    for (let i: any = 0.0; __qin_binary__("<", i, 10.0); i++) {
      let configFile: any = new __QinJavaIoFile(currentDir, "qin.config.js");
      if (configFile.exists()) {
        return currentDir.getAbsolutePath();
      }
      let parentDir: any = currentDir.getParentFile();
      if ((__qin_binary__("==", parentDir, null) || parentDir.equals(currentDir))) {
        break;
      }
      currentDir = parentDir;
    }
    return __QinJavaLangSystem.getProperty("user.dir");
  }
  static getDefaultLogPath(): any {
    return (__qin_binary__("+", com_subhuti_debug_ProjectRootFinder.findProjectRoot(), __QinJavaIoFile.separator) + ".subhuti" + __QinJavaIoFile.separator + "logs" + __QinJavaIoFile.separator + com_subhuti_debug_ProjectRootFinder.getTimestamp() + ".log");
  }
  static getTimestamp(): any {
    return __QinJavaTimeLocalDateTime.now().format(__QinJavaTimeFormatDateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm"));
  }
}
const ProjectRootFinder = com_subhuti_debug_ProjectRootFinder;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m47_e_com_subhuti_debug_ProjectRootFinder = __qin_export_init__(__qesm_m47_e_com_subhuti_debug_ProjectRootFinder, com_subhuti_debug_ProjectRootFinder);