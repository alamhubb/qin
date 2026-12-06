// sourceFile: D:\project\qkyproject\qinall\ovsjs\ovs\ovs-compiler\src\factory\OvsCstToSlimeAstUtils.ts
// moduleIndex: 364
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule364
const __qesm_m362_e_cstNameOf = __qin_global__("__qesm_m362_e_cstNameOf");
const __qesm_m364_e_checkCstName = __qin_global__("__qesm_m364_e_checkCstName");
const __qesm_m364_e_throwNewError = __qin_global__("__qesm_m364_e_throwNewError");
const __qesm_m364_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m364_e_OvsCstToSlimeAstUtils");
const __qesm_m364_e_registerOvsCstToSlimeAst = __qin_global__("__qesm_m364_e_registerOvsCstToSlimeAst");
const __qesm_m367_e_registerOvsCstToSlimeAst = __qin_global__("__qesm_m367_e_registerOvsCstToSlimeAst");
const __qesm_m367_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m367_e_OvsCstToSlimeAstUtils");
const cstNameOf = __qin_export_get__(__qesm_m362_e_cstNameOf);
function checkCstName(cst: OvsCst, cstName: string) {
    const actualName = cstNameOf(cst)
    if (actualName !== cstName) {
        console.log(cst)
        throwNewError(`Expected ${cstName}, got ${actualName}`)
    }
    return cstName
}
function throwNewError(errorMsg: string = 'syntax error') {
    throw new Error(errorMsg)
}

const __qesm_init___qesm_m364_e_checkCstName = __qin_export_init__(__qesm_m364_e_checkCstName, checkCstName);
const __qesm_init___qesm_m364_e_throwNewError = __qin_export_init__(__qesm_m364_e_throwNewError, throwNewError);
const __qesm_init___qesm_m364_e_OvsCstToSlimeAstUtils = __qin_export_init__(__qesm_m364_e_OvsCstToSlimeAstUtils, __qin_export_get__(__qesm_m367_e_OvsCstToSlimeAstUtils));
const __qesm_init___qesm_m364_e_registerOvsCstToSlimeAst = __qin_export_init__(__qesm_m364_e_registerOvsCstToSlimeAst, __qin_export_get__(__qesm_m367_e_registerOvsCstToSlimeAst));