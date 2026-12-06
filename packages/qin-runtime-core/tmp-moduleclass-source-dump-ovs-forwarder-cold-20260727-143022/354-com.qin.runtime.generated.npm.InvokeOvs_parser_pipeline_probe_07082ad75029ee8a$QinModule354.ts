// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\ovs-compiler\src\parser\OvsConsumer.ts
// moduleIndex: 354
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule354
const __qesm_m90_e_createRegToken = __qin_global__("__qesm_m90_e_createRegToken");
const __qesm_m170_e_SlimeTokensObj = __qin_global__("__qesm_m170_e_SlimeTokensObj");
const __qesm_m170_e_SlimeTokenType = __qin_global__("__qesm_m170_e_SlimeTokenType");
const __qesm_m171_e_CssTsContextualKeywordTypes = __qin_global__("__qesm_m171_e_CssTsContextualKeywordTypes");
const __qesm_m171_e_cssTsTokens = __qin_global__("__qesm_m171_e_cssTsTokens");
const __qesm_m171_e_default = __qin_global__("__qesm_m171_e_default");
const __qesm_m354_e_ovsTokenName = __qin_global__("__qesm_m354_e_ovsTokenName");
const __qesm_m354_e_OvsContextualKeywordTypes = __qin_global__("__qesm_m354_e_OvsContextualKeywordTypes");
const __qesm_m354_e_ovs6Tokens = __qin_global__("__qesm_m354_e_ovs6Tokens");
const __qesm_m354_e_default = __qin_global__("__qesm_m354_e_default");
const createRegToken = __qin_export_get__(__qesm_m90_e_createRegToken);
const SlimeTokensObj = __qin_export_get__(__qesm_m170_e_SlimeTokensObj);
const SlimeTokenType = __qin_export_get__(__qesm_m170_e_SlimeTokenType);
const CssTsTokenConsumer = __qin_export_get__(__qesm_m171_e_default);
const CssTsContextualKeywordTypes = __qin_export_get__(__qesm_m171_e_CssTsContextualKeywordTypes);
const cssTsTokens = __qin_export_get__(__qesm_m171_e_cssTsTokens);
const ovsTokenName = {
  ...SlimeTokenType,
  Hash: "Hash"
}
const __qesm_init___qesm_m354_e_ovsTokenName = __qin_export_init__(__qesm_m354_e_ovsTokenName, ovsTokenName);


// OVS 软关键字（上下文关键字）
// 这些在词法层是 IdentifierName，在语法层通过值检查来识别
// 这样用户仍然可以使用 view 作为变量名
const OvsContextualKeywordTypes = {
  ...CssTsContextualKeywordTypes,  // 继承 CssTs 的软关键字 (css)
  View: 'view',  // view ComponentName() { ... }
} as const;
const __qesm_init___qesm_m354_e_OvsContextualKeywordTypes = __qin_export_init__(__qesm_m354_e_OvsContextualKeywordTypes, OvsContextualKeywordTypes);


// 合并 tokens:
// 1. cssTsTokens 包含了 SlimeTokensObj（PrivateIdentifier #name 需要优先于单独的 Hash #）
// 2. Hash 放最后，确保 PrivateIdentifier 优先匹配，单独 # 用于 NoRenderBlock
const ovs6Tokens = cssTsTokens.concat([
  createRegToken(ovsTokenName.Hash, /#/)  // 放在 PrivateIdentifier 之后
])
const __qesm_init___qesm_m354_e_ovs6Tokens = __qin_export_init__(__qesm_m354_e_ovs6Tokens, ovs6Tokens);


/**
 * OvsTokenConsumer - 继承 CssTsTokenConsumer
 * 
 * 继承链：SlimeTokenConsumer -> CssTsTokenConsumer -> OvsTokenConsumer
 * 
 * 这样 OVS 文件中可以同时使用：
 * - CssTs 的 css 软关键字
 * - OVS 的 view 软关键字
 */
class OvsTokenConsumer extends CssTsTokenConsumer {
  /**
   * 消费 'view' 软关键字
   * 用于 OVS 组件声明：view ComponentName(props) { ... }
   * 注意：view 可作为标识符使用，如 `const view = 123`
   */
  View() {
    this.consumeIdentifierValue(OvsContextualKeywordTypes.View)
  }

  /** 消费 # token（NoRenderBlock 的开始） */
  Hash() {
    this.consume(ovsTokenName.Hash)
  }
}
const __qesm_m354_default_local = OvsTokenConsumer;

const __qesm_init___qesm_m354_e_default = __qin_export_init__(__qesm_m354_e_default, OvsTokenConsumer);