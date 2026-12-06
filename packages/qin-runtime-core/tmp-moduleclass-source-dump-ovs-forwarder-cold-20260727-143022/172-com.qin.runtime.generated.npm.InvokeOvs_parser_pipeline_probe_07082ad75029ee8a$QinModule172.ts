// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\cssts-compiler\src\parser\CssTsParser.ts
// moduleIndex: 172
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule172
const __qesm_m90_e_Subhuti = __qin_global__("__qesm_m90_e_Subhuti");
const __qesm_m90_e_SubhutiRule = __qin_global__("__qesm_m90_e_SubhutiRule");
const __qesm_m170_e_default = __qin_global__("__qesm_m170_e_default");
const __qesm_m171_e_cssTsTokens = __qin_global__("__qesm_m171_e_cssTsTokens");
const __qesm_m171_e_default = __qin_global__("__qesm_m171_e_default");
const __qesm_m172_e_default = __qin_global__("__qesm_m172_e_default");
const CssTsTokenConsumer = __qin_export_get__(__qesm_m171_e_default);
const cssTsTokens = __qin_export_get__(__qesm_m171_e_cssTsTokens);
const Subhuti = __qin_export_get__(__qesm_m90_e_Subhuti);
const SubhutiRule = __qin_export_get__(__qesm_m90_e_SubhutiRule);
const SlimeParser = __qin_export_get__(__qesm_m170_e_default);
@Subhuti
class CssTsParser<T extends CssTsTokenConsumer = CssTsTokenConsumer> extends SlimeParser<T> {
  constructor(sourceCode: string = '', options?: SubhutiParserOptions<T>) {
    super(sourceCode)
    const Consumer = (options?.tokenConsumer ?? CssTsTokenConsumer) as any
    const consumer = new Consumer()
    consumer.setParser(this)
    ;(this as any).__qin_field_tokenConsumer = consumer
    ;(this as any).tokenConsumer = consumer
  }

  /**
   * CssExpression - css 表达式
   *
   * 语法：
   *   css { element1, element2, ... }
   *   css atomName
   */
  @SubhutiRule
  CssExpression(params: ExpressionParams = {}) {
    this.consumeIdentifierValue('css')
    if (this.match((cssTsTokens as any).LBrace)) {
      this.CssStyleObject(params)
    } else {
      this.tokenConsumer.IdentifierName()
    }
    return this.curCst
  }

  /**
   * CssStyleObject - css 样式对象
   *
   * 语法：{ element1, element2, ... }
   */
  @SubhutiRule
  CssStyleObject(params: ExpressionParams = {}) {
    this.tokenConsumer.LBrace()
    if (!this.match((cssTsTokens as any).RBrace)) {
      this.CssAtomList()
    }
    this.tokenConsumer.RBrace()
    return this.curCst
  }

  @SubhutiRule
  CssAtomList() {
    this.tokenConsumer.IdentifierName()
    while (this.match((cssTsTokens as any).Comma)) {
      this.tokenConsumer.Comma()
      this.tokenConsumer.IdentifierName()
    }
    return this.curCst
  }

  /**
   * 重写 PrimaryExpression，添加 CssExpression 支持
   *
   * 注意：CssExpression 以 'css' 软关键字开头，
   * 必须放在 IdentifierReference 之前，否则 'css' 会被当作普通标识符
   */
  @SubhutiRule
  PrimaryExpression(params: ExpressionParams = {}) {
    return this.Or([
      // === 1. 硬关键字表达式 ===
      { alt: () => this.tokenConsumer.This() },

      // === 2. async 开头（软关键字，必须在 IdentifierReference 之前）===
      { alt: () => this.AsyncGeneratorExpression() },
      { alt: () => this.AsyncFunctionExpression() },

      // === 3. css 表达式（软关键字，必须在 IdentifierReference 之前）===
      { alt: () => this.CssExpression(params) },

      // === 4. 标识符（在所有软关键字表达式之后）===
      { alt: () => this.IdentifierReference(params) },

      // === 5. 字面量 ===
      { alt: () => this.Literal() },

      // === 6. function 开头（硬关键字）===
      { alt: () => this.GeneratorExpression() },
      { alt: () => this.FunctionExpression() },

      // === 7. class 表达式（硬关键字）===
      { alt: () => this.ClassExpression(params) },

      // === 8. 符号开头 ===
      { alt: () => this.ArrayLiteral(params) },
      { alt: () => this.ObjectLiteral(params) },
      { alt: () => this.consumeRegularExpressionLiteral() },
      { alt: () => this.TemplateLiteral({ ...params, Tagged: false }) },
      { alt: () => this.CoverParenthesizedExpressionAndArrowParameterList(params) }
    ])
  }
}
const __qesm_m172_default_local = CssTsParser;

const __qesm_init___qesm_m172_e_default = __qin_export_init__(__qesm_m172_e_default, CssTsParser);