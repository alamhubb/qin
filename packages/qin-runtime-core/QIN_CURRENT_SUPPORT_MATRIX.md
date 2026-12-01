# Qin Current Support Matrix

This document records the current Qin-on-JVM support surface. Each entry
applies to the documented source forms and target.

- **Parsed** means the parser produced syntax for the form. Source validation can still reject it.
- **Class emitted** means the JVM build produced a `.class` artifact for the form.
- **Runtime verified** means a test executed the emitted classes and checked the result.
- **Partial** marks a documented subset or an unfinished stage. **Out of scope** records a language or host boundary.

Related documents:

- `QIN_JS_COMPATIBILITY_MODEL.md`
- `QIN_NPM_COMPATIBILITY_POLICY.md`
- `QIN_HOST_CAPABILITY_MODEL.md`
- `QIN_BUILTINS_STRATEGY.md`
- [Qin JVM non-goals and Java migration guide](../../docs/spec/jvm-js-non-goals-and-java-migration.md)

## 1. Source And Module Surface

### Verified / Supported

- JVM inputs can combine `.qin` with Qin-compatible `.js`, `.mjs`, and `.ts`. Each file follows Qin source rules.
- Ordinary browser `.js` and `.ts` follow the frontend toolchain. Browser `.qin` also uses Qin source rules. Project-local `shared/` uses portable `.qin`.
- ESM-first imports and exports.
- Named import/export.
- Default export/import.
- Static JSON default import attributes are verified by `QinJsonImportAttributeSmokeTestMain`. `QinStaticModuleFormsSmokeTestMain` adds 18 checks for same-line imports/exports, aliases, adjacent functions, side-effect execution, JSON default/named/namespace imports and named/default/star/namespace re-exports with attributes. Successful cases execute emitted `.class` output. Missing imports and named re-exports fail with ESM2003. Template/string/regex/comment text survives linkage scanning and rewriting.
- Re-export and export-all smoke coverage.
- Alias import/export patterns.
- Bare npm package import for Qin-compatible packages.
- Scoped package specifiers such as `@scope/pkg`.
- Workspace module graph resolution across mixed source files.

### Verified compile-time diagnostics

- JVM source rejects `import.meta` with `QIN_JS_UNSUPPORTED_IMPORT_META`.
- JVM Qin source rejects `async` functions and `await` expressions. Browser `.qin` accepts JavaScript async syntax and can lower cross-module RPC calls to awaited browser calls. `QinSynchronousSyntaxSmokeTestMain`, `QinFrontendSuspensionSmokeTestMain`, and `QinViteFrontendSmokeTestMain` cover the target boundary.
- JVM source rejects CommonJS `require` with `QIN_JS_UNSUPPORTED_REQUIRE`.

### Partial / Target-Specific

- Dynamic `import(...)` is allowed only for browser/frontend module output paths today. The JVM runtime now has a module namespace/registry foundation, but JVM source compilation still rejects `import(...)` with `ESM3001` until module-level/class-cache compilation can register loadable module artifacts.

### Not Current Scope

- Full Node loader parity.
- Full CommonJS module semantics.
- Native addon / N-API loading.
- Runtime code loading through `eval` or `new Function`.

## 2. JS / TS Syntax Surface

### JVM acceptance by stage

| Source form | Parse | JVM class output | JVM execution |
| --- | --- | --- | --- |
| Static ESM and documented JSON attributes | Pass | Emitted | `QinStaticModuleFormsSmokeTestMain` checks linking, side effects, and values. |
| Mixed `.qin`, `.js`, `.mjs`, and `.ts` static imports | Pass | Emitted as a module graph | `QinCompileRunSmokeTestMain` runs the output through the compiler CLI and checks the result. |
| Typed classes and interfaces | Pass | Emitted with JVM declarations and signatures | `QinTypeAliasSmokeTestMain` and `QinGenericDeclarationSmokeTestMain` check runtime behavior and reflection. |
| Ordinary functions and closures | Pass for tested forms | Emitted, with the Qin function model used by some forms | `QinCoreFeatureAcceptanceSmokeTestMain` checks calls and closure state. |
| `async function`, `await`, use of `undefined` as a value, binding, or type | Syntax covered by source validation | Rejected before emission | Source diagnostics checked by the synchronous and null-only smoke tests. |
| `Iterator.from(...).map(...)` and tested ES2025 Float16 calls | Pass in recorded probes | Emitted in recorded probes | Recorded probes fail at runtime. See the [ES2025 migration notes](../../docs/spec/jvm-js-non-goals-and-java-migration.md#8-es2025-检查项与-java-做法). |

A runtime-verified case may call a Qin runtime helper. A direct JVM method or
field is a separate claim, supported by an artifact inspection such as the
signature checks above. For entries that cite only a parser smoke, the
class-output and runtime stages are unverified. [Acceptance ledger](../../docs/spec/jvm-js-subset.md)

### Verified / Supported

- `const`, `let`, `var`.
- Function declarations and function expressions.
- Arrow functions, including lexical `this` smoke coverage.
- Class declarations, class fields, inheritance, `super`, and selected private/static private field paths.
- Object and array literals.
- Object and array destructuring/pattern declarations.
- Spread in arrays and objects.
- Template literals and selected tagged template behavior.
- Member access, optional member access, and nullish/optional member smoke coverage.
- Binary, logical, unary, conditional, assignment, compound assignment, and update expressions.
- `if`, `for...of`, `for...in`, selected `switch`, and `try/catch`.
- `new` expressions and constructor dispatch.
- Decorator-adjacent syntax for Qin/JVM metadata flows, including Spring-style annotation lowering.
- Type annotations, typed fields and JVM interfaces. `QinTypeAliasSmokeTestMain` verifies local and cross-module aliases, including scalar, nullable, array, callable and Java types, generic aliases with default type arguments, and imported aliases for interface inheritance. Its classfile checks cover fields, constructors and methods.
- Java generic member signatures preserve concrete type arguments for fields, constructors, methods and generated property accessors. `QinTypeAliasSmokeTestMain` verifies nested generics on classes and interfaces through reflection and execution.
- `QinGenericDeclarationSmokeTestMain` verifies class and interface type variables in JVM signatures, unbounded and single reference-bound erasure, applied parameter types, generic interface inheritance, specialized JVM bridges for string and numeric methods and properties, and method-owned type variables with Java reflection.

### Partial

- Function runtime execution currently uses a Qin function model/interpreter path for many JS functions.
- Large function-heavy bundled npm packages stress the current function-model/classfile backend.
- Qin collection iteration has runtime coverage. The full JavaScript iterator protocol is outside the verified surface.
- TypeScript support is practical syntax compatibility, not a full TypeScript type-checker.
- Tested same-module generic call and construction bounds have compile-time diagnostics, including module constants with a type annotation or a statically known initializer. Local shadowing is respected. Named, default, and namespace imports have tested call-bound cases, including re-exported functions and imported constructors and methods with a Java upper bound. Tested alias bounds cover matching scalar types, Java reference assignability, defaults, definition-module resolution, and same-module classes that inherit or implement the required nominal type. A callable field declared with an alias is verified inside declaration methods. Direct invocation of a callable field from module top-level code has a known method-resolution gap.

### Not Current Scope

- Full TS type-level programming.
- JavaScript generators and their suspension protocol. Tested generator forms receive a JVM source diagnostic.
- Exact JS `this`/`arguments` historical edge-case parity.
- Exact `==` coercion parity.
- Exact sparse-array behavior.
- Exact source-map-grade JS stack/debug parity.

## 3. JS Builtin Runtime Surface

### Verified / Supported

- `console.log`, `debug`, `info`, `warn`, and `error` are verified on emitted JVM classes. The first three use JVM stdout and the last two use stderr. See the [per-method JVM checks](../../docs/spec/jvm-js-subset.md#common-jvm-built-ins).
- `Math`: selected numeric functions such as `random`, `abs`, `floor`, `ceil`, `max`, `min`, `round`, `trunc`, `pow`, `sqrt`, `sin`, `cos`, `tan`, `log`, `exp`.
- `JSON.parse` and `JSON.stringify`, including selected replacer behavior.
- `Number`: `parseInt`, `parseFloat`, `isNaN`, `isFinite`, `isInteger`, `isSafeInteger`.
- `String`: selected member operations including `substr`, `lastIndexOf`, `valueOf`, and template/tagged-template paths.
- `Array`: selected mutation/iteration operations including `concat`, `flat`, `shift`, `unshift`, `forEach`-style callback paths, length assignment, spread, and `for...of`.
- `Object`: selected Qin object paths for `keys`, `values`, `entries`, `hasOwn` and `assign`.
- `Map` and `Set`: Qin runtime object implementations with identity-aware key handling. `QinMapEntriesAndNullSmokeTestMain` verifies Map entry construction, duplicate-key updates, keys/values/entries, for-of, forEach, null keys/values, copy construction and deletion through emitted `.class` execution.
- Set-to-Set `union`, `intersection`, `difference`, `symmetricDifference`, `isSubsetOf`, `isSupersetOf`, `isDisjointFrom` are verified through emitted `.class` execution by `QinSetOperationsSmokeTestMain`. Operations preserve receiver insertion order and return new sets. Inputs use Qin Set objects.
- `Date.now`.
- `RegExp`: verified `escape`, selected literal and replace/capture paths, and `g/y` match position. `QinRegExpJvmSmokeTestMain` runs the emitted `.class` and checks null results, UTF-16 escaping, ordinary named captures, match metadata, named replacement text, callback arguments, sticky search and replacement, zero-width splitting, and Unicode advancement after an empty match.
- `Error`, `TypeError`, `RangeError`, and selected error-message behavior.
- `Symbol.iterator` returns the same value with dot and bracket access in a compiled JVM module. `Symbol.hasInstance` is admitted and the standalone read probe returns null.
- `TextDecoder`.
- Typed arrays: selected `Uint8Array`/typed-array construction, proto/member, and `subarray` paths.

### Verified compile-time diagnostics

- Invalid JVM RegExp literals report `QIN_JS_UNSUPPORTED_REGEXP_LITERAL`. The smoke covers duplicate group names, unknown or duplicate flags, malformed patterns and exact source positions. Direct `new RegExp` with an unshadowed builtin and unescaped string literals reports `QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR` for invalid patterns or flags. Browser output retains browser flags.
- Tested advanced Symbol references report `QIN_JS_UNSUPPORTED_SYMBOL`.
- JVM source rejects `new Proxy(...)` with `QIN_JS_UNSUPPORTED_PROXY`.

### Partial

- Prototypes, descriptors, accessors, and inherited members are Qin-owned implementations with growing smoke coverage, not V8 identity.
- JVM compilation rejects direct attribute-only descriptor literals on builtin `Object.defineProperty` and `Object.defineProperties` with `QIN_JS_UNSUPPORTED_OBJECT_DEFINE_PROPERTY`. Existing value and getter compatibility paths are exercised by `QinJsAccessorDefinePropertySmokeTestMain`.
- Qin uses synchronous source calls. Explicit Java concurrency APIs provide JVM task execution.
- Qin source uses `null`. `undefined` values, bindings and types are rejected before JVM and browser Qin lowering. `void` expressions evaluate the operand once and produce `null`. `QinNullOnlySyntaxSmokeTestMain` verifies diagnostics, empty-value behavior, and object rest parameters in JVM classes and browser output. Covered forms include default values, numeric keys, and one-time evaluation of computed keys.

### Not Current Scope

- Full ECMAScript object-model edge-case parity.
- Full property descriptor / Reflect surface.
- Full Symbol-heavy metaprogramming parity.
- Exact Promise/microtask/event-loop behavior. An unshadowed `Promise` reference in JVM source reports `QIN_JS_UNSUPPORTED_PROMISE`. Selected browser globals and JavaScript timers report `QIN_JS_UNSUPPORTED_BROWSER_GLOBAL`. The JVM permits statically named members and `typeof globalThis`. A dynamically computed global key reports `QIN_JS_UNSUPPORTED_DYNAMIC_GLOBAL_KEY`. Passing, exporting, assigning, or destructuring the builtin global object as a value reports `QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE`. Browser output and ordinary local bindings are available.
- `eval`.
- `new Function`.

## 4. Node-Style Host Surface

Node support is a selected host adapter layer, not the Qin platform definition.

### Verified / Supported Subset

- `fs` / `node:fs` namespace marker.
- `fs.existsSync`.
- `fs.writeFileSync`.
- `fs.appendFileSync`.
- `fs.mkdirSync`, including selected `{ recursive: true }`.
- `fs.createWriteStream` with `write`, `end`, and no-op `on`.
- `path` / `node:path`.
- `path.dirname`.
- `path.join`.
- `path.resolve`.
- `url` / `node:url`.
- `url.fileURLToPath`.
- `util` / `node:util`.
- `util.deprecate`.
- `process` / `node:process`.
- `process.cwd`.
- `diagnostics_channel` / `node:diagnostics_channel`: selected `channel`, `tracingChannel`, publish/subscribe no-op shape, `traceSync`, and `tracePromise`.

### Partial

- These APIs are Java-backed compatibility adapters for npm package execution.
- They are synchronous and minimal by design.
- Stream/event behavior is intentionally not Node-equivalent yet.
- `process` is a narrow namespace, not full Node process state.

### Not Current Scope

- `child_process`.
- `worker_threads`.
- `cluster`.
- Full `fs` async API.
- Full Node stream/event behavior.
- Full `process` parity.
- Full package loader / resolution parity.
- Native addons / N-API.

## 5. Current Large npm Package Boundary

Small Qin-compatible npm packages can run through the current pipeline.

Large bundled compiler packages expose the current architecture boundary:

- `@vue/compiler-sfc` can be resolved and parsed.
- The current linked-source/single-class JVM emission path is too heavy for it.
- The blocker is not currently an unsupported syntax such as `Proxy` or `eval`.
- The blocker is package compiler architecture: module-level compilation, class caching, and function-body emission need to replace giant linked class emission.
- The dynamic import runtime registry is the intended loading boundary for those future compiled module artifacts.
- Large interpreted function models now have a runtime registry boundary as well. The remaining compiler work is to emit
  function-model artifacts and register them instead of embedding every large AST model into one generated class.

## 6. Long-Term Direction

The long-term Qin-compatible npm path should be:

- fail fast on unsupported language or host capabilities
- keep Qin ESM as the normative module model
- grow host adapters only when they are explicit and documented
- compile npm packages module-by-module or file-by-file
- cache generated classes per package/module
- compile function bodies to JVM methods/classes where practical
- keep function-model interpretation as a compatibility tool, not the only large-package execution path

## Qin JVM core acceptance, 2026-12-01

`QinCoreFeatureAcceptanceSmokeTestMain` builds real JVM `.class` files, loads the generated entry and checks 113 named examples. Each example covers its listed inputs.

| Area | Verified examples |
| --- | --- |
| String | length, slice, includes, startsWith, endsWith, split, replace, toUpperCase, toLowerCase, interpolation |
| Array | length, push/pop, slice, map/filter/find, some/every/reduce, for-of, rest/spread, empty pop/find, empty some/every/reduce |
| Object | literals, spread, destructuring and defaults |
| Functions | default parameters, closures, lexical state updates |
| Control flow | if/else, for, while, switch, break/continue, throw/catch/finally, return through finally |
| Map/Set | basic mutation and membership, Map entry construction and for-of |
| JSON | parse/stringify composition |
| Math | abs, floor, ceil, min/max, round including negative halves, sqrt, pow, trunc |
| RegExp | test, exec capture, match capture, global replacement with captures |
| Empty values | nullish coalescing, optional call, strict equality |

Additional focused acceptance entries cover synchronous source rejection, null-only source rejection, Set algebra, Map null entries, JSON static import attributes and JSON computed input. The acceptance ledger records the completed static module, Java interoperability, and regular-expression checks. General type constraints, numeric policy, complex browser parameter defaults, and final regression checks remain in progress.

`QinDeclaredOptionalPropertySmokeTestMain` covers nine declared-method property-read cases through emitted classes, including null, zero, false, nested optional properties and single receiver evaluation. QinDeclaredOptionalInvocationSmokeTestMain adds 16 emitted-class checks for optional indexing and receiver calls, lazy dependent expressions, void-to-null results and nullish fallback. QinDeclaredOptionalCallableSmokeTestMain adds 15 emitted-class cases for nullable functions and bound methods, including callable properties, single callee evaluation, lazy arguments, statement position and object property values. QinDeclaredOptionalChainSmokeTestMain adds 33 emitted-class cases for continuous property, index and receiver-call chains, parenthesis boundaries, normal null-field exceptions, lazy dependent expressions and temporary-name collisions. Generated JavaScript conditionals are executed through the Qin module compiler to verify lazy branch selection. QinTypedCallableReturnSmokeTestMain adds 32 emitted-class cases for annotated callback return values, callback properties, local aliases/results, returned functions, bound methods and nullable call chains. Its IR serialization checks cover current and legacy type metadata. QinDeclaredBooleanStringSmokeTestMain adds 12 emitted-class cases for primitive/nullable boolean toString, optional chains, null exceptions and single receiver evaluation. Full callable parameter signatures and overload resolution remain pending. The current goal acceptance ledger is maintained in `docs/spec/jvm-js-subset.md`.

`QinJvmSourceInterfaceSmokeTestMain` verifies actual JVM interfaces from Qin source, multiple interface inheritance, class implementation, typed nullable method returns, interface-typed constructor fields, abstract property accessors, inherited class implementation and constructor parameter properties/defaults. Eight invalid interface forms fail compilation with `QJS2031`. Readonly enforcement and general structural object assignment remain pending. The generic declaration and cross-module tests cover the documented interface bridges and imports.

`QinCrossModuleInterfaceSmokeTestMain` verifies 21 groups for ordinary/type-only/aliased interface imports, named and type-only re-exports, star re-exports, interface inheritance and imported class type aliases. Emitted classes retain actual interfaces, implementation relationships, method signatures and typed service fields. Type-only dependency modules are compiled with their declarations and excluded from module execution, including memory/session/disk-cache runs. Dependency fingerprints include type sources. The acceptance ledger details the verified namespace types and type-only export-all forms.
