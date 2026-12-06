// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\util\optional.js
// moduleIndex: 14
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule14
const __qesm_m14_e___QinJavaUtilOptionalValue = __qin_global__("__qesm_m14_e___QinJavaUtilOptionalValue");
const __qesm_m14_e___QinJavaUtilOptional = __qin_global__("__qesm_m14_e___QinJavaUtilOptional");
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
class __QinJavaUtilOptionalRuntime {
  empty() {
    return new __QinJavaUtilOptionalValue(false, null);
  }
  of(value) {
    if (value == null) {
      throw new Error("Optional.of requires a non-null value");
    }
    return new __QinJavaUtilOptionalValue(true, value);
  }
  ofNullable(value) {
    return value == null
      ? new __QinJavaUtilOptionalValue(false, null)
      : new __QinJavaUtilOptionalValue(true, value);
  }
}
const __QinJavaUtilOptional = new __QinJavaUtilOptionalRuntime();
const __qesm_init___qesm_m14_e___QinJavaUtilOptional = __qin_export_init__(__qesm_m14_e___QinJavaUtilOptional, __QinJavaUtilOptional);

const __qesm_init___qesm_m14_e___QinJavaUtilOptionalValue = __qin_export_init__(__qesm_m14_e___QinJavaUtilOptionalValue, __QinJavaUtilOptionalValue);