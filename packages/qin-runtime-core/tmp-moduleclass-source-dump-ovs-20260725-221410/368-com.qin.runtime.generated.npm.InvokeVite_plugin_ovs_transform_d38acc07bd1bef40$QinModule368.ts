// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\ovs-compiler\src\index.ts
// moduleIndex: 368
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule368
const __qesm_m0_e_SlimeCodeMapping = __qin_global__("__qesm_m0_e_SlimeCodeMapping");
const __qesm_m0_e_SlimeGenerator = __qin_global__("__qesm_m0_e_SlimeGenerator");
const __qesm_m172_e_SubhutiMatchToken = __qin_global__("__qesm_m172_e_SubhutiMatchToken");
const __qesm_m174_e_normalizeGeneratedCst = __qin_global__("__qesm_m174_e_normalizeGeneratedCst");
const __qesm_m174_e_normalizeGeneratedAst = __qin_global__("__qesm_m174_e_normalizeGeneratedAst");
const __qesm_m194_e_CsstsInit = __qin_global__("__qesm_m194_e_CsstsInit");
const __qesm_m333_e_registerSlimeCstToAstUtil = __qin_global__("__qesm_m333_e_registerSlimeCstToAstUtil");
const __qesm_m341_e_SlimeAstTypeName = __qin_global__("__qesm_m341_e_SlimeAstTypeName");
const __qesm_m342_e_default = __qin_global__("__qesm_m342_e_default");
const __qesm_m343_e_default = __qin_global__("__qesm_m343_e_default");
const __qesm_m344_e_SlimeProgramSourceType = __qin_global__("__qesm_m344_e_SlimeProgramSourceType");
const __qesm_m346_e_registerCssTsCstToAst = __qin_global__("__qesm_m346_e_registerCssTsCstToAst");
const __qesm_m356_e_default = __qin_global__("__qesm_m356_e_default");
const __qesm_m366_e_OvsCstToSlimeAst = __qin_global__("__qesm_m366_e_OvsCstToSlimeAst");
const __qesm_m366_e_registerOvsCstToSlimeAst = __qin_global__("__qesm_m366_e_registerOvsCstToSlimeAst");
const __qesm_m366_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m366_e_OvsCstToSlimeAstUtils");
const __qesm_m368_e_ovsTransformBase = __qin_global__("__qesm_m368_e_ovsTransformBase");
const __qesm_m368_e_ovsTransformFile = __qin_global__("__qesm_m368_e_ovsTransformFile");
const __qesm_m368_e_vitePluginOvsTransform = __qin_global__("__qesm_m368_e_vitePluginOvsTransform");
const __qesm_m368_e_simpleFormatWithMapping = __qin_global__("__qesm_m368_e_simpleFormatWithMapping");
const __qesm_m368_e_OvsParser = __qin_global__("__qesm_m368_e_OvsParser");
const __qesm_m368_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m368_e_OvsCstToSlimeAstUtils");
const SlimeGenerator = __qin_export_get__(__qesm_m0_e_SlimeGenerator);
const SlimeCodeMapping = __qin_export_get__(__qesm_m0_e_SlimeCodeMapping);
const OvsParser = __qin_export_get__(__qesm_m356_e_default);
const OvsCstToSlimeAstUtils = __qin_export_get__(__qesm_m366_e_OvsCstToSlimeAstUtils);
const OvsCstToSlimeAst = __qin_export_get__(__qesm_m366_e_OvsCstToSlimeAst);
const registerOvsCstToSlimeAst = __qin_export_get__(__qesm_m366_e_registerOvsCstToSlimeAst);
const registerCssTsCstToAst = __qin_export_get__(__qesm_m346_e_registerCssTsCstToAst);
const SlimeProgramSourceType = __qin_export_get__(__qesm_m344_e_SlimeProgramSourceType);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m342_e_default);
const SlimeTokenCreateUtils = __qin_export_get__(__qesm_m343_e_default);
const SlimeAstTypeName = __qin_export_get__(__qesm_m341_e_SlimeAstTypeName);
const SubhutiMatchToken = __qin_export_get__(__qesm_m172_e_SubhutiMatchToken);
const registerSlimeCstToAstUtil = __qin_export_get__(__qesm_m333_e_registerSlimeCstToAstUtil);
const CsstsInit = __qin_export_get__(__qesm_m194_e_CsstsInit);
const normalizeGeneratedAst = __qin_export_get__(__qesm_m174_e_normalizeGeneratedAst);
const normalizeGeneratedCst = __qin_export_get__(__qesm_m174_e_normalizeGeneratedCst);
const OVS_COMPILER_VERSION = '0.0.2-reactive-expression'
console.error(`[ovs-compiler] version: ${OVS_COMPILER_VERSION}`)









// ==================== 内部工具函数 ====================

function hasReactiveExpression(sourceCode: string): boolean {
    return sourceCode.includes('#{')
}

function createCallArguments(args: any[]): any[] {
    return args.map((arg, index) => SlimeAstCreateUtils.createCallArgument(
        normalizeGeneratedAst(arg),
        index < args.length - 1 ? SlimeTokenCreateUtils.createCommaToken() : undefined
    ))
}

function createNamedImportSpecifierItem(name: string): any {
    return SlimeAstCreateUtils.createImportSpecifierItem(
        SlimeAstCreateUtils.createImportSpecifier(
            SlimeAstCreateUtils.createIdentifier(name),
            SlimeAstCreateUtils.createIdentifier(name)
        )
    )
}

function importSpecifierOf(item: any): any {
    const specifier = item?.specifier
    if (!specifier) {
        throw new Error('OVS import declaration specifier must use Slime import-specifier wrapper')
    }
    return specifier
}

function ensureDefineOvsComponentImport(imports: any[]): any[] {
    let reactiveVNodeImport: SlimeImportDeclaration | null = null
    for (const imp of imports) {
        if (imp.type === SlimeAstTypeName.ImportDeclaration) {
            const source = (imp as SlimeImportDeclaration).source
            if (source.value === 'ovsjs') {
                reactiveVNodeImport = imp as SlimeImportDeclaration
                break
            }
        }
    }
    if (reactiveVNodeImport) {
        const specifiers = reactiveVNodeImport.specifiers || []
        const has = specifiers.some((s: any) => {
            const spec = importSpecifierOf(s)
            return spec.imported?.name === 'defineOvsComponent' || spec.local?.name === 'defineOvsComponent'
        })
        if (!has) {
            specifiers.push(createNamedImportSpecifierItem('defineOvsComponent'))
        }
        return imports
    }
    const newImport = SlimeAstCreateUtils.createImportDeclaration(
        [createNamedImportSpecifierItem('defineOvsComponent')],
        SlimeAstCreateUtils.createStringLiteral('ovsjs'))
    return [newImport, ...imports]
}

function createFragmentWrapper(expressions: any[]): any {
    const arrayElements = expressions.map((expr, index) => {
        const isLast = index === expressions.length - 1
        return SlimeAstCreateUtils.createArrayElement(expr, isLast ? undefined : SlimeTokenCreateUtils.createCommaToken())
    })
    return SlimeAstCreateUtils.createCallExpression(SlimeAstCreateUtils.createIdentifier('h'),
        createCallArguments([
            SlimeAstCreateUtils.createIdentifier('Fragment'),
            SlimeAstCreateUtils.createNullLiteralToken(),
            SlimeAstCreateUtils.createArrayExpression(arrayElements)
        ]))
}

function createArrowFunctionExpressionAst(params: any[], body: any, expression: boolean, async: boolean = false, loc?: any): any {
    return normalizeGeneratedAst({
        type: SlimeAstTypeName.ArrowFunctionExpression,
        params,
        body: normalizeGeneratedAst(body),
        expression,
        async,
        paramsParenthesized: params.length !== 1,
        loc: loc ?? null
    } as any)
}

function ensureFragmentImport(imports: any[]): any[] {
    let vueImport: SlimeImportDeclaration | null = null
    for (const imp of imports) {
        if (imp.type === SlimeAstTypeName.ImportDeclaration) {
            const source = (imp as SlimeImportDeclaration).source
            if (source.value === 'vue') { vueImport = imp as SlimeImportDeclaration; break }
        }
    }
    if (vueImport) {
        const specifiers = vueImport.specifiers || []
        const hasFragment = specifiers.some((s: any) => {
            const spec = importSpecifierOf(s)
            return spec.imported?.name === 'Fragment' || spec.local?.name === 'Fragment'
        })
        const hasH = specifiers.some((s: any) => {
            const spec = importSpecifierOf(s)
            return spec.imported?.name === 'h' || spec.local?.name === 'h'
        })
        if (!hasFragment) specifiers.push(createNamedImportSpecifierItem('Fragment'))
        if (!hasH) specifiers.push(createNamedImportSpecifierItem('h'))
        return imports
    }
    const newImport = SlimeAstCreateUtils.createImportDeclaration([
        createNamedImportSpecifierItem('Fragment'),
        createNamedImportSpecifierItem('h')
    ], SlimeAstCreateUtils.createStringLiteral('vue'))
    return [newImport, ...imports]
}

/** 检查 AST 中是否使用了 $OvsHtmlTag */
function usesOvsHtmlTag(ast: SlimeProgram): boolean {
    const code = JSON.stringify(ast)
    return typeof code === 'string' && code.includes('$OvsHtmlTag')
}

/** 检查 AST 中是否使用了 defineOvsComponent */
function usesDefineOvsComponent(ast: SlimeProgram): boolean {
    const code = JSON.stringify(ast)
    return typeof code === 'string' && code.includes('defineOvsComponent')
}

/** 检查 AST 中是否使用了 cssts */
function usesCssts(ast: SlimeProgram): boolean {
    const code = JSON.stringify(ast)
    return typeof code === 'string' && (code.includes('"cssts"') || code.includes('"name":"cssts"'))
}

/** 检查 AST 中是否使用了 csstsAtom */
function usesCsstsAtom(ast: SlimeProgram): boolean {
    const code = JSON.stringify(ast)
    return typeof code === 'string' && (code.includes('"csstsAtom"') || code.includes('"name":"csstsAtom"'))
}

/** 确保有 $OvsHtmlTag 的导入 */
function ensureOvsHtmlTagImport(imports: any[]): any[] {
    // 检查是否已经有 ovsjs 的导入
    let ovsjsImport: SlimeImportDeclaration | null = null
    for (const imp of imports) {
        if (imp.type === SlimeAstTypeName.ImportDeclaration) {
            const source = (imp as SlimeImportDeclaration).source
            if (source.value === 'ovsjs') {
                ovsjsImport = imp as SlimeImportDeclaration
                break
            }
        }
    }
    if (ovsjsImport) {
        // 已有 ovsjs 导入，检查是否有 $OvsHtmlTag
        const specifiers = ovsjsImport.specifiers || []
        const has = specifiers.some((s: any) => {
            const spec = importSpecifierOf(s)
            return spec.imported?.name === '$OvsHtmlTag' || spec.local?.name === '$OvsHtmlTag'
        })
        if (!has) {
            specifiers.push(createNamedImportSpecifierItem('$OvsHtmlTag'))
        }
        return imports
    }
    // 没有 ovsjs 导入，创建新的
    const newImport = SlimeAstCreateUtils.createImportDeclaration(
        [createNamedImportSpecifierItem('$OvsHtmlTag')],
        SlimeAstCreateUtils.createStringLiteral('ovsjs'))
    return [newImport, ...imports]
}

/** 确保有 cssts 的导入 */
function ensureCsstsImport(imports: any[]): any[] {
    // 检查是否已经有 cssts 的导入
    for (const imp of imports) {
        if (imp.type === SlimeAstTypeName.ImportDeclaration) {
            const source = (imp as SlimeImportDeclaration).source
            if (source.value === 'cssts') {
                const specifiers = imp.specifiers || []
                const has = specifiers.some((s: any) => {
                    const spec = importSpecifierOf(s)
                    return spec.imported?.name === 'cssts' || spec.local?.name === 'cssts'
                })
                if (!has) {
                    specifiers.push(createNamedImportSpecifierItem('cssts'))
                }
                return imports
            }
        }
    }
    // 没有 cssts 导入，创建新的
    const newImport = SlimeAstCreateUtils.createImportDeclaration(
        [createNamedImportSpecifierItem('cssts')],
        SlimeAstCreateUtils.createStringLiteral('cssts'))
    return [newImport, ...imports]
}

/** 确保有 csstsAtom 的导入 */
function ensureCsstsAtomImport(imports: any[]): any[] {
    // 检查是否已经有 cssts-theme-element 的导入
    for (const imp of imports) {
        if (imp.type === SlimeAstTypeName.ImportDeclaration) {
            const source = (imp as SlimeImportDeclaration).source
            if (source.value === 'cssts-theme-element') {
                const specifiers = imp.specifiers || []
                const has = specifiers.some((s: any) => {
                    const spec = importSpecifierOf(s)
                    return spec.imported?.name === 'csstsAtom' || spec.local?.name === 'csstsAtom'
                })
                if (!has) {
                    specifiers.push(createNamedImportSpecifierItem('csstsAtom'))
                }
                return imports
            }
        }
    }
    // 没有 cssts-theme-element 导入，创建新的
    const newImport = SlimeAstCreateUtils.createImportDeclaration(
        [createNamedImportSpecifierItem('csstsAtom')],
        SlimeAstCreateUtils.createStringLiteral('cssts-theme-element'))
    return [newImport, ...imports]
}

function wrapTopLevelExpressions(ast: SlimeProgram, sourceCode: string): SlimeProgram {
    let imports: any[] = [], declarations: any[] = [], expressions: SlimeStatement[] = [], hasAnyExport = false
    for (const statement of ast.body) {
        if (statement.type === SlimeAstTypeName.ImportDeclaration) imports.push(statement)
        else if (statement.type === SlimeAstTypeName.ExportDefaultDeclaration ||
            statement.type === SlimeAstTypeName.ExportNamedDeclaration) hasAnyExport = true
        else if (statement.type === SlimeAstTypeName.VariableDeclaration ||
            statement.type === SlimeAstTypeName.FunctionDeclaration ||
            statement.type === SlimeAstTypeName.ClassDeclaration) declarations.push(statement)
        else expressions.push(statement as SlimeStatement)
    }

    // 检查是否使用了 $OvsHtmlTag，如果是则自动添加导入
    if (usesOvsHtmlTag(ast)) {
        imports = ensureOvsHtmlTagImport(imports)
    }

    // 检查是否使用了 cssts，如果是则自动添加导入
    if (usesCssts(ast)) {
        imports = ensureCsstsImport(imports)
    }

    // 检查是否使用了 csstsAtom，如果是则自动添加导入
    if (usesCsstsAtom(ast)) {
        imports = ensureCsstsAtomImport(imports)
    }

    if (hasAnyExport || expressions.length === 0) {
        // 即使有 export，也需要检查并添加必要的导入
        let needsRebuild = false
        if (usesOvsHtmlTag(ast)) {
            imports = ensureOvsHtmlTagImport(imports)
            needsRebuild = true
        }
        if (usesDefineOvsComponent(ast)) {
            imports = ensureDefineOvsComponentImport(imports)
            needsRebuild = true
        }
        if (usesCssts(ast)) {
            imports = ensureCsstsImport(imports)
            needsRebuild = true
        }
        if (usesCsstsAtom(ast)) {
            imports = ensureCsstsAtomImport(imports)
            needsRebuild = true
        }
        if (needsRebuild) {
            // 重建 AST，将新的 imports 放入
            const newBody = [...imports, ...ast.body.filter(s => s.type !== SlimeAstTypeName.ImportDeclaration)]
            return SlimeAstCreateUtils.createProgram(newBody as any, SlimeProgramSourceType.Module)
        }
        return ast
    }
    const exprValues = expressions.map(e => e.type === SlimeAstTypeName.ExpressionStatement ?
        (e as SlimeExpressionStatement).expression : e)
    let finalExpr: any = exprValues.length === 1 ? exprValues[0] :
        (imports = ensureFragmentImport(imports), createFragmentWrapper(exprValues))

    // 最外层始终使用 defineOvsComponent 包裹，确保每个组件实例有独立的状态
    imports = ensureDefineOvsComponentImport(imports)
    const returnStmt = SlimeAstCreateUtils.createReturnStatement(finalExpr)
    const blockStatement = SlimeAstCreateUtils.createBlockStatement([...declarations, returnStmt])
    const arrowFunction = createArrowFunctionExpressionAst(
        [SlimeAstCreateUtils.createIdentifier('props')], blockStatement, false, false, null)
    const defineOvsCall = SlimeAstCreateUtils.createCallExpression(
        SlimeAstCreateUtils.createIdentifier('defineOvsComponent'), createCallArguments([arrowFunction]))
    return SlimeAstCreateUtils.createProgram([...imports,
    SlimeAstCreateUtils.createExportDefaultDeclaration(defineOvsCall)] as any, SlimeProgramSourceType.Module)
}

// ==================== 导出的 API ====================
function ovsNow(): number {
    return Date.now()
}

function createOvsTransformProfiler(enabled?: boolean): OvsTransformProfileCheckpoint | undefined {
    if (!enabled) return undefined
    return (phase: string, started: number, detail?: string) => {
        const suffix = detail ? " :: " + detail : ""
        console.log("[QinProfile] ovs-compiler " + phase + " +" + (ovsNow() - started) + "ms" + suffix)
    }
}

function emitOvsTransformProfile(profile: OvsTransformProfileCheckpoint | undefined, phase: string, started: number, detail?: string): void {
    if (profile) profile(phase, started, detail)
}

function createOvsCstToSlimeAst(): any {
    const instance = new OvsCstToSlimeAst()
    console.error("[QinProfile] create-ovs-helper register-cssts-start")
    registerCssTsCstToAst(instance as any)
    console.error("[QinProfile] create-ovs-helper register-cssts-done")
    console.error("[QinProfile] create-ovs-helper register-ovs-start")
    registerOvsCstToSlimeAst(instance)
    console.error("[QinProfile] create-ovs-helper register-ovs-done")
    return instance
}

function ovsTransformFileWithProfile(code: string, profile?: OvsTransformProfileCheckpoint): ovsTransformBaseResult {
    const parseStarted = ovsNow()
    const parser = new OvsParser(code)
    let curCst = normalizeGeneratedCst(parser.OvsProgram())
    const tokens = parser.parsedTokens
    emitOvsTransformProfile(profile, "parse+cst", parseStarted, "tokens=" + tokens.length + ", chars=" + code.length)
    const cacheStats = typeof (parser as any).getCacheStats === "function" ? (parser as any).getCacheStats() : ""
    if (cacheStats) emitOvsTransformProfile(profile, "parser-cache", parseStarted, cacheStats)
    if (!tokens.length) return { ast: null, tokens: tokens }

    const astStarted = ovsNow()
    console.error("[QinProfile] create-ovs-helper file-start")
    const ovsCstToSlimeAst: any = createOvsCstToSlimeAst()
    console.error("[QinProfile] create-ovs-helper file-after-helper")
    let ast = normalizeGeneratedAst(ovsCstToSlimeAst.toFileAst(curCst))
    emitOvsTransformProfile(profile, "cst-to-ast", astStarted, "body=" + ((ast as any)?.body?.length ?? 0))
    return { ast, tokens }
}

/**
 * OVS 代码转换基础函数（纯 AST 转换）
 * 
 * 使用 toProgram，不做导入处理和组件包装
 * 适用场景：测试、AST 分析
 */
function ovsTransformBase(code: string): ovsTransformBaseResult {
    const parser = new OvsParser(code)
    let curCst = normalizeGeneratedCst(parser.OvsProgram())
    const tokens = parser.parsedTokens
    if (!tokens.length) return { ast: null, tokens: tokens }
    const ovsCstToSlimeAst: any = createOvsCstToSlimeAst()
    let ast = normalizeGeneratedAst(ovsCstToSlimeAst.toProgram(curCst))
    return { ast, tokens }
}

/**
 * OVS 代码转换完整函数（包含后处理）
 * 
 * 使用 toFileAst，包含导入处理和组件包装
 * 适用场景：vite 插件、实际编译
 */
function ovsTransformFile(code: string): ovsTransformBaseResult {
    return ovsTransformFileWithProfile(code)
}

/** Vite 插件转换选项 */
/** Vite 插件专用的 OVS 代码转换 */
function vitePluginOvsTransform(code: string, options?: VitePluginOvsTransformOptions): SlimeGeneratorResult {
    const profile = createOvsTransformProfiler(options?.profile)
    const initStarted = ovsNow()
    CsstsInit.init(Object.assign({}, options?.cssts ?? {}, {
        dts: false,
        usedStyles: options?.globalStyles
    }) as any)
    emitOvsTransformProfile(profile, "cssts-init", initStarted)

    // 确保 OvsCstToSlimeAst 被注册（防止被其他模块覆盖，如 cssts-compiler 的 transformCssTs）
    const createStarted = ovsNow()
    emitOvsTransformProfile(profile, "ovs-ast-create-start", createStarted)
    let ovsCstToSlimeAst: any
    try {
        ovsCstToSlimeAst = createOvsCstToSlimeAst()
    } catch (error) {
        console.error("[QinProfile] ovs-ast-create failed", error)
        throw error
    }
    emitOvsTransformProfile(profile, "ovs-ast-create", createStarted)
    const registerStarted = ovsNow()
    emitOvsTransformProfile(profile, "ovs-ast-register-start", registerStarted)
    registerOvsCstToSlimeAst(ovsCstToSlimeAst)
    emitOvsTransformProfile(profile, "ovs-ast-register", registerStarted)
    registerSlimeCstToAstUtil(ovsCstToSlimeAst as unknown as SlimeCstToAst)
    emitOvsTransformProfile(profile, "register-cst-to-ast", registerStarted)

    // 转换前清空 usedAtoms
    const clearStarted = ovsNow()
    try {
        console.error("[QinProfile] create-ovs-helper clear-start")
        ovsCstToSlimeAst.clearUsedAtoms()
        console.error("[QinProfile] create-ovs-helper clear-done")
    } catch (error) {
        console.error("[QinProfile] ovs-clear-used-atoms failed", error)
        throw error
    }
    emitOvsTransformProfile(profile, "clear-used-atoms", clearStarted)

    // 使用 toFileAst 进行完整转换（包含导入处理和组件包装）
    const transformStarted = ovsNow()
    console.error("[QinProfile] transform-call-start", typeof ovsTransformFileWithProfile)
    let codeResult = ovsTransformFileWithProfile(code, profile)
    console.error("[QinProfile] transform-call-done")
    emitOvsTransformProfile(profile, "ovs-transform-file", transformStarted)
    let ast = codeResult.ast
    if (!ast) return { code: '', mapping: [] }

    // 把收集到的 usedAtoms 写入共享的 globalStyles
    if (options?.globalStyles) {
        const atomsStarted = ovsNow()
        const usedAtoms = ovsCstToSlimeAst.getUsedAtoms()
        for (const atom of usedAtoms) {
            options.globalStyles.add(atom)
        }
        emitOvsTransformProfile(profile, "collect-used-atoms", atomsStarted, "atoms=" + usedAtoms.size)
    }

    const generatorStarted = ovsNow()
    const result = SlimeGenerator.generator(ast, codeResult.tokens)
    emitOvsTransformProfile(profile, "slime-generator", generatorStarted, "tokens=" + codeResult.tokens.length)
    const mappingStarted = ovsNow()
    result.mapping = result.mapping.filter(m => m.source && m.source.value && m.source.value !== '' && m.source.length > 0)
    emitOvsTransformProfile(profile, "mapping-filter", mappingStarted, "mapping=" + result.mapping.length)
    return result
}

/** @deprecated 已废弃 */
function simpleFormatWithMapping(code: string, mapping: SlimeCodeMapping[]): { code: string; mapping: SlimeCodeMapping[] } {
    const insertPositions: number[] = []
    for (let i = 0; i < code.length; i++) {
        if (code[i] === ';' && code[i + 1] !== '\n') insertPositions.push(i + 1)
    }
    if (insertPositions.length === 0) return { code, mapping }
    let formatted = code
    for (let i = insertPositions.length - 1; i >= 0; i--) {
        const pos = insertPositions[i]
        formatted = formatted.slice(0, pos) + '\n' + formatted.slice(pos)
    }
    const newMapping = mapping.map(map => {
        if (!map.generate) return map
        const newMap = new SlimeCodeMapping()
        newMap.source = map.source
        newMap.generate = { ...map.generate }
        let offsetCount = 0
        for (const insertPos of insertPositions) {
            if (insertPos <= map.generate.index) offsetCount++
        }
        newMap.generate.index += offsetCount
        return newMap
    })
    return { code: formatted, mapping: newMapping }
}

// 导出 Parser 和相关类型

const __qesm_init___qesm_m368_e_ovsTransformBase = __qin_export_init__(__qesm_m368_e_ovsTransformBase, ovsTransformBase);
const __qesm_init___qesm_m368_e_ovsTransformFile = __qin_export_init__(__qesm_m368_e_ovsTransformFile, ovsTransformFile);
const __qesm_init___qesm_m368_e_vitePluginOvsTransform = __qin_export_init__(__qesm_m368_e_vitePluginOvsTransform, vitePluginOvsTransform);
const __qesm_init___qesm_m368_e_simpleFormatWithMapping = __qin_export_init__(__qesm_m368_e_simpleFormatWithMapping, simpleFormatWithMapping);
const __qesm_init___qesm_m368_e_OvsParser = __qin_export_init__(__qesm_m368_e_OvsParser, OvsParser);
const __qesm_init___qesm_m368_e_OvsCstToSlimeAstUtils = __qin_export_init__(__qesm_m368_e_OvsCstToSlimeAstUtils, OvsCstToSlimeAstUtils);