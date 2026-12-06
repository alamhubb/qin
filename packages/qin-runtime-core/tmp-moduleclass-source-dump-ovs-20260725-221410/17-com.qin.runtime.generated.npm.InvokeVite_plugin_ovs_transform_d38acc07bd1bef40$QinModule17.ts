// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\util\concurrent.js
// moduleIndex: 17
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule17
const __qesm_m17_e___QinJavaUtilConcurrentAtomicLong = __qin_global__("__qesm_m17_e___QinJavaUtilConcurrentAtomicLong");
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

const __qesm_init___qesm_m17_e___QinJavaUtilConcurrentAtomicLong = __qin_export_init__(__qesm_m17_e___QinJavaUtilConcurrentAtomicLong, __QinJavaUtilConcurrentAtomicLong);