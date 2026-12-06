// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\cssts-compiler\src\utils\unitCategory.ts
// moduleIndex: 352
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule352
const __qesm_m178_e_PROPERTY_CATEGORIES_MAP = __qin_global__("__qesm_m178_e_PROPERTY_CATEGORIES_MAP");
const __qesm_m179_e_ALL_NUMBER_CATEGORIES = __qin_global__("__qesm_m179_e_ALL_NUMBER_CATEGORIES");
const __qesm_m179_e_CATEGORY_UNITS_MAP = __qin_global__("__qesm_m179_e_CATEGORY_UNITS_MAP");
const __qesm_m352_e_getUnitCategory = __qin_global__("__qesm_m352_e_getUnitCategory");
const __qesm_m352_e_getUnitsInCategory = __qin_global__("__qesm_m352_e_getUnitsInCategory");
const __qesm_m352_e_isUnitInCategory = __qin_global__("__qesm_m352_e_isUnitInCategory");
const __qesm_m352_e_getUnitsFromCategories = __qin_global__("__qesm_m352_e_getUnitsFromCategories");
const __qesm_m352_e_getPropertyCategories = __qin_global__("__qesm_m352_e_getPropertyCategories");
const __qesm_m352_e_getPropertyUnits = __qin_global__("__qesm_m352_e_getPropertyUnits");
const ALL_NUMBER_CATEGORIES = __qin_export_get__(__qesm_m179_e_ALL_NUMBER_CATEGORIES);
const CATEGORY_UNITS_MAP = __qin_export_get__(__qesm_m179_e_CATEGORY_UNITS_MAP);
const PROPERTY_CATEGORIES_MAP = __qin_export_get__(__qesm_m178_e_PROPERTY_CATEGORIES_MAP);
// 构建反向映射：单位 -> 分类
const CATEGORY_BY_UNIT: Record<string, UnitCategoryName> = {};
for (const [category, units] of Object.entries(CATEGORY_UNITS_MAP)) {
  for (const unit of units) {
    CATEGORY_BY_UNIT[unit] = category as UnitCategoryName;
  }
}

// ==================== 单位分类查询 ====================

/** 获取单位所属分类 */
function getUnitCategory(unit: string): UnitCategoryName | undefined {
  return CATEGORY_BY_UNIT[unit];
}

/** 获取分类下的所有单位 */
function getUnitsInCategory(category: UnitCategoryName): readonly string[] {
  return CATEGORY_UNITS_MAP[category] || [];
}

/** 判断单位是否属于某分类 */
function isUnitInCategory(unit: string, category: UnitCategoryName): boolean {
  return CATEGORY_BY_UNIT[unit] === category;
}

// ==================== Category 链式查询 ====================

/**
 * 根据 unitCategories 获取对应的 units
 *
 * @example
 * getUnitsFromCategories(['pixel', 'fontRelative'])
 * // => ['px', 'em', 'rem', 'ch', 'ex', 'cap', 'ic', 'lh', 'rlh']
 */
function getUnitsFromCategories(categories: UnitCategoryName[]): string[] {
  const units = new Set<string>();
  for (const cat of categories) {
    const catUnits = CATEGORY_UNITS_MAP[cat];
    if (catUnits) catUnits.forEach((u: string) => units.add(u));
  }
  return Array.from(units);
}

/**
 * 获取属性支持的所有 categories
 *
 * @example
 * getPropertyCategories('width')
 * // => ['fontRelative', 'percentage', 'physical', 'pixel']
 */
function getPropertyCategories(propertyName: string): UnitCategoryName[] {
  const categories = PROPERTY_CATEGORIES_MAP[propertyName as keyof typeof PROPERTY_CATEGORIES_MAP];
  return categories ? [...categories] : [];
}

/**
 * 获取属性支持的所有 units
 *
 * @example
 * getPropertyUnits('width')
 * // => ['px', 'em', 'rem', '%', 'vw', 'vh', ...]
 */
function getPropertyUnits(propertyName: string): string[] {
  const categories = getPropertyCategories(propertyName);
  return getUnitsFromCategories(categories);
}

const __qesm_init___qesm_m352_e_getUnitCategory = __qin_export_init__(__qesm_m352_e_getUnitCategory, getUnitCategory);
const __qesm_init___qesm_m352_e_getUnitsInCategory = __qin_export_init__(__qesm_m352_e_getUnitsInCategory, getUnitsInCategory);
const __qesm_init___qesm_m352_e_isUnitInCategory = __qin_export_init__(__qesm_m352_e_isUnitInCategory, isUnitInCategory);
const __qesm_init___qesm_m352_e_getUnitsFromCategories = __qin_export_init__(__qesm_m352_e_getUnitsFromCategories, getUnitsFromCategories);
const __qesm_init___qesm_m352_e_getPropertyCategories = __qin_export_init__(__qesm_m352_e_getPropertyCategories, getPropertyCategories);
const __qesm_init___qesm_m352_e_getPropertyUnits = __qin_export_init__(__qesm_m352_e_getPropertyUnits, getPropertyUnits);