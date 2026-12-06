export class __QinJavaUtilConcurrentAtomicLong {
  constructor(initialValue         = 0) {
    this.__value = initialValue;
  }
  get()         {
    return this.__value;
  }
  set(value        )       {
    this.__value = value;
  }
  incrementAndGet()         {
    this.__value += 1;
    return this.__value;
  }
  getAndIncrement()         {
    const previous = this.__value;
    this.__value += 1;
    return previous;
  }
  addAndGet(delta        )         {
    this.__value += delta;
    return this.__value;
  }
  getAndAdd(delta        )         {
    const previous = this.__value;
    this.__value += delta;
    return previous;
  }
  compareAndSet(expectedValue        , newValue        )          {
    if (this.__value !== expectedValue) {
      return false;
    }
    this.__value = newValue;
    return true;
  }
}
