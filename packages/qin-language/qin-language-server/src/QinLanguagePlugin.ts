import {
  forEachEmbeddedCode,
  type CodeMapping,
  type LanguagePlugin,
  type VirtualCode,
} from '@volar/language-core'
import { readCstChildren, readCstName, readCstValue, readTokenStart, readTokenEnd } from './QinCst'
import type { TypeScriptExtraServiceScript } from '@volar/typescript'
import { URI } from 'vscode-uri'
import type { LanguageServerMetadata } from './LanguageServerMetadata'
import { extensionWithoutDot } from './LanguageServerMetadata'
import { buildJavaSourceSymbolDts } from './QinJavaSourceSymbols'
import { parseGeneratedQinSource, probeGeneratedQinParser } from './QinGeneratedParserProbe'
import { logToFile } from './logutil'
import { javaImportVersionRanges } from './QinModuleSpecifiers'
import { LightTokenKind, scanLightTokens } from './QinTsLightSyntax'

interface IScriptSnapshot {
  getText(start: number, end: number): string
  getLength(): number
  getChangeRange(oldSnapshot: IScriptSnapshot): { span: { start: number; length: number }; newLength: number } | undefined
}

const ScriptKind = {
  Deferred: 0,
  JS: 1,
  TS: 3,
} as const

const QIN_LANGUAGE_ID = 'qin'
const QIN_MEMBER_COMPLETION_PLACEHOLDER = '__qin_member_completion__'

interface QinLoweringResult {
  code: string
  mappings: CodeMapping[]
  objectBindingOffsets?: ReadonlySet<number>
  objectClassNameOffsets?: ReadonlySet<number>
}

interface QinLoweringOptions {
  mode?: 'strict' | 'editor'
}

interface QinTextMapping {
  sourceOffset: number
  generatedOffset: number
  length: number
  generatedLength?: number
  semantic?: boolean
  structure?: boolean
}

interface QinObjectDeclarationInfo {
  body: unknown
  wrapper: unknown
  exported: boolean
  defaultExport: boolean
}

export function QinLanguagePlugin(metadata: LanguageServerMetadata): LanguagePlugin<URI> {
  const sourceExtension = extensionWithoutDot(metadata.sourceExtension)
  return {
    getLanguageId(uri) {
      if (uri.path.endsWith(`.${sourceExtension}`)) {
        return QIN_LANGUAGE_ID
      }
      return undefined
    },

    createVirtualCode(uri, languageId, snapshot) {
      if (languageId === QIN_LANGUAGE_ID) {
        return new QinVirtualCode(uri, snapshot)
      }
      return undefined
    },

    typescript: {
      extraFileExtensions: [
        {
          extension: sourceExtension,
          isMixedContent: true,
          scriptKind: ScriptKind.Deferred,
        },
      ],
      getServiceScript(root) {
        const code = root.embeddedCodes.find(item => item.id === 'qin-script' && item.languageId === 'typescript')
        if (!code) {
          return undefined
        }
        return {
          code,
          extension: metadata.serviceExtension,
          scriptKind: ScriptKind.TS,
        }
      },
      getExtraServiceScripts(fileName, root) {
        const scripts: TypeScriptExtraServiceScript[] = []
        for (const code of forEachEmbeddedCode(root)) {
          if (code.id === 'qin-script') {
            continue
          }
          if (code.languageId === 'typescript') {
            const extension = code.id === 'qin-java-symbols' ? '.d.ts' : metadata.serviceExtension
            scripts.push({
              fileName: fileName + '.' + code.id + extension,
              code,
              extension,
              scriptKind: ScriptKind.TS,
            })
          } else if (code.languageId === 'js') {
            scripts.push({
              fileName: fileName + '.' + code.id + '.js',
              code,
              extension: '.js',
              scriptKind: ScriptKind.JS,
            })
          }
        }
        return scripts
      },
    },
  }
}

export class QinVirtualCode implements VirtualCode {
  id = 'root'
  languageId = QIN_LANGUAGE_ID
  mappings: CodeMapping[]
  embeddedCodes: VirtualCode[] = []
  readonly objectBindingOffsets: ReadonlySet<number> | undefined
  readonly objectClassNameOffsets: ReadonlySet<number> | undefined

  constructor(public uri: URI, public snapshot: IScriptSnapshot) {
    const sourceCode = snapshot.getText(0, snapshot.getLength())
    const parserProbe = probeGeneratedQinParser(sourceCode, { mode: 'editor' })
    if (parserProbe.available && !parserProbe.ok) {
      logToFile('Generated Qin parser did not accept source:', JSON.stringify(parserProbe))
    }
    logToFile('[QinVirtualCode] create', JSON.stringify({
      length: sourceCode.length,
      preview: sourceCode.slice(0, 120),
      parserAvailable: parserProbe.available,
      parserOk: parserProbe.ok,
    }))
    let lowering: QinLoweringResult = createTransformErrorResult(sourceCode, 'Qin transform did not run')

    try {
      lowering = lowerQinToTypeScriptWithMappings(sourceCode, { mode: 'editor' })
    } catch (e) {
      logToFile('Qin transform failed:', e instanceof Error ? e.stack || e.message : String(e))
      lowering = createTransformErrorResult(sourceCode, formatTransformErrorMessage(e))
    }

    this.mappings = createSourceRootMappings(sourceCode)
    this.objectBindingOffsets = lowering.objectBindingOffsets
    this.objectClassNameOffsets = lowering.objectClassNameOffsets

    logToFile('[QinVirtualCode] embedded script ready', JSON.stringify({
      sourceLength: sourceCode.length,
      generatedLength: lowering.code.length,
      generatedPreview: lowering.code.slice(0, 160),
      mappingCount: lowering.mappings.length,
    }))

    this.embeddedCodes = [{
      id: 'qin-script',
      languageId: 'typescript',
      snapshot: {
        getText: (start, end) => lowering.code.substring(start, end),
        getLength: () => lowering.code.length,
        getChangeRange: () => undefined,
      },
      mappings: lowering.mappings,
      embeddedCodes: [],
    }]

    const javaSymbolDts = buildJavaSourceSymbolDts(uri, sourceCode)
    if (javaSymbolDts) {
      logToFile('[QinVirtualCode] java source symbols ready', JSON.stringify({
        uri: uri.toString(),
        generatedLength: javaSymbolDts.length,
        preview: javaSymbolDts.slice(0, 160),
      }))
      this.embeddedCodes.push({
        id: 'qin-java-symbols',
        languageId: 'typescript',
        snapshot: {
          getText: (start, end) => javaSymbolDts.substring(start, end),
          getLength: () => javaSymbolDts.length,
          getChangeRange: () => undefined,
        },
        mappings: [],
        embeddedCodes: [],
      })
    }
  }
}

export function lowerQinToTypeScript(source: string, options: QinLoweringOptions = {}): string {
  return lowerQinToTypeScriptWithMappings(source, options).code
}

export function lowerQinToTypeScriptWithMappings(
  source: string,
  options: QinLoweringOptions = {},
): QinLoweringResult {
  const sourceCode = source ?? ''
  const parsed = parseGeneratedQinSource(sourceCode, { mode: options.mode ?? 'strict' })
  if (!parsed.available) {
    return createTransformErrorResult(sourceCode, parsed.error ?? 'Java Qin parser is not available')
  }
  if ((!parsed.ok && options.mode !== 'editor') || !parsed.cst || parsed.cstName !== 'Program') {
    return createTransformErrorResult(sourceCode, parsed.error ?? 'Generated Qin parser rejected source')
  }
  return lowerProgramCstToTypeScript(sourceCode, parsed.cst, options.mode ?? 'strict')
}

function lowerProgramCstToTypeScript(source: string, cst: unknown, mode: 'strict' | 'editor'): QinLoweringResult {
  const objectDeclarations = findQinObjectDeclarations(cst)
  const recoveredEdits = mode === 'editor' ? collectRecoveredEdits(cst, source) : []
  if (objectDeclarations.length === 0) {
    return createSourceProjectionResult(source, mode, recoveredEdits)
  }

  let cursor = 0
  let generatedCursor = 0
  let generated = ''
  const mappings: QinTextMapping[] = []
  const objectBindingOffsets = new Set<number>()
  const objectClassNameOffsets = new Set<number>()
  const appendGenerated = (text: string): number => {
    const start = generatedCursor
    generated += text
    generatedCursor = generated.length
    return start
  }
  const appendMappedSource = (sourceStart: number, sourceEnd: number): void => {
    if (sourceEnd <= sourceStart) {
      return
    }
    if (mode === 'editor') {
      appendEditorProjectedMappedSource(source, sourceStart, sourceEnd, appendGenerated, mappings, recoveredEdits)
    } else {
      const generatedStart = appendGenerated(source.slice(sourceStart, sourceEnd))
      mappings.push({
        sourceOffset: sourceStart,
        generatedOffset: generatedStart,
        length: sourceEnd - sourceStart,
        generatedLength: sourceEnd - sourceStart,
      })
    }
  }
  const appendMappedGenerated = (
    text: string,
    sourceStart: number,
    sourceEnd: number,
    generatedOffsetInText = 0,
    generatedLength = sourceEnd - sourceStart,
  ): void => {
    const generatedStart = appendGenerated(text)
    if (sourceEnd > sourceStart) {
      mappings.push({
        sourceOffset: sourceStart,
        generatedOffset: generatedStart + generatedOffsetInText,
        length: sourceEnd - sourceStart,
        generatedLength,
      })
    }
  }
  for (const declaration of objectDeclarations) {
    const node = declaration.body
    const objectKeyword = findToken(node, item => readCstName(item) === 'IdentifierName' && readCstValue(item) === 'object')
    const bindingName = findBindingIdentifierName(node)
    const openBrace = findToken(node, item => readCstName(item) === 'LBrace')
    const closeBrace = findLastToken(node, item => readCstName(item) === 'RBrace')
    if (!objectKeyword || !bindingName || !openBrace || !closeBrace) {
      return createTransformErrorResult(source, 'Generated Qin CST is missing object declaration tokens')
    }

    const objectStart = readTokenStart(objectKeyword)
    const objectEnd = readTokenEnd(objectKeyword)
    const nameStart = readTokenStart(bindingName)
    const nameEnd = readTokenEnd(bindingName)
    const bodyStart = readTokenStart(openBrace)
    const bodyEnd = readTokenEnd(closeBrace)
    if (!isValidRange(objectStart, objectEnd, source.length)
      || !isValidRange(nameStart, nameEnd, source.length)
      || !isValidRange(bodyStart, bodyEnd, source.length)
      || objectStart < cursor) {
      return createTransformErrorResult(source, 'Generated Qin CST has invalid object declaration ranges')
    }

    const objectName = source.slice(nameStart, nameEnd)
    const internalName = `__QinObject_${objectName}`
    const decoratorsEnd = declaration.exported
      ? findExportTokenStart(declaration.wrapper, objectStart)
      : objectStart
    appendMappedSource(cursor, decoratorsEnd)
    const classStart = generatedCursor
    objectClassNameOffsets.add(classStart + 'class '.length)
    appendMappedGenerated(`class ${internalName}`, nameStart, nameEnd, 'class '.length, internalName.length)
    appendMappedSource(nameEnd, bodyStart)
    appendMappedSource(bodyStart, bodyEnd)
    appendGenerated('\n')
    mappings.push({
      sourceOffset: nameStart,
      generatedOffset: classStart,
      length: nameEnd - nameStart,
      generatedLength: generatedCursor - classStart,
      semantic: false,
      structure: true,
    })
    objectBindingOffsets.add(generatedCursor + 'const '.length)
    appendMappedGenerated(`const ${objectName} = new ${internalName}();\n`, nameStart, nameEnd, 'const '.length)
    if (declaration.defaultExport) {
      appendMappedGenerated(`export default ${objectName};\n`, nameStart, nameEnd, 'export default '.length)
    } else if (declaration.exported) {
      appendMappedGenerated(`export { ${objectName} };\n`, nameStart, nameEnd, 'export { '.length)
    }
    cursor = bodyEnd
  }
  appendMappedSource(cursor, source.length)
  return {
    code: generated,
    mappings: createCodeMappings(mappings),
    objectBindingOffsets,
    objectClassNameOffsets,
  }
}

function createSourceProjectionResult(
  source: string,
  mode: 'strict' | 'editor',
  recoveredEdits: { offset: number; text: string }[],
): QinLoweringResult {
  if (mode !== 'editor') {
    return {
      code: source,
      mappings: createCodeMappings([{
        sourceOffset: 0,
        generatedOffset: 0,
        length: source.length,
        generatedLength: source.length,
      }]),
    }
  }

  let generated = ''
  const mappings: QinTextMapping[] = []
  appendEditorProjectedMappedSource(
    source,
    0,
    source.length,
    text => {
      const start = generated.length
      generated += text
      return start
    },
    mappings,
    recoveredEdits,
  )
  return {
    code: generated,
    mappings: createCodeMappings(mappings),
  }
}

function appendEditorProjectedMappedSource(
  source: string,
  sourceStart: number,
  sourceEnd: number,
  appendGenerated: (text: string) => number,
  mappings: QinTextMapping[],
  recoveredEdits: { offset: number; text: string }[],
): void {
  const insertions = collectDanglingMemberAccessOffsets(source.slice(sourceStart, sourceEnd))
    .map(offset => ({ offset: sourceStart + offset, text: QIN_MEMBER_COMPLETION_PLACEHOLDER }))
  insertions.push(...recoveredEdits.filter(item => sourceStart < item.offset && item.offset <= sourceEnd
    && (item.text !== QIN_MEMBER_COMPLETION_PLACEHOLDER || !insertions.some(edit => edit.offset === item.offset))))
  insertions.sort((left, right) => left.offset - right.offset)
  if (insertions.length === 0) {
    const generatedStart = appendGenerated(source.slice(sourceStart, sourceEnd))
    mappings.push({
      sourceOffset: sourceStart,
      generatedOffset: generatedStart,
      length: sourceEnd - sourceStart,
      generatedLength: sourceEnd - sourceStart,
    })
    return
  }

  let cursor = sourceStart
  for (const insertion of insertions) {
    appendMappedSourceChunk(source, cursor, insertion.offset, appendGenerated, mappings)
    appendGenerated(insertion.text)
    cursor = insertion.offset
  }
  appendMappedSourceChunk(source, cursor, sourceEnd, appendGenerated, mappings)
}

function collectRecoveredEdits(cst: unknown, source: string): { offset: number; text: string }[] {
  const results: { offset: number; text: string }[] = []
  const closers = new Map([['RParen', ')'], ['RBracket', ']'], ['RBrace', '}']])
  walkCst(cst, node => {
    if (readCstName(node) === 'IncompleteMemberAccessProperty') {
      results.push({ offset: readTokenEnd(node), text: QIN_MEMBER_COMPLETION_PLACEHOLDER })
      return
    }
    const token = node as { virtual?: boolean; error?: boolean }
    if (!token.virtual || !token.error) return
    const text = closers.get(readCstName(node) ?? '')
    if (text) {
      const offset = readTokenStart(node)
      let before = offset - 1
      while (before >= 0 && (source[before] === ' ' || source[before] === '\t')) before--
      const afterLineBreak = before >= 0 && containsLineTerminator(source[before])
      results.push({ offset, text: afterLineBreak ? `${text}\n` : text })
    }
  })
  return results
}

function appendMappedSourceChunk(
  source: string,
  sourceStart: number,
  sourceEnd: number,
  appendGenerated: (text: string) => number,
  mappings: QinTextMapping[],
): void {
  if (sourceEnd <= sourceStart) {
    return
  }
  const generatedStart = appendGenerated(source.slice(sourceStart, sourceEnd))
  mappings.push({
    sourceOffset: sourceStart,
    generatedOffset: generatedStart,
    length: sourceEnd - sourceStart,
    generatedLength: sourceEnd - sourceStart,
  })
}

function findQinObjectDeclarations(cst: unknown): QinObjectDeclarationInfo[] {
  const found: QinObjectDeclarationInfo[] = []
  walkCstWithParents(cst, [], (node, parents) => {
    if (readCstName(node) === 'QinObjectDeclarationBody') {
      const exportDeclaration = findNearestParent(parents, 'ExportDeclaration')
      found.push({
        body: node,
        wrapper: exportDeclaration ?? node,
        exported: !!exportDeclaration,
        defaultExport: exportDeclaration ? hasDirectToken(exportDeclaration, 'Default', 'default') : false,
      })
    }
  })
  return found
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

function hasDirectToken(cst: unknown, tokenName: string, value: string): boolean {
  return readCstChildren(cst).some(child => readCstName(child) === tokenName || readCstValue(child) === value)
}

function findExportTokenStart(cst: unknown, defaultStart: number): number {
  const token = findToken(cst, item => readCstName(item) === 'Export' || readCstValue(item) === 'export')
  const start = token ? readTokenStart(token) : -1
  return start >= 0 ? start : defaultStart
}

function formatTransformErrorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error)
}

function createTransformErrorCode(message: string): string {
  return `throw new Error(${JSON.stringify(`Qin transform failed: ${message}`)});\n`
}

function createTransformErrorResult(source: string, message: string): QinLoweringResult {
  const code = createTransformErrorCode(message)
  return {
    code,
    mappings: createCodeMappings([{
      sourceOffset: 0,
      generatedOffset: 0,
      length: source.length,
      generatedLength: code.length,
    }]),
  }
}

function collectDanglingMemberAccessOffsets(source: string): number[] {
  const offsets: number[] = []
  const tokens = scanLightTokens(source)
  for (let i = 0; i < tokens.length; i++) {
    const token = tokens[i]
    if (token.kind !== LightTokenKind.Dot) continue
    const nextToken = i + 1 < tokens.length ? tokens[i + 1] : undefined
    const nextTokenStart = nextToken ? nextToken.start : source.length
    const gap = source.slice(token.end, nextTokenStart)
    if (!nextToken || containsLineTerminator(gap)) {
      offsets.push(token.end)
    }
  }
  return offsets
}

function containsLineTerminator(text: string): boolean {
  return text.includes('\n') || text.includes('\r')
}

function createCodeMappings(mappings: QinTextMapping[]): CodeMapping[] {
  return mappings.map(item => ({
    sourceOffsets: [item.sourceOffset],
    generatedOffsets: [item.generatedOffset],
    lengths: [item.length],
    generatedLengths: [item.generatedLength ?? item.length],
    data: {
      completion: true,
      format: true,
      inlayHints: true,
      navigation: true,
      semantic: item.semantic ?? true,
      structure: item.structure ?? false,
      verification: true,
    },
  }))
}

function createSourceRootMappings(source: string): CodeMapping[] {
  const length = source.length
  return [{
    sourceOffsets: [0],
    generatedOffsets: [0],
    lengths: [length],
    generatedLengths: [length],
    data: {
      structure: true,
      verification: true,
    },
  }, ...javaImportVersionRanges(source).map(range => ({
    sourceOffsets: [range.start],
    generatedOffsets: [range.start],
    lengths: [range.end - range.start],
    data: { completion: true },
  }))]
}
