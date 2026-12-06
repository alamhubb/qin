// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\cssts-compiler\src\transform\index.ts
// moduleIndex: 348
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule348
const __qesm_m172_e_default = __qin_global__("__qesm_m172_e_default");
const __qesm_m177_e_ConfigLookup = __qin_global__("__qesm_m177_e_ConfigLookup");
const __qesm_m185_e_generatePseudoAtoms = __qin_global__("__qesm_m185_e_generatePseudoAtoms");
const __qesm_m185_e_generateClassGroupAtoms = __qin_global__("__qesm_m185_e_generateClassGroupAtoms");
const __qesm_m186_e_RuntimeStore = __qin_global__("__qesm_m186_e_RuntimeStore");
const __qesm_m188_e_ensureRuntimeAtomData = __qin_global__("__qesm_m188_e_ensureRuntimeAtomData");
const __qesm_m188_e_camelToKebab = __qin_global__("__qesm_m188_e_camelToKebab");
const __qesm_m188_e_generateAtomCssRule = __qin_global__("__qesm_m188_e_generateAtomCssRule");
const __qesm_m188_e_CSSTS_CONFIG = __qin_global__("__qesm_m188_e_CSSTS_CONFIG");
const __qesm_m189_e_default = __qin_global__("__qesm_m189_e_default");
const __qesm_m190_e_generateCsstsAtomModule = __qin_global__("__qesm_m190_e_generateCsstsAtomModule");
const __qesm_m344_e_CssTsCstToAstUtils = __qin_global__("__qesm_m344_e_CssTsCstToAstUtils");
const __qesm_m347_e_SlimeGenerator = __qin_global__("__qesm_m347_e_SlimeGenerator");
const __qesm_m348_e_parseStyleName = __qin_global__("__qesm_m348_e_parseStyleName");
const __qesm_m348_e_hasPseudos = __qin_global__("__qesm_m348_e_hasPseudos");
const __qesm_m348_e_expandClassGroup = __qin_global__("__qesm_m348_e_expandClassGroup");
const __qesm_m348_e_transformCssTs = __qin_global__("__qesm_m348_e_transformCssTs");
const __qesm_m348_e_generateStylesCss = __qin_global__("__qesm_m348_e_generateStylesCss");
const __qesm_m348_e_generateCsstsAtomModule = __qin_global__("__qesm_m348_e_generateCsstsAtomModule");
const CssTsParser = __qin_export_get__(__qesm_m172_e_default);
const CssTsCstToAstUtils = __qin_export_get__(__qesm_m344_e_CssTsCstToAstUtils);
const SlimeGenerator = __qin_export_get__(__qesm_m347_e_SlimeGenerator);
const Glog = __qin_export_get__(__qesm_m189_e_default);
const ConfigLookup = __qin_export_get__(__qesm_m177_e_ConfigLookup);
const RuntimeStore = __qin_export_get__(__qesm_m186_e_RuntimeStore);
const camelToKebab = __qin_export_get__(__qesm_m188_e_camelToKebab);
const generateAtomCssRule = __qin_export_get__(__qesm_m188_e_generateAtomCssRule);
const ensureRuntimeAtomData = __qin_export_get__(__qesm_m188_e_ensureRuntimeAtomData);
const CSSTS_CONFIG = __qin_export_get__(__qesm_m188_e_CSSTS_CONFIG);
const generatePseudoAtoms = __qin_export_get__(__qesm_m185_e_generatePseudoAtoms);
const generateClassGroupAtoms = __qin_export_get__(__qesm_m185_e_generateClassGroupAtoms);
/**
 * 转换上下文（用于多文件聚合）
 */
/**
 * 转换结果
 */
/**
 * 带 mapping 的转换结果（用于 LSP）
 */
// ==================== 样式名解析 ====================

/**
 * 解析样式名
 *
 * @example
 * parseStyleName('displayFlex')              // { baseName: 'displayFlex', pseudos: [] }
 * parseStyleName('clickable$$hover$$active') // { baseName: 'clickable', pseudos: ['hover', 'active'] }
 */
function parseStyleName(name: string): ParsedStyleInfo {
  const parts = name.split(CSSTS_CONFIG.PSEUDO_SEPARATOR)
  return {
    baseName: parts[0],
    pseudos: parts.slice(1)
  }
}

/**
 * 判断是否是伪类样式
 */
function hasPseudos(name: string): boolean {
  return name.includes(CSSTS_CONFIG.PSEUDO_SEPARATOR)
}

/**
 * 递归展开类组合
 *
 * @param items 要展开的项目列表
 * @param classGroup 类组合配置
 * @param visited 已访问的组合名（防止循环引用）
 */
function expandClassGroup(
  items: string[],
  classGroup: Record<string, string[]>,
  visited: Set<string> = new Set()
): string[] {
  const result: string[] = []

  for (const item of items) {
    // 检查是否是类组合（且未访问过）
    if (item in classGroup && !visited.has(item)) {
      visited.add(item)
      // 递归展开
      result.push(...expandClassGroup(classGroup[item], classGroup, visited))
    } else {
      // 普通项目或伪类
      result.push(item)
    }
  }

  return result
}

// ==================== 核心转换 ====================

/**
 * 转换 .cssts 文件
 *
 * @param code - 源代码
 * @returns 转换结果（包含 code、mapping 和 hasStyles）
 */
// 版本号
const TRANSFORM_VERSION = '2.2.0'
let _transformLoggedVersion = false
function transformCssTs(code: string): TransformResultWithMapping {
  // 版本日志（只打印一次）
  if (!_transformLoggedVersion) {
    Glog.debug(`[transformCssTs v${TRANSFORM_VERSION}] initialized`)
    _transformLoggedVersion = true
  }

  const parser = new CssTsParser(code)
  const cst = parser.Program()  // 使用默认的 module 模式
  // 使用单例，避免重复注册覆盖子类（如 OvsCstToSlimeAst）
  const ast = CssTsCstToAstUtils.toFileAst(cst)

  const localUsedAtoms = CssTsCstToAstUtils.getUsedAtoms()

  // 将使用的原子类累加到全局 RuntimeStore.usedStyles
  RuntimeStore.addUsedStyles(localUsedAtoms)
  for (const atomName of localUsedAtoms) {
    ensureRuntimeAtomData(atomName)
  }

  // 生成代码
  const tokens = parser.parsedTokens
  const result = SlimeGenerator.generator(ast, tokens)

  // 过滤无效的 mapping
  // 只检查 source 和 generate 存在，以及 source.length > 0
  // 不再要求 source.value，因为新创建的节点可能没有 value
  const mapping = result.mapping.filter(
    (m: any) => m.source && m.generate && m.source.length > 0
  )

  return {
    code: result.code,
    mapping,
    hasStyles: localUsedAtoms.size > 0
  }
}

// ==================== CSS 生成 ====================

function generatePseudoCssRule(
  className: string,
  pseudo: string,
  pseudoConfig: CssPropertyValueMap,
  prefix: string
): string {
  const fullClassName = `${prefix}${className}`
  const props = Object.entries(pseudoConfig)
    .filter(([, val]) => val !== undefined)
    .map(([prop, val]) => `${camelToKebab(prop)}: ${val}`)
    .join('; ')
  return `.${fullClassName}:${pseudo} { ${props}; }`
}

/**
 * 生成所有 CSS（原子类 + 伪类样式）
 */
function generateStylesCss(): string {
  const styles = RuntimeStore.getUsedStyles();
  const prefix = ConfigLookup.classPrefix
  const lines: string[] = ['/* Auto-generated by cssts-compiler */', '']

  // 分离原子类和伪类样式
  const atomStyles: string[] = []
  const pseudoStyles: Array<{ baseName: string; pseudos: string[] }> = []

  for (const name of styles) {
    const parsed = parseStyleName(name)
    if (parsed.pseudos.length > 0) {
      pseudoStyles.push(parsed)
    } else {
      atomStyles.push(name)
    }
  }

  // 1. 生成原子类 CSS（按属性分组）
  const grouped = new Map<string, string[]>()
  for (const atomName of atomStyles) {
    ensureRuntimeAtomData(atomName)
    const rule = generateAtomCssRule(atomName, prefix)
    if (rule) {
      const data = RuntimeStore.getRuntimeData(atomName)
      const property = (data && data.group === 'atom') ? data.property : 'other'
      if (!grouped.has(property)) grouped.set(property, [])
      grouped.get(property)!.push(rule)
    }
  }

  for (const property of [...grouped.keys()].sort()) {
    lines.push(`/* ${property} */`)
    lines.push(...grouped.get(property)!.sort())
    lines.push('')
  }

  // 2. 生成伪类 CSS（从 ConfigLookup 获取配置）
  const pseudoUtils = ConfigLookup.pseudoClassConfig
  if (pseudoUtils && pseudoStyles.length > 0) {
    lines.push('/* $$ Pseudo-class styles */')
    for (const { baseName, pseudos } of pseudoStyles) {
      const className = camelToKebab(baseName)
      for (const pseudo of pseudos) {
        const pseudoConfig = (pseudoUtils as Record<string, CssPropertyValueMap | undefined>)[pseudo]
        if (pseudoConfig) {
          const rule = generatePseudoCssRule(className, pseudo, pseudoConfig, prefix)
          lines.push(rule)
        }
      }
    }
    lines.push('')
  }

  // 3. 生成伪类原子类 CSS（始终生成）
  // 如 hover → .hover:hover { filter: brightness(1.15) }
  const pseudoAtoms = generatePseudoAtoms()
  if (pseudoAtoms.length > 0) {
    lines.push('/* CSSTS Pseudo-class atoms */')
    for (const atom of pseudoAtoms) {
      const fullClassName = `${prefix}${atom.className}`
      const styleEntries = Object.entries(atom.styles)
        .map(([prop, val]) => `${camelToKebab(prop)}: ${val}`)
        .join('; ')
      lines.push(`.${fullClassName}:${atom.pseudo} { ${styleEntries}; }`)
    }
    lines.push('')
  }

  // 4. 生成类组合 CSS（展开组合内容）
  const classGroupAtoms = generateClassGroupAtoms()
  const pseudoConfig = ConfigLookup.pseudoClassConfig

  if (classGroupAtoms.length > 0) {
    lines.push('/* CSSTS Class Group atoms */')
    for (const group of classGroupAtoms) {
      const fullClassName = `${prefix}${group.className}`
      const normalProps: string[] = []

      // 展开组合内容
      const expandedItems = expandClassGroup(group.items, ConfigLookup.classGroup || {})

      for (const item of expandedItems) {
        // 检查是否是伪类
        if (pseudoConfig && item in pseudoConfig) {
          const pseudoStyles = (pseudoConfig as Record<string, CssPropertyValueMap>)[item]
          const styleEntries = Object.entries(pseudoStyles)
            .map(([prop, val]) => `${camelToKebab(prop)}: ${val}`)
            .join('; ')
          lines.push(`.${fullClassName}:${item} { ${styleEntries}; }`)
        }
        // 检查是否是普通原子类（使用 RuntimeStore 而不是 generateAtomPropertyMap）
        else if (RuntimeStore.isValidAtomName(item)) {
          const data = RuntimeStore.getRuntimeData(item)
          if (data && data.group === 'atom') {
            normalProps.push(`${data.property}: ${data.value}`)
          }
        }
      }

      // 生成普通样式规则
      if (normalProps.length > 0) {
        lines.push(`.${fullClassName} { ${normalProps.join('; ')}; }`)
      }
    }
    lines.push('')
  }

  return lines.join('\n')
}

const __qesm_init___qesm_m348_e_parseStyleName = __qin_export_init__(__qesm_m348_e_parseStyleName, parseStyleName);
const __qesm_init___qesm_m348_e_hasPseudos = __qin_export_init__(__qesm_m348_e_hasPseudos, hasPseudos);
const __qesm_init___qesm_m348_e_expandClassGroup = __qin_export_init__(__qesm_m348_e_expandClassGroup, expandClassGroup);
const __qesm_init___qesm_m348_e_transformCssTs = __qin_export_init__(__qesm_m348_e_transformCssTs, transformCssTs);
const __qesm_init___qesm_m348_e_generateStylesCss = __qin_export_init__(__qesm_m348_e_generateStylesCss, generateStylesCss);
const __qesm_init___qesm_m348_e_generateCsstsAtomModule = __qin_export_init__(__qesm_m348_e_generateCsstsAtomModule, __qin_export_get__(__qesm_m190_e_generateCsstsAtomModule));