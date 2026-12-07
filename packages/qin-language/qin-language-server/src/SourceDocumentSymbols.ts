import { readCstChildren, readCstName, readCstValue, readTokenStart, readTokenEnd } from './QinCst'
import type { DocumentSymbol } from 'vscode-languageserver-protocol'
import { SymbolKind } from 'vscode-languageserver-protocol'
import type { TextDocument } from 'vscode-languageserver-textdocument'
import { parseGeneratedQinSource } from './QinGeneratedParserProbe'
import { collectClassesAndInterfaces, findMatchingClose, LightTokenKind, scanLightTokens, type LightMemberDecl } from './QinTsLightSyntax'

interface QinObjectSymbolInfo {
  name: string
  nameStart: number
  nameEnd: number
  rangeStart: number
  rangeEnd: number
}

export function provideSourceDocumentSymbols(document: TextDocument): DocumentSymbol[] {
  const source = document.getText()
  const qinObjects = collectQinObjectSymbols(source)
  if (qinObjects.length) {
    return qinObjects.map(item => createQinObjectSymbol(document, item))
  }
  return provideTypeScriptSourceDocumentSymbols(document)
}

function provideTypeScriptSourceDocumentSymbols(document: TextDocument): DocumentSymbol[] {
  const source = document.getText()
  const symbols: DocumentSymbol[] = []
  const { interfaces, classes } = collectClassesAndInterfaces(source)

  for (const iface of interfaces) {
    symbols.push(createSpanSymbol(
      document, iface.name.text, SymbolKind.Interface,
      iface.start, iface.end, iface.name.start, iface.name.end,
      iface.members.map(m => memberToSymbol(document, m)),
    ))
  }
  for (const cls of classes) {
    symbols.push(createSpanSymbol(
      document, cls.name.text, SymbolKind.Class,
      cls.start, cls.end, cls.name.start, cls.name.end,
      cls.members.map(m => memberToSymbol(document, m)),
    ))
  }

  // Top-level type aliases, functions, and single-binding const/let/var declarations
  const tokens = scanLightTokens(source)
  let depth = 0
  for (let i = 0; i < tokens.length; i++) {
    const t = tokens[i]
    if (t.text === '{') { depth++; continue }
    if (t.text === '}') { if (depth > 0) depth--; continue }
    if (depth !== 0) continue

    if (t.text === 'function' && i + 1 < tokens.length && tokens[i + 1].kind === LightTokenKind.Identifier) {
      const nameTok = tokens[i + 1]
      let j = i + 2
      while (j < tokens.length && tokens[j].text !== '{' && tokens[j].text !== ';') j++
      const endIdx = j < tokens.length && tokens[j].text === '{' ? findMatchingClose(tokens, j, '{', '}') : Math.min(j, tokens.length - 1)
      symbols.push(createSpanSymbol(document, nameTok.text, SymbolKind.Function, t.start, tokens[endIdx].end, nameTok.start, nameTok.end))
      i = endIdx
    } else if (t.text === 'type' && i + 2 < tokens.length && tokens[i + 1].kind === LightTokenKind.Identifier && tokens[i + 2].text === '=') {
      const nameTok = tokens[i + 1]
      let j = i + 3
      let endIdx = j
      if (j < tokens.length && tokens[j].text === '{') {
        endIdx = findMatchingClose(tokens, j, '{', '}')
      } else {
        while (j < tokens.length && tokens[j].text !== ';') j++
        endIdx = Math.min(j, tokens.length - 1)
      }
      symbols.push(createSpanSymbol(document, nameTok.text, SymbolKind.TypeParameter, t.start, tokens[endIdx].end, nameTok.start, nameTok.end))
      i = endIdx
    } else if ((t.text === 'const' || t.text === 'let' || t.text === 'var')
        && i + 1 < tokens.length && tokens[i + 1].kind === LightTokenKind.Identifier) {
      const nameTok = tokens[i + 1]
      let j = i + 2
      let braceDepth = 0
      let parenDepth = 0
      while (j < tokens.length) {
        const jt = tokens[j].text
        if (jt === '{') braceDepth++
        else if (jt === '}') { if (braceDepth > 0) braceDepth-- }
        else if (jt === '(') parenDepth++
        else if (jt === ')') { if (parenDepth > 0) parenDepth-- }
        else if (braceDepth === 0 && parenDepth === 0 && jt === ';') break
        j++
      }
      const endIdx = Math.min(j, tokens.length - 1)
      symbols.push(createSpanSymbol(document, nameTok.text, SymbolKind.Variable, t.start, tokens[endIdx].end, nameTok.start, nameTok.end))
    }
  }

  symbols.sort((a, b) => a.range.start.line - b.range.start.line || a.range.start.character - b.range.start.character)
  return symbols
}

function memberToSymbol(document: TextDocument, m: LightMemberDecl): DocumentSymbol {
  const kind = (m.kind === 'method' || m.kind === 'constructor' || m.kind === 'callSignature' || m.kind === 'constructSignature')
    ? SymbolKind.Method
    : SymbolKind.Property
  return createSpanSymbol(document, m.name, kind, m.start, m.end, m.selectionStart, m.selectionEnd)
}

function createSpanSymbol(
  document: TextDocument,
  name: string,
  kind: SymbolKind,
  start: number,
  end: number,
  selectionStart: number,
  selectionEnd: number,
  children: DocumentSymbol[] = [],
): DocumentSymbol {
  return {
    name,
    kind,
    range: { start: document.positionAt(start), end: document.positionAt(end) },
    selectionRange: { start: document.positionAt(selectionStart), end: document.positionAt(selectionEnd) },
    children,
  }
}

function collectQinObjectSymbols(source: string): QinObjectSymbolInfo[] {
  const parsed = parseGeneratedQinSource(source)
  if (!parsed.ok || !parsed.cst) {
    return []
  }
  const symbols: QinObjectSymbolInfo[] = []
  walkCstWithParents(parsed.cst, [], (node, parents) => {
    if (readCstName(node) !== 'QinObjectDeclarationBody') {
      return
    }
    const nameToken = findBindingIdentifierName(node)
    const objectToken = findToken(node, item => readCstName(item) === 'IdentifierName' && readCstValue(item) === 'object')
    const closeBrace = findLastToken(node, item => readCstName(item) === 'RBrace')
    if (!nameToken || !objectToken || !closeBrace) {
      return
    }
    const exportDeclaration = findNearestParent(parents, 'ExportDeclaration')
    const exportToken = exportDeclaration
      ? findToken(exportDeclaration, item => readCstName(item) === 'Export' || readCstValue(item) === 'export')
      : undefined
    const rangeStart = readTokenStart(exportToken ?? objectToken)
    const rangeEnd = readTokenEnd(closeBrace)
    const nameStart = readTokenStart(nameToken)
    const nameEnd = readTokenEnd(nameToken)
    if (!isValidRange(rangeStart, rangeEnd, source.length) || !isValidRange(nameStart, nameEnd, source.length)) {
      return
    }
    symbols.push({
      name: source.slice(nameStart, nameEnd),
      nameStart,
      nameEnd,
      rangeStart,
      rangeEnd,
    })
  })
  return symbols
}

function createQinObjectSymbol(document: TextDocument, info: QinObjectSymbolInfo): DocumentSymbol {
  return {
    name: info.name,
    kind: SymbolKind.Class,
    range: {
      start: document.positionAt(info.rangeStart),
      end: document.positionAt(info.rangeEnd),
    },
    selectionRange: {
      start: document.positionAt(info.nameStart),
      end: document.positionAt(info.nameEnd),
    },
    children: [],
  }
}

function findBindingIdentifierName(cst: unknown): unknown | undefined {
  let found: unknown | undefined
  walkCst(cst, node => {
    if (found) {
      return
    }
    const name = readCstName(node)
    if (name === 'BindingIdentifier' || name === 'QinObjectName') {
      const token = findToken(node, item => readCstName(item) === 'IdentifierName' && readCstValue(item) !== undefined)
      if (token) {
        found = token
      }
    }
  })
  return found
}

function findToken(cst: unknown, predicate: (node: unknown) => boolean): unknown | undefined {
  let found: unknown | undefined
  walkCst(cst, node => {
    if (!found && predicate(node)) {
      found = node
    }
  })
  return found
}

function findLastToken(cst: unknown, predicate: (node: unknown) => boolean): unknown | undefined {
  let found: unknown | undefined
  walkCst(cst, node => {
    if (predicate(node)) {
      found = node
    }
  })
  return found
}

function walkCst(cst: unknown, visit: (node: unknown) => void): void {
  if (!cst || typeof cst !== 'object') {
    return
  }
  visit(cst)
  for (const child of readCstChildren(cst)) {
    walkCst(child, visit)
  }
}

function walkCstWithParents(cst: unknown, parents: unknown[], visit: (node: unknown, parents: unknown[]) => void): void {
  if (!cst || typeof cst !== 'object') {
    return
  }
  visit(cst, parents)
  const nextParents = [...parents, cst]
  for (const child of readCstChildren(cst)) {
    walkCstWithParents(child, nextParents, visit)
  }
}

function findNearestParent(parents: unknown[], name: string): unknown | undefined {
  for (let i = parents.length - 1; i >= 0; i--) {
    if (readCstName(parents[i]) === name) {
      return parents[i]
    }
  }
  return undefined
}

function isValidRange(start: number, end: number, sourceLength: number): boolean {
  return start >= 0 && end >= start && end <= sourceLength
}
