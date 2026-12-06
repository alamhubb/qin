// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\parser\cstToAst\components\SlimeFunctionBodyCstToAst.ts
// moduleIndex: 300
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule300
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m192_e_com_slime_ast_Expression = __qin_global__("__qesm_m192_e_com_slime_ast_Expression");
const __qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement = __qin_global__("__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement");
const __qesm_m210_e_com_slime_ast_Statement = __qin_global__("__qesm_m210_e_com_slime_ast_Statement");
const __qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m300_e_com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst = __qin_global__("__qesm_m300_e_com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst");
const __qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_global__("__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils");
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const com_slime_ast_Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const com_slime_ast_nodes_statements_BlockStatement = __qin_export_get__(__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement);
const BlockStatement = __qin_export_get__(__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement);
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const com_subhuti_struct_SubhutiSourceLocation = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation);
const SubhutiSourceLocation = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation);
const com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder);
const com_slime_ast_Statement = __qin_export_get__(__qesm_m210_e_com_slime_ast_Statement);
const Statement = __qin_export_get__(__qesm_m210_e_com_slime_ast_Statement);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst {
  __qin_field_transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_parser_cstToAst_SlimeCstToAstUtils))) {
      const transformer: any = __qin_args[0];
      this.__qin_constructor_com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst_1_0(transformer);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeFunctionBodyCstToAst/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst_1_0(transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils): void {
    this.__qin_field_transformer = null;
    this.__qin_field_transformer = transformer;
  }
  createFunctionBodyAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_statements_BlockStatement {
    if (__qin_binary__("==", cst, null)) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createBlockStatement(Array.from({ length: 0.0 }, () => null), (null as com_subhuti_struct_SubhutiSourceLocation));
    }
    return this.__qin_field_transformer.createBlockStatementAst(cst);
  }
  createConciseBodyAst(cst: com_subhuti_struct_SubhutiCst): any {
    if (__qin_binary__("==", cst, null)) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createBlockStatement(Array.from({ length: 0.0 }, () => null), (null as com_subhuti_struct_SubhutiSourceLocation));
    }
    let children: any = (__qin_binary__("==", cst, null) ? null : cst.getChildren());
    if ((__qin_binary__("==", children, null) || children.isEmpty())) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createBlockStatement(Array.from({ length: 0.0 }, () => null), cst.getLocation());
    }
    let hasBraces: boolean = false;
    for (const child of children) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      let name: string = child.getName();
      if ((__QinJavaLangString.equals("LBrace", name) || __QinJavaLangString.equals("RBrace", name))) {
        hasBraces = true;
        continue;
      }
      if ((__QinJavaLangString.equals("FunctionBody", name) || __QinJavaLangString.equals("GeneratorBody", name) || __QinJavaLangString.equals("AsyncFunctionBody", name) || __QinJavaLangString.equals("AsyncGeneratorBody", name) || __QinJavaLangString.equals("Block", name) || __QinJavaLangString.equals("BlockStatement", name))) {
        return this.createFunctionBodyAst(child);
      }
      if (__QinJavaLangString.equals("StatementList", name)) {
        return com_slime_parser_cstToAst_SlimeAstCreateUtils.createBlockStatement(this.createStatementListAst(child), cst.getLocation());
      }
      if ((__QinJavaLangString.equals("AsyncConciseBody", name) || __QinJavaLangString.equals("ExpressionBody", name) || __QinJavaLangString.equals("ConciseBody", name))) {
        return this.createConciseBodyAst(child);
      }
    }
    if (hasBraces) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createBlockStatement(Array.from({ length: 0.0 }, () => null), cst.getLocation());
    }
    for (const child of children) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      let name: string = child.getName();
      if ((__qin_binary__("!=", name, null) && __QinJavaLangString.endsWith(name, "Token"))) {
        continue;
      }
      if ((__QinJavaLangString.equals("Arrow", name) || __QinJavaLangString.equals("LParen", name) || __QinJavaLangString.equals("RParen", name) || __QinJavaLangString.equals("Comma", name))) {
        continue;
      }
      return this.createExpressionAst(child);
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createBlockStatement(Array.from({ length: 0.0 }, () => null), cst.getLocation());
  }
  createStatementListAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Statement[] {
    let children: any = (__qin_binary__("==", cst, null) ? null : cst.getChildren());
    if ((__qin_binary__("==", children, null) || children.isEmpty())) {
      let statement: com_slime_ast_Statement = (this.__qin_field_transformer.createStatementListItemAst(cst) as com_slime_ast_Statement);
      return (__qin_binary__("==", statement, null) ? Array.from({ length: 0.0 }, () => null) : [statement]);
    }
    let result: any = new __QinJavaUtilArrayList();
    for (const child of children) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      let statement: com_slime_ast_Statement = (this.__qin_field_transformer.createStatementListItemAst(child) as com_slime_ast_Statement);
      if (__qin_binary__("!=", statement, null)) {
        result.add(statement);
      }
    }
    return result.toArray(Array.from({ length: 0.0 }, () => null));
  }
  createExpressionAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Expression {
    return this.__qin_field_transformer.createExpressionAst(cst);
  }
}
const SlimeFunctionBodyCstToAst = com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m300_e_com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst = __qin_export_init__(__qesm_m300_e_com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst, com_slime_parser_cstToAst_components_SlimeFunctionBodyCstToAst);