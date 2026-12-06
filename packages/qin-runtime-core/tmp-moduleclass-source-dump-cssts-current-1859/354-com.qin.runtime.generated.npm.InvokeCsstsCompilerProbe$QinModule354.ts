// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\invoke-cssts_compiler-3d8b40e6600a538f.js
// moduleIndex: 354
// className: com.qin.runtime.generated.npm.InvokeCsstsCompilerProbe$QinModule354
const __qesm_m186_e_RuntimeStore = __qin_global__("__qesm_m186_e_RuntimeStore");
const __qesm_m190_e_generateCsstsAtomModule = __qin_global__("__qesm_m190_e_generateCsstsAtomModule");
const __qesm_m192_e_CsstsInit = __qin_global__("__qesm_m192_e_CsstsInit");
const __qesm_m348_e_transformCssTs = __qin_global__("__qesm_m348_e_transformCssTs");
const __qesm_m348_e_generateStylesCss = __qin_global__("__qesm_m348_e_generateStylesCss");
const CsstsInit = __qin_export_get__(__qesm_m192_e_CsstsInit);
const RuntimeStore = __qin_export_get__(__qesm_m186_e_RuntimeStore);
const transformCssTs = __qin_export_get__(__qesm_m348_e_transformCssTs);
const generateStylesCss = __qin_export_get__(__qesm_m348_e_generateStylesCss);
const generateCsstsAtomModule = __qin_export_get__(__qesm_m190_e_generateCsstsAtomModule);
CsstsInit.init({ dts: false });
const __qin_result__ = transformCssTs("import { ref } from 'vue'\n\nconst count = ref(0)\nconst title = 'Rendered from Vue lang=cssts'\nconst panelStyle = css { displayFlex, colorBlue }\n\nfunction increment() {\n  count.value++\n}\n");
const __qin_css__ = generateStylesCss.length > 0
  ? generateStylesCss(RuntimeStore.getUsedStyles())
  : generateStylesCss();
const __qin_atom__ = generateCsstsAtomModule.length > 0
  ? generateCsstsAtomModule(RuntimeStore.getUsedStyles())
  : generateCsstsAtomModule();
({
  code: __qin_result__.code,
  hasStyles: __qin_result__.hasStyles,
  css: __qin_css__,
  atomModule: __qin_atom__
});