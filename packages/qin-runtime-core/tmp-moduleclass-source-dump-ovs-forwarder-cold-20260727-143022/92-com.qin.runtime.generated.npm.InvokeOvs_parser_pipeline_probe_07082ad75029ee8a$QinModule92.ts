// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\generated-qin-parser-ts\com\slime\parser\consumer\SlimeTokenConsumer.ts
// moduleIndex: 92
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule92
const __qesm_m1_e___qin_java_class_info__ = __qin_global__("__qesm_m1_e___qin_java_class_info__");
const __qesm_m1_e___qin_instanceof__ = __qin_global__("__qesm_m1_e___qin_instanceof__");
const __qesm_m1_e___qin_binary__ = __qin_global__("__qesm_m1_e___qin_binary__");
const __qesm_m1_e___qin_logical__ = __qin_global__("__qesm_m1_e___qin_logical__");
const __qesm_m1_e___qin_builtin_constructor__ = __qin_global__("__qesm_m1_e___qin_builtin_constructor__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m25_e_com_subhuti_struct_SubhutiMatchToken = __qin_global__("__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken");
const __qesm_m25_e_com_subhuti_struct_SubhutiMatchToken$Builder = __qin_global__("__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken$Builder");
const __qesm_m27_e_com_subhuti_lookahead_SubhutiTokenConsumer = __qin_global__("__qesm_m27_e_com_subhuti_lookahead_SubhutiTokenConsumer");
const __qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer = __qin_global__("__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer");
const __qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer$MethodKey = __qin_global__("__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer$MethodKey");
const __qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer = __qin_global__("__qesm_m92_e_com_slime_parser_consumer_SlimeTokenConsumer");
const com_subhuti_struct_SubhutiMatchToken = __qin_export_get__(__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken);
const SubhutiMatchToken = __qin_export_get__(__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken);
const com_subhuti_struct_SubhutiMatchToken$Builder = __qin_export_get__(__qesm_m25_e_com_subhuti_struct_SubhutiMatchToken$Builder);
const com_slime_parser_consumer_SlimeJavascriptTokenConsumer = __qin_export_get__(__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer);
const SlimeJavascriptTokenConsumer = __qin_export_get__(__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer);
const com_slime_parser_consumer_SlimeJavascriptTokenConsumer$MethodKey = __qin_export_get__(__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer$MethodKey);
const MethodKey = __qin_export_get__(__qesm_m91_e_com_slime_parser_consumer_SlimeJavascriptTokenConsumer$MethodKey);
const com_subhuti_lookahead_SubhutiTokenConsumer = __qin_export_get__(__qesm_m27_e_com_subhuti_lookahead_SubhutiTokenConsumer);
const SubhutiTokenConsumer = __qin_export_get__(__qesm_m27_e_com_subhuti_lookahead_SubhutiTokenConsumer);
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
    if (__qin_args.length !== 0) {
      throw new Error("Unsupported Java constructor arity: SlimeTokenConsumer/" + __qin_args.length);
    }
    super();
  }
  TSNumber(): any {
    return this.consumeIdentifierValue("number");
  }
  TSString(): any {
    return this.consumeIdentifierValue("string");
  }
  TSBoolean(): any {
    return this.consumeIdentifierValue("boolean");
  }
  TSAny(): any {
    return this.consumeIdentifierValue("any");
  }
  TSUnknown(): any {
    return this.consumeIdentifierValue("unknown");
  }
  TSNever(): any {
    return this.consumeIdentifierValue("never");
  }
  TSUndefined(): any {
    return this.consumeIdentifierValue("undefined");
  }
  TSObject(): any {
    return this.consumeIdentifierValue("object");
  }
  TSSymbol(): any {
    return this.consumeIdentifierValue("symbol");
  }
  TSBigint(): any {
    return this.consumeIdentifierValue("bigint");
  }
  TSInterface(): any {
    return this.consumeIdentifierValue("interface");
  }
  TSType(): any {
    return this.consumeIdentifierValue("type");
  }
  TSNamespace(): any {
    return this.consumeIdentifierValue("namespace");
  }
  TSModule(): any {
    return this.consumeIdentifierValue("module");
  }
  TSDeclare(): any {
    return this.consumeIdentifierValue("declare");
  }
  TSGlobal(): any {
    return this.consumeIdentifierValue("global");
  }
  TSImplements(): any {
    return this.consumeIdentifierValue("implements");
  }
  TSKeyof(): any {
    return this.consumeIdentifierValue("keyof");
  }
  TSReadonly(): any {
    return this.consumeIdentifierValue("readonly");
  }
  TSUnique(): any {
    return this.consumeIdentifierValue("unique");
  }
  TSInfer(): any {
    return this.consumeIdentifierValue("infer");
  }
  TSIs(): any {
    return this.consumeIdentifierValue("is");
  }
  TSAsserts(): any {
    return this.consumeIdentifierValue("asserts");
  }
  TSSatisfies(): any {
    return this.consumeIdentifierValue("satisfies");
  }
  TSPublic(): any {
    return this.consumeIdentifierValue("public");
  }
  TSPrivate(): any {
    return this.consumeIdentifierValue("private");
  }
  TSProtected(): any {
    return this.consumeIdentifierValue("protected");
  }
  TSOverride(): any {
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