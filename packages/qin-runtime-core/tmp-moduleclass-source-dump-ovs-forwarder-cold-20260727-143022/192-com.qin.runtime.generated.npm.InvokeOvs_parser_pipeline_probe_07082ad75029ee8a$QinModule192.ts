// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\cssts-compiler\src\init\CsstsInit.ts
// moduleIndex: 192
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule192
const __qesm_m177_e_ConfigLookup = __qin_global__("__qesm_m177_e_ConfigLookup");
const __qesm_m185_e_generateAtoms = __qin_global__("__qesm_m185_e_generateAtoms");
const __qesm_m185_e_generatePseudoAtoms = __qin_global__("__qesm_m185_e_generatePseudoAtoms");
const __qesm_m185_e_generateClassGroupAtoms = __qin_global__("__qesm_m185_e_generateClassGroupAtoms");
const __qesm_m185_e_generateGroupAtoms = __qin_global__("__qesm_m185_e_generateGroupAtoms");
const __qesm_m186_e_RuntimeStore = __qin_global__("__qesm_m186_e_RuntimeStore");
const __qesm_m189_e_default = __qin_global__("__qesm_m189_e_default");
const __qesm_m191_e_generateDtsFiles = __qin_global__("__qesm_m191_e_generateDtsFiles");
const __qesm_m192_e_CsstsInit = __qin_global__("__qesm_m192_e_CsstsInit");
const ConfigLookup = __qin_export_get__(__qesm_m177_e_ConfigLookup);
const generateAtoms = __qin_export_get__(__qesm_m185_e_generateAtoms);
const generateGroupAtoms = __qin_export_get__(__qesm_m185_e_generateGroupAtoms);
const generatePseudoAtoms = __qin_export_get__(__qesm_m185_e_generatePseudoAtoms);
const generateClassGroupAtoms = __qin_export_get__(__qesm_m185_e_generateClassGroupAtoms);
const generateDtsFiles = __qin_export_get__(__qesm_m191_e_generateDtsFiles);
const RuntimeStore = __qin_export_get__(__qesm_m186_e_RuntimeStore);
const Glog = __qin_export_get__(__qesm_m189_e_default);
class CsstsInit {
    /**
     * 设置 Vite 环境标志
     */
    static setViteEnvironment(isVite: boolean): void {
        RuntimeStore.setViteEnvironment(isVite)
    }

    /**
     * 判断是否在 Vite 环境中运行
     */
    static isViteEnvironment(): boolean {
        return RuntimeStore.isViteEnvironment()
    }

    /**
     * 初始化
     *
     * @param config - 用户配置
     */
    static init(config?: Partial<CsstsCompilerConfig>): void {
        CsstsInit.reset()
        // 1. 初始化配置
        ConfigLookup.init(config)

        // 1.5 设置 usedStyles（如果用户传入了自己的 Set）
        if (config?.usedStyles) {
            RuntimeStore.setUsedStyles(config.usedStyles)
        }

        if (config?.dts === false) {
            return
        }

        // 2. 生成完整数据（临时变量，用完即丢）
        const fullAtoms = generateAtoms()
        const fullGroups = generateGroupAtoms()
        const fullPseudos = generatePseudoAtoms()
        const fullClassGroups = generateClassGroupAtoms()

        // 3. 提取运行时数据并存储到 RuntimeStore
        const runtimeMap = new Map<string, RuntimeAtomData>()

        // 3.1 atom：存储 property 和 value
        for (const atom of fullAtoms) {
            runtimeMap.set(atom.name, {
                group: 'atom',
                property: atom.property,
                value: atom.value
            })
        }

        // 3.2 group：存储 styles
        for (const group of fullGroups) {
            runtimeMap.set(group.name, {
                group: 'group',
                styles: group.styles
            })
        }

        // 3.3 pseudo：存储 pseudo 和 styles
        for (const pseudo of fullPseudos) {
            runtimeMap.set(pseudo.name, {
                group: 'pseudo',
                pseudo: pseudo.pseudo,
                styles: pseudo.styles
            })
        }

        // 3.4 classGroup：存储 items
        for (const classGroup of fullClassGroups) {
            runtimeMap.set(classGroup.name, {
                group: 'classGroup',
                items: classGroup.items
            })
        }

        // 存储到 RuntimeStore
        Glog.debug(`[CsstsInit] 设置 RuntimeStore.runtimeMap，共 ${runtimeMap.size} 个条目`)
        RuntimeStore.setRuntimeMap(runtimeMap)

        // 4. 调用 DTS 生成工具（传递完整数据，不保留引用）
        if (config?.dts !== false) {
            // 异步生成，不阻塞
            Promise.resolve().then(() => {
                return generateDtsFiles({
                    config,
                    atoms: fullAtoms,
                    groups: fullGroups,
                    pseudos: fullPseudos,
                    classGroups: fullClassGroups
                })
            }).catch(err => {
                console.error('[cssts] DTS generation failed:', err)
            })
        }

        // fullAtoms 等变量超出作用域后会被 GC 回收
    }

    /**
     * 重置（用于测试或重新初始化）
     */
    static reset(): void {
        ConfigLookup.reset()
        RuntimeStore.reset()
    }

    /**
     * 判断是否是合法的原子类名
     */
    static isValidAtomName(name: string): boolean {
        return RuntimeStore.isValidAtomName(name)
    }

    /**
     * 获取运行时数据
     */
    static getRuntimeData(name: string): RuntimeAtomData | undefined {
        return RuntimeStore.getRuntimeData(name)
    }

    /**
     * 获取原子类的类型
     */
    static getAtomGroup(name: string): 'atom' | 'group' | 'pseudo' | 'classGroup' | undefined {
        return RuntimeStore.getAtomGroup(name)
    }

    /**
     * 获取所有原子类名称
     */
    static getAllAtomNames(filterGroup?: 'atom' | 'group' | 'pseudo' | 'classGroup'): string[] {
        return RuntimeStore.getAllAtomNames(filterGroup)
    }
}

const __qesm_init___qesm_m192_e_CsstsInit = __qin_export_init__(__qesm_m192_e_CsstsInit, CsstsInit);