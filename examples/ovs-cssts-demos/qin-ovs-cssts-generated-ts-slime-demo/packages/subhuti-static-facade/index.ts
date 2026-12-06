import { com_subhuti_parser_SubhutiParser } from "@qin/generated-qin-parser-ts/com/subhuti/parser/SubhutiParser.ts"
import { com_subhuti_struct_SubhutiCst } from "@qin/generated-qin-parser-ts/SubhutiCst"
import { com_subhuti_struct_SubhutiSourceLocation } from "@qin/generated-qin-parser-ts/SubhutiSourceLocation"
import { com_subhuti_struct_SubhutiPosition } from "@qin/generated-qin-parser-ts/SubhutiPosition"
import { com_subhuti_struct_SubhutiCreateToken } from "@qin/generated-qin-parser-ts/com/subhuti/struct/SubhutiCreateToken.ts"
import { com_subhuti_struct_SubhutiMatchToken } from "@qin/generated-qin-parser-ts/com/subhuti/struct/SubhutiMatchToken.ts"
import { com_subhuti_struct_LexerMode } from "@qin/generated-qin-parser-ts/com/subhuti/struct/LexerMode.ts"
import { com_subhuti_lookahead_SubhutiTokenConsumer } from "@qin/generated-qin-parser-ts/com/subhuti/lookahead/SubhutiTokenConsumer.ts"
import { com_subhuti_cache_SubhutiPackratCache } from "@qin/generated-qin-parser-ts/com/subhuti/cache/SubhutiPackratCache.ts"

export const Subhuti = (target: any): any => target
export const SubhutiRule = (target: any, _propertyKey: string, descriptor: any): any => descriptor

export const SubhutiParser = com_subhuti_parser_SubhutiParser
export const SubhutiCst = com_subhuti_struct_SubhutiCst
export const SubhutiSourceLocation = com_subhuti_struct_SubhutiSourceLocation
export const SubhutiPosition = com_subhuti_struct_SubhutiPosition
export const SubhutiCreateToken = com_subhuti_struct_SubhutiCreateToken
export const SubhutiMatchToken = com_subhuti_struct_SubhutiMatchToken
export const SubhutiTokenConsumer = com_subhuti_lookahead_SubhutiTokenConsumer
export const SubhutiPackratCache = com_subhuti_cache_SubhutiPackratCache
export const LexerMode = com_subhuti_struct_LexerMode

export type SubhutiCst = com_subhuti_struct_SubhutiCst
export type SubhutiSourceLocation = com_subhuti_struct_SubhutiSourceLocation
export type SubhutiPosition = com_subhuti_struct_SubhutiPosition
export type SubhutiCreateToken = com_subhuti_struct_SubhutiCreateToken
export type SubhutiMatchToken = com_subhuti_struct_SubhutiMatchToken
export type SubhutiTokenConsumer<T = any> = com_subhuti_lookahead_SubhutiTokenConsumer
export type SubhutiPackratCache = com_subhuti_cache_SubhutiPackratCache
export type SubhutiParserOr = { alt: () => void }
export type LexerMode = com_subhuti_struct_LexerMode

export function createMode(name: string): com_subhuti_struct_LexerMode {
  return com_subhuti_struct_LexerMode.create(name)
}

export function createRegToken(name: string, pattern: string): com_subhuti_struct_SubhutiCreateToken {
  return com_subhuti_struct_SubhutiCreateToken.createRegToken(name, pattern)
}

export function createKeywordToken(name: string, keyword: string): com_subhuti_struct_SubhutiCreateToken {
  return com_subhuti_struct_SubhutiCreateToken.createKeywordToken(name, keyword)
}

export function createValueRegToken(
  name: string,
  pattern: string,
  value: string,
  skip: boolean = false,
  lookahead: any = null,
  contextConstraint: any = null
): com_subhuti_struct_SubhutiCreateToken {
  return com_subhuti_struct_SubhutiCreateToken.createValueRegToken(name, pattern, value, skip, lookahead, contextConstraint)
}

export function createEmptyValueRegToken(
  name: string,
  pattern: string,
  mode: com_subhuti_struct_LexerMode | null = null
): com_subhuti_struct_SubhutiCreateToken {
  return com_subhuti_struct_SubhutiCreateToken.createEmptyValueRegToken(name, pattern, mode)
}
