// sourceFile: D:\project\qkyproject\qinall\ovsjs\ovs\ovs-compiler\src\factory\OvsCstToSlimeAst\cst-utils.ts
// moduleIndex: 362
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule362
const __qesm_m172_e_normalizeGeneratedCst = __qin_global__("__qesm_m172_e_normalizeGeneratedCst");
const __qesm_m362_e_cstNameOf = __qin_global__("__qesm_m362_e_cstNameOf");
const __qesm_m362_e_cstValueOf = __qin_global__("__qesm_m362_e_cstValueOf");
const __qesm_m362_e_toArray = __qin_global__("__qesm_m362_e_toArray");
const __qesm_m362_e_cstChildrenOf = __qin_global__("__qesm_m362_e_cstChildrenOf");
const __qesm_m362_e_cstLocOf = __qin_global__("__qesm_m362_e_cstLocOf");
const __qesm_m362_e_isCstNamed = __qin_global__("__qesm_m362_e_isCstNamed");
const normalizeGeneratedCst = __qin_export_get__(__qesm_m172_e_normalizeGeneratedCst);
function isDescriptorText(value: any): boolean {
    return typeof value === 'string' && value.startsWith('{__qin_accessor_descriptor=')
}

function toTextValue(value: any): string | undefined {
    if (value === null || value === undefined || isDescriptorText(value)) return undefined
    return '' + value
}
function cstNameOf(cst: OvsCst | undefined): string | undefined {
    if (cst === null || cst === undefined) return undefined
    return toTextValue(__qin_cst_name_of__(cst))
}
function cstValueOf(cst: OvsCst | undefined): string | undefined {
    if (cst === null || cst === undefined) return undefined
    return toTextValue(__qin_cst_value_of__(cst))
}
function toArray<T = any>(value: any): T[] {
    return __qin_collection_to_array__(value) as T[]
}
function cstChildrenOf(cst: OvsCst | undefined): OvsCst[] {
    if (cst === null || cst === undefined) return []
    return toArray<OvsCst>(__qin_cst_children_of__(cst)).map(child => {
        const astType = __qin_ast_type_of__(child)
        if (astType !== null && astType !== undefined && ('' + astType).length > 0) return child
        return normalizeGeneratedCst(child)
    })
}
function cstLocOf(cst: OvsCst | undefined): any {
    if (cst === null || cst === undefined) return undefined
    return __qin_cst_loc_of__(cst)
}
function isCstNamed(cst: OvsCst | undefined, name: string): boolean {
    return cstNameOf(cst) === name
}

const __qesm_init___qesm_m362_e_cstNameOf = __qin_export_init__(__qesm_m362_e_cstNameOf, cstNameOf);
const __qesm_init___qesm_m362_e_cstValueOf = __qin_export_init__(__qesm_m362_e_cstValueOf, cstValueOf);
const __qesm_init___qesm_m362_e_toArray = __qin_export_init__(__qesm_m362_e_toArray, toArray);
const __qesm_init___qesm_m362_e_cstChildrenOf = __qin_export_init__(__qesm_m362_e_cstChildrenOf, cstChildrenOf);
const __qesm_init___qesm_m362_e_cstLocOf = __qin_export_init__(__qesm_m362_e_cstLocOf, cstLocOf);
const __qesm_init___qesm_m362_e_isCstNamed = __qin_export_init__(__qesm_m362_e_isCstNamed, isCstNamed);