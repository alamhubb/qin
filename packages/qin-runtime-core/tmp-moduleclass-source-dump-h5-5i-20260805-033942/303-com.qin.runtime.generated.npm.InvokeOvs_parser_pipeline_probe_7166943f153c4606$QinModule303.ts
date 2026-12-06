// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\parser\cstToAst\typescript\SlimeTSDecoratorCstToAst.ts
// moduleIndex: 303
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule303
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m15_e___QinJavaUtilList = __qin_global__("__qesm_m15_e___QinJavaUtilList");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m192_e_com_slime_ast_Expression = __qin_global__("__qesm_m192_e_com_slime_ast_Expression");
const __qesm_m203_e_com_slime_ast_nodes_misc_Decorator = __qin_global__("__qesm_m203_e_com_slime_ast_nodes_misc_Decorator");
const __qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m303_e_com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst = __qin_global__("__qesm_m303_e_com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst");
const __qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_global__("__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils");
const com_slime_ast_Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const com_slime_ast_nodes_misc_Decorator = __qin_export_get__(__qesm_m203_e_com_slime_ast_nodes_misc_Decorator);
const Decorator = __qin_export_get__(__qesm_m203_e_com_slime_ast_nodes_misc_Decorator);
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
const __QinJavaUtilList = __qin_export_get__(__qesm_m15_e___QinJavaUtilList);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const ArrayList = __QinJavaUtilArrayList;
class com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst {
  __qin_field_transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_parser_cstToAst_SlimeCstToAstUtils))) {
      const transformer: any = __qin_args[0];
      this.__qin_constructor_com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst_1_0(transformer);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeTSDecoratorCstToAst/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst_1_0(transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils): void {
    this.__qin_field_transformer = null;
    this.__qin_field_transformer = transformer;
  }
  createDecoratorsAst(cst: com_subhuti_struct_SubhutiCst): __QinJavaUtilList<com_slime_ast_nodes_misc_Decorator> {
    let result: __QinJavaUtilList<com_slime_ast_nodes_misc_Decorator> = new __QinJavaUtilArrayList();
    {
      const __qin_typed_receiver_2205: com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst = this;
      __qin_typed_receiver_2205.collectDecorators(cst, result);
    }
    return result;
  }
  createDecoratorAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_misc_Decorator {
    let expression: com_slime_ast_Expression = null;
    for (const child of com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst.safeChildren(cst)) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      let name: string = child.getName();
      if ((__QinJavaLangString.equals("LeftHandSideExpression", name) || __QinJavaLangString.equals("CallExpression", name) || __QinJavaLangString.equals("MemberExpression", name) || __QinJavaLangString.equals("PrimaryExpression", name) || __QinJavaLangString.equals("IdentifierReference", name) || __QinJavaLangString.equals("Identifier", name))) {
        expression = this.__qin_field_transformer.createExpressionAst(child);
        break;
      }
    }
    if (__qin_binary__("==", expression, null)) {
      expression = com_slime_parser_cstToAst_SlimeAstCreateUtils.createIdentifier("decorator", cst.getLocation());
    }
    return new com_slime_ast_nodes_misc_Decorator(expression, com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSourceLocation(cst));
  }
  collectDecorators(cst: com_subhuti_struct_SubhutiCst, result: __QinJavaUtilList<com_slime_ast_nodes_misc_Decorator>): void {
    if (__qin_binary__("==", cst, null)) {
      return null;
    }
    if (__QinJavaLangString.equals("TSDecorator", cst.getName())) {
      result.add(this.createDecoratorAst(cst));
      return null;
    }
    for (const child of com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst.safeChildren(cst)) {
      {
        const __qin_typed_receiver_2206: com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst = this;
        __qin_typed_receiver_2206.collectDecorators(child, result);
      }
    }
    return null;
  }
  static safeChildren(cst: com_subhuti_struct_SubhutiCst): __QinJavaUtilList<com_subhuti_struct_SubhutiCst> {
    return (__qin_binary__("==", (__qin_binary__("==", cst, null) ? null : cst.getChildren()), null) ? __QinJavaUtilList.of() : (__qin_binary__("==", cst, null) ? null : cst.getChildren()));
  }
}
const SlimeTSDecoratorCstToAst = com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m303_e_com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst = __qin_export_init__(__qesm_m303_e_com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst, com_slime_parser_cstToAst_typescript_SlimeTSDecoratorCstToAst);