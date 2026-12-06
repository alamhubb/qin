// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\util\concurrent.js
// moduleIndex: 16
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule16
const __qesm_m16_e___QinJavaUtilConcurrentAtomicLong = __qin_global__("__qesm_m16_e___QinJavaUtilConcurrentAtomicLong");
class __QinJavaUtilConcurrentAtomicLong {
  constructor(initialValue = 0) {
    this.__value = Number(initialValue);
  }
  get() {
    return this.__value;
  }
  set(value) {
    this.__value = Number(value);
  }
  incrementAndGet() {
    this.__value += 1;
    return this.__value;
  }
  getAndIncrement() {
    const previous = this.__value;
    this.__value += 1;
    return previous;
  }
  addAndGet(delta) {
    this.__value += Number(delta);
    return this.__value;
  }
  getAndAdd(delta) {
    const previous = this.__value;
    this.__value += Number(delta);
    return previous;
  }
  compareAndSet(expectedValue, newValue) {
    if (this.__value !== Number(expectedValue)) {
      return false;
    }
    this.__value = Number(newValue);
    return true;
  }
}

const __qesm_init___qesm_m16_e___QinJavaUtilConcurrentAtomicLong = __qin_export_init__(__qesm_m16_e___QinJavaUtilConcurrentAtomicLong, __QinJavaUtilConcurrentAtomicLong);