// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\slime-ast\src\deprecated\SlimeJavascript\SlimeJavascriptAstNode.ts
// moduleIndex: 323
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule323
const __qesm_m319_e_SlimeJavascriptAstTypeName = __qin_global__("__qesm_m319_e_SlimeJavascriptAstTypeName");
const __qesm_m320_e_SlimeJavascriptAssignmentOperatorTokenTypes = __qin_global__("__qesm_m320_e_SlimeJavascriptAssignmentOperatorTokenTypes");
const __qesm_m320_e_SlimeJavascriptUpdateOperatorTokenTypes = __qin_global__("__qesm_m320_e_SlimeJavascriptUpdateOperatorTokenTypes");
const __qesm_m320_e_SlimeJavascriptUnaryOperatorTokenTypes = __qin_global__("__qesm_m320_e_SlimeJavascriptUnaryOperatorTokenTypes");
const __qesm_m320_e_SlimeJavascriptBinaryOperatorTokenTypes = __qin_global__("__qesm_m320_e_SlimeJavascriptBinaryOperatorTokenTypes");
const __qesm_m320_e_SlimeJavascriptLogicalOperatorTokenTypes = __qin_global__("__qesm_m320_e_SlimeJavascriptLogicalOperatorTokenTypes");
const __qesm_m320_e_SlimeJavascriptTokenType = __qin_global__("__qesm_m320_e_SlimeJavascriptTokenType");
const __qesm_m323_e_SlimeJavascriptProgramSourceType = __qin_global__("__qesm_m323_e_SlimeJavascriptProgramSourceType");
const SlimeJavascriptAstTypeName = __qin_export_get__(__qesm_m319_e_SlimeJavascriptAstTypeName);
const SlimeJavascriptTokenType = __qin_export_get__(__qesm_m320_e_SlimeJavascriptTokenType);
const SlimeJavascriptUpdateOperatorTokenTypes = __qin_export_get__(__qesm_m320_e_SlimeJavascriptUpdateOperatorTokenTypes);
const SlimeJavascriptUnaryOperatorTokenTypes = __qin_export_get__(__qesm_m320_e_SlimeJavascriptUnaryOperatorTokenTypes);
const SlimeJavascriptBinaryOperatorTokenTypes = __qin_export_get__(__qesm_m320_e_SlimeJavascriptBinaryOperatorTokenTypes);
const SlimeJavascriptLogicalOperatorTokenTypes = __qin_export_get__(__qesm_m320_e_SlimeJavascriptLogicalOperatorTokenTypes);
const SlimeJavascriptAssignmentOperatorTokenTypes = __qin_export_get__(__qesm_m320_e_SlimeJavascriptAssignmentOperatorTokenTypes);
// ============================================
// Token 节点基础类型
// ============================================

/**
 * Token 节点基础类型
 * 所有 token 节点都继承此类型，包含 value 和位置信息
 */
// ============================================
// 变量声明关键字 Token
// ============================================
/** 变量声明关键字 Token 联合类型 */


// ============================================
// 赋值运算符 Token
// ============================================
// ============================================
// 标点符号 Token
// ============================================
// ============================================
// 通用 Token 组合接口
// ============================================

/** 包含大括号的节点 { } */
/** 包含中括号的节点 [ ] */
/** 包含小括号的节点 ( ) */
/** 函数结构：小括号 + 大括号 */
/** 包含冒号的节点 */
/** 包含分号的节点 */
// ============================================
// 关键字 Token
// ============================================
// 控制流关键字
// 类相关关键字
// 操作符关键字
// 模块关键字
// 展开运算符 (Ellipsis)
// 点号
// 可选链
// 问号
// ============================================
// 运算符 Token（用于表达式）
// ============================================

/** 二元运算符 Token */
/** 一元运算符 Token */
/** 逻辑运算符 Token */
/** 赋值运算符 Token */
/** 更新运算符 Token */
// ============================================
// 元素/参数包装类型（用于精确关联逗号 Token）
// ============================================

/** 数组元素包装 - 用于 SlimeJavascriptArrayExpression */
/** 对象属性包装 - 用于 SlimeJavascriptObjectExpression */
/** 函数参数包装 - 用于 SlimeJavascriptBaseFunction.params */
/** 调用参数包装 - 用于 SlimeJavascriptBaseCallExpression.arguments */
/** 解构数组元素包装 - 用于 SlimeJavascriptArrayPattern */
/** 解构对象属性包装 - 用于 SlimeJavascriptObjectPattern */
/** Import specifier 包装 - 用于 SlimeJavascriptImportDeclaration */
/** Export specifier 包装 - 用于 SlimeJavascriptExportNamedDeclaration */
/** Program source type */
const SlimeJavascriptProgramSourceType = {
    Script: "script",
    Module: "module"
} as const;
const __qesm_init___qesm_m323_e_SlimeJavascriptProgramSourceType = __qin_export_init__(__qesm_m323_e_SlimeJavascriptProgramSourceType, SlimeJavascriptProgramSourceType);

/** String literal - 字符串字面量 */
/** Numeric literal - 数字字面量 */
/** Boolean literal - 布尔字面量 */
/** Null literal - 空值字面量 */