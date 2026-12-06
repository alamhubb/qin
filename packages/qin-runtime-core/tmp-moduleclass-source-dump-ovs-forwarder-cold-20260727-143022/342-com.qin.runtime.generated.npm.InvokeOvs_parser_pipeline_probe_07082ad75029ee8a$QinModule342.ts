// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\slime-ast\src\SlimeAstNode.ts
// moduleIndex: 342
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule342
const __qesm_m336_e_SlimeJavascriptProgramSourceType = __qin_global__("__qesm_m336_e_SlimeJavascriptProgramSourceType");
const __qesm_m339_e_SlimeAstTypeName = __qin_global__("__qesm_m339_e_SlimeAstTypeName");
const __qesm_m342_e_SlimeProgramSourceType = __qin_global__("__qesm_m342_e_SlimeProgramSourceType");
const SlimeAstTypeName = __qin_export_get__(__qesm_m339_e_SlimeAstTypeName);
const SlimeJavascriptProgramSourceType = __qin_export_get__(__qesm_m336_e_SlimeJavascriptProgramSourceType);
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

/** 数组元素包装 - 用于 SlimeArrayExpression */
/** 对象属性包装 - 用于 SlimeObjectExpression */
/** 函数参数包装 - 用于 SlimeBaseFunction.params */
/** 调用参数包装 - 用于 SlimeBaseCallExpression.arguments */
/** 解构数组元素包装 - 用于 SlimeArrayPattern */
/** 解构对象属性包装 - 用于 SlimeObjectPattern */
/** Import specifier 包装 - 用于 SlimeImportDeclaration */
/** Export specifier 包装 - 用于 SlimeExportNamedDeclaration */
// ============================================
// TypeScript 元素包装类型（用于精确关联分隔符 Token）
// ============================================

/** 分隔符 Token - 可以是逗号或分号 */


/** [TypeScript] 类型成员包装 - 用于 TSTypeLiteral.members 和 TSInterfaceBody.body */
/** [TypeScript] 元组元素包装 - 用于 TSTupleType.elementTypes */
/** [TypeScript] 枚举成员包装 - 用于 TSEnumDeclaration.members */
/** [TypeScript] 类型参数包装 - 用于 TSTypeParameterDeclaration.params */
/** [TypeScript] 类型实参包装 - 用于 TSTypeParameterInstantiation.params */
/** [TypeScript] 联合/交叉类型成员包装 - 用于 TSUnionType/TSIntersectionType */
/** Program source type */
const SlimeProgramSourceType = {
    Script: "script",
    Module: "module"
} as const;
const __qesm_init___qesm_m342_e_SlimeProgramSourceType = __qin_export_init__(__qesm_m342_e_SlimeProgramSourceType, SlimeProgramSourceType);

// ============================================
// TypeScript 类型节点
// ============================================

/** [TypeScript] 类型注解节点 */
// ============================================
// TypeScript: 基础类型关键字 (Phase 1)
// ============================================

/** [TypeScript] number 类型关键字 */
/** [TypeScript] string 类型关键字 */
/** [TypeScript] boolean 类型关键字 */
/** [TypeScript] any 类型关键字 */
/** [TypeScript] unknown 类型关键字 */
/** [TypeScript] void 类型关键字 */
/** [TypeScript] never 类型关键字 */
/** [TypeScript] null 类型关键字 */
/** [TypeScript] undefined 类型关键字 */
/** [TypeScript] object 类型关键字 */
/** [TypeScript] symbol 类型关键字 */
/** [TypeScript] bigint 类型关键字 */
// ============================================
// TypeScript: 字面量类型和类型引用 (Phase 1)
// ============================================

/** [TypeScript] 字面量类型 */
/** [TypeScript] 模板字面量类型 */
/** [TypeScript] 类型引用 */
/** [TypeScript] 限定名称 (Namespace.Type) */
// ============================================
// TypeScript: 复合类型 (Phase 2)
// ============================================

/** [TypeScript] 联合类型 */
/** [TypeScript] 交叉类型 */
/** [TypeScript] 数组类型 */
/** [TypeScript] 元组类型 */
/** [TypeScript] 命名元组成员 */
/** [TypeScript] 剩余类型 */
/** [TypeScript] 可选类型 */
/** [TypeScript] 对象类型字面量 */
/** [TypeScript] 类型元素联合 */


/** [TypeScript] 属性签名 */
/** [TypeScript] 索引签名 */
/** [TypeScript] 方法签名 */
/** [TypeScript] 调用签名 */
/** [TypeScript] 构造签名 */
/** [TypeScript] 函数类型 */
/** [TypeScript] 构造函数类型 */
// ============================================
// TypeScript: 类型声明 (Phase 4)
// ============================================

/** [TypeScript] 接口声明 */
/** [TypeScript] 接口体 */
/** [TypeScript] 接口继承 */
/** [TypeScript] 类型别名声明 */
/** [TypeScript] 枚举声明 */
/** [TypeScript] 枚举成员 */
// ============================================
// TypeScript: 泛型 (Phase 5)
// ============================================

/** [TypeScript] 类型参数声明 */
/** [TypeScript] 类型参数 */
/** [TypeScript] 类型参数实例化 */
// ============================================
// TypeScript: 类型操作符 (Phase 6)
// ============================================

/** [TypeScript] 类型查询 (typeof x) */
/** [TypeScript] 类型操作符 (keyof, readonly, unique) */
/** [TypeScript] 索引访问类型 (T[K]) */
/** [TypeScript] 条件类型 (T extends U ? X : Y) */
/** [TypeScript] 推断类型 (infer R) */
/** [TypeScript] 映射类型 */
// ============================================
// TypeScript: 模块和命名空间 (Phase 7)
// ============================================

/** [TypeScript] 导入类型 */
/** [TypeScript] 模块/命名空间声明 */
/** [TypeScript] 模块块 */
// ============================================
// TypeScript: 特殊语法 (Phase 8)
// ============================================

/** [TypeScript] as 表达式 */
/** [TypeScript] 类型断言 (<T>x) */
/** [TypeScript] 非空断言 (x!) */
/** [TypeScript] satisfies 表达式 */
// ============================================
// TypeScript: 其他
// ============================================

/** [TypeScript] this 类型 */
/** [TypeScript] 类型谓词 (x is T) */
/** [TypeScript] 括号类型 */
// ============================================
// TypeScript: 类型联合
// ============================================

/** [TypeScript] 所有类型的联合 */
/** String literal - 字符串字面量 */
/** Numeric literal - 数字字面量 */
/** Boolean literal - 布尔字面量 */
/** Null literal - 空值字面量 */