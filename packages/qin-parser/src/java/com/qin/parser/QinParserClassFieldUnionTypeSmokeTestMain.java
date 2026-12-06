package com.qin.parser;

import com.subhuti.struct.SubhutiCst;

/**
 * Focused smoke for generated TypeScript class field annotations emitted by
 * Java-to-TS parser packages, e.g. {@code field: string | null = null as any}.
 */
public final class QinParserClassFieldUnionTypeSmokeTestMain {
    private QinParserClassFieldUnionTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class TokenCacheEntry {
                  token: string | null = null as any;
                  items: string[] | null = null as any;
                }
                """;
        QinParserFacade facade = new QinParserFacade();
        SubhutiCst cst = facade.createProgramCst(source);
        int fieldCount = countByName(cst, "FieldDefinition");
        int typeAnnotationCount = countByName(cst, "TSTypeAnnotation");
        if (fieldCount < 2 || typeAnnotationCount < 2) {
            throw new IllegalStateException(
                    "Expected class fields with type annotations, fields="
                            + fieldCount
                            + " annotations="
                            + typeAnnotationCount);
        }
        System.out.println("QinParserClassFieldUnionTypeSmokeTestMain passed.");
    }

    private static int countByName(SubhutiCst cst, String name) {
        if (cst == null) {
            return 0;
        }
        int count = name.equals(cst.getName()) ? 1 : 0;
        if (cst.getChildren() == null) {
            return count;
        }
        for (SubhutiCst child : cst.getChildren()) {
            count += countByName(child, name);
        }
        return count;
    }
}
