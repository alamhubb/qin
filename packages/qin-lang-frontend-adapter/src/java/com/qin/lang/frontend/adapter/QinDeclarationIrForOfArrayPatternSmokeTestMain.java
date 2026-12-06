package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrForEachStatement;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrStatementExpression;
import com.slime.ast.Position;
import com.slime.ast.SourceLocation;
import com.slime.ast.nodes.declarations.VariableDeclaration;
import com.slime.ast.nodes.expressions.CallExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.misc.VariableDeclarator;
import com.slime.ast.nodes.patterns.ArrayPattern;
import com.slime.ast.nodes.statements.BlockStatement;
import com.slime.ast.nodes.statements.ExpressionStatement;
import com.slime.ast.nodes.statements.ForOfStatement;
import com.slime.ast.nodes.statements.ReturnStatement;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class QinDeclarationIrForOfArrayPatternSmokeTestMain {
    private QinDeclarationIrForOfArrayPatternSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        SourceLocation location = new SourceLocation(new Position(0, 0), new Position(0, 1));
        ArrayPattern pattern = new ArrayPattern(List.of(
                new Identifier("name", location),
                new Identifier("data", location)), location);
        VariableDeclaration left = new VariableDeclaration(
                "const",
                List.of(new VariableDeclarator(pattern, null, location)),
                location);
        BlockStatement body = new BlockStatement(List.of(new ReturnStatement(
                new MemberExpression(
                        new Identifier("data", location),
                        new Identifier("group", location),
                        false,
                        false,
                        location),
                location)), location);
        ForOfStatement statement = new ForOfStatement(
                left,
                new Identifier("items", location),
                body,
                false,
                location);

        Class<?> contextClass = Class.forName(
                "com.qin.lang.frontend.adapter.QinDeclarationIrLowerer$DeclarationClassContext");
        Constructor<?> contextConstructor = contextClass.getDeclaredConstructor(
                String.class,
                List.class,
                List.class);
        contextConstructor.setAccessible(true);
        Object context = contextConstructor.newInstance("Owner", List.of(), List.of());

        QinDeclarationIrLowerer lowerer = new QinDeclarationIrLowerer(new QinSlimeFrontendAdapter());
        Method method = QinDeclarationIrLowerer.class.getDeclaredMethod(
                "lowerDeclarationForOfStatement",
                Object.class,
                Map.class,
                contextClass,
                Map.class);
        method.setAccessible(true);
        Map<String, QinIrExpression> locals = new LinkedHashMap<>();
        locals.put("items", new QinIrIdentifierReference("items"));
        QinIrForEachStatement lowered = (QinIrForEachStatement) method.invoke(
                lowerer,
                statement,
                Map.of(),
                context,
                locals);

        if (!lowered.itemName().startsWith("__qin_forof_item_")) {
            throw new IllegalStateException("Array-pattern for...of should use a synthetic item binding: " + lowered);
        }
        if (lowered.body().size() != 1
                || !(lowered.body().get(0) instanceof QinIrReturnStatement returnStatement)) {
            throw new IllegalStateException("Unexpected lowered for...of body: " + lowered.body());
        }
        String expression = String.valueOf(returnStatement.value());
        if (!expression.contains("__qin_member_get__")
                || !expression.contains(lowered.itemName())
                || !expression.contains("1.0")
                || !expression.contains("group")) {
            throw new IllegalStateException("Array-pattern data binding did not lower to item[1].group: " + expression);
        }

        BlockStatement callBody = new BlockStatement(List.of(new ExpressionStatement(
                new CallExpression(
                        new Identifier("action", location),
                        List.of(new Identifier("key", location), new Identifier("value", location)),
                        false,
                        location),
                location)), location);
        ForOfStatement callStatement = new ForOfStatement(
                new VariableDeclaration(
                        "const",
                        List.of(new VariableDeclarator(new ArrayPattern(List.of(
                                new Identifier("key", location),
                                new Identifier("value", location)), location), null, location)),
                        location),
                new Identifier("entries", location),
                callBody,
                false,
                location);
        Map<String, QinIrExpression> callLocals = new LinkedHashMap<>();
        callLocals.put("entries", new QinIrIdentifierReference("entries"));
        callLocals.put("action", new QinIrIdentifierReference("action"));
        QinIrForEachStatement loweredCall = (QinIrForEachStatement) method.invoke(
                lowerer,
                callStatement,
                Map.of(),
                context,
                callLocals);
        if (loweredCall.body().size() != 1
                || !(loweredCall.body().get(0) instanceof QinIrStatementExpression statementExpression)
                || !(statementExpression.expression() instanceof QinIrBuiltinCallExpression call)
                || !"__qin_call__".equals(call.methodName())) {
            throw new IllegalStateException("Unexpected lowered call body: " + loweredCall.body());
        }
        String callExpression = String.valueOf(call);
        if (!callExpression.contains("__qin_member_get__")
                || !callExpression.contains(loweredCall.itemName())
                || !callExpression.contains("0.0")
                || !callExpression.contains("1.0")) {
            throw new IllegalStateException("Array-pattern call arguments did not lower key/value from item[0]/item[1]: "
                    + callExpression);
        }

        assertParsedSourceForOfArrayPatternCall();
        assertParsedSourceTypedArrayForOfItemType();
        assertParsedSourceThisFieldListForOfItemType();
        assertParsedSourceLocalGenericJavaListForOfItemType();
        assertParsedSourceMapKeysForOfItemType();
        assertParsedSourceMapConstructorStaticArgumentType();

        System.out.println("QinDeclarationIrForOfArrayPatternSmokeTestMain OK");
    }

    private static void assertParsedSourceForOfArrayPatternCall() {
        String source = """
                export class Owner {
                  __values() {
                    return entries;
                  }
                  forEach(action) {
                    const entries = this.__values().entries();
                    for (const [key, value] of entries) {
                      action(key, value);
                    }
                    return null;
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(declaration -> "Owner".equals(declaration.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Owner class was not lowered: " + program.classDeclarations()));
        QinIrMethodDeclaration forEach = owner.methods().stream()
                .filter(methodDeclaration -> "forEach".equals(methodDeclaration.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("forEach method was not lowered: " + owner.methods()));
        QinIrForEachStatement forEachStatement = forEach.bodyStatements().stream()
                .filter(QinIrForEachStatement.class::isInstance)
                .map(QinIrForEachStatement.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Parsed source for...of was not lowered: "
                        + forEach.bodyStatements()));
        if (!forEachStatement.itemName().startsWith("__qin_forof_item_")) {
            throw new IllegalStateException("Parsed array-pattern for...of should use a synthetic item binding: "
                    + forEachStatement);
        }
        String body = String.valueOf(forEachStatement.body());
        if (body.contains("QinIrIdentifierReference[name=key]")
                || body.contains("QinIrIdentifierReference[name=value]")
                || !body.contains("__qin_member_get__")
                || !body.contains(forEachStatement.itemName())
                || !body.contains("0.0")
                || !body.contains("1.0")) {
            throw new IllegalStateException("Parsed array-pattern call body kept unresolved key/value: " + body);
        }
    }

    private static void assertParsedSourceTypedArrayForOfItemType() {
        String source = """
                export class Owner {
                  process(body: Array<SlimeStatement | SlimeModuleDeclaration>) {
                    for (const stmt of body) {
                      return stmt.type;
                    }
                    return null;
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(declaration -> "Owner".equals(declaration.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Owner class was not lowered: " + program.classDeclarations()));
        QinIrMethodDeclaration process = owner.methods().stream()
                .filter(methodDeclaration -> "process".equals(methodDeclaration.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("process method was not lowered: " + owner.methods()));
        QinIrForEachStatement forEachStatement = process.bodyStatements().stream()
                .filter(QinIrForEachStatement.class::isInstance)
                .map(QinIrForEachStatement.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Parsed typed for...of was not lowered: "
                        + process.bodyStatements()));
        if (!"java.util.Map".equals(forEachStatement.itemType().binaryName())) {
            throw new IllegalStateException("Typed for...of item type should stay structural Map: " + forEachStatement);
        }
        if (forEachStatement.itemType().typeArguments() != null
                && !forEachStatement.itemType().typeArguments().isEmpty()) {
            String tag = String.valueOf(forEachStatement.itemType().typeArguments().get(0).binaryName());
            if (!tag.startsWith("__qin.struct.Slime")) {
                throw new IllegalStateException("Typed for...of item type should stay structural Map or tagged structural Map: "
                        + forEachStatement.itemType());
            }
        }
        String body = String.valueOf(forEachStatement.body());
        if (!body.contains("stmt") || !body.contains("type")) {
            throw new IllegalStateException("Typed for...of body did not preserve stmt.type access: " + body);
        }
    }

    private static void assertParsedSourceThisFieldListForOfItemType() {
        String source = """
                class com_subhuti_struct_SubhutiCst {
                  __qin_field_children: __QinJavaUtilList<com_subhuti_struct_SubhutiCst> | null = null as any;

                  getName(): string {
                    return "";
                  }

                  findName(name: string): string {
                    for (const child of this.__qin_field_children) {
                      return child.getName();
                    }
                    return name;
                  }
                }
                const SubhutiCst = com_subhuti_struct_SubhutiCst;
                export { com_subhuti_struct_SubhutiCst };
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(declaration -> "com_subhuti_struct_SubhutiCst".equals(declaration.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("SubhutiCst class was not lowered: "
                        + program.classDeclarations()));
        QinIrMethodDeclaration findName = owner.methods().stream()
                .filter(methodDeclaration -> "findName".equals(methodDeclaration.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("findName method was not lowered: " + owner.methods()));
        QinIrForEachStatement forEachStatement = findName.bodyStatements().stream()
                .filter(QinIrForEachStatement.class::isInstance)
                .map(QinIrForEachStatement.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("this-field list for...of was not lowered: "
                        + findName.bodyStatements()));
        if (!"com_subhuti_struct_SubhutiCst".equals(forEachStatement.itemType().binaryName())) {
            throw new IllegalStateException("this-field list for...of item type should be SubhutiCst: "
                    + forEachStatement.itemType());
        }
        String body = String.valueOf(forEachStatement.body());
        if (!body.contains("child") || !body.contains("getName")) {
            throw new IllegalStateException("this-field list for...of body did not preserve child.getName: " + body);
        }
    }

    private static void assertParsedSourceLocalGenericJavaListForOfItemType() {
        String source = """
                class FunctionalListForOfProbe {
                  run(): any {
                    const rules: __QinJavaUtilArrayList<QinJavaSupplier> = new __QinJavaUtilArrayList();
                    for (const rule of rules) {
                      return rule.get();
                    }
                    return null;
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(declaration -> "FunctionalListForOfProbe".equals(declaration.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("FunctionalListForOfProbe class was not lowered: "
                        + program.classDeclarations()));
        QinIrMethodDeclaration run = owner.methods().stream()
                .filter(methodDeclaration -> "run".equals(methodDeclaration.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("run method was not lowered: " + owner.methods()));
        QinIrForEachStatement forEachStatement = run.bodyStatements().stream()
                .filter(QinIrForEachStatement.class::isInstance)
                .map(QinIrForEachStatement.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("local generic list for...of was not lowered: "
                        + run.bodyStatements()));
        if (!"java.util.function.Supplier".equals(forEachStatement.itemType().binaryName())) {
            throw new IllegalStateException("local generic list for...of item type should be Supplier: "
                    + forEachStatement.itemType());
        }
    }

    private static void assertParsedSourceMapKeysForOfItemType() {
        String source = """
                class RuntimeAtomData {
                  group: string
                }

                class RuntimeStoreProbe {
                  static read(runtimeMap: Map<string, RuntimeAtomData>): string {
                    for (const name of runtimeMap.keys()) {
                      return name
                    }
                    return ""
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(declaration -> "RuntimeStoreProbe".equals(declaration.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("RuntimeStoreProbe class was not lowered: "
                        + program.classDeclarations()));
        QinIrMethodDeclaration read = owner.methods().stream()
                .filter(methodDeclaration -> "read".equals(methodDeclaration.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("read method was not lowered: " + owner.methods()));
        QinIrForEachStatement forEachStatement = read.bodyStatements().stream()
                .filter(QinIrForEachStatement.class::isInstance)
                .map(QinIrForEachStatement.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Map.keys for...of was not lowered: "
                        + read.bodyStatements()));
        if (forEachStatement.itemType().kind() != com.qin.lang.ir.QinIrTypeKind.STRING) {
            throw new IllegalStateException("Map.keys for...of item type should be string: "
                    + forEachStatement.itemType());
        }
    }

    private static void assertParsedSourceMapConstructorStaticArgumentType() {
        String source = """
                class RuntimeAtomData {
                  group: string
                }

                class RuntimeStoreProbe {
                  static setRuntimeMap(map: Map<string, RuntimeAtomData>): string {
                    return ""
                  }

                  static init(): string {
                    return RuntimeStoreProbe.setRuntimeMap(new Map<string, RuntimeAtomData>())
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(declaration -> "RuntimeStoreProbe".equals(declaration.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("RuntimeStoreProbe class was not lowered: "
                        + program.classDeclarations()));
        QinIrMethodDeclaration init = owner.methods().stream()
                .filter(methodDeclaration -> "init".equals(methodDeclaration.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("init method was not lowered: " + owner.methods()));
        QinIrStaticMethodCallExpression call = init.bodyStatements().stream()
                .filter(QinIrReturnStatement.class::isInstance)
                .map(QinIrReturnStatement.class::cast)
                .map(QinIrReturnStatement::value)
                .filter(QinIrStaticMethodCallExpression.class::isInstance)
                .map(QinIrStaticMethodCallExpression.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("setRuntimeMap call was not lowered statically: "
                        + init.bodyStatements()));
        if (call.arguments().size() != 1
                || !(call.arguments().get(0) instanceof QinIrJavaNewExpression javaNewExpression)) {
            throw new IllegalStateException("setRuntimeMap argument should stay a Java new expression: " + call);
        }
        if (!"com.qin.lang.runtime.JavaEsmMapObject".equals(javaNewExpression.ownerBinaryName())) {
            throw new IllegalStateException("new Map<K,V> should lower to JavaEsmMapObject, not "
                    + javaNewExpression.ownerBinaryName());
        }
    }
}
