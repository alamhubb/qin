import ts from 'typescript'

export interface SourceModuleSpecifierInfo {
  text: string
  start: number
  end: number
  namedImports?: string[]
}

export function collectModuleSpecifiers(source: string): SourceModuleSpecifierInfo[] {
  const sourceFile = ts.createSourceFile('source.qin', source, ts.ScriptTarget.Latest, true, ts.ScriptKind.TS)
  const specifiers: SourceModuleSpecifierInfo[] = []
  const visit = (node: ts.Node): void => {
    if (ts.isImportDeclaration(node) || ts.isExportDeclaration(node)) {
      const literal = node.moduleSpecifier
      if (literal && (ts.isStringLiteral(literal) || ts.isNoSubstitutionTemplateLiteral(literal))) {
        const clause = ts.isImportDeclaration(node) ? node.importClause : undefined
        const bindings = clause?.namedBindings
        specifiers.push({
          text: literal.text,
          start: literal.getStart(sourceFile) + 1,
          end: literal.getEnd() - (literal.isUnterminated ? 0 : 1),
          namedImports: !clause?.name && bindings && ts.isNamedImports(bindings)
            ? bindings.elements.map(binding => (binding.propertyName ?? binding.name).text)
            : undefined,
        })
      }
    }
    ts.forEachChild(node, visit)
  }
  ts.forEachChild(sourceFile, visit)
  return specifiers
}

export function javaImportVersionRanges(source: string) {
  if (!source.includes('java:') || !source.includes('@')) return []
  return collectModuleSpecifiers(source).flatMap(specifier => {
    if (!specifier.namedImports) return []
    const match = /^java:([\w$.]+)@/.exec(source.slice(specifier.start, specifier.end))
    return match ? [{
      packageName: match[1],
      namedImports: specifier.namedImports,
      start: specifier.start + match[0].length,
      end: specifier.end,
    }] : []
  })
}
