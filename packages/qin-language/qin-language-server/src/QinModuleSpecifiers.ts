import { LightTokenKind, scanLightTokens } from './QinTsLightSyntax'

export interface SourceModuleSpecifierInfo {
  text: string
  start: number
  end: number
  namedImports?: string[]
}

export function collectModuleSpecifiers(source: string): SourceModuleSpecifierInfo[] {
  const tokens = scanLightTokens(source)
  const specifiers: SourceModuleSpecifierInfo[] = []

  for (let i = 0; i < tokens.length; i++) {
    const tok = tokens[i]
    if (tok.text !== 'import' && tok.text !== 'export') continue
    const isImport = tok.text === 'import'

    // Bare side-effect import: import 'mod'
    if (isImport && i + 1 < tokens.length && isStringLike(tokens[i + 1].kind)) {
      const lit = tokens[i + 1]
      specifiers.push({
        text: lit.text,
        start: lit.start + 1,
        end: lit.end - (lit.unterminated ? 0 : 1),
      })
      i = i + 1
      continue
    }

    // Scan forward until 'from' or statement boundary
    let j = i + 1
    let hasDefaultImport = false
    let namedImports: string[] | undefined
    while (j < tokens.length) {
      const t = tokens[j]
      if (t.text === ';') break
      if (t.text === 'from' && j + 1 < tokens.length && isStringLike(tokens[j + 1].kind)) {
        const lit = tokens[j + 1]
        specifiers.push({
          text: lit.text,
          start: lit.start + 1,
          end: lit.end - (lit.unterminated ? 0 : 1),
          namedImports: isImport && !hasDefaultImport ? namedImports : undefined,
        })
        i = j + 1
        break
      }
      if (isImport) {
        if (t.text === '{') {
          const names: string[] = []
          j++
          while (j < tokens.length && tokens[j].text !== '}') {
            if (tokens[j].text === 'type' && j + 1 < tokens.length && tokens[j + 1].kind === LightTokenKind.Identifier) {
              j++
            }
            if (tokens[j].kind === LightTokenKind.Identifier || tokens[j].kind === LightTokenKind.Keyword) {
              names.push(tokens[j].text)
              j++
              if (j < tokens.length && tokens[j].text === 'as') {
                j += 2
              }
            } else {
              j++
            }
          }
          namedImports = names
        } else if (t.kind === LightTokenKind.Identifier && t.text !== 'type' && namedImports === undefined) {
          hasDefaultImport = true
        }
      }
      j++
    }
  }

  return specifiers
}

function isStringLike(kind: LightTokenKind): boolean {
  return kind === LightTokenKind.StringLiteral || kind === LightTokenKind.NoSubstitutionTemplate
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
