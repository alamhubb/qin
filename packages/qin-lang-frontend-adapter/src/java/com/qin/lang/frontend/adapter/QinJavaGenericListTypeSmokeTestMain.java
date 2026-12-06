package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;
import com.slime.java.ast.JavaCstToAst;

import java.util.List;

/**
 * Proves Java generic collection types survive the Java AST semantic and IR lowering path.
 */
public final class QinJavaGenericListTypeSmokeTestMain {
    private QinJavaGenericListTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package com.subhuti.struct;
                import java.util.ArrayList;
                import java.util.List;

                public class SubhutiCst {
                    private String name;
                    private List<SubhutiCst> children;

                    public String getName() {
                        return name;
                    }

                    public List<SubhutiCst> getChildren() {
                        return children;
                    }

                    public void setChildren(List<SubhutiCst> children) {
                        this.children = children;
                    }

                    public List<SubhutiCst> getChildren(String name) {
                        List<SubhutiCst> result = new ArrayList<>();
                        for (SubhutiCst child : children) {
                            if (name.equals(child.getName())) {
                                result.add(child);
                            }
                        }
                        return result;
                    }
                }
                """;

        String astFieldType = JavaCstToAst.parse(source)
                .classes()
                .get(0)
                .fields()
                .stream()
                .filter(field -> "children".equals(field.name()))
                .findFirst()
                .orElseThrow()
                .typeName();
        require("List<SubhutiCst>".equals(astFieldType), "Java AST field generic text: " + astFieldType);

        QinJavaSemanticClass semanticClass = new QinJavaSemanticAnalyzer()
                .analyzeSource(source)
                .classes()
                .get(0);
        QinJavaSemanticField semanticChildren = semanticClass.fields().stream()
                .filter(field -> "children".equals(field.name()))
                .findFirst()
                .orElseThrow();
        requireListOfSubhutiCst(semanticChildren.type(), "children field semantic type");

        QinJavaSemanticMethod semanticGetter = findSemanticMethod(semanticClass, "getChildren", 0);
        requireListOfSubhutiCst(semanticGetter.returnType(), "getChildren() semantic return type");

        QinJavaSemanticMethod semanticNamedGetter = findSemanticMethod(semanticClass, "getChildren", 1);
        requireListOfSubhutiCst(semanticNamedGetter.returnType(), "getChildren(String) semantic return type");

        QinJavaSemanticMethod semanticSetter = findSemanticMethod(semanticClass, "setChildren", 1);
        requireListOfSubhutiCst(semanticSetter.parameters().get(0).type(), "setChildren semantic parameter type");

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration cst = program.classDeclarations().get(0);
        QinIrFieldDeclaration children = findField(cst, "children");
        requireListOfSubhutiCst(children.type(), "children field IR type");

        QinIrMethodDeclaration getter = findMethod(cst, "getChildren", 0);
        requireListOfSubhutiCst(getter.returnType(), "getChildren() IR return type");

        QinIrMethodDeclaration namedGetter = findMethod(cst, "getChildren", 1);
        requireListOfSubhutiCst(namedGetter.returnType(), "getChildren(String) IR return type");

        QinIrMethodDeclaration setter = findMethod(cst, "setChildren", 1);
        requireListOfSubhutiCst(setter.parameters().get(0).type(), "setChildren IR parameter type");

        System.out.println("QinJavaGenericListTypeSmokeTestMain OK");
    }

    private static QinJavaSemanticMethod findSemanticMethod(
            QinJavaSemanticClass classDeclaration,
            String name,
            int arity) {
        return classDeclaration.methods().stream()
                .filter(method -> name.equals(method.name()) && method.parameters().size() == arity)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing semantic method " + name + "/" + arity));
    }

    private static QinIrFieldDeclaration findField(QinIrClassDeclaration classDeclaration, String name) {
        return classDeclaration.fields().stream()
                .filter(field -> name.equals(field.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing field " + name));
    }

    private static QinIrMethodDeclaration findMethod(
            QinIrClassDeclaration classDeclaration,
            String name,
            int arity) {
        return classDeclaration.methods().stream()
                .filter(method -> name.equals(method.name()) && method.parameters().size() == arity)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing method " + name + "/" + arity));
    }

    private static void requireListOfSubhutiCst(QinIrTypeRef type, String label) {
        require("java.util.List".equals(type.binaryName()), label + " owner");
        require(type.typeArguments().size() == 1, label + " type argument count");
        require("com.subhuti.struct.SubhutiCst".equals(type.typeArguments().get(0).binaryName()),
                label + " element type: " + type);
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
