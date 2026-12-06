// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\invoke-ovs_parser_pipeline_probe-07082ad75029ee8a.js
// moduleIndex: 367
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule367
const __qesm_m174_e_normalizeGeneratedAst = __qin_global__("__qesm_m174_e_normalizeGeneratedAst");
const __qesm_m347_e_SlimeGenerator = __qin_global__("__qesm_m347_e_SlimeGenerator");
const __qesm_m355_e_default = __qin_global__("__qesm_m355_e_default");
const __qesm_m366_e_OvsCstToSlimeAstUtils = __qin_global__("__qesm_m366_e_OvsCstToSlimeAstUtils");
const OvsParser = __qin_export_get__(__qesm_m355_e_default);
const OvsCstToSlimeAstUtils = __qin_export_get__(__qesm_m366_e_OvsCstToSlimeAstUtils);
const normalizeGeneratedAst = __qin_export_get__(__qesm_m174_e_normalizeGeneratedAst);
const SlimeGenerator = __qin_export_get__(__qesm_m347_e_SlimeGenerator);
const source = "div{Open}";
let parser = null;
let cst = null;
let parseFailure = null;
try {
  parser = new OvsParser(source);
  cst = parser.OvsProgram();
} catch (error) {
  parseFailure = {
    parseOk: false,
    currentTokenIndex: parser == null ? -1 : parser.currentTokenIndex(),
    afterEof: parser == null ? false : parser.isEof(),
    nextToken: parser == null ? null : tokenSummary(parser.LA(1)),
    nextToken2: parser == null ? null : tokenSummary(parser.LA(2))
  };
}

let program = null;
let generated = "";
if (parseFailure == null) {
  program = normalizeGeneratedAst(OvsCstToSlimeAstUtils.toFileAst(cst));
  generated = SlimeGenerator.generator(program, parser.parsedTokens).code;
}

function arrayOf(value) {
  if (!value) return [];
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
  if (!node) return null;
  const raw = typeof node.type === "function" ? node.type() : node.type;
  if (typeof raw === "string") return raw;
  const enumName = raw && typeof raw.name === "function" ? raw.name() : raw && raw.__qinEnumName;
  if (enumName == null) return null;
  return String(enumName).split("_").filter(Boolean).map(part => {
    if (part === "TS") return "TS";
    const lower = part.toLowerCase();
    return lower.slice(0, 1).toUpperCase() + lower.slice(1);
  }).join("");
}

function bodyOf(node) {
  if (!node) return null;
  return typeof node.body === "function" ? node.body() : node.body;
}

function cstName(node) {
  if (!node) return null;
  return typeof node.getName === "function" ? node.getName() : node.name;
}

function cstValue(node) {
  if (!node) return "";
  const value = typeof node.getValue === "function" ? node.getValue() : node.value;
  return value == null ? "" : String(value);
}

function cstChildren(node) {
  if (!node) return [];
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
  if (!node || depth > 18) return out;
  const name = cstName(node);
  if (interestingCst.indexOf(name) >= 0) {
    const value = cstValue(node);
    out.push(indent(depth) + name + (value ? "=" + value : "") + " -> [" + cstChildren(node).map(cstName).join(",") + "]");
  }
  for (const child of cstChildren(node)) dumpInterestingCst(child, depth + 1, out);
  return out;
}

function tokenSummary(token) {
  if (!token) return null;
  const name = typeof token.tokenName === "function" ? token.tokenName() :
    typeof token.getTokenName === "function" ? token.getTokenName() : token.tokenName;
  const value = typeof token.value === "function" ? token.value() :
    typeof token.getTokenValue === "function" ? token.getTokenValue() : token.value;
  return { name, value };
}

function walk(node, visit, seen = []) {
  if (!node || typeof node !== "object") return null;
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
    return params.some(param => param && param.name === paramName) ? candidate : null;
  });
}

function findProperty(node, keyName) {
  return walk(node, candidate => {
    if (nodeType(candidate) !== "Property") return null;
    const key = candidate.key;
    return key && key.name === keyName ? candidate : null;
  });
}

function summarizeAstNode(node) {
  if (!node) return null;
  const body = bodyOf(node);
  return {
    type: nodeType(node),
    keys: Object.keys(node).filter(key => !key.startsWith("__")).join(","),
    bodyType: nodeType(body),
    bodyLength: arrayOf(body && body.body).length
  };
}

function summarizeStatement(node) {
  if (!node) return null;
  const summary = {
    type: nodeType(node),
    keys: Object.keys(node).filter(key => !key.startsWith("__")).join(",")
  };
  if (node.declarations) {
    summary.declarations = arrayOf(node.declarations).map(decl => ({
      type: nodeType(decl),
      id: decl && decl.id && decl.id.name,
      initType: nodeType(decl && decl.init)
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
  } else if (node.body && node.body.body) {
    summary.bodyStatementTypes = arrayOf(node.body.body).map(item => nodeType(item));
  }
  return summary;
}

const arrow = parseFailure == null ? findArrowWithParam(program, "value") : null;
const arrowBody = bodyOf(arrow);
const methodProp = parseFailure == null ? findProperty(program, "onClick") : null;
const methodValue = methodProp ? methodProp.value : null;
const methodBody = bodyOf(methodValue);
const tokens = parseFailure == null ? arrayOf(parser.parsedTokens).slice(0, 120).map(tokenSummary) : [];
const successResult = parseFailure == null ? {
  parseOk: true,
  sourceLength: source.length,
  afterEof: parser == null ? false : parser.isEof(),
  currentTokenIndex: parser == null ? -1 : parser.currentTokenIndex(),
  nextToken: parser == null ? null : tokenSummary(parser.LA(1)),
  tokenCount: arrayOf(parser.parsedTokens).length,
  tokens,
  cstDump: dumpInterestingCst(cst).join("\n"),
  astProgramType: nodeType(program),
  astBodyLength: arrayOf(program && program.body).length,
  arrow: summarizeAstNode(arrow),
  arrowBodyType: nodeType(arrowBody),
  arrowBodyLength: arrayOf(arrowBody && arrowBody.body).length,
  arrowBodyStatements: arrayOf(arrowBody && arrowBody.body).map(summarizeStatement),
  methodValue: summarizeAstNode(methodValue),
  methodBodyType: nodeType(methodBody),
  methodBodyLength: arrayOf(methodBody && methodBody.body).length,
  methodBodyStatements: arrayOf(methodBody && methodBody.body).map(summarizeStatement),
  generated
} : null;
parseFailure == null ? successResult : parseFailure;