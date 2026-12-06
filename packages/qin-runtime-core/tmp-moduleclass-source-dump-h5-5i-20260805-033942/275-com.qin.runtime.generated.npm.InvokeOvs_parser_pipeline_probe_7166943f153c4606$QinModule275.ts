// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\parser\cstToAst\statements\SlimeControlFlowCstToAst.ts
// moduleIndex: 275
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule275
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m15_e___QinJavaUtilList = __qin_global__("__qesm_m15_e___QinJavaUtilList");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m192_e_com_slime_ast_Expression = __qin_global__("__qesm_m192_e_com_slime_ast_Expression");
const __qesm_m210_e_com_slime_ast_Statement = __qin_global__("__qesm_m210_e_com_slime_ast_Statement");
const __qesm_m212_e_com_slime_ast_nodes_statements_IfStatement = __qin_global__("__qesm_m212_e_com_slime_ast_nodes_statements_IfStatement");
const __qesm_m218_e_com_slime_ast_nodes_statements_ReturnStatement = __qin_global__("__qesm_m218_e_com_slime_ast_nodes_statements_ReturnStatement");
const __qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m275_e_com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst = __qin_global__("__qesm_m275_e_com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst");
const __qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_global__("__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils");
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const com_slime_ast_nodes_statements_IfStatement = __qin_export_get__(__qesm_m212_e_com_slime_ast_nodes_statements_IfStatement);
const IfStatement = __qin_export_get__(__qesm_m212_e_com_slime_ast_nodes_statements_IfStatement);
const com_slime_ast_Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const Expression = __qin_export_get__(__qesm_m192_e_com_slime_ast_Expression);
const com_slime_ast_Statement = __qin_export_get__(__qesm_m210_e_com_slime_ast_Statement);
const Statement = __qin_export_get__(__qesm_m210_e_com_slime_ast_Statement);
const com_slime_ast_nodes_statements_ReturnStatement = __qin_export_get__(__qesm_m218_e_com_slime_ast_nodes_statements_ReturnStatement);
const ReturnStatement = __qin_export_get__(__qesm_m218_e_com_slime_ast_nodes_statements_ReturnStatement);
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
class com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst {
  __qin_field_transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_parser_cstToAst_SlimeCstToAstUtils))) {
      const transformer: any = __qin_args[0];
      this.__qin_constructor_com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst_1_0(transformer);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeControlFlowCstToAst/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst_1_0(transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils): void {
    this.__qin_field_transformer = null;
    this.__qin_field_transformer = transformer;
  }
  createIfStatementAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_statements_IfStatement {
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    if (__qin_binary__("==", children, null)) {
      children = __QinJavaUtilList.of();
    }
    let test: com_slime_ast_Expression = null;
    let consequent: com_slime_ast_Statement = null;
    let alternate: com_slime_ast_Statement = null;
    let sawElse: boolean = false;
    for (const child of children) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      let name: string = child.getName();
      if ((__QinJavaLangString.equals("Else", name) || __QinJavaLangString.equals("else", child.getValue()))) {
        sawElse = true;
        continue;
      }
      if ((com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst.isExpressionNode(name) && __qin_binary__("==", test, null))) {
        test = this.createExpressionAst(child);
        continue;
      }
      let body: com_slime_ast_Statement = this.extractIfBodyStatement(child);
      if (__qin_binary__("==", body, null)) {
        continue;
      }
      if ((!sawElse && __qin_binary__("==", consequent, null))) {
        consequent = body;
      } else {
        if ((sawElse && __qin_binary__("==", alternate, null))) {
          alternate = body;
        }
      }
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createIfStatement(test, consequent, alternate, com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst));
  }
  createReturnStatementAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_statements_ReturnStatement {
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    if (__qin_binary__("==", children, null)) {
      children = __QinJavaUtilList.of();
    }
    let argument: com_slime_ast_Expression = null;
    for (const child of children) {
      if ((__qin_binary__("!=", child, null) && __QinJavaLangString.equals("Expression", child.getName()))) {
        argument = this.createExpressionAst(child);
        break;
      }
    }
    if (__qin_binary__("==", argument, null)) {
      for (const child of children) {
        if ((__qin_binary__("!=", child, null) && com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst.isExpressionNode(child.getName()))) {
          argument = this.createExpressionAst(child);
          break;
        }
      }
    }
    if (__qin_binary__("==", argument, null)) {
      for (const child of children) {
        if ((__qin_binary__("==", child, null) || com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst.isReturnPunctuation(child))) {
          continue;
        }
        argument = this.createExpressionAst(child);
        if (__qin_binary__("!=", argument, null)) {
          break;
        }
      }
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createReturnStatement(argument, com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst));
  }
  createExpressionAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Expression {
    return this.__qin_field_transformer.createExpressionAst(cst);
  }
  createStatementAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Statement {
    return (__qin_binary__("!=", (this.__qin_field_transformer.createDeclarationAst(cst) as com_slime_ast_Statement), null) ? (this.__qin_field_transformer.createDeclarationAst(cst) as com_slime_ast_Statement) : com_slime_parser_cstToAst_SlimeAstCreateUtils.createEmptyStatement(com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst)));
  }
  findFirstExpression(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Expression {
    if (__qin_binary__("==", cst, null)) {
      return null;
    }
    if (com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst.isExpressionNode(cst.getName())) {
      return this.createExpressionAst(cst);
    }
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    if (__qin_binary__("==", children, null)) {
      return null;
    }
    for (const child of children) {
      let expression: com_slime_ast_Expression = this.findFirstExpression(child);
      if (__qin_binary__("!=", expression, null)) {
        return expression;
      }
    }
    return null;
  }
  static isReturnPunctuation(cst: com_subhuti_struct_SubhutiCst): boolean {
    return (__QinJavaLangString.equals("Return", cst.getName()) || __QinJavaLangString.equals("Semicolon", cst.getName()) || __QinJavaLangString.equals("SemicolonASI", cst.getName()) || __QinJavaLangString.equals("LineTerminator", cst.getName()) || __QinJavaLangString.equals(";", cst.getValue()));
  }
  extractIfBodyStatement(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Statement {
    if (__qin_binary__("==", cst, null)) {
      return null;
    }
    let name: string = cst.getName();
    if (__qin_binary__("==", name, null)) {
      return null;
    }
    if (__QinJavaLangString.equals("IfStatementBody", name)) {
      return this.createIfStatementBodyAst(cst);
    }
    if (com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst.isStatementNode(name)) {
      return this.createStatementAst(cst);
    }
    if ((__QinJavaLangString.equals("Declaration", name) || __QinJavaLangString.equals("LabelledItem", name))) {
      let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
      if (__qin_binary__("==", children, null)) {
        return null;
      }
      for (const child of children) {
        let body: com_slime_ast_Statement = this.extractIfBodyStatement(child);
        if (__qin_binary__("!=", body, null)) {
          return body;
        }
      }
    }
    return null;
  }
  createIfStatementBodyAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_Statement {
    let children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> = cst.getChildren();
    if (__qin_binary__("==", children, null)) {
      children = __QinJavaUtilList.of();
    }
    for (const child of children) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      let name: string = child.getName();
      if ((__QinJavaLangString.equals("Statement", name) || __QinJavaLangString.equals("StatementListItem", name) || __QinJavaLangString.equals("FunctionDeclaration", name) || __QinJavaLangString.equals("Declaration", name))) {
        let body: com_slime_ast_Statement = this.createStatementAst(child);
        if (__qin_binary__("!=", body, null)) {
          return body;
        }
      }
    }
    let fallback: com_slime_ast_Statement = this.createStatementAst(cst);
    if (__qin_binary__("!=", fallback, null)) {
      return fallback;
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createEmptyStatement(com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst));
  }
  static isExpressionNode(name: string): boolean {
    return (__QinJavaLangString.equals("Expression", name) || __QinJavaLangString.equals("AssignmentExpression", name) || __QinJavaLangString.equals("ConditionalExpression", name) || __QinJavaLangString.equals("CallExpression", name) || __QinJavaLangString.equals("MemberExpression", name) || __QinJavaLangString.equals("PrimaryExpression", name) || __QinJavaLangString.equals("Identifier", name) || __QinJavaLangString.equals("IdentifierReference", name) || __QinJavaLangString.equals("Literal", name) || __QinJavaLangString.equals("ObjectLiteral", name) || __QinJavaLangString.equals("ArrayLiteral", name));
  }
  static isStatementNode(name: string): boolean {
    return (__QinJavaLangString.equals("Statement", name) || __QinJavaLangString.equals("StatementListItem", name) || __QinJavaLangString.equals("IfStatementBody", name) || __QinJavaLangString.equals("Declaration", name) || __QinJavaLangString.equals("LabelledItem", name) || __QinJavaLangString.equals("Block", name) || __QinJavaLangString.equals("BlockStatement", name) || __QinJavaLangString.equals("ExpressionStatement", name) || __QinJavaLangString.equals("IfStatement", name) || __QinJavaLangString.equals("ReturnStatement", name) || __QinJavaLangString.equals("ForStatement", name) || __QinJavaLangString.equals("WhileStatement", name) || __QinJavaLangString.equals("DoWhileStatement", name) || __QinJavaLangString.equals("TryStatement", name) || __QinJavaLangString.equals("SwitchStatement", name) || __QinJavaLangString.equals("BreakStatement", name) || __QinJavaLangString.equals("ContinueStatement", name) || __QinJavaLangString.equals("ThrowStatement", name) || __QinJavaLangString.equals("VariableStatement", name) || __QinJavaLangString.equals("LexicalDeclaration", name) || __QinJavaLangString.equals("FunctionDeclaration", name) || __QinJavaLangString.equals("ClassDeclaration", name));
  }
}
const SlimeControlFlowCstToAst = com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m275_e_com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst = __qin_export_init__(__qesm_m275_e_com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst, com_slime_parser_cstToAst_statements_SlimeControlFlowCstToAst);