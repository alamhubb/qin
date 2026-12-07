import type { LanguageServicePlugin } from '@volar/language-service'
import type { Provide } from 'volar-service-typescript'
import { URI } from 'vscode-uri'
import { QinVirtualCode } from './QinLanguagePlugin'
import { collectClassesAndInterfaces } from './QinTsLightSyntax'

const qinNativeMember = 'qinNativeMember'

export function withQinObjectSemanticTokens(plugin: LanguageServicePlugin): LanguageServicePlugin {
  const provider = plugin.capabilities.semanticTokensProvider
  if (!provider) {
    return plugin
  }
  return {
    ...plugin,
    capabilities: {
      ...plugin.capabilities,
      semanticTokensProvider: {
        ...provider,
        legend: {
          ...provider.legend,
          tokenModifiers: [...provider.legend.tokenModifiers, qinNativeMember],
        },
      },
    },
    create(context) {
      const service = plugin.create(context)
      const provideTokens = service.provideDocumentSemanticTokens
      if (!provideTokens) {
        return service
      }
      return {
        ...service,
        async provideDocumentSemanticTokens(document, range, legend, cancellationToken) {
          const tokens = await provideTokens(document, range, legend, cancellationToken)
          const documentUri = URI.parse(document.uri)
          const [sourceUri, codeId] = context.decodeEmbeddedDocumentUri(documentUri) ?? []
          if (!tokens?.length || !sourceUri || codeId !== 'qin-script') {
            return tokens
          }
          const tsService = context.inject<Provide, 'typescript/languageService'>('typescript/languageService')
          const file = context.inject<Provide, 'typescript/documentFileName'>('typescript/documentFileName', documentUri)
          const variable = legend.tokenTypes.indexOf('variable')
          const object = legend.tokenTypes.indexOf('class')
          if (!tsService || !file) {
            return tokens
          }
          const local = legend.tokenModifiers.indexOf('local')
          const localMask = local < 0 ? 0 : 1 << local
          const library = legend.tokenModifiers.indexOf('defaultLibrary')
          const libraryMask = library < 0 ? 0 : 1 << library
          const memberIndex = legend.tokenModifiers.indexOf(qinNativeMember)
          const memberMask = memberIndex < 0 ? 0 : 1 << memberIndex
          const program = tsService.getProgram()
          const generatedOwners = new Map<string, {
            bindingOffsets?: ReadonlySet<number>
            memberOffsets?: ReadonlySet<number>
            java: boolean
          }>()
          const ownerOf = (fileName: string) => {
            let owner = generatedOwners.get(fileName)
            if (!owner) {
              const definitionUri = context.inject<Provide, 'typescript/documentUri'>('typescript/documentUri', fileName)
              const [definitionSource, codeId] = definitionUri ? context.decodeEmbeddedDocumentUri(definitionUri) ?? [] : []
              const root = definitionSource && context.language.scripts.get(definitionSource)?.generated?.root
              const qinCode = root instanceof QinVirtualCode ? root : undefined
              const sourceText = program?.getSourceFile(fileName)?.getText?.()
              owner = {
                bindingOffsets: qinCode?.objectBindingOffsets,
                memberOffsets: objectMemberOffsets(sourceText, qinCode?.objectClassNameOffsets),
                java: codeId === 'qin-java-symbols',
              }
              generatedOwners.set(fileName, owner)
            }
            return owner
          }
          return tokens.map(token => {
            const topLevelVariable = token[3] === variable && object >= 0 && (token[4] & localMask) === 0
            const kind = legend.tokenTypes[token[3]]
            const member = memberMask !== 0 && (kind === 'property' || kind === 'method')
            if ((!topLevelVariable && !member) || (token[4] & libraryMask) !== 0) {
              return token
            }
            const offset = document.offsetAt({ line: token[0], character: token[1] })
            const definitions = tsService.getDefinitionAtPosition(file, offset)
            const native = definitions?.some(({ fileName, textSpan }: { fileName: string; textSpan: { start: number } }) => {
              const owner = ownerOf(fileName)
              return topLevelVariable
                ? owner.bindingOffsets?.has(textSpan.start)
                : owner.java || owner.memberOffsets?.has(textSpan.start)
            })
            if (!native) {
              return token
            }
            return topLevelVariable
              ? [token[0], token[1], token[2], object, token[4]]
              : [token[0], token[1], token[2], token[3], token[4] | memberMask]
          })
        },
      }
    },
  }
}

function objectMemberOffsets(source: string | undefined, objects: ReadonlySet<number> | undefined): ReadonlySet<number> | undefined {
  if (!source || !objects?.size) {
    return undefined
  }
  const members = new Set<number>()
  const { classes } = collectClassesAndInterfaces(source)
  for (const cls of classes) {
    if (objects.has(cls.name.start)) {
      for (const member of cls.members) {
        members.add(member.selectionStart)
      }
    }
  }
  return members
}
