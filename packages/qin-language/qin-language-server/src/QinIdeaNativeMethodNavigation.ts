import type { LanguageServicePlugin } from '@volar/language-service'
import type { Provide } from 'volar-service-typescript'
import { URI } from 'vscode-uri'
import { collectClassesAndInterfaces } from './QinTsLightSyntax'

export function withQinIdeaNativeMethodNavigation(plugin: LanguageServicePlugin): LanguageServicePlugin {
  return {
    ...plugin,
    create(context) {
      const service = plugin.create(context)
      const filter = (provide: typeof service.provideDefinition): typeof service.provideDefinition => {
        if (!provide) return undefined
        return async (document, position, token) => {
          const definitions = await provide(document, position, token)
          const uri = URI.parse(document.uri)
          if (!definitions?.length || context.decodeEmbeddedDocumentUri(uri)?.[1] !== 'qin-script') {
            return definitions
          }
          const offset = document.offsetAt(position)
          const isSelf = (link: (typeof definitions)[number]) => link.targetUri === document.uri
            && document.offsetAt(link.targetSelectionRange.start) <= offset
            && offset < document.offsetAt(link.targetSelectionRange.end)
          if (!definitions.some(isSelf)) return definitions

          const file = context.inject<Provide, 'typescript/documentFileName'>('typescript/documentFileName', uri)
          const tsService = context.inject<Provide, 'typescript/languageService'>('typescript/languageService')
          const sourceText = file && tsService?.getProgram()?.getSourceFile(file)?.getText?.()
          if (!sourceText || !isClassMethodNameAt(sourceText, offset)) return definitions

          // IDEA turns a definition at the caret into an LSP-only usages target.
          // Native Qin PSI already owns references to this method.
          return definitions.filter(link => !isSelf(link))
        }
      }
      return {
        ...service,
        provideDefinition: filter(service.provideDefinition),
        provideDeclaration: filter(service.provideDeclaration),
      }
    },
  }
}

function isClassMethodNameAt(source: string, offset: number): boolean {
  const { classes } = collectClassesAndInterfaces(source)
  for (const cls of classes) {
    if (offset < cls.start || offset >= cls.end) continue
    return cls.members.some(member => member.kind === 'method'
      && member.selectionStart <= offset && offset < member.selectionEnd)
  }
  return false
}
