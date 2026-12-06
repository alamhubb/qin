// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\util\stream.js
// moduleIndex: 15
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule15
const __qesm_m14_e___QinJavaUtilOptional = __qin_global__("__qesm_m14_e___QinJavaUtilOptional");
const __qesm_m15_e___QinJavaUtilStream = __qin_global__("__qesm_m15_e___QinJavaUtilStream");
const __qesm_m15_e___QinJavaUtilComparator = __qin_global__("__qesm_m15_e___QinJavaUtilComparator");
const __qesm_m15_e___QinJavaUtilStreamCollectors = __qin_global__("__qesm_m15_e___QinJavaUtilStreamCollectors");
const __qesm_m16_e___QinJavaUtilArrayList = __qin_global__("__qesm_m16_e___QinJavaUtilArrayList");
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m16_e___QinJavaUtilArrayList);
const __QinJavaUtilOptional = __qin_export_get__(__qesm_m14_e___QinJavaUtilOptional);
function __qin_java_compare_values(left, right) {
  if (left === right) {
    return 0;
  }
  if (left == null) {
    return -1;
  }
  if (right == null) {
    return 1;
  }
  if (typeof left === "number" && typeof right === "number") {
    return left < right ? -1 : 1;
  }
  if (typeof left === "string" && typeof right === "string") {
    return left < right ? -1 : 1;
  }
  if (typeof left.compareTo === "function") {
    return Number(left.compareTo(right));
  }
  const leftText = String(left);
  const rightText = String(right);
  if (leftText === rightText) {
    return 0;
  }
  return leftText < rightText ? -1 : 1;
}

function __qin_java_comparator_compare(comparator, left, right) {
  if (comparator == null) {
    return __qin_java_compare_values(left, right);
  }
  if (typeof comparator === "function") {
    return Number(comparator(left, right));
  }
  if (typeof comparator.compare === "function") {
    return Number(comparator.compare(left, right));
  }
  throw new TypeError("java.util.Comparator value is not callable");
}

function __qin_java_comparator(compare) {
  const comparator = (left, right) => Number(compare(left, right));
  comparator.compare = comparator;
  comparator.thenComparing = (next) => __qin_java_comparator((left, right) => {
    const first = comparator(left, right);
    return first !== 0 ? first : __qin_java_comparator_compare(next, left, right);
  });
  comparator.thenComparingInt = (extractor) => comparator.thenComparing(__QinJavaUtilComparator.comparingInt(extractor));
  comparator.reversed = () => __qin_java_comparator((left, right) => -comparator(left, right));
  return comparator;
}
const __QinJavaUtilComparator = {
  comparing(extractor) {
    return __qin_java_comparator((left, right) => __qin_java_compare_values(extractor(left), extractor(right)));
  },
  comparingInt(extractor) {
    return __qin_java_comparator((left, right) => {
      const leftValue = Number(extractor(left));
      const rightValue = Number(extractor(right));
      if (leftValue === rightValue) {
        return 0;
      }
      return leftValue < rightValue ? -1 : 1;
    });
  }
};
const __qesm_init___qesm_m15_e___QinJavaUtilComparator = __qin_export_init__(__qesm_m15_e___QinJavaUtilComparator, __QinJavaUtilComparator);

class __QinJavaUtilStream {
  constructor(source) {
    this.__items = source == null ? [] : Array.from(source);
  }
  filter(predicate) {
    return new __QinJavaUtilStream(this.__items.filter(item => predicate(item)));
  }
  map(mapper) {
    return new __QinJavaUtilStream(this.__items.map(item => mapper(item)));
  }
  distinct() {
    const result = [];
    for (const item of this.__items) {
      if (!result.some(existing => existing === item || (existing != null && typeof existing.equals === "function" && existing.equals(item)))) {
        result.push(item);
      }
    }
    return new __QinJavaUtilStream(result);
  }
  sorted(comparator) {
    const sorted = this.__items.slice();
    sorted.sort((left, right) => __qin_java_comparator_compare(comparator, left, right));
    return new __QinJavaUtilStream(sorted);
  }
  anyMatch(predicate) {
    return this.__items.some(item => predicate(item));
  }
  allMatch(predicate) {
    return this.__items.every(item => predicate(item));
  }
  noneMatch(predicate) {
    return !this.__items.some(item => predicate(item));
  }
  count() {
    return this.__items.length;
  }
  forEach(consumer) {
    for (const item of this.__items) {
      consumer(item);
    }
  }
  flatMap(mapper) {
    const result = [];
    for (const item of this.__items) {
      const mapped = mapper(item);
      if (mapped != null) {
        for (const child of mapped) {
          result.push(child);
        }
      }
    }
    return new __QinJavaUtilStream(result);
  }
  mapToInt(mapper) {
    return new __QinJavaUtilIntStream(this.__items.map(item => Number(mapper(item))));
  }
  flatMapToInt(mapper) {
    const result = [];
    for (const item of this.__items) {
      const mapped = mapper(item);
      if (mapped != null) {
        for (const child of mapped) {
          result.push(Number(child));
        }
      }
    }
    return new __QinJavaUtilIntStream(result);
  }
  findFirst() {
    return this.__items.length === 0
      ? __QinJavaUtilOptional.empty()
      : __QinJavaUtilOptional.ofNullable(this.__items[0]);
  }
  collect(collector) {
    if (collector == null || typeof collector.__collect !== "function") {
      throw new TypeError("java.util.stream.Stream.collect requires a Qin collector");
    }
    return collector.__collect(this.__items);
  }
  toArray() {
    return this.__items.slice();
  }
  toList() {
    return new __QinJavaUtilArrayList(this.__items);
  }
  static of(...items) {
    return new __QinJavaUtilStream(items);
  }
  static concat(left, right) {
    return new __QinJavaUtilStream([
      ...(left == null ? [] : Array.from(left)),
      ...(right == null ? [] : Array.from(right))
    ]);
  }
  [Symbol.iterator]() {
    return this.__items[Symbol.iterator]();
  }
}
class __QinJavaUtilOptionalNumber {
  constructor(present, value) {
    this.__present = present;
    this.__value = value;
  }
  orElse(defaultValue) {
    return this.__present ? this.__value : defaultValue;
  }
  orElseThrow() {
    if (!this.__present) {
      throw new Error("No value present");
    }
    return this.__value;
  }
}
class __QinJavaUtilIntStream {
  constructor(source) {
    this.__items = source == null ? [] : Array.from(source).map(item => Number(item));
  }
  filter(predicate) {
    return new __QinJavaUtilIntStream(this.__items.filter(item => predicate(item)));
  }
  map(mapper) {
    return new __QinJavaUtilIntStream(this.__items.map(item => Number(mapper(item))));
  }
  sum() {
    return this.__items.reduce((left, right) => left + right, 0);
  }
  min() {
    if (this.__items.length === 0) {
      return new __QinJavaUtilOptionalNumber(false, 0);
    }
    return new __QinJavaUtilOptionalNumber(true, Math.min(...this.__items));
  }
  max() {
    if (this.__items.length === 0) {
      return new __QinJavaUtilOptionalNumber(false, 0);
    }
    return new __QinJavaUtilOptionalNumber(true, Math.max(...this.__items));
  }
  toArray() {
    return this.__items.slice();
  }
  forEach(consumer) {
    for (const item of this.__items) {
      consumer(item);
    }
  }
  [Symbol.iterator]() {
    return this.__items[Symbol.iterator]();
  }
}
class __QinJavaUtilToListCollector {
  __collect(items) {
    return new __QinJavaUtilArrayList(items);
  }
}
class __QinJavaUtilToCollectionCollector {
  constructor(supplier) {
    this.__supplier = supplier;
  }
  __collect(items) {
    const supplier = this.__supplier;
    if (supplier == null || typeof supplier !== "function") {
      throw new TypeError("Collectors.toCollection requires a supplier");
    }
    const collection = supplier();
    if (collection == null || typeof collection.add !== "function") {
      throw new TypeError("Collectors.toCollection supplier must return a mutable collection");
    }
    for (const item of items) {
      collection.add(item);
    }
    return collection;
  }
}
class __QinJavaUtilJoiningCollector {
  constructor(delimiter) {
    this.__delimiter = delimiter;
  }
  __collect(items) {
    return items.map(item => String(item)).join(String(this.__delimiter));
  }
}
class __QinJavaUtilStreamCollectorsRuntime {
  toList() {
    return new __QinJavaUtilToListCollector();
  }
  toCollection(supplier) {
    return new __QinJavaUtilToCollectionCollector(supplier);
  }
  joining(delimiter = "") {
    return new __QinJavaUtilJoiningCollector(delimiter);
  }
}
const __QinJavaUtilStreamCollectors = new __QinJavaUtilStreamCollectorsRuntime();
const __qesm_init___qesm_m15_e___QinJavaUtilStreamCollectors = __qin_export_init__(__qesm_m15_e___QinJavaUtilStreamCollectors, __QinJavaUtilStreamCollectors);

const __qesm_init___qesm_m15_e___QinJavaUtilStream = __qin_export_init__(__qesm_m15_e___QinJavaUtilStream, __QinJavaUtilStream);