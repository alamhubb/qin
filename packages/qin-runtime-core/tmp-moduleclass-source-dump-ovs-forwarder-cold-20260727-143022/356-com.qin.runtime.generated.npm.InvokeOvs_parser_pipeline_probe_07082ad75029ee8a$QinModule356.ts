// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\ovs-compiler\src\factory\helpers\html-tags.ts
// moduleIndex: 356
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule356
const __qesm_m340_e_default = __qin_global__("__qesm_m340_e_default");
const __qesm_m341_e_default = __qin_global__("__qesm_m341_e_default");
const __qesm_m356_e_isHtmlTag = __qin_global__("__qesm_m356_e_isHtmlTag");
const __qesm_m356_e_createCalleeForTag = __qin_global__("__qesm_m356_e_createCalleeForTag");
const __qesm_m356_e_HTML_TAGS = __qin_global__("__qesm_m356_e_HTML_TAGS");
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m340_e_default);
const SlimeTokenCreateUtils = __qin_export_get__(__qesm_m341_e_default);
const HTML_TAGS = [
    'a', 'abbr', 'address', 'area', 'article', 'aside', 'audio',
    'b', 'base', 'bdi', 'bdo', 'blockquote', 'body', 'br', 'button',
    'canvas', 'caption', 'cite', 'code', 'col', 'colgroup',
    'data', 'datalist', 'dd', 'del', 'details', 'dfn', 'dialog', 'div', 'dl', 'dt',
    'em', 'embed',
    'fieldset', 'figcaption', 'figure', 'footer', 'form',
    'h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'head', 'header', 'hgroup', 'hr', 'html',
    'i', 'iframe', 'img', 'input', 'ins',
    'kbd',
    'label', 'legend', 'li', 'link',
    'main', 'map', 'mark', 'menu', 'meta', 'meter',
    'nav', 'noscript',
    'object', 'ol', 'optgroup', 'option', 'output',
    'p', 'picture', 'pre', 'progress',
    'q',
    'rp', 'rt', 'ruby',
    's', 'samp', 'script', 'section', 'select', 'slot', 'small', 'source', 'span', 'strong', 'style', 'sub', 'summary', 'sup', 'svg',
    'table', 'tbody', 'td', 'template', 'textarea', 'tfoot', 'th', 'thead', 'time', 'title', 'tr', 'track',
    'u', 'ul',
    'var', 'video',
    'wbr'
]
const __qesm_init___qesm_m356_e_HTML_TAGS = __qin_export_init__(__qesm_m356_e_HTML_TAGS, HTML_TAGS);


/**
 * 检查标签名是否是 HTML 标签
 */
function isHtmlTag(tagName: string): boolean {
    const normalizedTagName = tagName.trim().toLowerCase()
    for (let i = 0; i < HTML_TAGS.length; i++) {
        if (HTML_TAGS[i] === normalizedTagName) {
            return true
        }
    }
    return false
}

/**
 * 创建 callee 表达式
 * - HTML 标签返回 $OvsHtmlTag.xxx
 * - 用户组件返回标识符（需要配合 h() 使用）
 */
function createCalleeForTag(tagName: string, loc?: any): SlimeExpression {
    const normalizedTagName = tagName.trim()
    if (isHtmlTag(normalizedTagName)) {
        // HTML tag -> $OvsHtmlTag.tagName.
        // Keep the synthetic member property unmapped; mapping the property
        // back to the source tag can make the generator insert source-layout
        // gaps between "$OvsHtmlTag." and the property name.
        const tagIdentifier = SlimeAstCreateUtils.createIdentifier(normalizedTagName)
        const memberExpr = SlimeAstCreateUtils.createMemberExpression(
            SlimeAstCreateUtils.createIdentifier('$OvsHtmlTag'),
            SlimeTokenCreateUtils.createDotToken(),
            tagIdentifier
        )
        return memberExpr
    } else {
        // 用户组件 → 直接使用标识符
        const id = SlimeAstCreateUtils.createIdentifier(normalizedTagName)
        if (loc) id.loc = loc
        return id
    }
}

const __qesm_init___qesm_m356_e_isHtmlTag = __qin_export_init__(__qesm_m356_e_isHtmlTag, isHtmlTag);
const __qesm_init___qesm_m356_e_createCalleeForTag = __qin_export_init__(__qesm_m356_e_createCalleeForTag, createCalleeForTag);