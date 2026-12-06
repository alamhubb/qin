// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\packages\java-sdk-js\util\concurrent.js
// moduleIndex: 16
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule16
const __qesm_m16_e___QinJavaUtilConcurrentAtomicLong = __qin_global__("__qesm_m16_e___QinJavaUtilConcurrentAtomicLong");
class __QinJavaUtilConcurrentAtomicLong {
  constructor(initialValue: number = 0) {
    this.__value = initialValue;
  }
  get(): number {
    return this.__value;
  }
  set(value: number): void {
    this.__value = value;
  }
  incrementAndGet(): number {
    this.__value += 1;
    return this.__value;
  }
  getAndIncrement(): number {
    const previous = this.__value;
    this.__value += 1;
    return previous;
  }
  addAndGet(delta: number): number {
    this.__value += delta;
    return this.__value;
  }
  getAndAdd(delta: number): number {
    const previous = this.__value;
    this.__value += delta;
    return previous;
  }
  compareAndSet(expectedValue: number, newValue: number): boolean {
    if (this.__value !== expectedValue) {
      return false;
    }
    this.__value = newValue;
    return true;
  }
}

const __qesm_init___qesm_m16_e___QinJavaUtilConcurrentAtomicLong = __qin_export_init__(__qesm_m16_e___QinJavaUtilConcurrentAtomicLong, __QinJavaUtilConcurrentAtomicLong);