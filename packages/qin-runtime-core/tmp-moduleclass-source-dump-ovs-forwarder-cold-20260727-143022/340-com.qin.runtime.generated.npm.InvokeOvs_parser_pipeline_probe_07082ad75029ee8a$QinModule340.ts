// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\slime-ast\src\SlimeAstCreateUtils.ts
// moduleIndex: 340
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule340
const __qesm_m338_e_SlimeJavascriptAstCreateFactory = __qin_global__("__qesm_m338_e_SlimeJavascriptAstCreateFactory");
const __qesm_m339_e_SlimeAstTypeName = __qin_global__("__qesm_m339_e_SlimeAstTypeName");
const __qesm_m340_e_default = __qin_global__("__qesm_m340_e_default");
const SlimeJavascriptAstCreateFactory = __qin_export_get__(__qesm_m338_e_SlimeJavascriptAstCreateFactory);
const SlimeAstTypeName = __qin_export_get__(__qesm_m339_e_SlimeAstTypeName);
class SlimeAstCreateFactory extends SlimeJavascriptAstCreateFactory {

    // ============================================
    // TypeScript: 基础类型节点
    // ============================================

    /**
     * 创建 TSTypeAnnotation 节点
     * 例如: : string
     */
    createTSTypeAnnotation(typeAnnotation: any, loc?: SubhutiSourceLocation): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeAnnotation,
            typeAnnotation,
            loc,
        })
    }

    /**
     * 创建 TSTypeReference 节点
     * 例如: Array<T>, Promise<void>
     */
    createTSTypeReference(
        typeName: any,
        typeParameters?: any,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeReference,
            typeName,
            typeParameters,
            loc,
        })
    }

    /**
     * 创建 TSQualifiedName 节点
     * 例如: Namespace.Type
     */
    createTSQualifiedName(left: any, right: SlimeIdentifier, loc?: SubhutiSourceLocation): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSQualifiedName,
            left,
            right,
            loc,
        })
    }

    // ============================================
    // TypeScript: 泛型参数
    // ============================================

    /**
     * 创建 TSTypeParameter 节点
     * 例如: T extends U = DefaultType
     */
    createTSTypeParameter(
        name: SlimeIdentifier,
        constraint?: any,
        defaultType?: any,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeParameter,
            name,
            constraint,
            default: defaultType,
            loc,
        })
    }

    /**
     * 创建 TSTypeParameterDeclaration 节点
     * 例如: <T, U extends V>
     */
    createTSTypeParameterDeclaration(params: any[], loc?: SubhutiSourceLocation, lessToken?: any, greaterToken?: any): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeParameterDeclaration,
            params,
            lessToken,
            greaterToken,
            loc,
        })
    }

    /**
     * 创建 TSTypeParameterInstantiation 节点
     * 例如: <string, number>
     */
    createTSTypeParameterInstantiation(params: any[], loc?: SubhutiSourceLocation, lessToken?: any, greaterToken?: any): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeParameterInstantiation,
            params,
            lessToken,
            greaterToken,
            loc,
        })
    }

    // ============================================
    // TypeScript: 表达式类型断言
    // ============================================

    /**
     * 创建 TSAsExpression 节点
     * 例如: value as string
     */
    createTSAsExpression(
        expression: SlimeExpression,
        typeAnnotation: any,
        loc?: SubhutiSourceLocation,
        asToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSAsExpression,
            expression,
            typeAnnotation,
            asToken,
            loc,
        })
    }

    /**
     * 创建 TSSatisfiesExpression 节点
     * 例如: value satisfies Type
     */
    createTSSatisfiesExpression(
        expression: SlimeExpression,
        typeAnnotation: any,
        loc?: SubhutiSourceLocation,
        satisfiesToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSSatisfiesExpression,
            expression,
            typeAnnotation,
            satisfiesToken,
            loc,
        })
    }

    /**
     * 创建 TSNonNullExpression 节点
     * 例如: value!
     */
    createTSNonNullExpression(
        expression: SlimeExpression,
        loc?: SubhutiSourceLocation,
        exclamationToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSNonNullExpression,
            expression,
            exclamationToken,
            loc,
        })
    }

    /**
     * 创建 TSTypeAssertion 节点
     * 例如: <string>value
     */
    createTSTypeAssertion(
        typeAnnotation: any,
        expression: SlimeExpression,
        loc?: SubhutiSourceLocation,
        lessToken?: any,
        greaterToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeAssertion,
            typeAnnotation,
            expression,
            lessToken,
            greaterToken,
            loc,
        })
    }

    // ============================================
    // TypeScript: 类型字面量成员
    // ============================================

    /**
     * 创建 TSCallSignatureDeclaration 节点
     * 例如: (x: T): U
     */
    createTSCallSignatureDeclaration(
        parameters: any[],
        typeAnnotation?: any,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSCallSignatureDeclaration,
            parameters,
            typeAnnotation,
            loc,
        })
    }

    /**
     * 创建 TSConstructSignatureDeclaration 节点
     * 例如: new (x: T): U
     */
    createTSConstructSignatureDeclaration(
        parameters: any[],
        typeAnnotation?: any,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSConstructSignatureDeclaration,
            parameters,
            typeAnnotation,
            loc,
        })
    }

    /**
     * 创建 TSPropertySignature 节点
     * 例如: prop: number
     */
    createTSPropertySignature(
        key: any,
        typeAnnotation?: any,
        optional?: boolean,
        readonly?: boolean,
        computed?: boolean,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSPropertySignature,
            key,
            typeAnnotation,
            optional,
            readonly,
            computed,
            loc,
        })
    }

    /**
     * 创建 TSMethodSignature 节点
     * 例如: method(x: T): U
     */
    createTSMethodSignature(
        key: any,
        parameters: any[],
        typeAnnotation?: any,
        optional?: boolean,
        computed?: boolean,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSMethodSignature,
            key,
            parameters,
            typeAnnotation,
            optional,
            computed,
            loc,
        })
    }

    /**
     * 创建 TSIndexSignature 节点
     * 例如: [key: string]: number
     */
    createTSIndexSignature(
        parameters: any[],
        typeAnnotation?: any,
        readonly?: boolean,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSIndexSignature,
            parameters,
            typeAnnotation,
            readonly,
            loc,
        })
    }

    // ============================================
    // TypeScript: 复合类型
    // ============================================

    /**
     * 创建 TSUnionType 节点
     * 例如: string | number
     */
    createTSUnionType(types: any[], loc?: SubhutiSourceLocation, pipeTokens?: any[]): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSUnionType,
            types,
            pipeTokens,
            loc,
        })
    }

    /**
     * 创建 TSIntersectionType 节点
     * 例如: A & B
     */
    createTSIntersectionType(types: any[], loc?: SubhutiSourceLocation, ampersandTokens?: any[]): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSIntersectionType,
            types,
            ampersandTokens,
            loc,
        })
    }

    /**
     * 创建 TSArrayType 节点
     * 例如: string[]
     */
    createTSArrayType(elementType: any, loc?: SubhutiSourceLocation, lBracketToken?: any, rBracketToken?: any): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSArrayType,
            elementType,
            lBracketToken,
            rBracketToken,
            loc,
        })
    }

    /**
     * 创建 TSTupleType 节点
     * 例如: [string, number]
     */
    createTSTupleType(elementTypes: any[], loc?: SubhutiSourceLocation, lBracketToken?: any, rBracketToken?: any): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTupleType,
            elementTypes,
            lBracketToken,
            rBracketToken,
            loc,
        })
    }

    /**
     * 创建 TSFunctionType 节点
     * 例如: (x: T) => U
     */
    createTSFunctionType(
        typeParameters: any,
        parameters: any[],
        returnType: any,
        loc?: SubhutiSourceLocation,
        lParenToken?: any,
        rParenToken?: any,
        arrowToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSFunctionType,
            typeParameters,
            parameters,
            returnType,
            lParenToken,
            rParenToken,
            arrowToken,
            loc,
        })
    }

    /**
     * 创建 TSConstructorType 节点
     * 例如: new (x: T) => U
     */
    createTSConstructorType(
        typeParameters: any,
        parameters: any[],
        returnType: any,
        loc?: SubhutiSourceLocation,
        newToken?: any,
        lParenToken?: any,
        rParenToken?: any,
        arrowToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSConstructorType,
            typeParameters,
            parameters,
            returnType,
            newToken,
            lParenToken,
            rParenToken,
            arrowToken,
            loc,
        })
    }

    /**
     * 创建 TSTypeLiteral 节点
     * 例如: { prop: string }
     */
    createTSTypeLiteral(members: any[], loc?: SubhutiSourceLocation, lBraceToken?: any, rBraceToken?: any): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeLiteral,
            members,
            lBraceToken,
            rBraceToken,
            loc,
        })
    }

    // ============================================
    // TypeScript: 类型声明
    // ============================================

    /**
     * 创建 TSInterfaceDeclaration 节点
     * 例如: interface Foo { }
     */
    createTSInterfaceDeclaration(
        id: SlimeIdentifier,
        body: any,
        typeParameters?: any,
        extendsClause?: any[],
        loc?: SubhutiSourceLocation,
        interfaceToken?: any,
        extendsToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSInterfaceDeclaration,
            id,
            body,
            typeParameters,
            extends: extendsClause,
            interfaceToken,
            extendsToken,
            loc,
        })
    }

    /**
     * 创建 TSInterfaceBody 节点
     */
    createTSInterfaceBody(body: any[], loc?: SubhutiSourceLocation): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSInterfaceBody,
            body,
            loc,
        })
    }

    /**
     * 创建 TSTypeAliasDeclaration 节点
     * 例如: type Foo = string
     */
    createTSTypeAliasDeclaration(
        id: SlimeIdentifier,
        typeAnnotation: any,
        typeParameters?: any,
        loc?: SubhutiSourceLocation,
        typeToken?: any,
        equalToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeAliasDeclaration,
            id,
            typeAnnotation,
            typeParameters,
            typeToken,
            equalToken,
            loc,
        })
    }

    /**
     * 创建 TSEnumDeclaration 节点
     * 例如: enum Color { Red, Green }
     */
    createTSEnumDeclaration(
        id: SlimeIdentifier,
        members: any[],
        isConst?: boolean,
        loc?: SubhutiSourceLocation,
        enumToken?: any,
        constToken?: any,
        lBraceToken?: any,
        rBraceToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSEnumDeclaration,
            id,
            members,
            const: isConst,
            enumToken,
            constToken,
            lBraceToken,
            rBraceToken,
            loc,
        })
    }

    /**
     * 创建 TSEnumMember 节点
     */
    createTSEnumMember(
        id: any,
        initializer?: any,
        loc?: SubhutiSourceLocation,
        equalToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSEnumMember,
            id,
            initializer,
            equalToken,
            loc,
        })
    }

    // ============================================
    // TypeScript: 类型操作符
    // ============================================

    /**
     * 创建 TSTypeQuery 节点
     * 例如: typeof x
     */
    createTSTypeQuery(exprName: any, loc?: SubhutiSourceLocation, typeofToken?: any): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeQuery,
            exprName,
            typeofToken,
            loc,
        })
    }

    /**
     * 创建 TSTypeOperator 节点
     * 例如: keyof T, readonly T
     */
    createTSTypeOperator(
        operator: string,
        typeAnnotation: any,
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypeOperator,
            operator,
            typeAnnotation,
            loc,
        })
    }

    /**
     * 创建 TSIndexedAccessType 节点
     * 例如: T[K]
     */
    createTSIndexedAccessType(
        objectType: any,
        indexType: any,
        loc?: SubhutiSourceLocation,
        lBracketToken?: any,
        rBracketToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSIndexedAccessType,
            objectType,
            indexType,
            lBracketToken,
            rBracketToken,
            loc,
        })
    }

    /**
     * 创建 TSConditionalType 节点
     * 例如: T extends U ? X : Y
     */
    createTSConditionalType(
        checkType: any,
        extendsType: any,
        trueType: any,
        falseType: any,
        loc?: SubhutiSourceLocation,
        extendsToken?: any,
        questionToken?: any,
        colonToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSConditionalType,
            checkType,
            extendsType,
            trueType,
            falseType,
            extendsToken,
            questionToken,
            colonToken,
            loc,
        })
    }

    /**
     * 创建 TSMappedType 节点
     * 例如: { [K in keyof T]: T[K] }
     */
    createTSMappedType(
        typeParameter: any,
        typeAnnotation?: any,
        loc?: SubhutiSourceLocation,
        lBraceToken?: any,
        rBraceToken?: any,
        lBracketToken?: any,
        rBracketToken?: any,
        inToken?: any,
        colonToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSMappedType,
            typeParameter,
            typeAnnotation,
            lBraceToken,
            rBraceToken,
            lBracketToken,
            rBracketToken,
            inToken,
            colonToken,
            loc,
        })
    }

    /**
     * 创建 TSLiteralType 节点
     * 例如: 'hello', 123, true
     */
    createTSLiteralType(literal: any, loc?: SubhutiSourceLocation): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSLiteralType,
            literal,
            loc,
        })
    }

    // ============================================
    // TypeScript: 模块和命名空间
    // ============================================

    /**
     * 创建 TSModuleDeclaration 节点
     * 例如: namespace Foo { }
     */
    createTSModuleDeclaration(
        id: any,
        body?: any,
        loc?: SubhutiSourceLocation,
        namespaceToken?: any,
        moduleToken?: any,
        lBraceToken?: any,
        rBraceToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSModuleDeclaration,
            id,
            body,
            namespaceToken,
            moduleToken,
            lBraceToken,
            rBraceToken,
            loc,
        })
    }

    /**
     * 创建 TSModuleBlock 节点
     */
    createTSModuleBlock(body: any[], loc?: SubhutiSourceLocation): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSModuleBlock,
            body,
            loc,
        })
    }

    // ============================================
    // TypeScript: 其他节点
    // ============================================

    /**
     * 创建 TSTypePredicate 节点
     * 例如: x is string
     */
    createTSTypePredicate(
        parameterName: any,
        typeAnnotation?: any,
        asserts?: boolean,
        loc?: SubhutiSourceLocation,
        assertsToken?: any,
        isToken?: any
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSTypePredicate,
            parameterName,
            typeAnnotation,
            asserts,
            assertsToken,
            isToken,
            loc,
        })
    }

    /**
     * 创建 TSParenthesizedType 节点
     * 例如: (string | number)
     */
    createTSParenthesizedType(typeAnnotation: any, loc?: SubhutiSourceLocation): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSParenthesizedType,
            typeAnnotation,
            loc,
        })
    }

    /**
     * 创建 TSThisType 节点
     */
    createTSThisType(loc?: SubhutiSourceLocation): any {
        return this.commonLocType({
            type: SlimeAstTypeName.TSThisType,
            loc,
        })
    }

    // ============================================
    // 覆盖/扩展 Import Specifier 以支持 importKind
    // ============================================

    // @ts-ignore - Override base method with different signature to support importKind and fix parameter order
    createImportSpecifier(
        imported: SlimeIdentifier,
        local: SlimeIdentifier,
        asToken?: any,
        importKind?: 'type' | 'value',
        loc?: SubhutiSourceLocation
    ): any {
        return this.commonLocType({
            type: SlimeAstTypeName.ImportSpecifier,
            imported,
            local,
            asToken,
            importKind,
            loc: loc || imported.loc
        })
    }

    // ============================================
    // TypeScript 包装类型创建方法
    // ============================================

    /**
     * 创建 TSTypeMemberItem - 类型成员包装
     * 用于 TSTypeLiteral.members 和 TSInterfaceBody.body
     */
    createTSTypeMemberItem(member: any, separatorToken?: any): any {
        return {
            member,
            separatorToken
        }
    }

    /**
     * 创建 TSTupleElementItem - 元组元素包装
     * 用于 TSTupleType.elementTypes
     */
    createTSTupleElementItem(element: any, commaToken?: any): any {
        return {
            element,
            commaToken
        }
    }

    /**
     * 创建 TSEnumMemberItem - 枚举成员包装
     * 用于 TSEnumDeclaration.members
     */
    createTSEnumMemberItem(member: any, commaToken?: any): any {
        return {
            member,
            commaToken
        }
    }

    /**
     * 创建 TSTypeParameterItem - 类型参数包装
     * 用于 TSTypeParameterDeclaration.params
     */
    createTSTypeParameterItem(param: any, commaToken?: any): any {
        return {
            param,
            commaToken
        }
    }

    /**
     * 创建 TSTypeArgumentItem - 类型实参包装
     * 用于 TSTypeParameterInstantiation.params
     */
    createTSTypeArgumentItem(argument: any, commaToken?: any): any {
        return {
            argument,
            commaToken
        }
    }
}

const SlimeAstCreateUtils = new SlimeAstCreateFactory()
const __qesm_m340_default_local = SlimeAstCreateUtils;

const __qesm_init___qesm_m340_e_default = __qin_export_init__(__qesm_m340_e_default, __qesm_m340_default_local);