export interface QinCst {
  name: string
  value?: string
  start?: number
  end?: number
  virtual?: boolean
  error?: boolean
  children?: QinCst[]
}

export function readCstChildren(node: unknown): QinCst[] {
  return (node as QinCst | undefined)?.children ?? []
}

export function readCstName(node: unknown): string | undefined {
  return (node as QinCst | undefined)?.name
}

export function readCstValue(node: unknown): string | undefined {
  return (node as QinCst | undefined)?.value
}

export function readTokenStart(node: unknown): number {
  return (node as QinCst | undefined)?.start ?? -1
}

export function readTokenEnd(node: unknown): number {
  return (node as QinCst | undefined)?.end ?? -1
}
