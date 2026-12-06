export class Base {
  isEof(): boolean {
    return true
  }
}

export class Probe extends Base {
  declare isEof: () => boolean

  run(): boolean {
    return this.isEof()
  }
}
