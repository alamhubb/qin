// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\cssts-compiler\src\utils\cssClassName.ts
// moduleIndex: 188
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule188
const __qesm_m177_e_ConfigLookup = __qin_global__("__qesm_m177_e_ConfigLookup");
const __qesm_m181_e_CSS_PROPERTY_NAME_MAP = __qin_global__("__qesm_m181_e_CSS_PROPERTY_NAME_MAP");
const __qesm_m186_e_RuntimeStore = __qin_global__("__qesm_m186_e_RuntimeStore");
const __qesm_m187_e_CSSTS_CONFIG = __qin_global__("__qesm_m187_e_CSSTS_CONFIG");
const __qesm_m188_e_isBuiltinAtom = __qin_global__("__qesm_m188_e_isBuiltinAtom");
const __qesm_m188_e_ensureRuntimeAtomData = __qin_global__("__qesm_m188_e_ensureRuntimeAtomData");
const __qesm_m188_e_camelToKebab = __qin_global__("__qesm_m188_e_camelToKebab");
const __qesm_m188_e_parseTsAtomName = __qin_global__("__qesm_m188_e_parseTsAtomName");
const __qesm_m188_e_getCssProperty = __qin_global__("__qesm_m188_e_getCssProperty");
const __qesm_m188_e_getCssValue = __qin_global__("__qesm_m188_e_getCssValue");
const __qesm_m188_e_getCssClassName = __qin_global__("__qesm_m188_e_getCssClassName");
const __qesm_m188_e_generateAtomCssRule = __qin_global__("__qesm_m188_e_generateAtomCssRule");
const __qesm_m188_e_CSSTS_CONFIG = __qin_global__("__qesm_m188_e_CSSTS_CONFIG");
const ConfigLookup = __qin_export_get__(__qesm_m177_e_ConfigLookup);
const RuntimeStore = __qin_export_get__(__qesm_m186_e_RuntimeStore);
const CSSTS_CONFIG = __qin_export_get__(__qesm_m187_e_CSSTS_CONFIG);
const CSS_PROPERTY_NAME_MAP = __qin_export_get__(__qesm_m181_e_CSS_PROPERTY_NAME_MAP);
let _properties: Record<string, string> | null = null
let _sortedPropertyNames: string[] | null = null

const KEYWORD_VALUES = new Set([
  'auto',
  'block',
  'blue',
  'bold',
  'center',
  'column',
  'flex',
  'grid',
  'hidden',
  'inline',
  'none',
  'normal',
  'red',
  'relative',
  'solid',
  'white'
])

/**
 * 判断标识符是否是内置原子类
 *
 * 使用 CsstsInit 的白名单判断
 *
 * @example
 * isBuiltinAtom('displayFlex') // true
 * isBuiltinAtom('myVariable') // false
 */
function isBuiltinAtom(name: string): boolean {
  return RuntimeStore.isValidAtomName(name) || parseTsAtomName(name) !== null
}
function ensureRuntimeAtomData(name: string): RuntimeAtomData | undefined {
  const existing = RuntimeStore.getRuntimeData(name)
  if (existing) return existing
  const parsed = parseTsAtomName(name)
  if (!parsed) return undefined
  const data: RuntimeAtomData = {
    group: 'atom',
    property: parsed.property,
    value: parsed.value
  }
  RuntimeStore.setRuntimeData(name, data)
  return data
}

function getProperties(): Record<string, string> {
  if (!_properties) {
    _properties = { ...CSS_PROPERTY_NAME_MAP } as Record<string, string>
  }
  return _properties
}

function getSortedPropertyNames(): string[] {
  if (!_sortedPropertyNames) {
    const props = getProperties()
    _sortedPropertyNames = Object.keys(props).sort((a, b) => b.length - a.length)
  }
  return _sortedPropertyNames
}

// 符号转义映射（用于 CSS 类名）
const symbolToEscape: Record<string, string> = {
  '.': '\\.',
  '%': '\\%',
  '/': '\\/',
}

/**
 * 驼峰转 kebab-case
 */
function camelToKebab(str: string): string {
  return str
    .replace(/([a-z])([A-Z])/g, '$1-$2')
    .replace(/([a-zA-Z])(\d)/g, '$1-$2')
    .toLowerCase()
}

/**
 * TS 值转 CSS 值
 */
function tsValueToCSS(tsValue: string): string {
  let result = tsValue
  // 负数处理：N 前缀转为 -
  if (result.startsWith('N') && result.length > 1 && /[0-9]/.test(result[1])) {
    result = '-' + result.slice(1)
  }
  // 特殊字符替换
  result = result.replace(/pct/g, '%')
  result = result.replace(/(\d)p(\d)/g, '$1.$2')
  result = result.replace(/(\d)s(\d)/g, '$1/$2')
  return camelToKebab(result)
}

/**
 * 解析 TS 原子类名为 CSS 属性和值
 *
 * @example
 * parseTsAtomName('displayFlex') // { property: 'display', value: 'flex' }
 * parseTsAtomName('paddingTop16px') // { property: 'padding-top', value: '16px' }
 */
function parseTsAtomName(tsName: string): { property: string; value: string } | null {
  const properties = getProperties()
  const sortedNames = getSortedPropertyNames()

  for (const propName of sortedNames) {
    if (tsName.startsWith(propName) && tsName.length > propName.length) {
      const valuePart = tsName.slice(propName.length)
      if (/^[A-Z0-9]/.test(valuePart) || /^N[0-9]/.test(valuePart)) {
        const value = tsValueToCSS(valuePart)
        if (
          /^[+-]?\d/.test(value)
          || KEYWORD_VALUES.has(value)
          || value.includes('-')
          || value.includes('%')
          || value.includes('/')
        ) {
          return { property: properties[propName], value }
        }
      }
    }
  }
  return null
}

/**
 * 获取原子类的 CSS 属性名
 *
 * @example
 * getCssProperty('colorRed') // 'color'
 * getCssProperty('paddingTop16px') // 'padding-top'
 */
function getCssProperty(atomName: string): string | undefined {
  return parseTsAtomName(atomName)?.property
}

/**
 * 获取原子类的 CSS 值
 *
 * @example
 * getCssValue('colorRed') // 'red'
 * getCssValue('paddingTop16px') // '16px'
 */
function getCssValue(atomName: string): string | undefined {
  const className = getCssClassName(atomName)
  const idx = className.indexOf(CSSTS_CONFIG.SEPARATOR)
  if (idx > 0) {
    return className.slice(idx + 1)
      .replace(/\\\./g, '.')
      .replace(/\\%/g, '%')
      .replace(/\\\//g, '/')
  }
  return undefined
}

/**
 * 生成 CSS 类名
 *
 * @example
 * getCssClassName('displayFlex') // 'display_flex'
 * getCssClassName('colorRed') // 'color_red'
 * getCssClassName('padding16px') // 'padding_16px'
 */
function getCssClassName(atomName: string): string {
  const parsed = parseTsAtomName(atomName)
  if (parsed) {
    let escapedValue = parsed.value
    for (const [symbol, escaped] of Object.entries(symbolToEscape)) {
      escapedValue = escapedValue.split(symbol).join(escaped)
    }
    return `${parsed.property}${CSSTS_CONFIG.SEPARATOR}${escapedValue}`
  }
  // 回退：简单的 kebab-case
  return camelToKebab(atomName)
}

/**
 * 生成单条 CSS 规则
 *
 * @example
 * generateAtomCssRule('displayFlex', 'cssts_') // '.cssts_display_flex { display: flex; }'
 */
function generateAtomCssRule(atomName: string, prefix: string): string | null {
  const className = getCssClassName(atomName)
  const property = getCssProperty(atomName)
  const value = getCssValue(atomName)
  if (!property || !value) return null
  const fullClassName = `${prefix}${className}`
  return `.${fullClassName} { ${property}: ${value}; }`
}

const __qesm_init___qesm_m188_e_isBuiltinAtom = __qin_export_init__(__qesm_m188_e_isBuiltinAtom, isBuiltinAtom);
const __qesm_init___qesm_m188_e_ensureRuntimeAtomData = __qin_export_init__(__qesm_m188_e_ensureRuntimeAtomData, ensureRuntimeAtomData);
const __qesm_init___qesm_m188_e_camelToKebab = __qin_export_init__(__qesm_m188_e_camelToKebab, camelToKebab);
const __qesm_init___qesm_m188_e_parseTsAtomName = __qin_export_init__(__qesm_m188_e_parseTsAtomName, parseTsAtomName);
const __qesm_init___qesm_m188_e_getCssProperty = __qin_export_init__(__qesm_m188_e_getCssProperty, getCssProperty);
const __qesm_init___qesm_m188_e_getCssValue = __qin_export_init__(__qesm_m188_e_getCssValue, getCssValue);
const __qesm_init___qesm_m188_e_getCssClassName = __qin_export_init__(__qesm_m188_e_getCssClassName, getCssClassName);
const __qesm_init___qesm_m188_e_generateAtomCssRule = __qin_export_init__(__qesm_m188_e_generateAtomCssRule, generateAtomCssRule);
const __qesm_init___qesm_m188_e_CSSTS_CONFIG = __qin_export_init__(__qesm_m188_e_CSSTS_CONFIG, CSSTS_CONFIG);