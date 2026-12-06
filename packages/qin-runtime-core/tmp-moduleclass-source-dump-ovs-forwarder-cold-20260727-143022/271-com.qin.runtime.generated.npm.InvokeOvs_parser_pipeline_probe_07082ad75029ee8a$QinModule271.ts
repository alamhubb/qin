// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\slime\parser\cstToAst\expressions\SlimeConditionalExpressionCstToAst.ts
// moduleIndex: 271
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule271
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m206_e_com_slime_ast_Expression = __qin_global__("__qesm_m206_e_com_slime_ast_Expression");
const __qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m271_e_com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst = __qin_global__("__qesm_m271_e_com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst");
const __qesm_m330_e_com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_global__("__qesm_m330_e_com_slime_parser_cstToAst_SlimeCstToAstUtils");
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m267_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_export_get__(__qesm_m330_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const SlimeCstToAstUtils = __qin_export_get__(__qesm_m330_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const com_slime_ast_Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m206_e_com_slime_ast_Expression);
const com_subhuti_struct_SubhutiSourceLocation = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation);
const SubhutiSourceLocation = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation);
const com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder);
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
class com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst {
  __qin_field_transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_parser_cstToAst_SlimeCstToAstUtils))) {
      const transformer: any = __qin_args[0];
      this.__qin_constructor_com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst_1_0(transformer);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeConditionalExpressionCstToAst/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst_1_0(transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils): void {
    this.__qin_field_transformer = null;
    this.__qin_field_transformer = transformer;
  }
  createConditionalExpressionAst(cst: com_subhuti_struct_SubhutiCst): any {
    if (__qin_binary__("==", cst, null)) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createIdentifier("unknown", (null));
    }
    let children: any = cst.getChildren();
    if ((__qin_binary__("==", children, null) || ((__qin_collection) => __qin_collection == null ? true : (Array.isArray(__qin_collection) ? __qin_collection.length === 0 : __qin_collection.isEmpty()))(children))) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createIdentifier("unknown", cst.getLocation());
    }
    let questionIdx: any = __qin_binary__("-", 0.0, 1.0);
    let colonIdx: any = __qin_binary__("-", 0.0, 1.0);
    for (let i: any = 0.0; __qin_binary__("<", i, ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(children)); i++) {
      let child: any = ((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(children, i);
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      if ((__QinJavaLangString.equals("Question", child.getName()) || __QinJavaLangString.equals("?", child.getValue()))) {
        questionIdx = i;
      } else {
        if ((__QinJavaLangString.equals("Colon", child.getName()) || __QinJavaLangString.equals(":", child.getValue()))) {
          colonIdx = i;
        }
      }
    }
    if ((__qin_binary__("<", questionIdx, 0.0) || __qin_binary__("<", colonIdx, 0.0) || __qin_binary__(">=", __qin_binary__("+", questionIdx, 1.0), ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(children)) || __qin_binary__(">=", __qin_binary__("+", colonIdx, 1.0), ((__qin_collection) => __qin_collection == null ? 0 : (Array.isArray(__qin_collection) ? __qin_collection.length : __qin_collection.size()))(children)))) {
      return this.createExpressionAst(((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(children, 0.0));
    }
    let test: any = this.createExpressionAst(((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(children, 0.0));
    let consequent: any = this.createExpressionAst(((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(children, __qin_binary__("+", questionIdx, 1.0)));
    let alternate: any = this.createExpressionAst(((__qin_collection, __qin_index) => Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)] : __qin_collection.get(__qin_index))(children, __qin_binary__("+", colonIdx, 1.0)));
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createConditionalExpression(test, consequent, alternate, com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst));
  }
  createExpressionAst(cst: com_subhuti_struct_SubhutiCst): any {
    return this.__qin_field_transformer.createExpressionAst(cst);
  }
}
const SlimeConditionalExpressionCstToAst = com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m271_e_com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst = __qin_export_init__(__qesm_m271_e_com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst, com_slime_parser_cstToAst_expressions_SlimeConditionalExpressionCstToAst);