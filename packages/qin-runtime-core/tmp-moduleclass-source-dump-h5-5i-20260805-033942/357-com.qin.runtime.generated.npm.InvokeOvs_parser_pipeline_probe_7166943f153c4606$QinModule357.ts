// sourceFile: D:\project\qkyproject\qinall\ovsjs\ovs\ovs-compiler\src\factory\helpers\html-tags.ts
// moduleIndex: 357
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule357
const __qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m357_e_isHtmlTag = __qin_global__("__qesm_m357_e_isHtmlTag");
const __qesm_m357_e_createCalleeForTag = __qin_global__("__qesm_m357_e_createCalleeForTag");
const __qesm_m357_e_HTML_TAGS = __qin_global__("__qesm_m357_e_HTML_TAGS");
const GeneratedSlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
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
const __qesm_init___qesm_m357_e_HTML_TAGS = __qin_export_init__(__qesm_m357_e_HTML_TAGS, HTML_TAGS);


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
function createCalleeForTag(tagName: string, loc?: any): any {
    const normalizedTagName = tagName.trim()
    if (isHtmlTag(normalizedTagName)) {
        // HTML tag -> $OvsHtmlTag.tagName.
        // Keep the synthetic member property unmapped; mapping the property
        // back to the source tag can make the generator insert source-layout
        // gaps between "$OvsHtmlTag." and the property name.
        return GeneratedSlimeAstCreateUtils.createMemberExpression(
            GeneratedSlimeAstCreateUtils.createIdentifier('$OvsHtmlTag', null),
            GeneratedSlimeAstCreateUtils.createIdentifier(normalizedTagName, null),
            false,
            false,
            loc ?? null
        ) as any
    } else {
        // 用户组件 → 直接使用标识符
        return GeneratedSlimeAstCreateUtils.createIdentifier(normalizedTagName, loc ?? null) as any
    }
}

const __qesm_init___qesm_m357_e_isHtmlTag = __qin_export_init__(__qesm_m357_e_isHtmlTag, isHtmlTag);
const __qesm_init___qesm_m357_e_createCalleeForTag = __qin_export_init__(__qesm_m357_e_createCalleeForTag, createCalleeForTag);