// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\cssts-compiler\src\parser\CssTsTokenConsumer.ts
// moduleIndex: 171
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule171
const __qesm_m90_e_createRegToken = __qin_global__("__qesm_m90_e_createRegToken");
const __qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer = __qin_global__("__qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer");
const __qesm_m170_e_SlimeTokensObj = __qin_global__("__qesm_m170_e_SlimeTokensObj");
const __qesm_m170_e_SlimeTokenType = __qin_global__("__qesm_m170_e_SlimeTokenType");
const __qesm_m171_e_cssTsTokenName = __qin_global__("__qesm_m171_e_cssTsTokenName");
const __qesm_m171_e_CssTsContextualKeywordTypes = __qin_global__("__qesm_m171_e_CssTsContextualKeywordTypes");
const __qesm_m171_e_cssTsTokens = __qin_global__("__qesm_m171_e_cssTsTokens");
const __qesm_m171_e_default = __qin_global__("__qesm_m171_e_default");
const createRegToken = __qin_export_get__(__qesm_m90_e_createRegToken);
const SlimeTokensObj = __qin_export_get__(__qesm_m170_e_SlimeTokensObj);
const SlimeTokenConsumer = __qin_export_get__(__qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer);
const SlimeTokenType = __qin_export_get__(__qesm_m170_e_SlimeTokenType);
const cssTsTokenName = {
  ...SlimeTokenType,
}
const __qesm_init___qesm_m171_e_cssTsTokenName = __qin_export_init__(__qesm_m171_e_cssTsTokenName, cssTsTokenName);


/**
 * CssTs 软关键字（上下文关键字）
 */
const CssTsContextualKeywordTypes = {
  Css: 'css',
} as const
const __qesm_init___qesm_m171_e_CssTsContextualKeywordTypes = __qin_export_init__(__qesm_m171_e_CssTsContextualKeywordTypes, CssTsContextualKeywordTypes);

const cssTsTokens = [
  ...Object.values(SlimeTokensObj),
]
const __qesm_init___qesm_m171_e_cssTsTokens = __qin_export_init__(__qesm_m171_e_cssTsTokens, cssTsTokens);


class CssTsTokenConsumer extends SlimeTokenConsumer {
  /**
   * 消费 'css' 软关键字
   */
  Css() {
    this.consumeIdentifierValue(CssTsContextualKeywordTypes.Css)
  }
}
const __qesm_m171_default_local = CssTsTokenConsumer;

const __qesm_init___qesm_m171_e_default = __qin_export_init__(__qesm_m171_e_default, CssTsTokenConsumer);