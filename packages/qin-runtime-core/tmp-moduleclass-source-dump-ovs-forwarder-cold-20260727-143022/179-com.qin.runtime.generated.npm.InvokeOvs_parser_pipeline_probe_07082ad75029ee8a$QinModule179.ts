// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\cssts-compiler\src\data\cssNumberData.ts
// moduleIndex: 179
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule179
const __qesm_m179_e_ALL_UNITS = __qin_global__("__qesm_m179_e_ALL_UNITS");
const __qesm_m179_e_UNIT_ALIAS_MAP = __qin_global__("__qesm_m179_e_UNIT_ALIAS_MAP");
const __qesm_m179_e_ALL_NUMBER_CATEGORIES = __qin_global__("__qesm_m179_e_ALL_NUMBER_CATEGORIES");
const __qesm_m179_e_CATEGORY_UNITS_MAP = __qin_global__("__qesm_m179_e_CATEGORY_UNITS_MAP");
const ALL_UNITS = ['Hz', 'Q', 'cap', 'ch', 'cm', 'deg', 'dpcm', 'dpi', 'dppx', 'dvh', 'dvw', 'em', 'ex', 'fr', 'grad', 'ic', 'in', 'kHz', 'lh', 'lvh', 'lvw', 'mm', 'ms', 'pc', 'percent', 'pt', 'px', 'rad', 'rem', 'rlh', 's', 'svh', 'svw', 'turn', 'unitless', 'vb', 'vh', 'vi', 'vmax', 'vmin', 'vw', 'x'] as const;
const __qesm_init___qesm_m179_e_ALL_UNITS = __qin_export_init__(__qesm_m179_e_ALL_UNITS, ALL_UNITS);

const UNIT_ALIAS_MAP: Record<string, string> = {
  '': 'unitless',
  '%': 'percent',
};
const __qesm_init___qesm_m179_e_UNIT_ALIAS_MAP = __qin_export_init__(__qesm_m179_e_UNIT_ALIAS_MAP, UNIT_ALIAS_MAP);

const ALL_NUMBER_CATEGORIES = ['angle', 'flex', 'fontRelative', 'frequency', 'percentage', 'physical', 'pixel', 'resolution', 'time', 'unitless'] as const;
const __qesm_init___qesm_m179_e_ALL_NUMBER_CATEGORIES = __qin_export_init__(__qesm_m179_e_ALL_NUMBER_CATEGORIES, ALL_NUMBER_CATEGORIES);

const CATEGORY_UNITS_MAP = {
  percentage: ['percent', 'vw', 'vh', 'vmin', 'vmax', 'svw', 'svh', 'lvw', 'lvh', 'dvw', 'dvh', 'vi', 'vb'] as const,
  pixel: ['px'] as const,
  fontRelative: ['em', 'rem', 'ch', 'ex', 'cap', 'ic', 'lh', 'rlh'] as const,
  physical: ['cm', 'mm', 'in', 'pt', 'pc', 'Q'] as const,
  angle: ['deg', 'grad', 'rad', 'turn'] as const,
  time: ['s', 'ms'] as const,
  frequency: ['Hz', 'kHz'] as const,
  resolution: ['dpi', 'dpcm', 'dppx', 'x'] as const,
  flex: ['fr'] as const,
  unitless: ['unitless'] as const,
} as const;
const __qesm_init___qesm_m179_e_CATEGORY_UNITS_MAP = __qin_export_init__(__qesm_m179_e_CATEGORY_UNITS_MAP, CATEGORY_UNITS_MAP);