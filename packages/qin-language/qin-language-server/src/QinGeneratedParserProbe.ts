import { existsSync } from 'node:fs'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'
import { MessageChannel, receiveMessageOnPort, Worker, type MessagePort } from 'node:worker_threads'
import { TextDocument } from 'vscode-languageserver-textdocument'
import type { QinCst } from './QinCst'

type ParseMode = 'strict' | 'editor'
export type QinJavaEntities = Record<string, Record<string, Record<string, string>>>

export interface QinGeneratedParserProbeResult {
  available: boolean
  ok: boolean
  cstName?: string
  error?: string
  diagnostics?: QinGeneratedParserDiagnostic[]
}

interface QinParseResult extends QinGeneratedParserProbeResult {
  cst?: QinCst
}

interface QinGeneratedParserDiagnostic {
  message: string
  line: number
  column: number
  offset: number
  length: number
  expected?: string
}

interface WireReply {
  version: number
  ok?: boolean
  cst?: QinCst
  error?: string
  diagnostics?: { message: string; offset: number; length: number; expected?: string }[]
  javaEntities?: QinJavaEntities
}

let worker: { thread: Worker; port: MessagePort; signal: Int32Array } | undefined
let version = 0
const lastParse = new Map<ParseMode, { source: string; result: QinParseResult }>()

export function probeGeneratedQinParser(source: string, options: { mode?: ParseMode } = {}): QinGeneratedParserProbeResult {
  const { cst: _cst, ...result } = parseGeneratedQinSource(source, options)
  return result
}

export function parseGeneratedQinSource(source: string, { mode = 'strict' }: { mode?: ParseMode } = {}): QinParseResult {
  const cached = lastParse.get(mode)
  if (cached?.source === source) return cached.result

  try {
    const reply = requestWorker(mode, source)
    if (reply.error) return { available: true, ok: false, error: reply.error }

    const document = TextDocument.create('', 'qin', reply.version, source)
    const diagnostics = reply.diagnostics?.map(diagnostic => {
      const { line, character } = document.positionAt(diagnostic.offset)
      return { ...diagnostic, line, column: character }
    })
    const result = {
      available: true,
      ok: reply.ok === true,
      cstName: reply.cst?.name,
      cst: reply.cst,
      diagnostics,
    }
    lastParse.set(mode, { source, result })
    return result
  } catch (error) {
    closeQinParserWorker()
    return { available: false, ok: false, error: error instanceof Error ? error.message : String(error) }
  }
}

export function readJavaEntities(sourceRoot: string): QinJavaEntities {
  const reply = requestWorker('javaEntities', sourceRoot)
  if (reply.error || !reply.javaEntities) throw new Error(reply.error ?? 'Qin worker did not return entity symbols')
  return reply.javaEntities
}

function requestWorker(mode: ParseMode | 'javaEntities', source: string): WireReply {
  const { port, signal } = worker ??= startWorker()
  const requestVersion = ++version
  Atomics.store(signal, 0, 0)
  port.postMessage({ version: requestVersion, mode, source })
  // Volar resolves script snapshots synchronously, including transitive imports from disk.
  // The worker owns the JVM and its I/O so the same process serves successive snapshots.
  if (Atomics.wait(signal, 0, 0, 15_000) === 'timed-out') {
    closeQinParserWorker()
    throw new Error('Qin parser JVM did not respond')
  }
  const reply = receiveMessageOnPort(port)?.message as WireReply | undefined
  if (reply?.version === requestVersion) return reply
  closeQinParserWorker()
  throw new Error('Qin parser returned a stale document snapshot')
}

export function closeQinParserWorker(): void {
  if (!worker) return
  worker.port.close()
  void worker.thread.terminate()
  worker = undefined
  lastParse.clear()
}

function startWorker() {
  const sourceWorker = new URL('./QinParserWorker.ts', import.meta.url)
  const fromSource = existsSync(sourceWorker)
  const workerUrl = fromSource ? sourceWorker : new URL('./qin-parser-worker.cjs', import.meta.url)
  const jar = process.env.QIN_LSP_PARSER_JAR ?? fileURLToPath(new URL(
    fromSource ? '../../../qin-parser/build/qin-parser.jar' : '../../qin-parser/build/qin-parser.jar',
    import.meta.url,
  ))
  if (!existsSync(jar)) throw new Error(`Qin Java parser JAR is missing at ${jar}. Build qin-parser first.`)
  const java = process.env.QIN_LSP_JAVA ?? (process.env.JAVA_HOME
    ? join(process.env.JAVA_HOME, 'bin', process.platform === 'win32' ? 'java.exe' : 'java')
    : 'java')
  const signal = new Int32Array(new SharedArrayBuffer(Int32Array.BYTES_PER_ELEMENT))
  const { port1, port2 } = new MessageChannel()
  const thread = new Worker(workerUrl, {
    execArgv: [],
    workerData: { port: port2, signal, java, jar },
    transferList: [port2],
  })
  thread.on('error', () => {
    if (worker?.thread === thread) closeQinParserWorker()
  })
  thread.unref()
  port1.unref()
  return { thread, port: port1, signal }
}
