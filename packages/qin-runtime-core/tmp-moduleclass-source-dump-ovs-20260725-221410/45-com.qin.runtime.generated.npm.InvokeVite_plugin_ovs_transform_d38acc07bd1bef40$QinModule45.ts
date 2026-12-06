// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\tooling\subhuti-parser.js
// moduleIndex: 45
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule45
const __qesm_m45_e___qin_subhuti_parser_create = __qin_global__("__qesm_m45_e___qin_subhuti_parser_create");
function __qin_subhuti_parser_create(parserClass, ...args) {
  if (parserClass == null) {
    throw new Error("Subhuti parser class cannot be null");
  }
  if (typeof parserClass.getDeclaredConstructor === "function") {
    return parserClass.getDeclaredConstructor().newInstance(...args);
  }
  if (typeof parserClass === "function") {
    return new parserClass(...args);
  }
  throw new Error("Unsupported Subhuti parser class metadata");
}

const __qesm_init___qesm_m45_e___qin_subhuti_parser_create = __qin_export_init__(__qesm_m45_e___qin_subhuti_parser_create, __qin_subhuti_parser_create);