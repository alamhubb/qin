// sourceFile: D:\project\qkyproject\qinall\ovsjs\ovs\ovs-compiler\src\factory\OvsCstToSlimeAst\OvsCstToSlimeAst.View.ts
// moduleIndex: 361
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule361
const __qesm_m172_e_normalizeGeneratedAst = __qin_global__("__qesm_m172_e_normalizeGeneratedAst");
const __qesm_m357_e_createCalleeForTag = __qin_global__("__qesm_m357_e_createCalleeForTag");
const __qesm_m360_e_OvsCstToSlimeAstIIFE = __qin_global__("__qesm_m360_e_OvsCstToSlimeAstIIFE");
const __qesm_m361_e_OvsCstToSlimeAstView = __qin_global__("__qesm_m361_e_OvsCstToSlimeAstView");
const normalizeGeneratedAst = __qin_export_get__(__qesm_m172_e_normalizeGeneratedAst);
const createCalleeForTag = __qin_export_get__(__qesm_m357_e_createCalleeForTag);
const OvsCstToSlimeAstIIFE = __qin_export_get__(__qesm_m360_e_OvsCstToSlimeAstIIFE);
class OvsCstToSlimeAstView extends OvsCstToSlimeAstIIFE {

    // ==================== 视图构建方法 ====================

    private readIdentifierName(id: any): string {
        const rawName = this.readAstField(id, 'name')
        if (typeof rawName === 'string') return rawName
        throw new Error('OVS view identifier must expose a name')
    }

    private statementExpression(stmt: any): any {
        const stmtType = this.readAstType(stmt)
        if (typeof stmtType === 'string' && stmtType !== 'ExpressionStatement') {
            return stmt as any
        }
        const rawExpression = this.readAstField(stmt, 'expression')
        if (rawExpression !== null && rawExpression !== undefined) {
            if (typeof rawExpression !== 'function') return rawExpression
            throw new Error('OVS render child expression must be a static field')
        }
        if (stmt !== null && stmt !== undefined) return stmt as any
        throw new Error('OVS render child statement must expose an expression')
    }

    /**
     * 创建简单视图（直接返回标签函数调用，无 IIFE）
     *
     * 生成：
     * - HTML 标签：div(props, children) - 直接调用 htmlElements 中的函数
     * - 组件：MyComponent(props, children) - 调用组件函数
     *
     * @param id 元素/组件标识符
     * @param statements 语句数组（只包含 ExpressionStatement）
     * @param attrsVarName attrs变量名（已弃用，保留用于将来功能）
     * @returns CallExpression - 标签函数调用
     */
    protected createSimpleView(
        id: any,
        statements: any[],
        _attrsVarName: string | null,
        componentProps: any
    ): any {
        // 从 ExpressionStatement 中提取表达式，并包装为 ArrayElement
        const childElements: any[] = []
        for (let index = 0; index < statements.length; index++) {
            const exprStmt = statements[index] as any
            const expr = this.statementExpression(exprStmt)
            // 判断是否是 children.push(expr) 形式
            // 如果是，提取 push 的参数；否则直接使用表达式
            /*
            if (expr !== null && expr !== undefined && expr.type === 'CallExpression') {
                const callExpr = expr as SlimeSimpleCallExpression
                const callee = callExpr.callee
                // 检查是否是 children.push 形式
                if (callee.type === 'MemberExpression') {
                    const memberCallee = callee as SlimeMemberExpression
                    const calleeObject = memberCallee.object as any
                    const calleeProperty = memberCallee.property as any
                    if (calleeObject.name === 'children' &&
                        calleeProperty.name === 'push' &&
                        callExpr.arguments.length > 0) {
                        element = this.callArgumentExpression(callExpr.arguments[0])
                    } else {
                        // 涓嶆槸 children.push 褰㈠紡锛岀洿鎺ヤ娇鐢ㄨ〃杈惧紡
                        element = expr
                    }
                } else {
                    // 不是 children.push 形式，直接使用表达式
                    element = expr
                }
            } else {
                element = expr
            }
            // 包装为 ArrayElement，除了最后一个元素都需要逗号
            */
            const needComma = index < statements.length - 1
            childElements.push(this.createArrayElementNode(expr, needComma ? this.createCommaToken() : undefined))
        }

        // 创建 children 数组
        const childrenArray = this.createArrayExpressionNode(childElements)

        // 创建 props 对象：如果是组件调用，使用 componentProps，否则用空对象
        const propsObject = componentProps !== null && componentProps !== undefined
            ? normalizeGeneratedAst(componentProps as any)
            : this.createObjectExpressionNode([])

        // 创建 callee：HTML 标签转换为 $OvsHtmlTag.xxx，其他保持原样
        const callee = createCalleeForTag(this.readIdentifierName(id), null)

        // 创建 tagName(props, children) 或 $OvsHtmlTag.tagName(props, children) 调用
        const vNodeCall = this.createCallExpressionNode(
            callee,
            this.createCallArguments([
                propsObject,      // 第一个参数：props
                childrenArray     // 第二个参数：children
            ]),
            null
        ) as any

        // 关键：设置 CallExpression 的 loc，使其指向源代码中的标签位置
        return vNodeCall
    }

    protected createComplexIIFE(
        id: any,
        statements: any[],
        attrsVarName: string | null,
        componentProps: any
    ): any {
        const iifeFunctionBody: any[] = [
            this.createChildrenDeclaration()
        ]

        if (attrsVarName !== null && attrsVarName !== undefined) {
            iifeFunctionBody.push(this.createAttrsDeclaration(attrsVarName))
        }

        for (let index = 0; index < statements.length; index++) {
            iifeFunctionBody.push(statements[index])
        }
        iifeFunctionBody.push(
            this.createReturnOvsAPICreateVNode(id, attrsVarName, componentProps)
        )

        return this.createIIFE(iifeFunctionBody)
    }

    /**
     * 创建 return tagName(props, children) 语句
     *
     * 生成：
     * - HTML 标签：return div(props, children)
     * - 组件：return MyComponent(props, children)
     *
     * @param id 元素/组件标识符
     * @param attrsVarName attrs变量名（已弃用，保留用于将来功能）
     * @param componentProps 组件props对象
     * @returns ReturnStatement
     */
    protected createReturnOvsAPICreateVNode(
        id: any,
        _attrsVarName: string | null,
        componentProps: any
    ): any {

        // 创建 props 对象
        let propsObject: any
        if (componentProps !== null && componentProps !== undefined) {
            // 组件调用：使用 componentProps
            propsObject = normalizeGeneratedAst(componentProps as any)
        } else {
            // 普通元素无自定义props：{}
            propsObject = this.createObjectExpressionNode([])
        }

        // 创建 callee：HTML 标签转换为 $OvsHtmlTag.xxx，其他保持原样
        const callee = createCalleeForTag(this.readIdentifierName(id), null)

        // 创建函数调用：tagName(props, children) 或 $OvsHtmlTag.tagName(props, children)
        const callExpression = this.createCallExpressionNode(
            callee,
            this.createCallArguments([
                propsObject,                                  // 第一个参数：props 对象
                this.createIdentifierNode('children')    // 第二个参数：children 数组（固定名字）
            ]),
            null
        )

        // 关键：设置 CallExpression 的 loc，使其指向源代码中的标签位置
        // 包装为 return 语句
        return this.createReturnStatementNode(callExpression, null)
    }
}

const __qesm_init___qesm_m361_e_OvsCstToSlimeAstView = __qin_export_init__(__qesm_m361_e_OvsCstToSlimeAstView, OvsCstToSlimeAstView);