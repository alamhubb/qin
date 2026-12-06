// sourceFile: C:\Users\qinky\AppData\Local\Temp\qin-ovs-compiler-3171065019108041096\.qin\runtime\npm-host\node_modules\cssts-compiler\src\parser\CssTsParser.ts
// moduleIndex: 175
// className: com.qin.runtime.generated.npm.InvokeVite_plugin_ovs_transform_d38acc07bd1bef40$QinModule175
const __qesm_m96_e_com_slime_parser_base_SlimeJavascriptParserBase$ExpressionParams = __qin_global__("__qesm_m96_e_com_slime_parser_base_SlimeJavascriptParserBase$ExpressionParams");
const __qesm_m96_e_com_slime_parser_base_SlimeJavascriptParserBase$TemplateLiteralParams = __qin_global__("__qesm_m96_e_com_slime_parser_base_SlimeJavascriptParserBase$TemplateLiteralParams");
const __qesm_m169_e_com_qin_parser_QinParser = __qin_global__("__qesm_m169_e_com_qin_parser_QinParser");
const __qesm_m172_e_Subhuti = __qin_global__("__qesm_m172_e_Subhuti");
const __qesm_m172_e_SubhutiRule = __qin_global__("__qesm_m172_e_SubhutiRule");
const __qesm_m173_e_cssTsTokens = __qin_global__("__qesm_m173_e_cssTsTokens");
const __qesm_m173_e_default = __qin_global__("__qesm_m173_e_default");
const __qesm_m174_e_normalizeGeneratedTokens = __qin_global__("__qesm_m174_e_normalizeGeneratedTokens");
const __qesm_m175_e_default = __qin_global__("__qesm_m175_e_default");
const CssTsTokenConsumer = __qin_export_get__(__qesm_m173_e_default);
const cssTsTokens = __qin_export_get__(__qesm_m173_e_cssTsTokens);
const Subhuti = __qin_export_get__(__qesm_m172_e_Subhuti);
const SubhutiRule = __qin_export_get__(__qesm_m172_e_SubhutiRule);
const QinParser = __qin_export_get__(__qesm_m169_e_com_qin_parser_QinParser);
const GeneratedExpressionParams = __qin_export_get__(__qesm_m96_e_com_slime_parser_base_SlimeJavascriptParserBase$ExpressionParams);
const GeneratedTemplateLiteralParams = __qin_export_get__(__qesm_m96_e_com_slime_parser_base_SlimeJavascriptParserBase$TemplateLiteralParams);
const normalizeGeneratedTokens = __qin_export_get__(__qesm_m174_e_normalizeGeneratedTokens);
const expressionParamsCache = new Map<string, any>()
const templateLiteralParamsCache = new Map<string, any>()

function expressionParamsWith(params: any = {}, overrides: Record<string, boolean> = {}) {
  const read = (key: string, defaultValue = false) => {
    const value = params?.[key]
    if (typeof value === 'function') return !!value.call(params)
    if (typeof value === 'boolean') return value
    const qinValue = params?.[`__qin_${key}`]
    if (typeof qinValue === 'function') return !!qinValue.call(params)
    return defaultValue
  }
  const inValue = Object.prototype.hasOwnProperty.call(overrides, 'In')
    ? !!overrides.In
    : read('in', true)
  const yieldValue = Object.prototype.hasOwnProperty.call(overrides, 'Yield')
    ? !!overrides.Yield
    : read('yield')
  const awaitValue = Object.prototype.hasOwnProperty.call(overrides, 'Await')
    ? !!overrides.Await
    : read('await')
  const key = `${inValue}:${yieldValue}:${awaitValue}`
  let stableParams = expressionParamsCache.get(key)
  if (!stableParams) {
    stableParams = new GeneratedExpressionParams(inValue, yieldValue, awaitValue)
    expressionParamsCache.set(key, stableParams)
  }
  return stableParams
}

function templateLiteralParamsWith(params: any = {}, tagged = false) {
  const expressionParams = expressionParamsWith(params)
  const inValue = typeof (expressionParams as any).__qin_in === 'function' ? !!(expressionParams as any).__qin_in() : true
  const yieldValue = typeof (expressionParams as any).__qin_yield === 'function' ? !!(expressionParams as any).__qin_yield() : false
  const awaitValue = typeof (expressionParams as any).__qin_await === 'function' ? !!(expressionParams as any).__qin_await() : false
  const key = `${inValue}:${yieldValue}:${awaitValue}:${tagged}`
  let stableParams = templateLiteralParamsCache.get(key)
  if (!stableParams) {
    stableParams = new GeneratedTemplateLiteralParams(inValue, yieldValue, awaitValue, tagged)
    templateLiteralParamsCache.set(key, stableParams)
  }
  return stableParams
}

/**
 * CssTsParser - CSS-in-TS 样式解析器
 * 
 * 支持的语法：
 * 
 * css 表达式 - 在任何表达式位置使用：
 *   const buttonBase = css { colorRed, fontBold }
 *   const styles = { primary: css { bgPrimary } }
 *   div(class = css { primaryButton, marginTop }) {}
 * 
 * 注意：不支持 css 声明语法（如 `css colorRed`），
 * 因为声明语法需要重写 Statement/Declaration 规则，
 * 会导致与标准 JS 语法冲突（如 async function）。
 * 推荐使用表达式语法，更灵活且不会破坏 JS 兼容性。
 */
@Subhuti
class CssTsParser<T extends CssTsTokenConsumer = CssTsTokenConsumer> extends QinParser<T> {
  constructor(sourceCode: string = '', options?: SubhutiParserOptions<T>) {
    super(sourceCode)
    const Consumer = (options?.tokenConsumer ?? CssTsTokenConsumer) as any
    const consumer = new Consumer()
    consumer.setParser(this)
    ;(this as any).__qin_field_tokenConsumer = consumer
    ;(this as any).tokenConsumer = consumer
  }

  get parsedTokens(): any[] {
    const tokens = typeof (this as any).getParsedTokens === 'function'
      ? (this as any).getParsedTokens()
      : (this as any).__qin_field_parsedTokens
    return normalizeGeneratedTokens(tokens)
  }

  /**
   * CssExpression - css 表达式
   * 
   * 语法：
   *   css { element1, element2, ... }
   *   css atomName
   */
  @SubhutiRule
  CssExpression(params: ExpressionParams = {} as any) {
    const expressionParams = expressionParamsWith(params) as ExpressionParams
    this.consumeIdentifierValue('css')
    if (this.tokenNameAt(1) === 'LBrace') {
      this.CssStyleObject(expressionParams)
    } else {
      this.tokenConsumer.IdentifierName()
    }
    return this.getCurCst()
  }

  /**
   * CssStyleObject - css 样式对象
   * 
   * 语法：{ element1, element2, ... }
   */
  @SubhutiRule
  CssStyleObject(params: ExpressionParams = {} as any) {
    this.tokenConsumer.LBrace()
    if (this.tokenNameAt(1) !== 'RBrace') {
      this.CssAtomList()
    }
    this.tokenConsumer.RBrace()
    return this.getCurCst()
  }

  @SubhutiRule
  CssAtomList() {
    this.tokenConsumer.IdentifierName()
    while (this.tokenNameAt(1) === 'Comma') {
      this.tokenConsumer.Comma()
      this.tokenConsumer.IdentifierName()
    }
    return this.getCurCst()
  }

  /**
   * 重写 PrimaryExpression，添加 CssExpression 支持
   * 
   * 注意：CssExpression 以 'css' 软关键字开头，
   * 必须放在 IdentifierReference 之前，否则 'css' 会被当作普通标识符
   */
  @SubhutiRule
  PrimaryExpression(params: ExpressionParams = {} as any) {
    const expressionParams = expressionParamsWith(params) as ExpressionParams
    if (this.matchIdentifierValue('css')) {
      return this.CssExpression(expressionParams)
    }
    return super.PrimaryExpression(expressionParams)
  }
}
const __qesm_m175_default_local = CssTsParser;

const __qesm_init___qesm_m175_e_default = __qin_export_init__(__qesm_m175_e_default, CssTsParser);