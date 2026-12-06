// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\cache\caffeine.js
// moduleIndex: 17
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule17
const __qesm_m12_e___qin_java_hash_key__ = __qin_global__("__qesm_m12_e___qin_java_hash_key__");
const __qesm_m12_e___qin_java_hash_key_equals__ = __qin_global__("__qesm_m12_e___qin_java_hash_key_equals__");
const __qesm_m17_e___QinCaffeineCache = __qin_global__("__qesm_m17_e___QinCaffeineCache");
const __qesm_m17_e___QinCaffeineBuilder = __qin_global__("__qesm_m17_e___QinCaffeineBuilder");
const __qesm_m17_e___QinCaffeineRemovalCause = __qin_global__("__qesm_m17_e___QinCaffeineRemovalCause");
const __qesm_m17_e___QinCaffeine = __qin_global__("__qesm_m17_e___QinCaffeine");
const __qin_java_hash_key__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key__);
const __qin_java_hash_key_equals__ = __qin_export_get__(__qesm_m12_e___qin_java_hash_key_equals__);
const __QinCaffeineRemovalCause = {
  SIZE: {
    wasEvicted() {
      return true;
    }
  },
  EXPLICIT: {
    wasEvicted() {
      return false;
    }
  }
};
const __qesm_init___qesm_m17_e___QinCaffeineRemovalCause = __qin_export_init__(__qesm_m17_e___QinCaffeineRemovalCause, __QinCaffeineRemovalCause);

class __QinCaffeineCache {
  constructor(maximumSize, removalListener) {
    this.__maximumSize = maximumSize == null ? Infinity : maximumSize;
    this.__removalListener = removalListener;
    this.__buckets = new Map();
    this.__order = [];
    this.__size = 0;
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
  __touch(entry) {
    const index = this.__order.indexOf(entry);
    if (index >= 0) {
      this.__order.splice(index, 1);
    }
    this.__order.push(entry);
  }
  __removeEntry(bucket, index, entry, cause) {
    bucket.splice(index, 1);
    const orderIndex = this.__order.indexOf(entry);
    if (orderIndex >= 0) {
      this.__order.splice(orderIndex, 1);
    }
    this.__size--;
    if (this.__removalListener != null) {
      this.__removalListener(entry.key, entry.value, cause);
    }
  }
  getIfPresent(key) {
    const found = this.__findEntry(key);
    if (found == null) {
      return null;
    }
    this.__touch(found.entry);
    return found.entry.value;
  }
  put(key, value) {
    const found = this.__findEntry(key);
    if (found != null) {
      found.entry.value = value;
      this.__touch(found.entry);
    } else {
      const entry = { key, value };
      this.__bucket(key, true).push(entry);
      this.__order.push(entry);
      this.__size++;
    }
    while (this.__size > this.__maximumSize) {
      const oldest = this.__order[0];
      const oldestFound = this.__findEntry(oldest.key);
      if (oldestFound == null) {
        this.__order.shift();
      } else {
        this.__removeEntry(oldestFound.bucket, oldestFound.index, oldestFound.entry, __QinCaffeineRemovalCause.SIZE);
      }
    }
  }
  invalidate(key) {
    const found = this.__findEntry(key);
    if (found == null) {
      return;
    }
    this.__removeEntry(found.bucket, found.index, found.entry, __QinCaffeineRemovalCause.EXPLICIT);
  }
  invalidateAll() {
    for (const entry of Array.from(this.__order)) {
      if (this.__removalListener != null) {
        this.__removalListener(entry.key, entry.value, __QinCaffeineRemovalCause.EXPLICIT);
      }
    }
    this.__buckets.clear();
    this.__order = [];
    this.__size = 0;
  }
  estimatedSize() {
    return this.__size;
  }
  stats() {
    return {};
  }
}
class __QinCaffeineBuilder {
  constructor() {
    this.__maximumSize = Infinity;
    this.__removalListener = null;
  }
  maximumSize(value) {
    this.__maximumSize = value;
    return this;
  }
  expireAfterAccess() {
    return this;
  }
  expireAfterWrite() {
    return this;
  }
  removalListener(listener) {
    this.__removalListener = listener;
    return this;
  }
  recordStats() {
    return this;
  }
  build() {
    return new __QinCaffeineCache(this.__maximumSize, this.__removalListener);
  }
}
const __QinCaffeine = {
  newBuilder() {
    return new __QinCaffeineBuilder();
  }
};
const __qesm_init___qesm_m17_e___QinCaffeine = __qin_export_init__(__qesm_m17_e___QinCaffeine, __QinCaffeine);

const __qesm_init___qesm_m17_e___QinCaffeineCache = __qin_export_init__(__qesm_m17_e___QinCaffeineCache, __QinCaffeineCache);
const __qesm_init___qesm_m17_e___QinCaffeineBuilder = __qin_export_init__(__qesm_m17_e___QinCaffeineBuilder, __QinCaffeineBuilder);