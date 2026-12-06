// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\parser\cstToAst\statements\SlimeTryStatementCstToAst.ts
// moduleIndex: 316
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule316
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m15_e___QinJavaUtilList = __qin_global__("__qesm_m15_e___QinJavaUtilList");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation");
const __qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_global__("__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m191_e_com_slime_ast_Pattern = __qin_global__("__qesm_m191_e_com_slime_ast_Pattern");
const __qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement = __qin_global__("__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement");
const __qesm_m222_e_com_slime_ast_nodes_misc_CatchClause = __qin_global__("__qesm_m222_e_com_slime_ast_nodes_misc_CatchClause");
const __qesm_m223_e_com_slime_ast_nodes_statements_TryStatement = __qin_global__("__qesm_m223_e_com_slime_ast_nodes_statements_TryStatement");
const __qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m254_e_com_slime_parser_cstToAst_identifier_SlimeIdentifierCstToAst = __qin_global__("__qesm_m254_e_com_slime_parser_cstToAst_identifier_SlimeIdentifierCstToAst");
const __qesm_m316_e_com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst = __qin_global__("__qesm_m316_e_com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst");
const __qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_global__("__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils");
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const com_slime_parser_cstToAst_identifier_SlimeIdentifierCstToAst = __qin_export_get__(__qesm_m254_e_com_slime_parser_cstToAst_identifier_SlimeIdentifierCstToAst);
const SlimeIdentifierCstToAst = __qin_export_get__(__qesm_m254_e_com_slime_parser_cstToAst_identifier_SlimeIdentifierCstToAst);
const com_slime_ast_nodes_statements_TryStatement = __qin_export_get__(__qesm_m223_e_com_slime_ast_nodes_statements_TryStatement);
const TryStatement = __qin_export_get__(__qesm_m223_e_com_slime_ast_nodes_statements_TryStatement);
const com_slime_ast_nodes_statements_BlockStatement = __qin_export_get__(__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement);
const BlockStatement = __qin_export_get__(__qesm_m206_e_com_slime_ast_nodes_statements_BlockStatement);
const com_slime_ast_nodes_misc_CatchClause = __qin_export_get__(__qesm_m222_e_com_slime_ast_nodes_misc_CatchClause);
const CatchClause = __qin_export_get__(__qesm_m222_e_com_slime_ast_nodes_misc_CatchClause);
const com_slime_ast_Pattern = __qin_export_get__(__qesm_m191_e_com_slime_ast_Pattern);
const Pattern = __qin_export_get__(__qesm_m191_e_com_slime_ast_Pattern);
const com_subhuti_struct_SubhutiSourceLocation = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation);
const SubhutiSourceLocation = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation);
const com_subhuti_struct_SubhutiSourceLocation$Builder = __qin_export_get__(__qesm_m28_e_com_subhuti_struct_SubhutiSourceLocation$Builder);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilList = __qin_export_get__(__qesm_m15_e___QinJavaUtilList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst {
  __qin_field_transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_parser_cstToAst_SlimeCstToAstUtils))) {
      const transformer: any = __qin_args[0];
      this.__qin_constructor_com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst_1_0(transformer);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeTryStatementCstToAst/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst_1_0(transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils): void {
    this.__qin_field_transformer = null;
    this.__qin_field_transformer = transformer;
  }
  createTryStatementAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_statements_TryStatement {
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    let block: com_slime_ast_nodes_statements_BlockStatement = null;
    let handler: com_slime_ast_nodes_misc_CatchClause = null;
    let finalizer: com_slime_ast_nodes_statements_BlockStatement = null;
    for (const child of children) {
      let name: string = child.getName();
      if ((__QinJavaLangString.equals("Block", name) && __qin_binary__("==", block, null))) {
        block = this.createBlockAst(child);
      } else {
        if (__QinJavaLangString.equals("Catch", name)) {
          handler = this.createCatchClauseAst(child);
        } else {
          if (__QinJavaLangString.equals("Finally", name)) {
            finalizer = this.createFinallyAst(child);
          }
        }
      }
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createTryStatement(block, handler, finalizer, cst.getLocation());
  }
  createCatchClauseAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_misc_CatchClause {
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    let param: com_slime_ast_Pattern = null;
    let body: com_slime_ast_nodes_statements_BlockStatement = null;
    for (const child of children) {
      let name: string = child.getName();
      if (__QinJavaLangString.equals("CatchParameter", name)) {
        param = this.createCatchParameterAst(child);
      } else {
        if (__QinJavaLangString.equals("Block", name)) {
          body = this.createBlockAst(child);
        }
      }
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createCatchClause(param, body, cst.getLocation());
  }
  createBlockAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_statements_BlockStatement {
    return this.__qin_field_transformer.createBlockStatementAst(cst);
  }
  createFinallyAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_statements_BlockStatement {
    for (const child of com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst.safeChildren(cst)) {
      if ((__qin_binary__("!=", child, null) && __QinJavaLangString.equals("Block", child.getName()))) {
        return this.createBlockAst(child);
      }
    }
    return this.createBlockAst(cst);
  }
  createCatchParameterAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Pattern {
    if (__qin_binary__("==", cst, null)) {
      return com_slime_parser_cstToAst_SlimeAstCreateUtils.createIdentifier("error", (null as com_subhuti_struct_SubhutiSourceLocation));
    }
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    if (__qin_binary__("!=", children, null)) {
      for (const child of children) {
        if (__qin_binary__("==", child, null)) {
          continue;
        }
        let name: string = child.getName();
        if ((__QinJavaLangString.equals("BindingIdentifier", name) || __QinJavaLangString.equals("Identifier", name) || __QinJavaLangString.equals("IdentifierReference", name))) {
          return com_slime_parser_cstToAst_identifier_SlimeIdentifierCstToAst.createIdentifierAst(child);
        }
        if ((__QinJavaLangString.equals("BindingPattern", name) || __QinJavaLangString.equals("ArrayBindingPattern", name) || __QinJavaLangString.equals("ObjectBindingPattern", name))) {
          return this.__qin_field_transformer.createBindingTargetAst(child);
        }
        let nested: com_slime_ast_Pattern = this.createCatchParameterAst(child);
        if (__qin_binary__("!=", nested, null)) {
          return nested;
        }
      }
    }
    return com_slime_parser_cstToAst_identifier_SlimeIdentifierCstToAst.createIdentifierAst(cst);
  }
  static safeChildren(cst: com_subhuti_struct_SubhutiCst): __QinJavaUtilList<com_subhuti_struct_SubhutiCst> {
    return (__qin_binary__("==", (__qin_binary__("==", cst, null) ? null : cst.getChildren()), null) ? __QinJavaUtilList.of() : (__qin_binary__("==", cst, null) ? null : cst.getChildren()));
  }
}
const SlimeTryStatementCstToAst = com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m316_e_com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst = __qin_export_init__(__qesm_m316_e_com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst, com_slime_parser_cstToAst_statements_SlimeTryStatementCstToAst);