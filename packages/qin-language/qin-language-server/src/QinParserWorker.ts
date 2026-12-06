import { spawn } from 'node:child_process'
import { createInterface } from 'node:readline'
import { workerData, type MessagePort } from 'node:worker_threads'

interface ParseRequest {
  version: number
  mode: 'strict' | 'editor' | 'javaEntities'
  source: string
}

const { port, signal, java, jar } = workerData as {
  port: MessagePort
  signal: Int32Array
  java: string
  jar: string
}

const child = spawn(java, [
  '-XX:+UnlockExperimentalVMOptions', '-XX:-UseJVMCICompiler', '-cp', jar, 'com.qin.parser.QinParserWorkerMain',
], { windowsHide: true, stdio: ['pipe', 'pipe', 'inherit'] })

let activeVersion: number | undefined
let failure: string | undefined

port.on('message', (request: ParseRequest) => {
  activeVersion = request.version
  if (failure) {
    respond({ version: request.version, error: failure })
    return
  }
  // Base64 carries the exact UTF-16 document, including a partially typed surrogate.
  const source = Buffer.from(request.source, 'utf16le').toString('base64')
  child.stdin.write(`${request.version}\t${request.mode}\t${source}\n`)
})

createInterface({ input: child.stdout }).on('line', (line: string) => {
  if (activeVersion === undefined) return
  try {
    const reply = JSON.parse(line) as { version: number }
    if (reply.version !== activeVersion) throw new Error('Unexpected Qin parser document version')
    respond(reply)
  } catch (error) {
    fail(error instanceof Error ? error.message : String(error))
  }
})

child.on('error', error => fail(error.message))
child.stdin.on('error', error => fail(error.message))
child.on('exit', (code, reason) => fail(`Qin parser JVM exited (${reason ?? code})`))
port.on('close', () => child.stdin.end())

function fail(message: string): void {
  failure ??= message
  if (activeVersion !== undefined) respond({ version: activeVersion, error: failure })
}

function respond(reply: { version: number; error?: string }): void {
  activeVersion = undefined
  port.postMessage(reply)
  Atomics.store(signal, 0, 1)
  Atomics.notify(signal, 0)
}
