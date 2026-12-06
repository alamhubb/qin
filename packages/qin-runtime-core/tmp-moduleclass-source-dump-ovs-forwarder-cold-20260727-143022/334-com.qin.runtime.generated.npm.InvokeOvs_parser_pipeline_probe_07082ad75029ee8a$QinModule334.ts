// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\slime-token\src\SlimeTokenType.ts
// moduleIndex: 334
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule334
const __qesm_m333_e_SlimeJavascriptTokenType = __qin_global__("__qesm_m333_e_SlimeJavascriptTokenType");
const __qesm_m334_e_SlimeTypescriptContextualKeywordTokenTypes = __qin_global__("__qesm_m334_e_SlimeTypescriptContextualKeywordTokenTypes");
const __qesm_m334_e_SlimeTokenType = __qin_global__("__qesm_m334_e_SlimeTokenType");
const SlimeJavascriptTokenType = __qin_export_get__(__qesm_m333_e_SlimeJavascriptTokenType);
const SlimeTypescriptContextualKeywordTokenTypes = {
    // 注意：值必须使用小写，与实际源码中的写法一致
    // consumeIdentifierValue() 会比较 token.tokenValue === value

    // ============================================
    // 基础类型关键字（全部是软关键字）
    // 可以作为变量名：let number = 1; let string = "hello";
    // ============================================
    Number: 'number',
    String: 'string',
    Boolean: 'boolean',
    Any: 'any',
    Unknown: 'unknown',
    Never: 'never',
    Undefined: 'undefined',  // undefined 不是保留字，可作变量名
    Object: 'object',
    Symbol: 'symbol',
    Bigint: 'bigint',

    // ============================================
    // 类型声明关键字（软关键字）
    // ============================================
    Interface: 'interface',
    Type: 'type',
    Namespace: 'namespace',
    Module: 'module',
    Declare: 'declare',

    // ============================================
    // 类型操作符关键字（软关键字）
    // ============================================
    Readonly: 'readonly',
    Keyof: 'keyof',
    Infer: 'infer',
    Unique: 'unique',       // unique symbol

    // ============================================
    // 类成员修饰符（软关键字）
    // ============================================
    Abstract: 'abstract',
    Implements: 'implements',
    Private: 'private',
    Protected: 'protected',
    Public: 'public',
    Override: 'override',

    // ============================================
    // 类型断言和谓词（软关键字）
    // ============================================
    As: 'as',               // 类型断言 `x as string`
    Satisfies: 'satisfies',
    Is: 'is',               // 类型谓词 `x is string`
    Asserts: 'asserts',     // 断言函数 `asserts x is string`

    // ============================================
    // 其他（软关键字）
    // ============================================
    Global: 'global',       // declare global
    Require: 'require',     // import = require()
    Out: 'out',             // 泛型协变 `out T`
    // 注意：in 在 for-in 中是硬关键字，泛型逆变 `in T` 需要特殊处理
} as const;
const __qesm_init___qesm_m334_e_SlimeTypescriptContextualKeywordTokenTypes = __qin_export_init__(__qesm_m334_e_SlimeTypescriptContextualKeywordTokenTypes, SlimeTypescriptContextualKeywordTokenTypes);

const SlimeTokenType = {
    ...SlimeJavascriptTokenType,
    ...SlimeTypescriptContextualKeywordTokenTypes,
} as const;
const __qesm_init___qesm_m334_e_SlimeTokenType = __qin_export_init__(__qesm_m334_e_SlimeTokenType, SlimeTokenType);