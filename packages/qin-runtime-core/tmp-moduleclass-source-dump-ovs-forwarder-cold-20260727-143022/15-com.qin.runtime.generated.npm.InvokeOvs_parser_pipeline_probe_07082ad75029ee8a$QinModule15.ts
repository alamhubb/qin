// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\util\collections.js
// moduleIndex: 15
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule15
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m12_e___qin_java_value_hash_code__ = __qin_global__("__qesm_m12_e___qin_java_value_hash_code__");
const __qesm_m12_e___qin_java_values_equal__ = __qin_global__("__qesm_m12_e___qin_java_values_equal__");
const __qesm_m12_e___qin_java_hash_key__ = __qin_global__("__qesm_m12_e___qin_java_hash_key__");
const __qesm_m12_e___qin_java_hash_key_equals__ = __qin_global__("__qesm_m12_e___qin_java_hash_key_equals__");
const __qesm_m14_e___QinJavaUtilStream = __qin_global__("__qesm_m14_e___QinJavaUtilStream");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilArrayDeque = __qin_global__("__qesm_m15_e___QinJavaUtilArrayDeque");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m15_e___QinJavaUtilHashSet = __qin_global__("__qesm_m15_e___QinJavaUtilHashSet");
const __qesm_m15_e___QinJavaUtilTreeSet = __qin_global__("__qesm_m15_e___QinJavaUtilTreeSet");
const __qesm_m15_e___QinJavaUtilUnmodifiableSet = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableSet");
const __qesm_m15_e___QinJavaUtilHashMap = __qin_global__("__qesm_m15_e___QinJavaUtilHashMap");
const __qesm_m15_e___QinJavaUtilIdentityHashMap = __qin_global__("__qesm_m15_e___QinJavaUtilIdentityHashMap");
const __qesm_m15_e___QinJavaUtilMapBackedSet = __qin_global__("__qesm_m15_e___QinJavaUtilMapBackedSet");
const __qesm_m15_e___QinJavaUtilUnmodifiableMap = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableMap");
const __qesm_m15_e___QinJavaUtilList = __qin_global__("__qesm_m15_e___QinJavaUtilList");
const __qesm_m15_e___QinJavaUtilSet = __qin_global__("__qesm_m15_e___QinJavaUtilSet");
const __qesm_m15_e___QinJavaUtilArrays = __qin_global__("__qesm_m15_e___QinJavaUtilArrays");
const __qesm_m15_e___QinJavaUtilCollections = __qin_global__("__qesm_m15_e___QinJavaUtilCollections");
const __qesm_m15_e___QinJavaUtilObjects = __qin_global__("__qesm_m15_e___QinJavaUtilObjects");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_hash_key__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key__);
const __qin_java_hash_key_equals__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key_equals__);
const __qin_java_value_hash_code__ = __qin_export_get__(__qesm_m12_e___qin_java_value_hash_code__);
const __qin_java_values_equal__ = __qin_export_get__(__qesm_m12_e___qin_java_values_equal__);
const __QinJavaUtilStream = __qin_export_get__(__qesm_m14_e___QinJavaUtilStream);
class __QinJavaUtilArrayList {
  constructor(initialValues) {
    this.__items = [];
    if (initialValues != null) {
      if (typeof initialValues === "number") {
        return;
      }
      const values = initialValues instanceof __QinJavaUtilArrayList
        ? initialValues.__items
        : initialValues;
      for (const item of values) {
        this.__items.push(item);
      }
    }
  }
  add(value) {
    this.__items.push(value);
    return true;
  }
  addAll(values) {
    const source = values instanceof __QinJavaUtilArrayList
      ? values.__items
      : Array.from(values);
    for (const item of source) {
      this.__items.push(item);
    }
    return source.length > 0;
  }
  get(index) {
    return this.__items[index];
  }
  set(index, value) {
    const previous = this.__items[index];
    this.__items[index] = value;
    return previous;
  }
  remove(index) {
    return this.__items.splice(index, 1)[0];
  }
  size() {
    return this.__items.length;
  }
  indexOf(value) {
    for (let index = 0; index < this.__items.length; index++) {
      if (__qin_java_hash_key_equals__(this.__items[index], value)) return index;
    }
    return -1;
  }
  contains(value) {
    return this.indexOf(value) >= 0;
  }
  isEmpty() {
    return this.__items.length === 0;
  }
  clear() {
    this.__items.length = 0;
  }
  sort(comparator) {
    this.__items.sort(comparator);
  }
  subList(fromIndex, toIndex) {
    return new __QinJavaUtilUnmodifiableList(this.__items.slice(fromIndex, toIndex));
  }
  slice(start, end) {
    return end == null ? this.__items.slice(start) : this.__items.slice(start, end);
  }
  map(callback, thisArg) {
    return this.__items.map(callback, thisArg);
  }
  forEach(callback, thisArg) {
    return this.__items.forEach(callback, thisArg);
  }
  filter(callback, thisArg) {
    return this.__items.filter(callback, thisArg);
  }
  find(callback, thisArg) {
    return this.__items.find(callback, thisArg);
  }
  findIndex(callback, thisArg) {
    return this.__items.findIndex(callback, thisArg);
  }
  some(callback, thisArg) {
    return this.__items.some(callback, thisArg);
  }
  every(callback, thisArg) {
    return this.__items.every(callback, thisArg);
  }
  flat(depth) {
    return this.__items.flat(depth == null ? 1 : depth);
  }
  toArray() {
    return this.__items.slice();
  }
  stream() {
    return new __QinJavaUtilStream(this.__items);
  }
  [Symbol.iterator]() {
    return this.__items[Symbol.iterator]();
  }
}
class __QinJavaUtilArrayDeque {
  constructor(initialValues) {
    this.__items = [];
    if (initialValues != null) {
      if (typeof initialValues === "number") {
        return;
      }
      const values = initialValues instanceof __QinJavaUtilArrayDeque
        ? initialValues.__items
        : initialValues instanceof __QinJavaUtilArrayList
          ? initialValues.__items
          : initialValues;
      for (const item of values) {
        this.__items.push(item);
      }
    }
  }
  add(value) {
    return this.addLast(value);
  }
  addAll(values) {
    let changed = false;
    for (const value of values ?? []) {
      this.addLast(value);
      changed = true;
    }
    return changed;
  }
  addFirst(value) {
    this.__items.unshift(value);
  }
  addLast(value) {
    this.__items.push(value);
    return true;
  }
  offer(value) {
    return this.offerLast(value);
  }
  offerFirst(value) {
    this.__items.unshift(value);
    return true;
  }
  offerLast(value) {
    this.__items.push(value);
    return true;
  }
  push(value) {
    this.addFirst(value);
  }
  pop() {
    return this.removeFirst();
  }
  remove(value) {
    if (arguments.length === 0) {
      return this.removeFirst();
    }
    const index = this.__findIndex(value);
    if (index < 0) {
      return false;
    }
    this.__items.splice(index, 1);
    return true;
  }
  removeFirst() {
    this.__requireNotEmpty();
    return this.__items.shift();
  }
  removeLast() {
    this.__requireNotEmpty();
    return this.__items.pop();
  }
  poll() {
    return this.pollFirst();
  }
  pollFirst() {
    return this.__items.length === 0 ? null : this.__items.shift();
  }
  pollLast() {
    return this.__items.length === 0 ? null : this.__items.pop();
  }
  element() {
    return this.getFirst();
  }
  getFirst() {
    this.__requireNotEmpty();
    return this.__items[0];
  }
  getLast() {
    this.__requireNotEmpty();
    return this.__items[this.__items.length - 1];
  }
  peek() {
    return this.peekFirst();
  }
  peekFirst() {
    return this.__items.length === 0 ? null : this.__items[0];
  }
  peekLast() {
    return this.__items.length === 0 ? null : this.__items[this.__items.length - 1];
  }
  contains(value) {
    return this.__findIndex(value) >= 0;
  }
  size() {
    return this.__items.length;
  }
  isEmpty() {
    return this.__items.length === 0;
  }
  clear() {
    this.__items.length = 0;
  }
  toArray() {
    return this.__items.slice();
  }
  stream() {
    return new __QinJavaUtilStream(this.__items);
  }
  descendingIterator() {
    return this.__items.slice().reverse()[Symbol.iterator]();
  }
  __findIndex(value) {
    for (let index = 0; index < this.__items.length; index++) {
      if (__qin_java_hash_key_equals__(this.__items[index], value)) return index;
    }
    return -1;
  }
  __requireNotEmpty() {
    if (this.__items.length === 0) {
      throw new Error("java.util.NoSuchElementException");
    }
  }
  [Symbol.iterator]() {
    return this.__items[Symbol.iterator]();
  }
}
class __QinJavaUtilUnmodifiableList {
  constructor(source) {
    this.__source = source == null ? [] : source;
  }
  __values() {
    return this.__source instanceof __QinJavaUtilArrayList
      ? this.__source.__items
      : Array.from(this.__source);
  }
  add() {
    throw new TypeError("java.util.List is unmodifiable");
  }
  addAll() {
    throw new TypeError("java.util.List is unmodifiable");
  }
  get(index) {
    return this.__values()[index];
  }
  remove() {
    throw new TypeError("java.util.List is unmodifiable");
  }
  set() {
    throw new TypeError("java.util.List is unmodifiable");
  }
  subList(fromIndex, toIndex) {
    return new __QinJavaUtilUnmodifiableList(this.__values().slice(fromIndex, toIndex));
  }
  slice(start, end) {
    const values = this.__values();
    return end == null ? values.slice(start) : values.slice(start, end);
  }
  map(callback, thisArg) {
    return this.__values().map(callback, thisArg);
  }
  forEach(callback, thisArg) {
    return this.__values().forEach(callback, thisArg);
  }
  filter(callback, thisArg) {
    return this.__values().filter(callback, thisArg);
  }
  find(callback, thisArg) {
    return this.__values().find(callback, thisArg);
  }
  findIndex(callback, thisArg) {
    return this.__values().findIndex(callback, thisArg);
  }
  some(callback, thisArg) {
    return this.__values().some(callback, thisArg);
  }
  every(callback, thisArg) {
    return this.__values().every(callback, thisArg);
  }
  flat(depth) {
    return this.__values().flat(depth == null ? 1 : depth);
  }
  size() {
    return this.__values().length;
  }
  indexOf(value) {
    const values = this.__values();
    for (let index = 0; index < values.length; index++) {
      if (__qin_java_hash_key_equals__(values[index], value)) return index;
    }
    return -1;
  }
  isEmpty() {
    return this.__values().length === 0;
  }
  clear() {
    throw new TypeError("java.util.List is unmodifiable");
  }
  sort() {
    throw new TypeError("java.util.List is unmodifiable");
  }
  toArray() {
    return this.__values().slice();
  }
  stream() {
    return new __QinJavaUtilStream(this.__values());
  }
  [Symbol.iterator]() {
    return this.__values()[Symbol.iterator]();
  }
}
const __QinJavaUtilList = {
  of(...values) {
    return new __QinJavaUtilUnmodifiableList(values);
  },
  copyOf(values) {
    return new __QinJavaUtilUnmodifiableList(
      values instanceof __QinJavaUtilArrayList ? values.__items.slice() : Array.from(values ?? [])
    );
  }
};
const __qesm_init___qesm_m15_e___QinJavaUtilList = __qin_export_init__(__qesm_m15_e___QinJavaUtilList, __QinJavaUtilList);

class __QinJavaUtilHashSet {
  constructor(initialValues) {
    const __QinJsMap = __qin_builtin_constructor__("Map");
    this.__buckets = new __QinJsMap();
    this.__size = 0;
    if (initialValues != null) {
      for (const value of initialValues) {
        this.add(value);
      }
    }
  }
  __bucket(value, create) {
    const hash = __qin_java_hash_key__(value);
    let bucket = this.__buckets.get(hash);
    if (bucket == null && create) {
      bucket = [];
      this.__buckets.set(hash, bucket);
    }
    return bucket;
  }
  __findEntry(value) {
    const bucket = this.__bucket(value, false);
    if (bucket == null) {
      return null;
    }
    for (let index = 0; index < bucket.length; index++) {
      if (__qin_java_hash_key_equals__(bucket[index], value)) {
        return { bucket, index, value: bucket[index] };
      }
    }
    return null;
  }
  add(value) {
    if (this.__findEntry(value) != null) {
      return false;
    }
    this.__bucket(value, true).push(value);
    this.__size++;
    return true;
  }
  addAll(values) {
    let changed = false;
    for (const value of values ?? []) {
      changed = this.add(value) || changed;
    }
    return changed;
  }
  retainAll(values) {
    const contains = values != null && typeof values.contains === "function"
      ? (value) => values.contains(value)
      : (value) => {
          for (const candidate of values ?? []) {
            if (this.__compare(candidate, value) === 0) return true;
          }
          return false;
        };
    let changed = false;
    for (const value of this.toArray()) {
      if (!contains(value)) {
        this.remove(value);
        changed = true;
      }
    }
    return changed;
  }
  contains(value) {
    return this.__findEntry(value) != null;
  }
  remove(value) {
    const found = this.__findEntry(value);
    if (found == null) {
      return false;
    }
    found.bucket.splice(found.index, 1);
    this.__size--;
    return true;
  }
  size() {
    return this.__size;
  }
  isEmpty() {
    return this.__size === 0;
  }
  clear() {
    this.__buckets.clear();
    this.__size = 0;
  }
  toArray() {
    const values = [];
    for (const bucket of this.__buckets.values()) {
      for (const value of bucket) {
        values.push(value);
      }
    }
    return values;
  }
  [Symbol.iterator]() {
    return this.toArray()[Symbol.iterator]();
  }
}
function __qin_java_tree_set_compare_values__(left, right) {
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
function __qin_java_tree_set_compare__(comparator, left, right) {
  if (comparator != null) {
    if (typeof comparator === "function") {
      return Number(comparator(left, right));
    }
    if (typeof comparator.compare === "function") {
      return Number(comparator.compare(left, right));
    }
  }
  return __qin_java_tree_set_compare_values__(left, right);
}
function __qin_java_tree_set_is_comparator__(value) {
  return typeof value === "function"
    || (value != null && typeof value.compare === "function");
}
class __QinJavaUtilTreeSet {
  constructor(initialValuesOrComparator) {
    this.__items = [];
    this.__comparator = null;
    if (initialValuesOrComparator != null) {
      if (__qin_java_tree_set_is_comparator__(initialValuesOrComparator)) {
        this.__comparator = initialValuesOrComparator;
      } else {
        for (const value of initialValuesOrComparator) {
          this.add(value);
        }
      }
    }
  }
  __compare(left, right) {
    return __qin_java_tree_set_compare__(this.__comparator, left, right);
  }
  __findIndex(value) {
    for (let index = 0; index < this.__items.length; index++) {
      if (this.__compare(this.__items[index], value) === 0) {
        return index;
      }
    }
    return -1;
  }
  __insertionIndex(value) {
    let index = 0;
    while (index < this.__items.length && this.__compare(this.__items[index], value) < 0) {
      index++;
    }
    return index;
  }
  add(value) {
    if (this.__findIndex(value) >= 0) {
      return false;
    }
    this.__items.splice(this.__insertionIndex(value), 0, value);
    return true;
  }
  addAll(values) {
    let changed = false;
    for (const value of values ?? []) {
      changed = this.add(value) || changed;
    }
    return changed;
  }
  retainAll(values) {
    const contains = values != null && typeof values.contains === "function"
      ? (value) => values.contains(value)
      : (value) => {
          for (const candidate of values ?? []) {
            if (__qin_java_hash_key_equals__(candidate, value)) return true;
          }
          return false;
        };
    let changed = false;
    for (const value of this.toArray()) {
      if (!contains(value)) {
        this.remove(value);
        changed = true;
      }
    }
    return changed;
  }
  contains(value) {
    return this.__findIndex(value) >= 0;
  }
  remove(value) {
    const index = this.__findIndex(value);
    if (index < 0) {
      return false;
    }
    this.__items.splice(index, 1);
    return true;
  }
  first() {
    if (this.__items.length === 0) {
      throw new Error("java.util.NoSuchElementException");
    }
    return this.__items[0];
  }
  last() {
    if (this.__items.length === 0) {
      throw new Error("java.util.NoSuchElementException");
    }
    return this.__items[this.__items.length - 1];
  }
  size() {
    return this.__items.length;
  }
  isEmpty() {
    return this.__items.length === 0;
  }
  clear() {
    this.__items.length = 0;
  }
  toArray() {
    return this.__items.slice();
  }
  stream() {
    return new __QinJavaUtilStream(this.__items);
  }
  [Symbol.iterator]() {
    return this.__items[Symbol.iterator]();
  }
}
class __QinJavaUtilUnmodifiableSet {
  constructor(source) {
    this.__source = source == null ? [] : source;
  }
  __values() {
    const __QinJsSet = __qin_builtin_constructor__("Set");
    if (this.__source instanceof __QinJsSet) {
      return this.__source;
    }
    return new __QinJsSet(this.__source);
  }
  add() {
    throw new TypeError("java.util.Set is unmodifiable");
  }
  addAll() {
    throw new TypeError("java.util.Set is unmodifiable");
  }
  retainAll() {
    throw new TypeError("java.util.Set is unmodifiable");
  }
  contains(value) {
    if (this.__source instanceof __QinJavaUtilHashSet || this.__source instanceof __QinJavaUtilTreeSet) {
      return this.__source.contains(value);
    }
    return this.__values().has(value);
  }
  remove() {
    throw new TypeError("java.util.Set is unmodifiable");
  }
  size() {
    if (this.__source instanceof __QinJavaUtilHashSet || this.__source instanceof __QinJavaUtilTreeSet) {
      return this.__source.size();
    }
    return this.__values().size;
  }
  isEmpty() {
    if (this.__source instanceof __QinJavaUtilHashSet || this.__source instanceof __QinJavaUtilTreeSet) {
      return this.__source.isEmpty();
    }
    return this.__values().size === 0;
  }
  clear() {
    throw new TypeError("java.util.Set is unmodifiable");
  }
  toArray() {
    if (this.__source instanceof __QinJavaUtilHashSet || this.__source instanceof __QinJavaUtilTreeSet) {
      return this.__source.toArray();
    }
    return Array.from(this.__values());
  }
  [Symbol.iterator]() {
    if (this.__source instanceof __QinJavaUtilHashSet || this.__source instanceof __QinJavaUtilTreeSet) {
      return this.__source[Symbol.iterator]();
    }
    return this.__values()[Symbol.iterator]();
  }
}
const __QinJavaUtilSet = {
  of(...values) {
    return new __QinJavaUtilUnmodifiableSet(values);
  }
};
const __qesm_init___qesm_m15_e___QinJavaUtilSet = __qin_export_init__(__qesm_m15_e___QinJavaUtilSet, __QinJavaUtilSet);

const __QinJavaUtilArrays = {
  asList(...values) {
    if (values.length === 1 && Array.isArray(values[0])) {
      return new __QinJavaUtilArrayList(values[0]);
    }
    return new __QinJavaUtilArrayList(values);
  },
  stream(value) {
    return new __QinJavaUtilStream(this.__items(value) ?? []);
  },
  copyOf(value, newLength) {
    const items = (this.__items(value) ?? []).slice(0, Number(newLength));
    while (items.length < Number(newLength)) {
      items.push(null);
    }
    return items;
  },
  fill(value, ...args) {
    const items = this.__items(value);
    if (items == null) {
      return;
    }
    if (args.length === 1) {
      items.fill(args[0]);
      return;
    }
    if (args.length === 3) {
      items.fill(args[2], Number(args[0]), Number(args[1]));
      return;
    }
    throw new TypeError("java.util.Arrays.fill expects (array, value) or (array, from, to, value)");
  },
  sort(value, fromIndex, toIndex) {
    const items = this.__items(value);
    if (items == null) {
      return;
    }
    if (fromIndex === undefined && toIndex === undefined) {
      items.sort();
      return;
    }
    const from = Number(fromIndex);
    const to = Number(toIndex);
    const sorted = items.slice(from, to).sort();
    items.splice(from, sorted.length, ...sorted);
  },
  toString(value) {
    const items = this.__items(value);
    if (items == null) {
      return "null";
    }
    return "[" + items.map(item => String(item)).join(", ") + "]";
  },
  __items(value) {
    if (value == null) {
      return null;
    }
    if (typeof value.size === "function" && typeof value.get === "function") {
      const result = [];
      const size = Number(value.size());
      for (let index = 0; index < size; index++) {
        result.push(value.get(index));
      }
      return result;
    }
    if (value instanceof __QinJavaUtilArrayList || Array.isArray(value.__items)) {
      return value.__items;
    }
    if (typeof value.__values === "function") {
      return value.__values();
    }
    if (Array.isArray(value)) {
      return value;
    }
    if (typeof value[Symbol.iterator] === "function" && typeof value !== "string") {
      return Array.from(value);
    }
    return [value];
  },
  equals(left, right) {
    if (left === right) {
      return true;
    }
    const leftItems = this.__items(left);
    const rightItems = this.__items(right);
    if (leftItems == null || rightItems == null || leftItems.length !== rightItems.length) {
      return false;
    }
    for (let index = 0; index < leftItems.length; index++) {
      if (!__qin_java_values_equal__(leftItems[index], rightItems[index])) {
        return false;
      }
    }
    return true;
  },
  hashCode(value) {
    const items = this.__items(value);
    if (items == null) {
      return 0;
    }
    let result = 1;
    for (const item of items) {
      result = result * 31 + __qin_java_value_hash_code__(item);
    }
    return result;
  },
  deepToString(value) {
    const format = (item, seen) => {
      if (item == null) {
        return "null";
      }
      let listItems = null;
      if (typeof item.size === "function" && typeof item.get === "function") {
        listItems = [];
        const size = Number(item.size());
        for (let index = 0; index < size; index++) {
          listItems.push(item.get(index));
        }
      } else if (item instanceof __QinJavaUtilArrayList || Array.isArray(item.__items)) {
        listItems = item.__items;
      } else if (typeof item.__values === "function") {
        listItems = item.__values();
      }
      if (Array.isArray(item) || listItems != null
          || (item != null && typeof item[Symbol.iterator] === "function"
          && typeof item !== "string")) {
        if (seen.indexOf(item) >= 0) {
          return "[...]";
        }
        seen.push(item);
        const parts = [];
        const iterable = listItems != null ? listItems : item;
        for (const child of iterable) {
          parts.push(format(child, seen));
        }
        seen.pop();
        return "[" + parts.join(", ") + "]";
      }
      return String(item);
    };
    return format(value, []);
  }
};
const __qesm_init___qesm_m15_e___QinJavaUtilArrays = __qin_export_init__(__qesm_m15_e___QinJavaUtilArrays, __QinJavaUtilArrays);

class __QinJavaUtilHashMap {
  static copyOf(value) {
    return new __QinJavaUtilUnmodifiableMap(value);
  }
  constructor(initialEntries) {
    const __QinJsMap = __qin_builtin_constructor__("Map");
    this.__buckets = new __QinJsMap();
    this.__size = 0;
    if (initialEntries != null) {
      if (typeof initialEntries === "number") {
        return;
      }
      const entries = typeof initialEntries.entrySet === "function"
        ? initialEntries.entrySet()
        : initialEntries;
      for (const entry of entries) {
        const key = typeof entry.getKey === "function" ? entry.getKey() : entry[0];
        const value = typeof entry.getValue === "function" ? entry.getValue() : entry[1];
        this.put(key, value);
      }
    }
  }
  __bucket(key, create) {
    const hash = __qin_java_hash_key__(key);
    let bucket = this.__buckets.get(hash);
    if (bucket == null && create) {
      bucket = [];
      this.__buckets.set(hash, bucket);
    }
    return bucket;
  }
  __findEntry(key) {
    const bucket = this.__bucket(key, false);
    if (bucket == null) {
      return null;
    }
    for (let index = 0; index < bucket.length; index++) {
      const entry = bucket[index];
      if (__qin_java_hash_key_equals__(entry.key, key)) {
        return { bucket, index, entry };
      }
    }
    return null;
  }
  put(key, value) {
    const found = this.__findEntry(key);
    if (found != null) {
      const previous = found.entry.value;
      found.entry.value = value;
      return previous;
    }
    this.__bucket(key, true).push({ key, value });
    this.__size++;
    return null;
  }
  get(key) {
    const found = this.__findEntry(key);
    return found == null ? null : found.entry.value;
  }
  getOrDefault(key, defaultValue) {
    const found = this.__findEntry(key);
    return found == null ? defaultValue : found.entry.value;
  }
  putIfAbsent(key, value) {
    const found = this.__findEntry(key);
    if (found == null) {
      this.__bucket(key, true).push({ key, value });
      this.__size++;
      return null;
    }
    const previous = found.entry.value;
    if (previous == null) {
      found.entry.value = value;
    }
    return previous;
  }
  values() {
    const values = [];
    for (const bucket of this.__buckets.values()) {
      for (const entry of bucket) {
        values.push(entry.value);
      }
    }
    return new __QinJavaUtilArrayList(values);
  }
  keys() {
    const keys = [];
    for (const bucket of this.__buckets.values()) {
      for (const entry of bucket) {
        keys.push(entry.key);
      }
    }
    return new __QinJavaUtilArrayList(keys);
  }
  keySet() {
    return this.keys();
  }
  entrySet() {
    const entries = [];
    for (const bucket of this.__buckets.values()) {
      for (const entry of bucket) {
        entries.push({
          0: entry.key,
          1: entry.value,
          getKey() { return entry.key; },
          getValue() { return entry.value; }
        });
      }
    }
    return new __QinJavaUtilArrayList(entries);
  }
  forEach(action) {
    for (const bucket of this.__buckets.values()) {
      for (const entry of bucket) {
        action(entry.key, entry.value);
      }
    }
    return null;
  }
  computeIfAbsent(key, mappingFunction) {
    const found = this.__findEntry(key);
    if (found == null || found.entry.value == null) {
      const value = mappingFunction(key);
      if (found == null) {
        this.__bucket(key, true).push({ key, value });
        this.__size++;
      } else {
        found.entry.value = value;
      }
      return value;
    }
    return found.entry.value;
  }
  merge(key, value, remappingFunction) {
    const found = this.__findEntry(key);
    if (found == null) {
      this.__bucket(key, true).push({ key, value });
      this.__size++;
      return value;
    }
    if (found.entry.value == null) {
      found.entry.value = value;
      return value;
    }
    const nextValue = remappingFunction(found.entry.value, value);
    if (nextValue == null) {
      found.bucket.splice(found.index, 1);
      this.__size--;
      return null;
    }
    found.entry.value = nextValue;
    return nextValue;
  }
  containsKey(key) {
    return this.__findEntry(key) != null;
  }
  remove(key) {
    const found = this.__findEntry(key);
    if (found == null) {
      return null;
    }
    const previous = found.entry.value;
    found.bucket.splice(found.index, 1);
    this.__size--;
    return previous;
  }
  size() {
    return this.__size;
  }
  isEmpty() {
    return this.__size === 0;
  }
  clear() {
    this.__buckets.clear();
    this.__size = 0;
  }
}
class __QinJavaUtilIdentityHashMap {
  constructor(initialEntries) {
    const __QinJsMap = __qin_builtin_constructor__("Map");
    this.__entries = new __QinJsMap();
    if (initialEntries != null) {
      for (const entry of initialEntries) {
        this.put(entry[0], entry[1]);
      }
    }
  }
  put(key, value) {
    const hadKey = this.__entries.has(key);
    const previous = hadKey ? this.__entries.get(key) : null;
    this.__entries.set(key, value);
    return hadKey ? previous : null;
  }
  get(key) {
    return this.__entries.has(key) ? this.__entries.get(key) : null;
  }
  getOrDefault(key, defaultValue) {
    return this.__entries.has(key) ? this.__entries.get(key) : defaultValue;
  }
  putIfAbsent(key, value) {
    if (!this.__entries.has(key)) {
      this.__entries.set(key, value);
      return null;
    }
    const previous = this.__entries.get(key);
    if (previous == null) {
      this.__entries.set(key, value);
    }
    return previous;
  }
  values() {
    return new __QinJavaUtilArrayList(Array.from(this.__entries.values()));
  }
  keys() {
    return new __QinJavaUtilArrayList(Array.from(this.__entries.keys()));
  }
  computeIfAbsent(key, mappingFunction) {
    if (!this.__entries.has(key) || this.__entries.get(key) == null) {
      const value = mappingFunction(key);
      this.__entries.set(key, value);
      return value;
    }
    return this.__entries.get(key);
  }
  merge(key, value, remappingFunction) {
    if (!this.__entries.has(key)) {
      this.__entries.set(key, value);
      return value;
    }
    const previous = this.__entries.get(key);
    if (previous == null) {
      this.__entries.set(key, value);
      return value;
    }
    const nextValue = remappingFunction(previous, value);
    if (nextValue == null) {
      this.__entries.delete(key);
      return null;
    }
    this.__entries.set(key, nextValue);
    return nextValue;
  }
  containsKey(key) {
    return this.__entries.has(key);
  }
  remove(key) {
    if (!this.__entries.has(key)) {
      return null;
    }
    const previous = this.__entries.get(key);
    this.__entries.delete(key);
    return previous;
  }
  size() {
    return this.__entries.size;
  }
  isEmpty() {
    return this.__entries.size === 0;
  }
  clear() {
    this.__entries.clear();
  }
}
class __QinJavaUtilMapBackedSet {
  constructor(sourceMap) {
    if (sourceMap == null || typeof sourceMap.put !== "function" || typeof sourceMap.containsKey !== "function") {
      throw new TypeError("Collections.newSetFromMap requires a mutable map");
    }
    if (typeof sourceMap.size === "function" && sourceMap.size() !== 0) {
      throw new TypeError("Collections.newSetFromMap requires an empty map");
    }
    this.__map = sourceMap;
  }
  add(value) {
    const hadValue = this.__map.containsKey(value);
    this.__map.put(value, true);
    return !hadValue;
  }
  addAll(values) {
    let changed = false;
    for (const value of values ?? []) {
      changed = this.add(value) || changed;
    }
    return changed;
  }
  retainAll(values) {
    const contains = values != null && typeof values.contains === "function"
      ? (value) => values.contains(value)
      : (value) => {
          for (const candidate of values ?? []) {
            if (__qin_java_hash_key_equals__(candidate, value)) return true;
          }
          return false;
        };
    let changed = false;
    for (const value of this.toArray()) {
      if (!contains(value)) {
        this.remove(value);
        changed = true;
      }
    }
    return changed;
  }
  contains(value) {
    return this.__map.containsKey(value);
  }
  remove(value) {
    if (!this.__map.containsKey(value)) {
      return false;
    }
    this.__map.remove(value);
    return true;
  }
  size() {
    return this.__map.size();
  }
  isEmpty() {
    return this.__map.isEmpty();
  }
  clear() {
    this.__map.clear();
  }
  toArray() {
    return Array.from(this.__map.keys());
  }
  [Symbol.iterator]() {
    return this.toArray()[Symbol.iterator]();
  }
}
class __QinJavaUtilUnmodifiableMap {
  constructor(source) {
    const __QinJsMap = __qin_builtin_constructor__("Map");
    this.__source = source == null ? new __QinJsMap() : source;
  }
  __values() {
    const __QinJsMap = __qin_builtin_constructor__("Map");
    if (this.__source instanceof __QinJsMap) {
      return this.__source;
    }
    const entries = new __QinJsMap();
    if (this.__source != null && typeof this.__source[Symbol.iterator] === "function") {
      for (const entry of this.__source) {
        entries.set(entry[0], entry[1]);
      }
    }
    return entries;
  }
  put() {
    throw new TypeError("java.util.Map is unmodifiable");
  }
  get(key) {
    if (this.__source instanceof __QinJavaUtilHashMap || this.__source instanceof __QinJavaUtilIdentityHashMap) {
      return this.__source.get(key);
    }
    const entries = this.__values();
    return entries.has(key) ? entries.get(key) : null;
  }
  getOrDefault(key, defaultValue) {
    if (this.__source instanceof __QinJavaUtilHashMap || this.__source instanceof __QinJavaUtilIdentityHashMap) {
      return this.__source.getOrDefault(key, defaultValue);
    }
    const entries = this.__values();
    return entries.has(key) ? entries.get(key) : defaultValue;
  }
  putIfAbsent() {
    throw new TypeError("java.util.Map is unmodifiable");
  }
  values() {
    if (this.__source instanceof __QinJavaUtilHashMap || this.__source instanceof __QinJavaUtilIdentityHashMap) {
      return new __QinJavaUtilUnmodifiableList(this.__source.values());
    }
    return new __QinJavaUtilUnmodifiableList(Array.from(this.__values().values()));
  }
  forEach(action) {
    if (this.__source instanceof __QinJavaUtilHashMap || this.__source instanceof __QinJavaUtilIdentityHashMap) {
      return this.__source.forEach(action);
    }
    for (const [key, value] of this.__values().entries()) {
      action(key, value);
    }
    return null;
  }
  computeIfAbsent() {
    throw new TypeError("java.util.Map is unmodifiable");
  }
  merge() {
    throw new TypeError("java.util.Map is unmodifiable");
  }
  containsKey(key) {
    if (this.__source instanceof __QinJavaUtilHashMap || this.__source instanceof __QinJavaUtilIdentityHashMap) {
      return this.__source.containsKey(key);
    }
    return this.__values().has(key);
  }
  remove() {
    throw new TypeError("java.util.Map is unmodifiable");
  }
  size() {
    if (this.__source instanceof __QinJavaUtilHashMap || this.__source instanceof __QinJavaUtilIdentityHashMap) {
      return this.__source.size();
    }
    return this.__values().size;
  }
  isEmpty() {
    if (this.__source instanceof __QinJavaUtilHashMap || this.__source instanceof __QinJavaUtilIdentityHashMap) {
      return this.__source.isEmpty();
    }
    return this.__values().size === 0;
  }
  clear() {
    throw new TypeError("java.util.Map is unmodifiable");
  }
}
const __QinJavaUtilCollections = {
  unmodifiableList(value) {
    return new __QinJavaUtilUnmodifiableList(value);
  },
  emptySet() {
    return new __QinJavaUtilUnmodifiableSet([]);
  },
  unmodifiableSet(value) {
    return new __QinJavaUtilUnmodifiableSet(value);
  },
  unmodifiableMap(value) {
    return new __QinJavaUtilUnmodifiableMap(value);
  },
  newSetFromMap(value) {
    return new __QinJavaUtilMapBackedSet(value);
  }
};
const __qesm_init___qesm_m15_e___QinJavaUtilCollections = __qin_export_init__(__qesm_m15_e___QinJavaUtilCollections, __QinJavaUtilCollections);

const __QinJavaUtilObjects = {
  isNull(value) {
    return value == null;
  },
  nonNull(value) {
    return value != null;
  },
  equals(left, right) {
    return __qin_java_values_equal__(left, right);
  },
  hash(...values) {
    let result = 1;
    for (const value of values) {
      result = result * 31 + __qin_java_value_hash_code__(value);
    }
    return result;
  },
  hashCode(value) {
    return __qin_java_value_hash_code__(value);
  },
  requireNonNull(value, message) {
    if (value == null) {
      throw new TypeError(message == null ? "null" : String(message));
    }
    return value;
  },
  requireNonNullElse(value, defaultValue) {
    if (value != null) {
      return value;
    }
    if (defaultValue == null) {
      throw new TypeError("defaultObj");
    }
    return defaultValue;
  },
  toString(value, nullDefault) {
    if (value == null) {
      return nullDefault === undefined ? "null" : nullDefault;
    }
    return String(value);
  }
};
const __qesm_init___qesm_m15_e___QinJavaUtilObjects = __qin_export_init__(__qesm_m15_e___QinJavaUtilObjects, __QinJavaUtilObjects);

const __qesm_init___qesm_m15_e___QinJavaUtilArrayList = __qin_export_init__(__qesm_m15_e___QinJavaUtilArrayList, __QinJavaUtilArrayList);
const __qesm_init___qesm_m15_e___QinJavaUtilArrayDeque = __qin_export_init__(__qesm_m15_e___QinJavaUtilArrayDeque, __QinJavaUtilArrayDeque);
const __qesm_init___qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_export_init__(__qesm_m15_e___QinJavaUtilUnmodifiableList, __QinJavaUtilUnmodifiableList);
const __qesm_init___qesm_m15_e___QinJavaUtilHashSet = __qin_export_init__(__qesm_m15_e___QinJavaUtilHashSet, __QinJavaUtilHashSet);
const __qesm_init___qesm_m15_e___QinJavaUtilTreeSet = __qin_export_init__(__qesm_m15_e___QinJavaUtilTreeSet, __QinJavaUtilTreeSet);
const __qesm_init___qesm_m15_e___QinJavaUtilUnmodifiableSet = __qin_export_init__(__qesm_m15_e___QinJavaUtilUnmodifiableSet, __QinJavaUtilUnmodifiableSet);
const __qesm_init___qesm_m15_e___QinJavaUtilHashMap = __qin_export_init__(__qesm_m15_e___QinJavaUtilHashMap, __QinJavaUtilHashMap);
const __qesm_init___qesm_m15_e___QinJavaUtilIdentityHashMap = __qin_export_init__(__qesm_m15_e___QinJavaUtilIdentityHashMap, __QinJavaUtilIdentityHashMap);
const __qesm_init___qesm_m15_e___QinJavaUtilMapBackedSet = __qin_export_init__(__qesm_m15_e___QinJavaUtilMapBackedSet, __QinJavaUtilMapBackedSet);
const __qesm_init___qesm_m15_e___QinJavaUtilUnmodifiableMap = __qin_export_init__(__qesm_m15_e___QinJavaUtilUnmodifiableMap, __QinJavaUtilUnmodifiableMap);