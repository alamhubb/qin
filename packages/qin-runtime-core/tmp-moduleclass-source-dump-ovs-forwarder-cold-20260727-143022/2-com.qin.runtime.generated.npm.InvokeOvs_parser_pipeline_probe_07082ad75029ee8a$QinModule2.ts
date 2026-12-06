// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\lang\system.js
// moduleIndex: 2
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule2
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m2_e___QinJavaLangSystem = __qin_global__("__qesm_m2_e___QinJavaLangSystem");
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __QinJavaLangSystem = (() => {
  let nextIdentityHashCode = 1;
  const __QinJsMap = __qin_builtin_constructor__("Map");
  const objectIdentityHashCodes = new __QinJsMap();
  const primitiveIdentityHashCodes = new __QinJsMap();
  function identityHashCode(value) {
    if ((typeof value === "object" && value !== null) || typeof value === "function") {
      if (!objectIdentityHashCodes.has(value)) {
        objectIdentityHashCodes.set(value, nextIdentityHashCode++);
      }
      return objectIdentityHashCodes.get(value);
    }
    const key = typeof value + ":" + String(value);
    if (!primitiveIdentityHashCodes.has(key)) {
      primitiveIdentityHashCodes.set(key, nextIdentityHashCode++);
    }
    return primitiveIdentityHashCodes.get(key);
  }
  function property(name) {
    const key = String(name);
    if (key === "user.dir") {
      return globalThis.__qinJavaUserDir == null ? "" : String(globalThis.__qinJavaUserDir);
    }
    if (key === "java.version") {
      return globalThis.__qinJavaVersion == null ? "25" : String(globalThis.__qinJavaVersion);
    }
    return null;
  }
  function printTo(methodName, value) {
    const target = typeof console === "undefined" ? null : console;
    if (target != null && typeof target[methodName] === "function") {
      target[methodName](value == null ? "null" : value);
    }
  }
  return {
    out: { println(value) { printTo("log", value); } },
    err: { println(value) { printTo("error", value); } },
    currentTimeMillis() { return Date.now(); },
    nanoTime() {
      const now = typeof performance !== "undefined" && performance != null
        && typeof performance.now === "function"
        ? performance.now()
        : Date.now();
      return Math.floor(now * 1000000);
    },
    getProperty: property,
    identityHashCode
  };
})();
const __qesm_init___qesm_m2_e___QinJavaLangSystem = __qin_export_init__(__qesm_m2_e___QinJavaLangSystem, __QinJavaLangSystem);