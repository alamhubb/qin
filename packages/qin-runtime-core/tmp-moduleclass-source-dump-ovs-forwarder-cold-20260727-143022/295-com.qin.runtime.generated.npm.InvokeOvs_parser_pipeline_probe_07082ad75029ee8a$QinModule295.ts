// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\slime\parser\cstToAst\expressions\SlimeBinaryExpressionCstToAst.ts
// moduleIndex: 295
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule295
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m206_e_com_slime_ast_Expression = __qin_global__("__qesm_m206_e_com_slime_ast_Expression");
const __qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m295_e_com_slime_parser_cstToAst_expressions_SlimeBinaryExpressionCstToAst = __qin_global__("__qesm_m295_e_com_slime_parser_cstToAst_expressions_SlimeBinaryExpressionCstToAst");
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const com_slime_ast_Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_parser_cstToAst_expressions_SlimeBinaryExpressionCstToAst {
  constructor(...__qin_args: any[]) {
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SlimeBinaryExpressionCstToAst/" + __qin_args.length);
    }
  }
  static createBinaryExpressionAst(left: com_slime_ast_Expression, operator: string, right: com_slime_ast_Expression, cst: com_subhuti_struct_SubhutiCst): any {
    let location: any = com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst);
    if ((__QinJavaLangString.equals("&&", operator) || __QinJavaLangString.equals("||", operator) || __QinJavaLangString.equals("??", operator))) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createLogicalExpression(operator, left, right, location);
    } else {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createBinaryExpression(operator, left, right, location);
    }
    return null;
  }
  static extractOperator(cst: com_subhuti_struct_SubhutiCst): any {
    if (__qin_binary__("!=", cst.getValue(), null)) {
      return cst.getValue();
    }
    return cst.getName();
  }
}
const SlimeBinaryExpressionCstToAst = com_slime_parser_cstToAst_expressions_SlimeBinaryExpressionCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m295_e_com_slime_parser_cstToAst_expressions_SlimeBinaryExpressionCstToAst = __qin_export_init__(__qesm_m295_e_com_slime_parser_cstToAst_expressions_SlimeBinaryExpressionCstToAst, com_slime_parser_cstToAst_expressions_SlimeBinaryExpressionCstToAst);