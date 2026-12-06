package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinOvsPropertyAstBoundaryProbeMain {
    private QinOvsPropertyAstBoundaryProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        String source = """
                div(class = "stable-wrapper") {
                  "probe-marker"
                }
                """;

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { OvsParser } from "ovs-compiler";

                declare function __qin_cst_name_of__(cst: any): any;
                declare function __qin_cst_value_of__(cst: any): any;
                declare function __qin_cst_children_of__(cst: any): any;
                declare function __qin_collection_to_array__(value: any): any[];
                declare function __qin_ast_type_of__(node: any): any;

                const source = %s;

                function text(value: any): string | null {
                  return value === null || value === undefined ? null : "" + value;
                }

                function astType(node: any): string | null {
                  const type = __qin_ast_type_of__(node);
                  return text(type);
                }

                function nameOf(cst: any): string | null {
                  return text(__qin_cst_name_of__(cst));
                }

                function valueOf(cst: any): string | null {
                  return text(__qin_cst_value_of__(cst));
                }

                function childrenOf(cst: any): any[] {
                  if (cst === null || cst === undefined) return [];
                  const raw = __qin_cst_children_of__(cst);
                  if (raw === null || raw === undefined) return [];
                  return __qin_collection_to_array__(raw);
                }

                function findFirst(cst: any, name: string): any {
                  if (cst === null || cst === undefined) return null;
                  if (nameOf(cst) === name) return cst;
                  const children = childrenOf(cst);
                  for (let i = 0; i < children.length; i++) {
                    const found = findFirst(children[i], name);
                    if (found !== null && found !== undefined) return found;
                  }
                  return null;
                }

                function summarize(node: any): any {
                  return {
                    name: nameOf(node),
                    value: valueOf(node),
                    astType: astType(node),
                    childCount: childrenOf(node).length
                  };
                }

                function firstChildChain(node: any): any[] {
                  const out: any[] = [];
                  let current = node;
                  for (let depth = 0; depth < 16; depth++) {
                    out.push(summarize(current));
                    const children = childrenOf(current);
                    if (children.length === 0) return out;
                    current = children[0];
                  }
                  return out;
                }

                const parser = new OvsParser(source);
                const cst = parser.OvsProgram();
                const property = findFirst(cst, "OvsPropertyDefinition");
                const propertyChildren = childrenOf(property);
                let valueNode: any = null;
                for (let i = 0; i < propertyChildren.length - 1; i++) {
                  const childName = nameOf(propertyChildren[i]);
                  const childValue = valueOf(propertyChildren[i]);
                  if (childName === "Assign" || childValue === "=") {
                    valueNode = propertyChildren[i + 1];
                  }
                }
                const directValueNode = propertyChildren.length > 2 ? propertyChildren[2] : null;
                const directValueChildren = childrenOf(directValueNode);
                const valueChildren = childrenOf(valueNode);
                const firstValueChild = valueChildren.length > 0 ? valueChildren[0] : null;
                const firstDirectValueChild = directValueChildren.length > 0 ? directValueChildren[0] : null;
                ({
                  root: summarize(cst),
                  property: summarize(property),
                  propertyChildren: propertyChildren.map(child => summarize(child)),
                  valueNode: summarize(valueNode),
                  valueChildren: valueChildren.map(child => summarize(child)),
                  firstValueChild: summarize(firstValueChild),
                  directValueNode: summarize(directValueNode),
                  directValueChildren: directValueChildren.map(child => summarize(child)),
                  firstDirectValueChild: summarize(firstDirectValueChild),
                  secondDirectValueChild: directValueChildren.length > 1 ? summarize(directValueChildren[1]) : null,
                  directValueFirstChildChain: firstChildChain(directValueNode)
                });
                """.formatted(QinJsPackageRunner.renderJsLiteral(source)), "ovs_property_ast_boundary_probe");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        System.out.println("QinOvsPropertyAstBoundaryProbeMain " + QinObjectJsonEncoder.toJson(map, 12000));
    }
}
