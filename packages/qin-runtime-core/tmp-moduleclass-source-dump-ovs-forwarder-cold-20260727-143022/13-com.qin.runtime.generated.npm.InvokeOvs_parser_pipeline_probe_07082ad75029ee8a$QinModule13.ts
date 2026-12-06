// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\util\optional.js
// moduleIndex: 13
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule13
const __qesm_m13_e___QinJavaUtilOptionalValue = __qin_global__("__qesm_m13_e___QinJavaUtilOptionalValue");
const __qesm_m13_e___QinJavaUtilOptional = __qin_global__("__qesm_m13_e___QinJavaUtilOptional");
class __QinJavaUtilOptionalValue {
  constructor(present, value) {
    this.__present = present;
    this.__value = value;
  }
  isPresent() {
    return this.__present;
  }
  isEmpty() {
    return !this.__present;
  }
  get() {
    if (!this.__present) {
      throw new Error("No value present");
    }
    return this.__value;
  }
  orElse(other) {
    return this.__present ? this.__value : other;
  }
  orElseGet(supplier) {
    return this.__present ? this.__value : supplier();
  }
}
const __QinJavaUtilOptional = {
  empty() {
    return new __QinJavaUtilOptionalValue(false, null);
  },
  of(value) {
    if (value == null) {
      throw new Error("Optional.of requires a non-null value");
    }
    return new __QinJavaUtilOptionalValue(true, value);
  },
  ofNullable(value) {
    return value == null
      ? new __QinJavaUtilOptionalValue(false, null)
      : new __QinJavaUtilOptionalValue(true, value);
  }
};

const __qesm_init___qesm_m13_e___QinJavaUtilOptionalValue = __qin_export_init__(__qesm_m13_e___QinJavaUtilOptionalValue, __QinJavaUtilOptionalValue);
const __qesm_init___qesm_m13_e___QinJavaUtilOptional = __qin_export_init__(__qesm_m13_e___QinJavaUtilOptional, __QinJavaUtilOptional);