import { readFile } from 'node:fs/promises'
import { homedir } from 'node:os'
import { join } from 'node:path'
import { CompletionItemKind, type CompletionList, type Range } from 'vscode-languageserver-protocol'

interface InstalledPackage {
  coordinate: string
  version: string
  classes: string[]
  local?: boolean
}

export async function completeGlobalPackageVersions(
  packageName: string,
  importedNames: string[],
  prefix: string,
  range: Range,
): Promise<CompletionList> {
  const namespace = `${packageName}.`
  const byVersion = new Map<string, InstalledPackage[]>()
  for (const entry of await readRegistry()) {
    if (!entry.version.startsWith(prefix) || !entry.classes.some(name =>
      name.startsWith(namespace) && !name.slice(namespace.length).includes('.'),
    )) continue
    const packages = byVersion.get(entry.version) ?? []
    packages.push(entry)
    byVersion.set(entry.version, packages)
  }

  const items = []
  for (const [version, packages] of byVersion) {
    const owners = new Set<InstalledPackage>()
    let available = true
    for (const name of importedNames) {
      const candidates = packages.filter(pkg => pkg.classes.includes(namespace + name))
      const local = candidates.filter(pkg => pkg.local)
      const matching = local.length > 0 ? local : candidates
      if (matching.length !== 1) {
        available = false
        break
      }
      owners.add(matching[0])
    }
    if (!available) continue
    const sources = owners.size ? [...owners] : packages
    items.push({
      label: version,
      kind: CompletionItemKind.Module,
      detail: sources.map(pkg => `${pkg.coordinate} (${pkg.local ? 'local source' : 'Maven'})`).join(', '),
      textEdit: { range, newText: version },
    })
  }
  return { isIncomplete: false, items }
}

async function readRegistry(): Promise<InstalledPackage[]> {
  const file = process.env.QIN_LSP_GLOBAL_PACKAGES || join(homedir(), '.qin', 'global.json')
  try {
    const value: unknown = JSON.parse(await readFile(file, 'utf8'))
    return Array.isArray(value) ? value.filter(isInstalledPackage) : []
  } catch {
    return []
  }
}

function isInstalledPackage(value: unknown): value is InstalledPackage {
  if (typeof value !== 'object' || value === null) return false
  const entry = value as Partial<InstalledPackage>
  return typeof entry.coordinate === 'string'
    && typeof entry.version === 'string' && /^[A-Za-z0-9][A-Za-z0-9_.+-]*$/.test(entry.version)
    && Array.isArray(entry.classes) && entry.classes.every(name => typeof name === 'string')
}
