// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\packages\java-sdk-js\lang\string-builder.js
// moduleIndex: 7
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule7
const __qesm_m7_e___QinJavaLangStringBuilder = __qin_global__("__qesm_m7_e___QinJavaLangStringBuilder");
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

const __qesm_init___qesm_m7_e___QinJavaLangStringBuilder = __qin_export_init__(__qesm_m7_e___QinJavaLangStringBuilder, __QinJavaLangStringBuilder);