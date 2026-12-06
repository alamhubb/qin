// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\ovs-compiler\src\factory\OvsCstToSlimeAstUtils.ts
// moduleIndex: 367
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule367
const __qesm_m366_e_registerOvsCstToSlimeAst = __qin_global__("__qesm_m366_e_registerOvsCstToSlimeAst");
const __qesm_m366_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m366_e_OvsCstToSlimeAstUtils");
const __qesm_m367_e_checkCstName = __qin_global__("__qesm_m367_e_checkCstName");
const __qesm_m367_e_throwNewError = __qin_global__("__qesm_m367_e_throwNewError");
const __qesm_m367_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m367_e_OvsCstToSlimeAstUtils");
const __qesm_m367_e_registerOvsCstToSlimeAst = __qin_global__("__qesm_m367_e_registerOvsCstToSlimeAst");
function checkCstName(cst: SubhutiCst, cstName: string) {
    const actualName = typeof (cst as any).getName === 'function' ? (cst as any).getName() : (cst as any).name
    if (actualName !== cstName) {
        console.log(cst)
        throwNewError(`Expected ${cstName}, got ${actualName}`)
    }
    return cstName
}
function throwNewError(errorMsg: string = 'syntax error') {
    throw new Error(errorMsg)
}

const __qesm_init___qesm_m367_e_checkCstName = __qin_export_init__(__qesm_m367_e_checkCstName, checkCstName);
const __qesm_init___qesm_m367_e_throwNewError = __qin_export_init__(__qesm_m367_e_throwNewError, throwNewError);
const __qesm_init___qesm_m367_e_OvsCstToSlimeAstUtils = __qin_export_init__(__qesm_m367_e_OvsCstToSlimeAstUtils, __qin_export_get__(__qesm_m366_e_OvsCstToSlimeAstUtils));
const __qesm_init___qesm_m367_e_registerOvsCstToSlimeAst = __qin_export_init__(__qesm_m367_e_registerOvsCstToSlimeAst, __qin_export_get__(__qesm_m366_e_registerOvsCstToSlimeAst));