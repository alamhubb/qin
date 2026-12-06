// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\parser\cstToAst\literal\SlimeTemplateLiteralCstToAst.ts
// moduleIndex: 269
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule269
const __qesm_m1_e___qin_collection_is_empty__ = __qin_global__("__qesm_m1_e___qin_collection_is_empty__");
const __qesm_m1_e___qin_collection_to_array__ = __qin_global__("__qesm_m1_e___qin_collection_to_array__");
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m15_e___QinJavaUtilArrayList = __qin_global__("__qesm_m15_e___QinJavaUtilArrayList");
const __qesm_m15_e___QinJavaUtilUnmodifiableList = __qin_global__("__qesm_m15_e___QinJavaUtilUnmodifiableList");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
const __qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder");
const __qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral = __qin_global__("__qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral");
const __qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_global__("__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils");
const __qesm_m269_e_com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst = __qin_global__("__qesm_m269_e_com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst");
const __qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_global__("__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils");
const com_slime_parser_cstToAst_SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const SlimeAstCreateUtils = __qin_export_get__(__qesm_m253_e_com_slime_parser_cstToAst_SlimeAstCreateUtils);
const com_slime_parser_cstToAst_SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const SlimeCstToAstUtils = __qin_export_get__(__qesm_m317_e_com_slime_parser_cstToAst_SlimeCstToAstUtils);
const com_subhuti_struct_SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);
const com_subhuti_struct_SubhutiCst$Builder = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst$Builder);
const com_slime_ast_nodes_expressions_TemplateLiteral = __qin_export_get__(__qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral);
const TemplateLiteral = __qin_export_get__(__qesm_m231_e_com_slime_ast_nodes_expressions_TemplateLiteral);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
const __QinJavaUtilArrayList = __qin_export_get__(__qesm_m15_e___QinJavaUtilArrayList);
const __QinJavaUtilUnmodifiableList = __qin_export_get__(__qesm_m15_e___QinJavaUtilUnmodifiableList);
const __qin_collection_to_array__ = __qin_export_get__(__qesm_m1_e___qin_collection_to_array__);
const __qin_collection_is_empty__ = __qin_export_get__(__qesm_m1_e___qin_collection_is_empty__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
const ArrayList = __QinJavaUtilArrayList;
class com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst {
  __qin_field_transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils | null = null as any;
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 1 && (__qin_args[0] === null || __qin_instanceof__(__qin_args[0], com_slime_parser_cstToAst_SlimeCstToAstUtils))) {
      const transformer: any = __qin_args[0];
      this.__qin_constructor_com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst_1_0(transformer);
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeTemplateLiteralCstToAst/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst_1_0(transformer: com_slime_parser_cstToAst_SlimeCstToAstUtils): void {
    this.__qin_field_transformer = null;
    this.__qin_field_transformer = transformer;
  }
  createTemplateLiteralAst(cst: com_subhuti_struct_SubhutiCst): com_slime_ast_nodes_expressions_TemplateLiteral {
    let quasis: __QinJavaUtilList = new __QinJavaUtilArrayList();
    let expressions: __QinJavaUtilList<com_slime_ast_Expression> = new __QinJavaUtilArrayList();
    {
      const __qin_typed_receiver_2164: com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst = this;
      __qin_typed_receiver_2164.collectTemplateParts(cst, quasis, expressions);
    }
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createTemplateLiteral(__qin_collection_to_array__(quasis), __qin_collection_to_array__(expressions), com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst));
  }
  static createTemplateElement(cst: com_subhuti_struct_SubhutiCst, tail: boolean): any {
    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createTemplateElement(com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.extractTemplateRaw(cst.getName(), com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.resolveTemplateTokenValue(cst)), com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.extractTemplateRaw(cst.getName(), com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.resolveTemplateTokenValue(cst)), tail, com_slime_parser_cstToAst_SlimeAstCreateUtils.resolveSubhutiLocation(cst));
  }
  static resolveTemplateTokenValue(cst: com_subhuti_struct_SubhutiCst): string {
    if (__qin_binary__("==", cst, null)) {
      return "";
    }
    if (__qin_binary__("!=", cst.getValue(), null)) {
      return cst.getValue();
    }
    let token: com_subhuti_struct_SubhutiCst = com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.findTemplateToken(cst, cst.getName());
    return ((__qin_binary__("==", token, null) || __qin_binary__("==", token.getValue(), null)) ? "" : token.getValue());
  }
  static findTemplateToken(cst: com_subhuti_struct_SubhutiCst, tokenName: string): com_subhuti_struct_SubhutiCst {
    if ((__qin_binary__("==", cst, null) || __qin_binary__("==", tokenName, null) || __qin_binary__("==", cst.getChildren(), null))) {
      return null;
    }
    for (const child of cst.getChildren()) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      if ((__QinJavaLangString.equals(tokenName, child.getName()) && __qin_binary__("!=", child.getValue(), null))) {
        return child;
      }
      let nested: com_subhuti_struct_SubhutiCst = com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.findTemplateToken(child, tokenName);
      if (__qin_binary__("!=", nested, null)) {
        return nested;
      }
    }
    return null;
  }
  static extractTemplateRaw(tokenName: string, tokenValue: string): string {
    if ((__qin_binary__("==", tokenValue, null) || __QinJavaLangString.isEmpty(tokenValue))) {
      return "";
    }
    if (__QinJavaLangString.equals("NoSubstitutionTemplate", tokenName)) {
      return com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.stripTokenBounds(tokenValue, 1.0, 1.0);
    }
    if (__QinJavaLangString.equals("TemplateHead", tokenName)) {
      return com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.stripTokenBounds(tokenValue, 1.0, 2.0);
    }
    if (__QinJavaLangString.equals("TemplateMiddle", tokenName)) {
      return com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.stripTokenBounds(tokenValue, 1.0, 2.0);
    }
    if (__QinJavaLangString.equals("TemplateTail", tokenName)) {
      return com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.stripTokenBounds(tokenValue, 1.0, 1.0);
    }
    return tokenValue;
  }
  static stripTokenBounds(value: string, prefixLength: number, suffixLength: number): string {
    if (__qin_binary__("<", __QinJavaLangString.length(value), __qin_binary__("+", prefixLength, suffixLength))) {
      return "";
    }
    return __QinJavaLangString.substring(value, prefixLength, __qin_binary__("-", __QinJavaLangString.length(value), suffixLength));
  }
  collectTemplateParts(cst: com_subhuti_struct_SubhutiCst, quasis: __QinJavaUtilList, expressions: __QinJavaUtilList<com_slime_ast_Expression>): void {
    if ((__qin_binary__("==", cst, null) || __qin_binary__("==", cst.getChildren(), null) || __qin_collection_is_empty__(cst.getChildren()))) {
      return null;
    }
    for (const child of cst.getChildren()) {
      if (__qin_binary__("==", child, null)) {
        continue;
      }
      let name: string = child.getName();
      if (__QinJavaLangString.equals("NoSubstitutionTemplate", name)) {
        quasis.add(com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.createTemplateElement(child, true));
        continue;
      }
      if ((__QinJavaLangString.equals("TemplateHead", name) || __QinJavaLangString.equals("TemplateMiddle", name))) {
        quasis.add(com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.createTemplateElement(child, false));
        continue;
      }
      if (__QinJavaLangString.equals("TemplateTail", name)) {
        quasis.add(com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst.createTemplateElement(child, true));
        continue;
      }
      if (__QinJavaLangString.equals("Expression", name)) {
        expressions.add(this.__qin_field_transformer.createExpressionAst(child));
        continue;
      }
      {
        const __qin_typed_receiver_2165: com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst = this;
        __qin_typed_receiver_2165.collectTemplateParts(child, quasis, expressions);
      }
    }
    return null;
  }
}
const SlimeTemplateLiteralCstToAst = com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m269_e_com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst = __qin_export_init__(__qesm_m269_e_com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst, com_slime_parser_cstToAst_literal_SlimeTemplateLiteralCstToAst);