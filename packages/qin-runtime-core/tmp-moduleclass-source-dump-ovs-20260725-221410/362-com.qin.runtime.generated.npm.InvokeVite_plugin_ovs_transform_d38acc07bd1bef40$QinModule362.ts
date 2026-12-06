// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\ovs-compiler\src\factory\OvsCstToSlimeAst\cst-utils.ts
// moduleIndex: 362
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule362
const __qesm_m362_e_cstNameOf = __qin_global__("__qesm_m362_e_cstNameOf");
const __qesm_m362_e_cstValueOf = __qin_global__("__qesm_m362_e_cstValueOf");
const __qesm_m362_e_toArray = __qin_global__("__qesm_m362_e_toArray");
const __qesm_m362_e_cstChildrenOf = __qin_global__("__qesm_m362_e_cstChildrenOf");
const __qesm_m362_e_isCstNamed = __qin_global__("__qesm_m362_e_isCstNamed");
function cstNameOf(cst: SubhutiCst | undefined): string | undefined {
    if (!cst) return undefined
    return typeof (cst as any).getName === 'function' ? (cst as any).getName() : (cst as any).name
}
function cstValueOf(cst: SubhutiCst | undefined): string | undefined {
    if (!cst) return undefined
    const value = typeof (cst as any).getValue === 'function' ? (cst as any).getValue() : (cst as any).value
    return typeof value === 'string' ? value : undefined
}
function toArray<T = any>(value: any): T[] {
    if (!value) return []
    if (Array.isArray(value)) return value as T[]
    if (Array.isArray(value.__items)) return value.__items as T[]
    if (typeof value.size === 'function' && typeof value.get === 'function') {
        const result: T[] = []
        for (let i = 0; i < value.size(); i++) {
            result.push(value.get(i))
        }
        return result
    }
    if (typeof value.size === 'number' && typeof value.get === 'function') {
        const result: T[] = []
        for (let i = 0; i < value.size; i++) {
            result.push(value.get(i))
        }
        return result
    }
    if (typeof value.length === 'number') {
        const result: T[] = []
        for (let i = 0; i < value.length; i++) {
            result.push(value[i])
        }
        return result
    }
    if (typeof value[Symbol.iterator] === 'function') {
        return Array.from(value) as T[]
    }
    return []
}
function cstChildrenOf(cst: SubhutiCst | undefined): SubhutiCst[] {
    if (!cst) return []
    const children = typeof (cst as any).getChildren === 'function'
        ? (cst as any).getChildren()
        : (cst as any).children
    return toArray<SubhutiCst>(children)
}
function isCstNamed(cst: SubhutiCst | undefined, name: string): boolean {
    return cstNameOf(cst) === name
}

const __qesm_init___qesm_m362_e_cstNameOf = __qin_export_init__(__qesm_m362_e_cstNameOf, cstNameOf);
const __qesm_init___qesm_m362_e_cstValueOf = __qin_export_init__(__qesm_m362_e_cstValueOf, cstValueOf);
const __qesm_init___qesm_m362_e_toArray = __qin_export_init__(__qesm_m362_e_toArray, toArray);
const __qesm_init___qesm_m362_e_cstChildrenOf = __qin_export_init__(__qesm_m362_e_cstChildrenOf, cstChildrenOf);
const __qesm_init___qesm_m362_e_isCstNamed = __qin_export_init__(__qesm_m362_e_isCstNamed, isCstNamed);