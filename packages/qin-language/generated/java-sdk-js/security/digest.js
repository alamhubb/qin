export class __QinJavaSecurityMessageDigestRuntime {
  constructor(_algorithm) {}
  static getInstance(algorithm) {
    return new __QinJavaSecurityMessageDigestRuntime(algorithm);
  }
  update(_value) {}
  digest(_value)        {
    return [];
  }
}

export const __QinJavaSecurityMessageDigest = __QinJavaSecurityMessageDigestRuntime;

export class __QinJavaUtilHexFormatRuntime {
  static of() {
    return new __QinJavaUtilHexFormatRuntime();
  }
  formatHex(_bytes)         {
    return "";
  }
}

export const __QinJavaUtilHexFormat = __QinJavaUtilHexFormatRuntime;
