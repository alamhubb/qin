// sourceFile: D:\project\qkyproject\qinall\qin\packages\qin-language\generated\qin-parser-ts\com\slime\parser\consumer\SlimeTokenConsumer.ts
// moduleIndex: 92
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule92
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m22_e_com_subhuti_struct_SubhutiMatchToken = __qin_global__("__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken");
const __qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder = __qin_global__("__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder");
const __qesm_m24_e_com_subhuti_lookahead_SubhutiTokenConsumer = __qin_global__("__qesm_m24_e_com_subhuti_lookahead_SubhutiTokenConsumer");
const __qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer = __qin_global__("__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer");
const __qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer = __qin_global__("__qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer");
const com_subhuti_struct_SubhutiMatchToken = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken);
const SubhutiMatchToken = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken);
const com_subhuti_struct_SubhutiMatchToken$Builder = __qin_export_get__(__qesm_m22_e_com_subhuti_struct_SubhutiMatchToken$Builder);
const com_slime_parser_consumer_SlimeJavascriptTokenConsumer = __qin_export_get__(__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer);
const SlimeJavascriptTokenConsumer = __qin_export_get__(__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer);
const com_subhuti_lookahead_SubhutiTokenConsumer = __qin_export_get__(__qesm_m24_e_com_subhuti_lookahead_SubhutiTokenConsumer);
const SubhutiTokenConsumer = __qin_export_get__(__qesm_m24_e_com_subhuti_lookahead_SubhutiTokenConsumer);
const __qin_builtin_constructor__ = __qin_export_get__(__qesm_m1_e___qin_builtin_constructor__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __qin_java_class_info__ = __qin_export_get__(__qesm_m1_e___qin_java_class_info__);
const __qin_binary__ = __qin_export_get__(__qesm_m1_e___qin_binary__);
const __qin_instanceof__ = __qin_export_get__(__qesm_m1_e___qin_instanceof__);
const __qin_logical__ = __qin_export_get__(__qesm_m1_e___qin_logical__);
function __qin_structural_object__(value) {
  if (value == null || typeof value !== "object" || Array.isArray(value)) return false;
  return value.__qin_structural_object__ === true || value.constructor == null || value.constructor === Object;
}
class com_slime_parser_consumer_SlimeTokenConsumer extends com_slime_parser_consumer_SlimeJavascriptTokenConsumer {
  constructor(...__qin_args: any[]) {
    if (__qin_args.length === 0 && true) {
      super();
      this.__qin_constructor_com_slime_parser_consumer_SlimeTokenConsumer_0_0();
      return;
    }
    throw new Error("Unsupported Java constructor overload: SlimeTokenConsumer/" + __qin_args.length);
  }
  __qin_constructor_com_slime_parser_consumer_SlimeTokenConsumer_0_0(): void {
    null;
  }
  TSNumber(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("number");
  }
  TSString(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("string");
  }
  TSBoolean(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("boolean");
  }
  TSAny(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("any");
  }
  TSUnknown(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("unknown");
  }
  TSNever(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("never");
  }
  TSUndefined(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("undefined");
  }
  TSObject(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("object");
  }
  TSSymbol(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("symbol");
  }
  TSBigint(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("bigint");
  }
  TSInterface(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("interface");
  }
  TSType(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("type");
  }
  TSNamespace(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("namespace");
  }
  TSModule(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("module");
  }
  TSDeclare(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("declare");
  }
  TSGlobal(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("global");
  }
  TSImplements(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("implements");
  }
  TSKeyof(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("keyof");
  }
  TSReadonly(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("readonly");
  }
  TSUnique(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("unique");
  }
  TSInfer(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("infer");
  }
  TSIs(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("is");
  }
  TSAsserts(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("asserts");
  }
  TSSatisfies(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("satisfies");
  }
  TSPublic(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("public");
  }
  TSPrivate(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("private");
  }
  TSProtected(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("protected");
  }
  TSOverride(): com_subhuti_struct_SubhutiMatchToken {
    return this.consumeIdentifierValue("override");
  }
}
const SlimeTokenConsumer = com_slime_parser_consumer_SlimeTokenConsumer;

function run() {
  return null;
}

const __qinResult = run();
if (typeof globalThis !== 'undefined') {
  const __qinGlobal = globalThis as any;
  __qinGlobal.__qinResult = __qinResult;
}

const __qesm_init___qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer = __qin_export_init__(__qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer, com_slime_parser_consumer_SlimeTokenConsumer);