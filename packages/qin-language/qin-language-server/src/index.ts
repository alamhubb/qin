import fs from 'node:fs'
import path from 'node:path'
import {
  createConnection,
  createServer,
  createSimpleProject,
  createTypeScriptProject,
  loadTsdkByPath,
} from '@volar/language-server/node'
import type { LanguageServicePlugin } from '@volar/language-service'
import { create as createTypeScriptServices } from 'volar-service-typescript'
import { QinLanguagePlugin } from './QinLanguagePlugin'
import { closeQinParserWorker } from './QinGeneratedParserProbe'
import { QinLanguageServicePlugin, provideSourceImplementations } from './QinLanguageServicePlugin'
import { javaImportVersionRanges } from './QinModuleSpecifiers'
import { withQinObjectSemanticTokens } from './QinObjectSemanticTokens'
import { withQinIdeaNativeMethodNavigation } from './QinIdeaNativeMethodNavigation'
import { extensionWithoutDot, resolveLanguageServerMetadata } from './LanguageServerMetadata'
import { logToFile } from './logutil'
import { URI } from 'vscode-uri'

const QIN_IDENTIFIER_COMPLETION_TRIGGER_CHARACTERS = [
  ...'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_$',
]

logToFile('=== Qin Language Server Starting ===')
logToFile('Process ID: ' + process.pid)
logToFile('Node version: ' + process.version)
logToFile('Current directory: ' + process.cwd())

const connection = createConnection()
const server = createServer(connection)

connection.listen()

connection.onInitialize((params) => {
  logToFile('=== onInitialize ===')
  logToFile('Client info: ' + JSON.stringify(params.clientInfo))
  logToFile('Root URI: ' + params.rootUri)
  logToFile('Workspace folders: ' + JSON.stringify(params.workspaceFolders))
  logToFile('Initialization options: ' + JSON.stringify(params.initializationOptions))

  const tsdkPath = params.initializationOptions?.typescript?.tsdk ?? process.env.QIN_LSP_TYPESCRIPT_TSDK
  const hasLegacyTsSdk = Boolean(tsdkPath && fs.existsSync(path.join(tsdkPath, 'typescript.js')))
  // POLICY: Default is ALWAYS TypeScript 7 Native Mode (Mode 1).
  // NEVER silently fall back to Mode 2 (Legacy Volar + typescript.js).
  // Switching to Mode 2 requires explicit user notice and two consecutive explicit confirmations.
  const legacyVolarExplicitlyConfirmed = process.env.QIN_LSP_LEGACY_VOLAR_CONFIRMED_TWICE === '1'
    && params.initializationOptions?.qin?.legacyVolarConfirmedTwice === true
  const languageServerMetadata = resolveLanguageServerMetadata(params.initializationOptions)
  const sourceExtension = extensionWithoutDot(languageServerMetadata.sourceExtension)
  const ideaNativeMethodNavigation = params.initializationOptions?.qin?.ideaNativeMethodNavigation === true
  logToFile('Language server metadata: ' + JSON.stringify(languageServerMetadata))

  const languagePlugins = [QinLanguagePlugin(languageServerMetadata)]
  let project: ReturnType<typeof createSimpleProject> | ReturnType<typeof createTypeScriptProject>
  let languageServicePlugins: LanguageServicePlugin[]
  if (legacyVolarExplicitlyConfirmed && hasLegacyTsSdk && tsdkPath) {
    logToFile('WARNING: Running in explicitly double-confirmed Mode 2 (Legacy Volar + typescript.js)')
    const tsdk = loadTsdkByPath(tsdkPath, params.locale)
    languageServicePlugins = [
      QinLanguageServicePlugin,
      ...withTypeScriptDeclarationProvider(withoutTypeScriptDocumentSymbols(createTypeScriptServices(tsdk.typescript, {
        disableAutoImportCache: true,
        isValidationEnabled(document) {
          return document.languageId !== 'qin' && !isQinDocumentUri(document.uri, sourceExtension)
        },
      })))
        .map(plugin => ideaNativeMethodNavigation ? withQinIdeaNativeMethodNavigation(plugin) : plugin)
        .map(withQinObjectSemanticTokens)
        .map(plugin => withQinSourceImplementationProvider(plugin, sourceExtension))
        .map(withoutTypeScriptJavaVersionCompletion)
        .map(withCompletionLogging),
    ]
    project = createTypeScriptProject(
      tsdk.typescript,
      tsdk.diagnosticMessages,
      () => ({
        languagePlugins,
      })
    )
  } else {
    if (hasLegacyTsSdk) {
      logToFile('Legacy typescript.js detected at tsdkPath, but Mode 1 (TypeScript 7 Native Mode) is enforced by default; Mode 2 requires explicit double confirmation.')
    }
    logToFile('Running in Mode 1: TypeScript 7 Native Mode (default; pair with tsgo contentMappers / QinContentMapperMain)')
    languageServicePlugins = [
      QinLanguageServicePlugin,
    ].map(plugin => withQinSourceImplementationProvider(plugin, sourceExtension))
      .map(withCompletionLogging)
    project = createSimpleProject(languagePlugins)
  }

  const result = withQinCompletionTriggerCharacters(server.initialize(params, project, [...languageServicePlugins]))
  logToFile('=== Qin Language Server Initialized ===')
  return result
})

connection.onInitialized(() => {
  server.initialized()
})

connection.onShutdown(() => {
  closeQinParserWorker()
  server.shutdown()
})

process.on('uncaughtException', (error) => {
  logToFile('Uncaught exception:', error.stack || error.message)
})

process.on('unhandledRejection', (reason) => {
  logToFile('Unhandled rejection:', String(reason))
})

function isQinDocumentUri(uri: string, sourceExtension: string): boolean {
  const lowerUri = uri.toLowerCase()
  return lowerUri.endsWith(`.${sourceExtension}`)
    || lowerUri.includes(`.${sourceExtension}.`)
    || lowerUri.includes(`.${sourceExtension}%`)
    || lowerUri.includes(`%2e${sourceExtension}`)
    || lowerUri.includes(`%252e${sourceExtension}`)
}

function withQinCompletionTriggerCharacters<T extends { capabilities?: { completionProvider?: { triggerCharacters?: string[] } } }>(result: T): T {
  const completionProvider = result.capabilities?.completionProvider
  if (!completionProvider) {
    return result
  }
  completionProvider.triggerCharacters = [
    ...new Set([
      ...(completionProvider.triggerCharacters ?? []),
      ...QIN_IDENTIFIER_COMPLETION_TRIGGER_CHARACTERS,
    ]),
  ]
  logToFile('Completion trigger characters:', JSON.stringify(completionProvider.triggerCharacters))
  return result
}

function withoutTypeScriptDocumentSymbols(plugins: LanguageServicePlugin[]): LanguageServicePlugin[] {
  return plugins.map(plugin => {
    if (plugin.name !== 'typescript-syntactic') {
      return plugin
    }
    return {
      ...plugin,
      capabilities: {
        ...plugin.capabilities,
        documentSymbolProvider: false,
      },
      create(context) {
        const service = plugin.create(context)
        return {
          ...service,
          provideDocumentSymbols: undefined,
        }
      },
    }
  })
}

function withTypeScriptDeclarationProvider(plugins: LanguageServicePlugin[]): LanguageServicePlugin[] {
  return plugins.map(plugin => {
    if (!plugin.capabilities.definitionProvider || plugin.capabilities.declarationProvider) {
      return plugin
    }
    return {
      ...plugin,
      capabilities: {
        ...plugin.capabilities,
        declarationProvider: true,
      },
      create(context) {
        const service = plugin.create(context)
        return {
          ...service,
          provideDeclaration: service.provideDefinition,
        }
      },
    }
  })
}

function withQinSourceImplementationProvider(plugin: LanguageServicePlugin, sourceExtension: string): LanguageServicePlugin {
  return {
    ...plugin,
    capabilities: {
      ...plugin.capabilities,
      implementationProvider: true,
    },
    create(context) {
      const service = plugin.create(context)
      return {
        ...service,
        async provideImplementation(document, position, token) {
          const sourceUri = context.decodeEmbeddedDocumentUri?.(URI.parse(document.uri))?.[0].toString() ?? document.uri
          const extra = sourceUri !== document.uri
              || document.languageId === 'qin'
              || isQinDocumentUri(document.uri, sourceExtension)
            ? provideSourceImplementations(document, position, sourceUri)
            : []
          const original = await service.provideImplementation?.(document, position, token) ?? []
          return [
            ...extra,
            ...original,
          ]
        },
      }
    },
  }
}

function withoutTypeScriptJavaVersionCompletion(plugin: LanguageServicePlugin): LanguageServicePlugin {
  return {
    ...plugin,
    create(context) {
      const service = plugin.create(context)
      const complete = service.provideCompletionItems
      if (!complete) return service
      return {
        ...service,
        provideCompletionItems(document, position, completionContext, token) {
          if (context.decodeEmbeddedDocumentUri?.(URI.parse(document.uri))?.[1] === 'qin-script') {
            const offset = document.offsetAt(position)
            if (javaImportVersionRanges(document.getText()).some(range => range.start <= offset && offset <= range.end)) {
              return
            }
          }
          return complete(document, position, completionContext, token)
        },
      }
    },
  }
}

function withCompletionLogging(plugin: LanguageServicePlugin): LanguageServicePlugin {
  return {
    ...plugin,
    create(context) {
      const service = plugin.create(context)
      if (!service.provideCompletionItems) {
        return service
      }
      return {
        ...service,
        async provideCompletionItems(document, position, completionContext, token) {
          logToFile('[Completion] request', JSON.stringify({
            plugin: plugin.name,
            uri: document.uri,
            languageId: document.languageId,
            position,
            triggerKind: completionContext?.triggerKind,
            triggerCharacter: completionContext?.triggerCharacter,
          }))
          const result = await service.provideCompletionItems!(document, position, completionContext, token)
          const labels = Array.isArray(result?.items)
            ? result.items.slice(0, 20).map(item => item.label)
            : []
          logToFile('[Completion] response', JSON.stringify({
            plugin: plugin.name,
            uri: document.uri,
            position,
            itemCount: result?.items?.length ?? 0,
            labels,
          }))
          return result
        },
      }
    },
  }
}
