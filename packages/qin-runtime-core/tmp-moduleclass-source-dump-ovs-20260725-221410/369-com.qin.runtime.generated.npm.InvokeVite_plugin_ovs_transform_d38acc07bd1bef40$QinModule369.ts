// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\invoke-vite_plugin_ovs_transform-d38acc07bd1bef40.js
// moduleIndex: 369
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule369
const __qesm_m188_e_RuntimeStore = __qin_global__("__qesm_m188_e_RuntimeStore");
const __qesm_m192_e_generateCsstsAtomModule = __qin_global__("__qesm_m192_e_generateCsstsAtomModule");
const __qesm_m349_e_generateStylesCss = __qin_global__("__qesm_m349_e_generateStylesCss");
const __qesm_m368_e_vitePluginOvsTransform = __qin_global__("__qesm_m368_e_vitePluginOvsTransform");
const vitePluginOvsTransform = __qin_export_get__(__qesm_m368_e_vitePluginOvsTransform);
const RuntimeStore = __qin_export_get__(__qesm_m188_e_RuntimeStore);
const generateStylesCss = __qin_export_get__(__qesm_m349_e_generateStylesCss);
const generateCsstsAtomModule = __qin_export_get__(__qesm_m192_e_generateCsstsAtomModule);
const __qin_source__ = globalThis.__qin_ovs_transform_source;
const __qin_id__ = globalThis.__qin_ovs_transform_id;
const __qin_options__ = globalThis.__qin_ovs_transform_options || {};
const __qin_profile__ = !!globalThis.__qin_ovs_transform_profile;
function __qinNow() { return Date.now(); }
function __qinProfile(phase, started, detail) {
  if (__qin_profile__) {
    const suffix = detail ? " :: " + detail : "";
    console.log("[QinProfile] ovs-transform " + phase + " +" + (Date.now() - started) + "ms" + suffix);
  }
}
const __qin_total_start__ = __qinNow();
const __qin_shared_styles__ = new Set();
const __qin_transform_start__ = __qinNow();
let __qin_result__ = vitePluginOvsTransform(
  __qin_source__,
  Object.assign({}, __qin_options__, { globalStyles: __qin_shared_styles__, profile: __qin_profile__ })
);
__qinProfile("core", __qin_transform_start__, __qin_id__);
let __qin_code__ = typeof __qin_result__ === "string" ? __qin_result__ : __qin_result__ && __qin_result__.code;
if (typeof __qin_code__ !== "string" || __qin_code__.length === 0) {
  throw new Error("ovs-compiler transform returned empty code for " + __qin_id__);
}
if (__qin_shared_styles__.size > 0 && !__qin_code__.includes("virtual:cssts.css")) {
  __qin_code__ = "import 'virtual:cssts.css'\n" + __qin_code__;
}
RuntimeStore.addUsedStyles(__qin_shared_styles__);
const __qin_css_start__ = __qinNow();
const __qin_css__ = __qin_shared_styles__.size > 0 ? generateStylesCss() : "";
__qinProfile("css", __qin_css_start__, "styles=" + __qin_shared_styles__.size);
const __qin_atom_start__ = __qinNow();
const __qin_atom__ = __qin_shared_styles__.size > 0 ? generateCsstsAtomModule() : "";
__qinProfile("atom", __qin_atom_start__, "styles=" + __qin_shared_styles__.size);
__qinProfile("total", __qin_total_start__, __qin_id__ + ", chars=" + __qin_source__.length);
({
  code: __qin_code__,
  hasStyles: __qin_code__.includes("virtual:cssts.css") || __qin_css__.length > 0,
  css: __qin_css__,
  atomModule: __qin_atom__,
  pluginName: "ovs-compiler"
});