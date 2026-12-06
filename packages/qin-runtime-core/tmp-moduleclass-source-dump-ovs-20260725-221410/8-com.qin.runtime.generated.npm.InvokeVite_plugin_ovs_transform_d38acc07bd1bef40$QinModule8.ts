// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\lang\string-builder.js
// moduleIndex: 8
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule8
const __qesm_m8_e___QinJavaLangStringBuilder = __qin_global__("__qesm_m8_e___QinJavaLangStringBuilder");
class __QinJavaLangStringBuilder {
  constructor(initialValue) {
    this.__text = "";
    if (initialValue != null) {
      this.__text += String(initialValue);
    }
  }
  append(value) {
    this.__text += String(value);
    return this;
  }
  length() {
    return this.__text.length;
  }
  isEmpty() {
    return this.__text.length === 0;
  }
  charAt(index) {
    return this.__text.charAt(index);
  }
  setLength(length) {
    this.__text = this.__text.slice(0, length);
  }
  toString() {
    return this.__text;
  }
}

const __qesm_init___qesm_m8_e___QinJavaLangStringBuilder = __qin_export_init__(__qesm_m8_e___QinJavaLangStringBuilder, __QinJavaLangStringBuilder);