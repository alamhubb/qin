// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\ovs-compiler\src\factory\OvsCstToSlimeAstUtils.ts
// moduleIndex: 363
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule363
const __qesm_m363_e_checkCstName = __qin_global__("__qesm_m363_e_checkCstName");
const __qesm_m363_e_throwNewError = __qin_global__("__qesm_m363_e_throwNewError");
const __qesm_m363_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m363_e_OvsCstToSlimeAstUtils");
const __qesm_m363_e_registerOvsCstToSlimeAst = __qin_global__("__qesm_m363_e_registerOvsCstToSlimeAst");
const __qesm_m366_e_registerOvsCstToSlimeAst = __qin_global__("__qesm_m366_e_registerOvsCstToSlimeAst");
const __qesm_m366_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m366_e_OvsCstToSlimeAstUtils");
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

const __qesm_init___qesm_m363_e_checkCstName = __qin_export_init__(__qesm_m363_e_checkCstName, checkCstName);
const __qesm_init___qesm_m363_e_throwNewError = __qin_export_init__(__qesm_m363_e_throwNewError, throwNewError);
const __qesm_init___qesm_m363_e_OvsCstToSlimeAstUtils = __qin_export_init__(__qesm_m363_e_OvsCstToSlimeAstUtils, __qin_export_get__(__qesm_m366_e_OvsCstToSlimeAstUtils));
const __qesm_init___qesm_m363_e_registerOvsCstToSlimeAst = __qin_export_init__(__qesm_m363_e_registerOvsCstToSlimeAst, __qin_export_get__(__qesm_m366_e_registerOvsCstToSlimeAst));