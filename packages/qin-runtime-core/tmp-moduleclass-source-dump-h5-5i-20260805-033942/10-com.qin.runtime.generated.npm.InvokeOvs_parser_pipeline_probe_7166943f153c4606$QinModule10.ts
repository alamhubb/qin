// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\packages\java-sdk-js\time\index.js
// moduleIndex: 10
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule10
const __qesm_m1_e___qin_java_time_now__ = __qin_global__("__qesm_m1_e___qin_java_time_now__");
const __qesm_m1_e___qin_java_time_from__ = __qin_global__("__qesm_m1_e___qin_java_time_from__");
const __qesm_m1_e___qin_java_time_format__ = __qin_global__("__qesm_m1_e___qin_java_time_format__");
const __qesm_m10_e___QinJavaTimeFormatDateTimeFormatter = __qin_global__("__qesm_m10_e___QinJavaTimeFormatDateTimeFormatter");
const __qesm_m10_e___QinJavaTimeLocalDateTime = __qin_global__("__qesm_m10_e___QinJavaTimeLocalDateTime");
const __qin_java_time_format__ = __qin_export_get__(__qesm_m1_e___qin_java_time_format__);
const __qin_java_time_from__ = __qin_export_get__(__qesm_m1_e___qin_java_time_from__);
const __qin_java_time_now__ = __qin_export_get__(__qesm_m1_e___qin_java_time_now__);
class __QinJavaTimeFormatDateTimeFormatter {
  __pattern: string = "";
  constructor(pattern) {
    this.__pattern = String(pattern == null ? "" : pattern);
  }
  static ofPattern(pattern) {
    return new __QinJavaTimeFormatDateTimeFormatter(pattern);
  }
  format(value: __QinJavaTimeLocalDateTime) {
    return value == null
      ? __QinJavaTimeLocalDateTime.__formatDate(__qin_java_time_now__(), this.__pattern)
      : value.format(this);
  }
}
class __QinJavaTimeLocalDateTime {
  __date: any = null;
  constructor(date) {
    this.__date = __qin_java_time_from__(date);
  }
  static now() {
    return new __QinJavaTimeLocalDateTime(__qin_java_time_now__());
  }
  format(formatter: __QinJavaTimeFormatDateTimeFormatter) {
    const pattern = formatter == null ? "" : formatter.__pattern;
    return __QinJavaTimeLocalDateTime.__formatDate(this.__date, pattern);
  }
  static __pad(value, width: number) {
    let text = String(value);
    while (text.length < width) {
      text = "0" + text;
    }
    return text;
  }
  static __formatDate(date: any, pattern: string) {
    return __qin_java_time_format__(date, pattern);
  }
}

const __qesm_init___qesm_m10_e___QinJavaTimeFormatDateTimeFormatter = __qin_export_init__(__qesm_m10_e___QinJavaTimeFormatDateTimeFormatter, __QinJavaTimeFormatDateTimeFormatter);
const __qesm_init___qesm_m10_e___QinJavaTimeLocalDateTime = __qin_export_init__(__qesm_m10_e___QinJavaTimeLocalDateTime, __QinJavaTimeLocalDateTime);