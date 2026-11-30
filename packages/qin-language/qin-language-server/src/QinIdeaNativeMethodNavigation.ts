import type { LanguageServicePlugin } from '@volar/language-service'
import type { Provide } from 'volar-service-typescript'
import ts from 'typescript'
import { URI } from 'vscode-uri'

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
          const source = file && tsService?.getProgram()?.getSourceFile(file)
          if (!source || !isClassMethodNameAt(source, offset)) return definitions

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

function isClassMethodNameAt(source: ts.SourceFile, offset: number): boolean {
  for (const statement of source.statements) {
    if (!ts.isClassDeclaration(statement) || !statement.name
      || offset < statement.getStart(source) || offset >= statement.end) continue
    return statement.members.some(member => ts.isMethodDeclaration(member) && ts.isIdentifier(member.name)
      && member.body && !member.typeParameters && !member.questionToken
      && member.name.getStart(source) <= offset && offset < member.name.end)
  }
  return false
}
