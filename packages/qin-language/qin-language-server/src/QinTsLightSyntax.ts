/**
 * Lightweight, zero-dependency TypeScript/Qin lexical scanner & structural helper.
 * Replaces legacy TypeScript 5/6 JS Compiler API (`ts.createSourceFile` / `ts.createScanner`)
 * so `qin-language` compiles and runs natively on TypeScript 7+ (Go native) without `typescript.js`.
 */

export const enum LightTokenKind {
  EndOfFile = 0,
  Identifier = 1,
  Keyword = 2,
  StringLiteral = 3,
  NoSubstitutionTemplate = 4,
  NumericLiteral = 5,
  Dot = 6,
  Punctuation = 7,
}

export interface LightToken {
  kind: LightTokenKind
  text: string
  start: number
  end: number
  unterminated?: boolean
}

export interface LightIdentifierSpan {
  text: string
  start: number
  end: number
}

export interface LightInterfaceDecl {
  name: LightIdentifierSpan
  start: number
  end: number
  members: LightMemberDecl[]
}

export interface LightClassDecl {
  name: LightIdentifierSpan
  start: number
  end: number
  implementsNames: string[]
  members: LightMemberDecl[]
}

export interface LightMemberDecl {
  kind: 'method' | 'property' | 'constructor' | 'callSignature' | 'constructSignature'
  name: string
  start: number
  end: number
  selectionStart: number
  selectionEnd: number
}

const TS_KEYWORDS = new Set([
  'break', 'case', 'catch', 'class', 'const', 'continue', 'debugger', 'default',
  'delete', 'do', 'else', 'enum', 'export', 'extends', 'false', 'finally', 'for',
  'function', 'if', 'import', 'in', 'instanceof', 'new', 'null', 'return', 'super',
  'switch', 'this', 'throw', 'true', 'try', 'typeof', 'var', 'void', 'while', 'with',
  'yield', 'let', 'static', 'implements', 'interface', 'package', 'private',
  'protected', 'public', 'await',
])

function isIdentStart(code: number): boolean {
  return (code >= 65 && code <= 90)
    || (code >= 97 && code <= 122)
    || code === 95 || code === 36 || code >= 128
}

function isIdentPart(code: number): boolean {
  return isIdentStart(code) || (code >= 48 && code <= 57)
}

/** Tokenizes JS/TS/Qin source skipping whitespace and comments, preserving exact UTF-16 spans. */
export function scanLightTokens(source: string): LightToken[] {
  const tokens: LightToken[] = []
  const len = source.length
  let i = 0

  while (i < len) {
    const ch = source.charCodeAt(i)

    // Whitespace
    if (ch === 32 || ch === 9 || ch === 10 || ch === 13 || ch === 12 || ch === 11 || ch === 0xFEFF) {
      i++
      continue
    }

    // Comments
    if (ch === 47 && i + 1 < len) {
      const next = source.charCodeAt(i + 1)
      if (next === 47) { // //
        i += 2
        while (i < len && source.charCodeAt(i) !== 10 && source.charCodeAt(i) !== 13) i++
        continue
      }
      if (next === 42) { // /* */
        i += 2
        while (i + 1 < len && !(source.charCodeAt(i) === 42 && source.charCodeAt(i + 1) === 47)) i++
        i = i + 1 < len ? i + 2 : len
        continue
      }
    }

    // String literal ('...' or "...")
    if (ch === 39 || ch === 34) {
      const start = i
      const quote = ch
      i++
      let closed = false
      while (i < len) {
        const c = source.charCodeAt(i)
        if (c === 92) { // backslash
          i += 2
          continue
        }
        if (c === quote) {
          i++
          closed = true
          break
        }
        if (c === 10 || c === 13) break
        i++
      }
      const raw = source.slice(start, i)
      const text = closed ? raw.slice(1, -1) : raw.slice(1)
      tokens.push({ kind: LightTokenKind.StringLiteral, text, start, end: i, unterminated: !closed })
      continue
    }

    // Template literal (`...`)
    if (ch === 96) {
      const start = i
      i++
      let closed = false
      let hasExpr = false
      while (i < len) {
        const c = source.charCodeAt(i)
        if (c === 92) {
          i += 2
          continue
        }
        if (c === 36 && i + 1 < len && source.charCodeAt(i + 1) === 123) {
          hasExpr = true
          i += 2
          let depth = 1
          while (i < len && depth > 0) {
            const ec = source.charCodeAt(i)
            if (ec === 123) depth++
            else if (ec === 125) depth--
            i++
          }
          continue
        }
        if (c === 96) {
          i++
          closed = true
          break
        }
        i++
      }
      const raw = source.slice(start, i)
      const text = closed ? raw.slice(1, -1) : raw.slice(1)
      tokens.push({
        kind: hasExpr ? LightTokenKind.Punctuation : LightTokenKind.NoSubstitutionTemplate,
        text,
        start,
        end: i,
        unterminated: !closed,
      })
      continue
    }

    // Identifier / Keyword
    if (isIdentStart(ch)) {
      const start = i
      i++
      while (i < len && isIdentPart(source.charCodeAt(i))) i++
      const text = source.slice(start, i)
      tokens.push({
        kind: TS_KEYWORDS.has(text) ? LightTokenKind.Keyword : LightTokenKind.Identifier,
        text,
        start,
        end: i,
      })
      continue
    }

    // Number
    if (ch >= 48 && ch <= 57) {
      const start = i
      i++
      while (i < len && (isIdentPart(source.charCodeAt(i)) || source.charCodeAt(i) === 46)) i++
      tokens.push({ kind: LightTokenKind.NumericLiteral, text: source.slice(start, i), start, end: i })
      continue
    }

    // Dot
    if (ch === 46) {
      if (i + 2 < len && source.charCodeAt(i + 1) === 46 && source.charCodeAt(i + 2) === 46) {
        tokens.push({ kind: LightTokenKind.Punctuation, text: '...', start: i, end: i + 3 })
        i += 3
      } else {
        tokens.push({ kind: LightTokenKind.Dot, text: '.', start: i, end: i + 1 })
        i++
      }
      continue
    }

    // Single-char punctuation
    tokens.push({ kind: LightTokenKind.Punctuation, text: source[i], start: i, end: i + 1 })
    i++
  }

  return tokens
}

/** Finds matching closing delimiter index (e.g. `{` -> `}`), or tokens.length - 1 if unterminated. */
export function findMatchingClose(tokens: LightToken[], openIdx: number, openText: string, closeText: string): number {
  let depth = 0
  for (let i = openIdx; i < tokens.length; i++) {
    if (tokens[i].text === openText) depth++
    else if (tokens[i].text === closeText) {
      depth--
      if (depth === 0) return i
    }
  }
  return Math.max(openIdx, tokens.length - 1)
}

/** Collects all top-level and nested interface and class declarations with implements lists. */
export function collectClassesAndInterfaces(source: string): {
  interfaces: LightInterfaceDecl[]
  classes: LightClassDecl[]
} {
  const tokens = scanLightTokens(source)
  const interfaces: LightInterfaceDecl[] = []
  const classes: LightClassDecl[] = []

  for (let i = 0; i < tokens.length; i++) {
    const tok = tokens[i]
    if (tok.text === 'interface' && i + 1 < tokens.length && tokens[i + 1].kind === LightTokenKind.Identifier) {
      const nameTok = tokens[i + 1]
      let braceIdx = i + 2
      while (braceIdx < tokens.length && tokens[braceIdx].text !== '{' && tokens[braceIdx].text !== ';') braceIdx++
      if (braceIdx < tokens.length && tokens[braceIdx].text === '{') {
        const closeIdx = findMatchingClose(tokens, braceIdx, '{', '}')
        interfaces.push({
          name: { text: nameTok.text, start: nameTok.start, end: nameTok.end },
          start: tok.start,
          end: tokens[closeIdx].end,
          members: collectBodyMembers(tokens, braceIdx + 1, closeIdx, true),
        })
      }
    } else if (tok.text === 'class' && i + 1 < tokens.length && tokens[i + 1].kind === LightTokenKind.Identifier) {
      const nameTok = tokens[i + 1]
      const implementsNames: string[] = []
      let j = i + 2
      let inImplements = false
      let angleDepth = 0
      while (j < tokens.length && tokens[j].text !== '{') {
        const t = tokens[j].text
        if (t === '<') angleDepth++
        else if (t === '>' && angleDepth > 0) angleDepth--
        else if (angleDepth === 0) {
          if (t === 'implements') inImplements = true
          else if (t === 'extends') inImplements = false
          else if (inImplements && tokens[j].kind === LightTokenKind.Identifier) {
            let full = tokens[j].text
            while (j + 2 < tokens.length && tokens[j + 1].text === '.' && tokens[j + 2].kind === LightTokenKind.Identifier) {
              full += '.' + tokens[j + 2].text
              j += 2
            }
            implementsNames.push(full)
          }
        }
        j++
      }
      if (j < tokens.length && tokens[j].text === '{') {
        const closeIdx = findMatchingClose(tokens, j, '{', '}')
        classes.push({
          name: { text: nameTok.text, start: nameTok.start, end: nameTok.end },
          start: tok.start,
          end: tokens[closeIdx].end,
          implementsNames,
          members: collectBodyMembers(tokens, j + 1, closeIdx, false),
        })
      }
    }
  }

  return { interfaces, classes }
}

const MEMBER_MODIFIERS = new Set([
  'public', 'private', 'protected', 'readonly', 'static', 'abstract', 'override', 'async', 'declare', 'get', 'set',
])

function collectBodyMembers(tokens: LightToken[], startIdx: number, endIdx: number, isInterface: boolean): LightMemberDecl[] {
  const members: LightMemberDecl[] = []
  let i = startIdx
  while (i < endIdx) {
    // Skip decorators
    while (i < endIdx && tokens[i].text === '@') {
      i++
      if (i < endIdx) i++
      if (i < endIdx && tokens[i].text === '(') i = findMatchingClose(tokens, i, '(', ')') + 1
    }
    const memberStartIdx = i
    while (i < endIdx && MEMBER_MODIFIERS.has(tokens[i].text)) i++
    if (i >= endIdx) break

    const tok = tokens[i]
    if (tok.text === ';') { i++; continue }
    if (tok.text === '(') {
      const closeParen = findMatchingClose(tokens, i, '(', ')')
      const endPos = skipMemberTail(tokens, closeParen + 1, endIdx)
      members.push({
        kind: 'callSignature',
        name: '()',
        start: tokens[memberStartIdx].start,
        end: tokens[Math.min(endPos, endIdx - 1)].end,
        selectionStart: tok.start,
        selectionEnd: tokens[Math.min(closeParen, endIdx - 1)].end,
      })
      i = endPos + 1
      continue
    }
    if (tok.text === 'new' && i + 1 < endIdx && (tokens[i + 1].text === '(' || tokens[i + 1].text === '<')) {
      const endPos = skipMemberTail(tokens, i + 1, endIdx)
      members.push({
        kind: 'constructSignature',
        name: 'new()',
        start: tokens[memberStartIdx].start,
        end: tokens[Math.min(endPos, endIdx - 1)].end,
        selectionStart: tok.start,
        selectionEnd: tok.end,
      })
      i = endPos + 1
      continue
    }

    if (tok.kind === LightTokenKind.Identifier || tok.kind === LightTokenKind.Keyword
        || tok.kind === LightTokenKind.StringLiteral || tok.kind === LightTokenKind.NumericLiteral) {
      const nameTok = tok
      let next = i + 1
      if (next < endIdx && (tokens[next].text === '?' || tokens[next].text === '!')) next++
      let isMethod = false
      if (next < endIdx && (tokens[next].text === '(' || tokens[next].text === '<')) {
        isMethod = true
      }
      const endPos = skipMemberTail(tokens, next, endIdx)
      const kind: LightMemberDecl['kind'] = nameTok.text === 'constructor'
        ? 'constructor'
        : isMethod ? 'method' : 'property'
      members.push({
        kind,
        name: nameTok.text,
        start: tokens[memberStartIdx].start,
        end: tokens[Math.min(endPos, endIdx - 1)].end,
        selectionStart: nameTok.start,
        selectionEnd: nameTok.end,
      })
      i = endPos + 1
      continue
    }

    i++
  }
  void isInterface
  return members
}

function skipMemberTail(tokens: LightToken[], startIdx: number, endIdx: number): number {
  let i = startIdx
  let paren = 0
  let bracket = 0
  let angle = 0
  while (i < endIdx) {
    const t = tokens[i].text
    if (t === '(') paren++
    else if (t === ')' && paren > 0) paren--
    else if (t === '[') bracket++
    else if (t === ']' && bracket > 0) bracket--
    else if (t === '<') angle++
    else if (t === '>' && angle > 0) angle--
    else if (paren === 0 && bracket === 0) {
      if (t === '{') {
        const close = findMatchingClose(tokens, i, '{', '}')
        return Math.min(close, endIdx - 1)
      }
      if (t === ';') return i
    }
    i++
  }
  return Math.max(startIdx, endIdx - 1)
}
