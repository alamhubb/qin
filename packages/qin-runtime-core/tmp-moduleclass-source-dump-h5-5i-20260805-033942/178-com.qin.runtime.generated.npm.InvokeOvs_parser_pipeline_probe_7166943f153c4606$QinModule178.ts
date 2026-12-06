// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\packages\cssts-compiler\src\init\CsstsInit.ts
// moduleIndex: 178
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule178
const __qesm_m176_e_ConfigLookup = __qin_global__("__qesm_m176_e_ConfigLookup");
const __qesm_m177_e_RuntimeStore = __qin_global__("__qesm_m177_e_RuntimeStore");
const __qesm_m178_e_CsstsInit = __qin_global__("__qesm_m178_e_CsstsInit");
const ConfigLookup = __qin_export_get__(__qesm_m176_e_ConfigLookup);
const RuntimeStore = __qin_export_get__(__qesm_m177_e_RuntimeStore);
class CsstsInit {
    static setViteEnvironment(isVite: boolean): void {
        RuntimeStore.setViteEnvironment(isVite)
    }

    static isViteEnvironment(): boolean {
        return RuntimeStore.isViteEnvironment()
    }

    static init(config?: CsstsCompilerConfig): void {
        CsstsInit.reset()
        ConfigLookup.init()
        RuntimeStore.setRuntimeMap(new Map<string, RuntimeAtomData>())
    }

    static reset(): void {
        ConfigLookup.reset()
        RuntimeStore.reset()
    }

    static isValidAtomName(name: string): boolean {
        return RuntimeStore.isValidAtomName(name)
    }

    static getRuntimeData(name: string): RuntimeAtomData | undefined {
        return RuntimeStore.getRuntimeData(name)
    }

    static getAtomGroup(name: string): 'atom' | 'group' | 'pseudo' | 'classGroup' | undefined {
        return RuntimeStore.getAtomGroup(name)
    }

    static getAllAtomNames(filterGroup?: 'atom' | 'group' | 'pseudo' | 'classGroup'): string[] {
        return RuntimeStore.getAllAtomNames(filterGroup)
    }
}

const __qesm_init___qesm_m178_e_CsstsInit = __qin_export_init__(__qesm_m178_e_CsstsInit, CsstsInit);