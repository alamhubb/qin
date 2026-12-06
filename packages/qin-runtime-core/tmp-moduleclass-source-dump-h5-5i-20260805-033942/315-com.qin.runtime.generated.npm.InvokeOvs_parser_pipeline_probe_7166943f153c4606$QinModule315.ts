// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\parser\cstToAst\expressions\SlimeYieldAwaitCstToAst.ts
// moduleIndex: 315
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule315
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m192_e_com_slime_ast_Expression = __qin_global__("__qesm_m192_e_com_slime_ast_Expression");
const __qesm_m244_e_com_slime_ast_nodes_expressions_YieldExpression = __qin_global__("__qesm_m244_e_com_slime_ast_nodes_expressions_YieldExpression");
const __qesm_m245_e_com_slime_ast_nodes_expressions_AwaitExpression = __qin_global__("__qesm_m245_e_com_slime_ast_nodes_expressions_AwaitExpression");
const __qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m315_e_com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst = __qin_global__("__qesm_m315_e_com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst");
const __qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_global__("__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils");
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const com_slime_ast_nodes_expressions_YieldExpression = __qin_export_get__(__qesm_m244_e_com_slime_ast_nodes_expressions_YieldExpression);
const YieldExpression = __qin_export_get__(__qesm_m244_e_com_slime_ast_nodes_expressions_YieldExpression);
const com_slime_ast_Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const com_slime_ast_nodes_expressions_AwaitExpression = __qin_export_get__(__qesm_m245_e_com_slime_ast_nodes_expressions_AwaitExpression);
const AwaitExpression = __qin_export_get__(__qesm_m245_e_com_slime_ast_nodes_expressions_AwaitExpression);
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
class com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst {
  __qin_field_transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_parser_cstToAst_SlimeCstToAstUtils))) {
      const transformer: any = __qin_args[0];
      this.__qin_constructor_com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst_1_0(transformer);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeYieldAwaitCstToAst/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst_1_0(transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils): void {
    this.__qin_field_transformer = null;
    this.__qin_field_transformer = transformer;
  }
  createYieldExpressionAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_expressions_YieldExpression {
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    let argument: com_slime_ast_Expression = null;
    let delegate: boolean = false;
    for (const child of children) {
      let name: string = child.getName();
      if ((__QinJavaLangString.equals("Asterisk", name) || __QinJavaLangString.equals("*", child.getValue()))) {
        delegate = true;
      } else {
        if ((__QinJavaLangString.equals("AssignmentExpression", name) || __QinJavaLangString.equals("Expression", name))) {
          argument = this.createExpressionAst(child);
        }
      }
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createYieldExpression(argument, delegate, cst.getLocation());
  }
  createAwaitExpressionAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_expressions_AwaitExpression {
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    let argument: com_slime_ast_Expression = null;
    for (const child of children) {
      let name: string = child.getName();
      if ((__QinJavaLangString.equals("UnaryExpression", name) || __QinJavaLangString.equals("Expression", name))) {
        argument = this.createExpressionAst(child);
      }
    }
    if (__qin_binary__("==", argument, null)) {
      argument = com_slime_parser_cstToAst_SlimeAstCreateUtils.createIdentifier("promise", cst.getLocation());
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createAwaitExpression(argument, cst.getLocation());
  }
  createExpressionAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Expression {
    return this.__qin_field_transformer.createExpressionAst(cst);
  }
}
const SlimeYieldAwaitCstToAst = com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m315_e_com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst = __qin_export_init__(__qesm_m315_e_com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst, com_slime_parser_cstToAst_expressions_SlimeYieldAwaitCstToAst);