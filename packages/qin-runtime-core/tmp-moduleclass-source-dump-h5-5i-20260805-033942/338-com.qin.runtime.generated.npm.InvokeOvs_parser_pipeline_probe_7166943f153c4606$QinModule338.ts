// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\slime-generator\index.ts
// moduleIndex: 338
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule338
const __qesm_m338_e_SlimeCodeLocation = __qin_global__("__qesm_m338_e_SlimeCodeLocation");
const __qesm_m338_e_SlimeCodeMapping = __qin_global__("__qesm_m338_e_SlimeCodeMapping");
const __qesm_m338_e___qin_smoke_generate = __qin_global__("__qesm_m338_e___qin_smoke_generate");
const __qesm_m338_e___qin_smoke_generate_java_style_ast = __qin_global__("__qesm_m338_e___qin_smoke_generate_java_style_ast");
const __qesm_m338_e___qin_smoke_generate_normalized_over_qin_fields = __qin_global__("__qesm_m338_e___qin_smoke_generate_normalized_over_qin_fields");
const __qesm_m338_e___qin_smoke_generate_escaped_arguments = __qin_global__("__qesm_m338_e___qin_smoke_generate_escaped_arguments");
const __qesm_m338_e___qin_smoke_generate_wrapped_object_array_items = __qin_global__("__qesm_m338_e___qin_smoke_generate_wrapped_object_array_items");
const __qesm_m338_e___qin_smoke_generate_token_kind_export = __qin_global__("__qesm_m338_e___qin_smoke_generate_token_kind_export");
const __qesm_m338_e___qin_smoke_generate_parenthesized_conditional = __qin_global__("__qesm_m338_e___qin_smoke_generate_parenthesized_conditional");
const __qesm_m338_e___qin_smoke_generate_update_expression = __qin_global__("__qesm_m338_e___qin_smoke_generate_update_expression");
const __qesm_m338_e_SlimeGenerator = __qin_global__("__qesm_m338_e_SlimeGenerator");
const __qesm_m338_e_default = __qin_global__("__qesm_m338_e_default");
class SlimeCodeLocation {
  type = "";
  line = 0;
  value = "";
  column = 0;
  length = 0;
  synthetic = false;
  index = 0;
}
class SlimeCodeMapping {
  source = null;
  generate = null;
}

function field(node, name) {
  if (node == null) return undefined;
  const direct = node[name];
  if (direct !== undefined && typeof direct !== "function") return direct;
  if (name === "arguments") {
    const escapedDirect = node.__qin_arguments;
    if (escapedDirect !== undefined && typeof escapedDirect !== "function") return escapedDirect;
    if (node.__qin_field___qin_arguments !== undefined) return node.__qin_field___qin_arguments;
    if (typeof escapedDirect === "function") return escapedDirect.call(node);
  }
  const qinName = "__qin_field_" + name;
  if (node[qinName] !== undefined) return node[qinName];
  if (typeof direct === "function") return direct.call(node);
  const getter = "get" + name.slice(0, 1).toUpperCase() + name.slice(1);
  if (typeof node[getter] === "function") return node[getter]();
  return undefined;
}

function normalizeNodeType(raw) {
  const text = String(raw == null ? "" : raw)
    .replace(/^SlimeAstTypeName\./, "")
    .replace(/^AstNodeType\./, "");
  if (!/^[A-Z][A-Z0-9_]*$/.test(text)) return text;
  const lower = text.toLowerCase();
  let result = "";
  let upperNext = true;
  for (let i = 0; i < lower.length; i++) {
    const ch = lower[i];
    if (ch === "_") {
      upperNext = true;
    } else if (upperNext) {
      result += ch.toUpperCase();
      upperNext = false;
    } else {
      result += ch;
    }
  }
  return result;
}

function nodeType(node) {
  return normalizeNodeType(field(node, "type"));
}

function list(value) {
  if (value == null) return [];
  if (Array.isArray(value)) return value;
  if (typeof value.toArray === "function") return value.toArray();
  if (typeof value.size === "function" && typeof value.get === "function") {
    const out = [];
    for (let i = 0; i < value.size(); i++) out.push(value.get(i));
    return out;
  }
  return [];
}

function literalValue(node) {
  const raw = field(node, "raw");
  if (raw != null && raw !== "") return String(raw);
  const value = field(node, "value");
  if (value == null) return "null";
  if (typeof value === "string") return JSON.stringify(value);
  return String(value);
}

function idName(node) {
  const name = field(node, "name");
  if (name != null) return String(name);
  const value = field(node, "value");
  return value == null ? "" : String(value);
}

function join(nodes, separator) {
  const values = [];
  for (const node of list(nodes)) {
    const text = generateNode(node);
    if (text !== "") values.push(text);
  }
  return values.join(separator);
}

function generateKey(node, computed) {
  const text = generateNode(node);
  return computed ? "[" + text + "]" : text;
}

function generateParams(params) {
  const values = [];
  for (const param of list(params)) {
    const paramNode = field(param, "param");
    const argumentNode = field(param, "argument");
    values.push(generateNode(paramNode !== undefined ? paramNode : argumentNode !== undefined ? argumentNode : param));
  }
  return values.join(", ");
}

function generateBlock(node) {
  const body = list(field(node, "body"));
  const values = [];
  for (const item of body) {
    const text = generateNode(item);
    if (text) values.push(text);
  }
  return "{\n" + values.join("\n") + "\n}";
}

function joinLocalSpecifiers(specifiers) {
  const values = [];
  for (const spec of list(specifiers)) {
    values.push(generateNode(field(spec, "local")));
  }
  return values.join(", ");
}

function generateImportDeclaration(node) {
  const specifiers = list(field(node, "specifiers"));
  const source = generateNode(field(node, "source"));
  if (!specifiers.length) return "import " + source + ";";
  const named = [];
  let defaultImport = "";
  let namespaceImport = "";
  for (const specifier of specifiers) {
    const type = nodeType(specifier);
    if (type === "ImportDefaultSpecifier") defaultImport = generateNode(field(specifier, "local"));
    else if (type === "ImportNamespaceSpecifier") namespaceImport = "* as " + generateNode(field(specifier, "local"));
    else {
      const imported = generateNode(field(specifier, "imported"));
      const local = generateNode(field(specifier, "local"));
      named.push(imported && local && imported !== local ? imported + " as " + local : (imported || local));
    }
  }
  const parts = [];
  if (defaultImport) parts.push(defaultImport);
  if (namespaceImport) parts.push(namespaceImport);
  if (named.length) parts.push("{ " + named.join(", ") + " }");
  return "import " + parts.join(", ") + " from " + source + ";";
}

function tokenText(value, fallback = "") {
  if (value == null) return fallback;
  if (typeof value === "string") return value;
  const rawValue = field(value, "value");
  if (rawValue != null) return tokenText(rawValue, fallback);
  const rawName = field(value, "name");
  if (rawName != null) return tokenText(rawName, fallback).toLowerCase();
  return String(value);
}

function generateVariableDeclaration(node, forHeader = false) {
  const kind = tokenText(field(node, "kind"), "const");
  const code = kind + " " + join(field(node, "declarations"), ", ");
  return forHeader ? code : code + ";";
}

function generateNode(node) {
  if (node == null) return "";
  const type = nodeType(node);
  switch (type) {
    case "Program":
      return join(field(node, "body"), "\n");
    case "Identifier":
    case "PrivateIdentifier":
      return idName(node);
    case "Literal":
    case "StringLiteral":
    case "NumericLiteral":
    case "BooleanLiteral":
    case "NullLiteral":
      return literalValue(node);
    case "ThisExpression":
      return "this";
    case "Super":
      return "super";
    case "ImportDeclaration":
      return generateImportDeclaration(node);
    case "ExportDefaultDeclaration":
      return "export default " + generateNode(field(node, "declaration")) + ";";
    case "ExportNamedDeclaration": {
      const declaration = field(node, "declaration");
      if (declaration) return "export " + generateNode(declaration);
      const specs = joinLocalSpecifiers(field(node, "specifiers"));
      const source = field(node, "source");
      return "export { " + specs + " }" + (source ? " from " + generateNode(source) : "") + ";";
    }
    case "VariableDeclaration":
      return generateVariableDeclaration(node);
    case "VariableDeclarator": {
      const init = field(node, "init");
      return generateNode(field(node, "id")) + (init ? " = " + generateNode(init) : "");
    }
    case "ExpressionStatement":
      return generateNode(field(node, "expression")) + ";";
    case "BlockStatement":
      return generateBlock(node);
    case "ReturnStatement": {
      const argument = field(node, "argument");
      return "return" + (argument ? " " + generateNode(argument) : "") + ";";
    }
    case "CallExpression":
    case "NewExpression": {
      const prefix = type === "NewExpression" ? "new " : "";
      return prefix + generateNode(field(node, "callee")) + "(" + join(field(node, "arguments"), ", ") + ")";
    }
    case "MemberExpression": {
      const object = generateNode(field(node, "object"));
      const property = generateNode(field(node, "property"));
      return field(node, "computed") ? object + "[" + property + "]" : object + "." + property;
    }
    case "ArrayExpression":
      return "[" + join(field(node, "elements"), ", ") + "]";
    case "ArrayElement":
      return generateNode(field(node, "element") !== undefined ? field(node, "element") : field(node, "argument"));
    case "ObjectExpression":
      return "{ " + join(field(node, "properties"), ", ") + " }";
    case "Property": {
      const wrappedProperty = field(node, "property");
      if (wrappedProperty !== undefined) return generateNode(wrappedProperty);
      const key = generateKey(field(node, "key"), field(node, "computed"));
      const value = field(node, "value");
      if (field(node, "method")) return key + "(" + generateParams(field(value, "params")) + ") " + generateNode(field(value, "body"));
      if (field(node, "shorthand")) return key;
      return key + ": " + generateNode(value);
    }
    case "ArrowFunctionExpression": {
      const body = field(node, "body");
      return "(" + generateParams(field(node, "params")) + ") => " + generateNode(body);
    }
    case "FunctionDeclaration":
    case "FunctionExpression": {
      const id = field(node, "id");
      return "function" + (id ? " " + generateNode(id) : "") + "(" + generateParams(field(node, "params")) + ") " + generateNode(field(node, "body"));
    }
    case "BinaryExpression":
    case "LogicalExpression":
    case "AssignmentExpression":
      return generateNode(field(node, "left")) + " " + String(field(node, "operator") || "") + " " + generateNode(field(node, "right"));
    case "UnaryExpression":
      return String(field(node, "operator") || "") + generateNode(field(node, "argument"));
    case "UpdateExpression": {
      const operator = tokenText(field(node, "operator"));
      const argument = generateNode(field(node, "argument"));
      return field(node, "prefix") ? operator + argument : argument + operator;
    }
    case "ParenthesizedExpression":
      return "(" + generateNode(field(node, "expression")) + ")";
    case "ConditionalExpression":
      return generateNode(field(node, "test")) + " ? " + generateNode(field(node, "consequent")) + " : " + generateNode(field(node, "alternate"));
    case "TemplateLiteral": {
      const quasis = list(field(node, "quasis"));
      const expressions = list(field(node, "expressions"));
      let out = "`";
      for (let i = 0; i < quasis.length; i++) {
        const raw = field(quasis[i], "raw");
        const valueRaw = field(field(quasis[i], "value"), "raw");
        out += raw != null ? raw : valueRaw != null ? valueRaw : "";
        if (i < expressions.length) out += "${" + generateNode(expressions[i]) + "}";
      }
      return out + "`";
    }
    default:
      if (field(node, "property") !== undefined) return generateNode(field(node, "property"));
      if (field(node, "element") !== undefined) return generateNode(field(node, "element"));
      if (field(node, "argument") !== undefined) return generateNode(field(node, "argument"));
      if (field(node, "param") !== undefined) return generateNode(field(node, "param"));
      return "";
  }
}
const SlimeGenerator = {
  generator(ast, tokens) {
    return { code: generateNode(ast), mapping: [] };
  },
  generate(ast) {
    return generateNode(ast);
  }
};
const __qesm_init___qesm_m338_e_SlimeGenerator = __qin_export_init__(__qesm_m338_e_SlimeGenerator, SlimeGenerator);

function __qin_smoke_generate() {
  return SlimeGenerator.generator({
    type: "Program",
    body: [{ type: "ExpressionStatement", expression: { type: "Literal", value: "ok" } }]
  }, []).code;
}
function __qin_smoke_generate_java_style_ast() {
  const ast = {
    type() { return "PROGRAM"; },
    body() {
      return [{
        type() { return "EXPRESSION_STATEMENT"; },
        expression() {
          return {
            type() { return "LITERAL"; },
            value() { return "java-style"; }
          };
        }
      }];
    }
  };
  return SlimeGenerator.generator(ast, []).code;
}
function __qin_smoke_generate_normalized_over_qin_fields() {
  const ast = {
    __qin_field_type: "PROGRAM",
    __qin_field_body: [],
    type: "Program",
    body: [{
      __qin_field_type: "EXPRESSION_STATEMENT",
      __qin_field_expression: { __qin_field_type: "LITERAL", __qin_field_value: "stale" },
      type: "ExpressionStatement",
      expression: { type: "Literal", value: "normalized" }
    }]
  };
  return SlimeGenerator.generator(ast, []).code;
}
function __qin_smoke_generate_escaped_arguments() {
  const ast = {
    type() { return "PROGRAM"; },
    body() {
      return [{
        type() { return "EXPRESSION_STATEMENT"; },
        expression() {
          return {
            type() { return "CALL_EXPRESSION"; },
            callee() { return { type() { return "IDENTIFIER"; }, name() { return "fn"; } }; },
            __qin_arguments() {
              return [
                { type() { return "LITERAL"; }, value() { return "a"; } },
                { type() { return "LITERAL"; }, value() { return "b"; } }
              ];
            }
          };
        }
      }];
    }
  };
  return SlimeGenerator.generator(ast, []).code;
}
function __qin_smoke_generate_wrapped_object_array_items() {
  const ast = {
    type: "Program",
    body: [{
      type: "ExpressionStatement",
      expression: {
        type: "CallExpression",
        callee: { type: "Identifier", name: "fn" },
        arguments: [{
          type: "ObjectExpression",
          properties: [{
            property: {
              type: "Property",
              key: { type: "Identifier", name: "id" },
              value: { type: "Literal", value: "balance-panel" }
            }
          }]
        }, {
          type: "ArrayExpression",
          elements: [{
            element: { type: "Literal", value: "Loading balance monitor..." }
          }]
        }]
      }
    }]
  };
  return SlimeGenerator.generator(ast, []).code;
}
function __qin_smoke_generate_token_kind_export() {
  const ast = {
    type: "Program",
    body: [{
      type: "ExportNamedDeclaration",
      declaration: {
        type: "VariableDeclaration",
        kind: { type: "Const", value: "const" },
        declarations: [{
          type: "VariableDeclarator",
          id: { type: "Identifier", name: "SummaryGrid" },
          init: {
            type: "ArrowFunctionExpression",
            params: [],
            body: { type: "BlockStatement", body: [] }
          }
        }]
      },
      specifiers: [],
      source: null
    }]
  };
  return SlimeGenerator.generator(ast, []).code;
}
function __qin_smoke_generate_parenthesized_conditional() {
  const ast = {
    type: "Program",
    body: [{
      type: "ExpressionStatement",
      expression: {
        type: "ConditionalExpression",
        test: { type: "Identifier", name: "ready" },
        consequent: {
          type: "ParenthesizedExpression",
          expression: {
            type: "ConditionalExpression",
            test: { type: "Identifier", name: "cached" },
            consequent: { type: "Literal", value: "cache" },
            alternate: { type: "Literal", value: "live" }
          }
        },
        alternate: { type: "Literal", value: "waiting" }
      }
    }]
  };
  return SlimeGenerator.generator(ast, []).code;
}
function __qin_smoke_generate_update_expression() {
  const ast = {
    type: "Program",
    body: [{
      type: "ExpressionStatement",
      expression: {
        type: "UpdateExpression",
        operator: { type: "Operator", value: "++" },
        prefix: false,
        argument: {
          type: "MemberExpression",
          object: { type: "Identifier", name: "count" },
          property: { type: "Identifier", name: "value" },
          computed: false
        }
      }
    }, {
      type: "ExpressionStatement",
      expression: {
        type: "UpdateExpression",
        operator: "--",
        prefix: true,
        argument: { type: "Identifier", name: "remaining" }
      }
    }]
  };
  return SlimeGenerator.generator(ast, []).code;
}
const __qesm_m338_default_local = SlimeGenerator;

const __qesm_init___qesm_m338_e_SlimeCodeLocation = __qin_export_init__(__qesm_m338_e_SlimeCodeLocation, SlimeCodeLocation);
const __qesm_init___qesm_m338_e_SlimeCodeMapping = __qin_export_init__(__qesm_m338_e_SlimeCodeMapping, SlimeCodeMapping);
const __qesm_init___qesm_m338_e___qin_smoke_generate = __qin_export_init__(__qesm_m338_e___qin_smoke_generate, __qin_smoke_generate);
const __qesm_init___qesm_m338_e___qin_smoke_generate_java_style_ast = __qin_export_init__(__qesm_m338_e___qin_smoke_generate_java_style_ast, __qin_smoke_generate_java_style_ast);
const __qesm_init___qesm_m338_e___qin_smoke_generate_normalized_over_qin_fields = __qin_export_init__(__qesm_m338_e___qin_smoke_generate_normalized_over_qin_fields, __qin_smoke_generate_normalized_over_qin_fields);
const __qesm_init___qesm_m338_e___qin_smoke_generate_escaped_arguments = __qin_export_init__(__qesm_m338_e___qin_smoke_generate_escaped_arguments, __qin_smoke_generate_escaped_arguments);
const __qesm_init___qesm_m338_e___qin_smoke_generate_wrapped_object_array_items = __qin_export_init__(__qesm_m338_e___qin_smoke_generate_wrapped_object_array_items, __qin_smoke_generate_wrapped_object_array_items);
const __qesm_init___qesm_m338_e___qin_smoke_generate_token_kind_export = __qin_export_init__(__qesm_m338_e___qin_smoke_generate_token_kind_export, __qin_smoke_generate_token_kind_export);
const __qesm_init___qesm_m338_e___qin_smoke_generate_parenthesized_conditional = __qin_export_init__(__qesm_m338_e___qin_smoke_generate_parenthesized_conditional, __qin_smoke_generate_parenthesized_conditional);
const __qesm_init___qesm_m338_e___qin_smoke_generate_update_expression = __qin_export_init__(__qesm_m338_e___qin_smoke_generate_update_expression, __qin_smoke_generate_update_expression);
const __qesm_init___qesm_m338_e_default = __qin_export_init__(__qesm_m338_e_default, __qesm_m338_default_local);