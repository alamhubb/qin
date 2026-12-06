// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\invoke-ovs_parser_pipeline_probe-7166943f153c4606.js
// moduleIndex: 368
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule368
const __qesm_m172_e_normalizeGeneratedCst = __qin_global__("__qesm_m172_e_normalizeGeneratedCst");
const __qesm_m172_e_normalizeGeneratedAst = __qin_global__("__qesm_m172_e_normalizeGeneratedAst");
const __qesm_m338_e_SlimeGenerator = __qin_global__("__qesm_m338_e_SlimeGenerator");
const __qesm_m356_e_default = __qin_global__("__qesm_m356_e_default");
const __qesm_m367_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m367_e_OvsCstToSlimeAstUtils");
const OvsParser = __qin_export_get__(__qesm_m356_e_default);
const OvsCstToSlimeAstUtils = __qin_export_get__(__qesm_m367_e_OvsCstToSlimeAstUtils);
const normalizeGeneratedAst = __qin_export_get__(__qesm_m172_e_normalizeGeneratedAst);
const normalizeGeneratedCst = __qin_export_get__(__qesm_m172_e_normalizeGeneratedCst);
const SlimeGenerator = __qin_export_get__(__qesm_m338_e_SlimeGenerator);
const source = "const normalizeRootUrl = (value) => {\n  const text = String(value || \"\").trim()\n  if (!text) {\n    return \"\"\n  }\n  return text\n}\n\ndiv(onClick() { console.log(normalizeRootUrl(\"https://example.test\")) }) {\n  \"Open\"\n}\n";
let parser = null;
let cst = null;
let parseFailure = null;
let preParse = null;
try {
  parser = new OvsParser(source);
  preParse = parserSnapshot(parser);
  cst = normalizeGeneratedCst(parser.OvsProgram());
} catch (error) {
  parseFailure = {
    parseOk: false,
    preParse,
    currentTokenIndex: parser == null ? -1 : parser.currentTokenIndex(),
    afterEof: parser == null ? false : parser.isEof(),
    nextToken: parser == null ? null : tokenSummary(parser.LA(1)),
    nextToken2: parser == null ? null : tokenSummary(parser.LA(2))
  };
}

let program = null;
let generated = "";
let astFailure = null;
const parsedTokens = parseFailure == null ? arrayOf(parser.parsedTokens) : [];
const parsedTokenCount = parsedTokens.length;
const parsedCstRootName = parseFailure == null ? cstName(cst) : null;
const parsedCstChildCount = parseFailure == null ? cstChildCount(cst) : 0;
const emptyParseDetected = parseFailure == null && (parsedTokenCount <= 0 || cst == null || parsedCstChildCount <= 0);
if (parseFailure == null) {
  if (emptyParseDetected) {
    parseFailure = {
      parseOk: false,
      transformOk: false,
      name: "EmptyParseResult",
      message: "OVS parser pipeline produced no tokens or CST nodes",
      text: "OVS parser pipeline produced no tokens or CST nodes"
    };
  } else {
    try {
      program = normalizeGeneratedAst(OvsCstToSlimeAstUtils.toFileAst(cst));
      generated = SlimeGenerator.generator(program, parser.parsedTokens).code;
      const programBodyLength = arrayOf(program == null ? null : program.body).length;
      const generatedCodeLength = generated == null ? 0 : generated.length;
      if (program == null) {
        astFailure = {
          transformOk: false,
          name: "NullProgram",
          message: "OvsCstToSlimeAstUtils.toFileAst returned null",
          text: "OvsCstToSlimeAstUtils.toFileAst returned null"
        };
      } else if (programBodyLength <= 0 || generatedCodeLength <= 0) {
        astFailure = {
          transformOk: false,
          name: "EmptyTransformResult",
          message: "OVS pipeline produced an empty AST or generated code",
          text: "OVS pipeline produced an empty AST or generated code"
        };
      }
    } catch (error) {
      astFailure = {
        transformOk: false,
        name: error == null ? null : error.name,
        message: error == null ? null : error.message,
        text: String(error)
      };
    }
  }
}

function arrayOf(value) {
  if (value == null) return [];
  if (Array.isArray(value)) return value;
  if (Array.isArray(value.__items)) return value.__items;
  if (typeof value.size === "function" && typeof value.get === "function") {
    const out = [];
    for (let i = 0; i < value.size(); i++) out.push(value.get(i));
    return out;
  }
  if (typeof value.length === "number") {
    const out = [];
    for (let i = 0; i < value.length; i++) out.push(value[i]);
    return out;
  }
  return [];
}

function nodeType(node) {
  if (node == null) return null;
  const raw = typeof node.type === "function" ? node.type() : node.type;
  if (typeof raw === "string") return raw;
  const enumName = raw != null && typeof raw.name === "function" ? raw.name() : raw == null ? null : raw.__qinEnumName;
  if (enumName == null) return null;
  return String(enumName).split("_").filter(Boolean).map(part => {
    if (part === "TS") return "TS";
    const lower = part.toLowerCase();
    return lower.slice(0, 1).toUpperCase() + lower.slice(1);
  }).join("");
}

function bodyOf(node) {
  if (node == null) return null;
  return typeof node.body === "function" ? node.body() : node.body;
}

function cstName(node) {
  if (node == null) return null;
  return typeof node.getName === "function" ? node.getName() : node.name;
}

function cstValue(node) {
  if (node == null) return "";
  const value = typeof node.getValue === "function" ? node.getValue() : node.value;
  return value == null ? "" : String(value);
}

function cstChildren(node) {
  if (node == null) return [];
  const children = typeof node.getChildren === "function" ? node.getChildren() : node.children;
  return arrayOf(children);
}

function indent(depth) {
  return new Array(depth + 1).join("  ");
}

const interestingCst = [
  "ModuleItem", "StatementListItem", "Statement", "Declaration",
  "ArrowFunction", "ConciseBody", "FunctionBody", "OvsFunctionBody", "OvsAsyncFunctionBody",
  "MethodDefinition", "OvsArguments", "OvsPropertyDefinition",
  "StatementList", "VariableStatement", "IfStatement", "ReturnStatement", "ExpressionStatement",
  "OvsRenderFunction", "OvsRenderStatement"
];

function dumpInterestingCst(node, depth = 0, out = []) {
  if (node == null || depth > 18) return out;
  const name = cstName(node);
  if (interestingCst.indexOf(name) >= 0) {
    const value = cstValue(node);
    out.push(indent(depth) + name + (value ? "=" + value : "") + " -> [" + cstChildren(node).map(cstName).join(",") + "]");
  }
  for (const child of cstChildren(node)) dumpInterestingCst(child, depth + 1, out);
  return out;
}

function cstTree(node) {
  if (node == null) return "";
  if (typeof node.toTreeString === "function") return String(node.toTreeString());
  return dumpInterestingCst(node).join("\n");
}

function cstChildCount(node) {
  if (node == null) return 0;
  if (typeof node.getChildCount === "function") return node.getChildCount();
  return cstChildren(node).length;
}

function tokenSummary(token) {
  if (token == null) return null;
  const name = typeof token.tokenName === "function" ? token.tokenName() :
    typeof token.getTokenName === "function" ? token.getTokenName() : token.tokenName;
  const value = typeof token.value === "function" ? token.value() :
    typeof token.getTokenValue === "function" ? token.getTokenValue() : token.value;
  const eof = typeof token.isEof === "function" ? token.isEof() : token.eof;
  return { name, value, eof };
}

function parserSnapshot(parser) {
  if (parser == null) return null;
  let sourceCode = null;
  try {
    sourceCode = typeof parser.getSourceCode === "function" ? parser.getSourceCode() : parser.__qin_field_sourceCode;
  } catch (_ignored) {
    sourceCode = null;
  }
  return {
    parserSourceLength: sourceCode == null ? -1 : String(sourceCode).length,
    parserSourcePreview: sourceCode == null ? null : String(sourceCode).slice(0, 80),
    isEof: typeof parser.isEof === "function" ? parser.isEof() : null,
    currentTokenIndex: typeof parser.currentTokenIndex === "function" ? parser.currentTokenIndex() : null,
    la1: tokenSummary(parser.LA(1)),
    la2: tokenSummary(parser.LA(2))
  };
}

function walk(node, visit, seen = []) {
  if (node == null || typeof node !== "object") return null;
  if (seen.indexOf(node) >= 0) return null;
  seen.push(node);
  const visited = visit(node);
  if (visited) return visited;
  for (const key of Object.keys(node)) {
    if (key === "loc" || key === "location" || key.startsWith("__")) continue;
    const child = node[key];
    if (typeof child === "function") continue;
    if (Array.isArray(child)) {
      for (const item of child) {
        const found = walk(item, visit, seen);
        if (found) return found;
      }
    } else {
      const found = walk(child, visit, seen);
      if (found) return found;
    }
  }
  return null;
}

function findArrowWithParam(node, paramName) {
  return walk(node, candidate => {
    if (nodeType(candidate) !== "ArrowFunctionExpression") return null;
    const params = arrayOf(candidate.params);
    return params.some(param => param != null && param.name === paramName) ? candidate : null;
  });
}

function findProperty(node, keyName) {
  return walk(node, candidate => {
    if (nodeType(candidate) !== "Property") return null;
    const key = candidate.key;
    return key != null && key.name === keyName ? candidate : null;
  });
}

function summarizeAstNode(node) {
  if (node == null) return null;
  const body = bodyOf(node);
  return {
    type: nodeType(node),
    keys: Object.keys(node).filter(key => !key.startsWith("__")).join(","),
    bodyType: nodeType(body),
    bodyLength: arrayOf(body == null ? null : body.body).length
  };
}

function summarizeStatement(node) {
  if (node == null) return null;
  const summary = {
    type: nodeType(node),
    keys: Object.keys(node).filter(key => !key.startsWith("__")).join(",")
  };
  if (node.declarations) {
    summary.declarations = arrayOf(node.declarations).map(decl => ({
      type: nodeType(decl),
      id: decl == null || decl.id == null ? null : decl.id.name,
      initType: nodeType(decl == null ? null : decl.init)
    }));
  }
  if (node.argument) summary.argumentType = nodeType(node.argument);
  if (node.test) summary.testType = nodeType(node.test);
  if (node.consequent) summary.consequentType = nodeType(node.consequent);
  if (node.alternate) summary.alternateType = nodeType(node.alternate);
  if (node.block) summary.blockType = nodeType(node.block);
  if (node.handler) summary.handlerType = nodeType(node.handler);
  if (node.finalizer) summary.finalizerType = nodeType(node.finalizer);
  const nestedBody = arrayOf(node.body);
  if (nestedBody.length > 0) {
    summary.bodyStatementTypes = nestedBody.map(item => nodeType(item));
  } else if (node.body != null && node.body.body != null) {
    summary.bodyStatementTypes = arrayOf(node.body.body).map(item => nodeType(item));
  }
  return summary;
}

const arrow = parseFailure == null ? findArrowWithParam(program, "value") : null;
const arrowBody = bodyOf(arrow);
const methodProp = parseFailure == null ? findProperty(program, "onClick") : null;
const methodValue = methodProp == null ? null : methodProp.value;
const methodBody = bodyOf(methodValue);
const tokens = parseFailure == null ? parsedTokens.slice(0, 120).map(tokenSummary) : [];
const successResult = parseFailure == null && astFailure == null ? {
  transformOk: true,
  parseOk: true,
  sourceLength: source.length,
  preParse,
  postParse: parserSnapshot(parser),
  afterEof: parser == null ? false : parser.isEof(),
  currentTokenIndex: parser == null ? -1 : parser.currentTokenIndex(),
  nextToken: parser == null ? null : tokenSummary(parser.LA(1)),
  tokenCount: parsedTokenCount,
  tokens,
  cstRootName: parsedCstRootName,
  cstRootChildCount: parsedCstChildCount,
  emptyParseDetected,
  cstDump: dumpInterestingCst(cst).join("\n"),
  cstTree: cstTree(cst),
  astProgramType: nodeType(program),
  astBodyLength: arrayOf(program == null ? null : program.body).length,
  arrow: summarizeAstNode(arrow),
  arrowBodyType: nodeType(arrowBody),
  arrowBodyLength: arrayOf(arrowBody == null ? null : arrowBody.body).length,
  arrowBodyStatements: arrayOf(arrowBody == null ? null : arrowBody.body).map(summarizeStatement),
  methodValue: summarizeAstNode(methodValue),
  methodBodyType: nodeType(methodBody),
  methodBodyLength: arrayOf(methodBody == null ? null : methodBody.body).length,
  methodBodyStatements: arrayOf(methodBody == null ? null : methodBody.body).map(summarizeStatement),
  generated
} : null;
const astFailureResult = parseFailure == null && astFailure != null ? {
  parseOk: true,
  transformOk: false,
  sourceLength: source.length,
  preParse,
  postParse: parserSnapshot(parser),
  afterEof: parser == null ? false : parser.isEof(),
  currentTokenIndex: parser == null ? -1 : parser.currentTokenIndex(),
  nextToken: parser == null ? null : tokenSummary(parser.LA(1)),
  tokenCount: parsedTokenCount,
  tokens,
  cstRootName: parsedCstRootName,
  cstRootChildCount: parsedCstChildCount,
  emptyParseDetected,
  cstDump: dumpInterestingCst(cst).join("\n"),
  cstTree: cstTree(cst),
  astFailure
} : null;
parseFailure == null ? (astFailure == null ? successResult : astFailureResult) : parseFailure;