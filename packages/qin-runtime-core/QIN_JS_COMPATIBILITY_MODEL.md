# Qin JS Compatibility Model

This document defines the normative JavaScript/TypeScript compatibility boundary for Qin.

It answers one core question directly:

- If Qin accepts `.js`, `.ts`, and `.qin`, which JS/TS capabilities are part of Qin's real support target?

The answer is:

- Qin should support a deliberate, documentable JS/TS subset as part of Qin's own language/runtime model.
- Qin should not promise full ECMAScript engine parity or full Node compatibility.

Related documents:

- `QIN_LANGUAGE_TARGET_MODEL.md`
- `QIN_BACKEND_MODEL.md`
- `QIN_BUILTINS_STRATEGY.md`
- `QIN_NPM_COMPATIBILITY_POLICY.md`
- `QIN_HOST_CAPABILITY_MODEL.md`
- `QIN_JS_ON_JVM_FEASIBILITY.md`
- `QIN_CURRENT_SUPPORT_MATRIX.md`

## 1. Core Position

Qin is:

- an ESM-style language platform
- `.qin` source with Qin-compatible `.js`, `.mjs`, and `.ts` inputs on the JVM route
- JVM-native on the backend
- JS-emitting on the frontend

Qin is not:

- a full JavaScript engine
- a full TypeScript compiler replacement
- a Node-defined runtime surface

So Qin compatibility should be described as:

- source compatibility where it serves Qin's language goals
- runtime compatibility where it fits Qin's own backend/frontend model
- target-filtered ESM compatibility, not universal ECMAScript compatibility

The most important filter is target feasibility:

- In both `app/` and `main/`, Qin core ESM syntax is admitted only where it can lower cleanly to Qin IR and predictable JVM `.class`.
- `app/` may accept frontend input surfaces such as `.js`, `.ts`, `.vue`, and `.ovs`, plus browser host capabilities, but those do not broaden Qin core semantics.
- In `shared/`, MVP code should be `.qin` only and must stay inside the intersection supported by both the JS backend and JVM `.class` backend.
- Future `shared/` `.java` must be a Qin-managed portable Java subset, not arbitrary JVM Java.
- A feature is rejected when its clean `.class` mapping would be hard, ugly, or would weaken Qin's static structure.

## 1.1 Static Class-Lowerable Rule

Qin support is defined by static semantics, not by whether a JavaScript engine could execute the source dynamically.

For `.ts`, `.js`, and `.qin` inputs, Qin's goal is to compile the static ESM/Qin/TypeScript-like subset to native JVM `.class` code. Static TypeScript-like source is supported when its runtime meaning can be known at compile time; dynamic TypeScript/JavaScript patterns are unsupported instead of being delegated to a broad JavaScript runtime.

Supported means:

- the parser can produce a stable Qin/Slime AST for the syntax
- lowering can map the AST to Qin IR without guessing runtime object shapes
- JVM lowering can emit predictable `.class` code with fixed fields, fixed methods, normal virtual dispatch, explicit collection/map operations, or Qin-owned builtin APIs
- frontend JS emission can preserve the same semantics without adding a second accepted language path

Unsupported means:

- the feature requires full JavaScript object-model fidelity, prototype-chain fidelity, property descriptor fidelity, `Proxy`, `Reflect` full-surface parity, `eval`, `Function(...)`, `with`, CommonJS loader behavior, exact Node/V8 runtime behavior, or other hard dynamic JS engine semantics
- the compiler would need dynamic member lookup on unknown object shapes, dynamic method invocation by string, runtime prototype walking, generated compatibility adapters for multiple AST/CST shapes, or broad catch-and-continue behavior to make the feature appear successful
- clean `.class` lowering would be hard, ugly, unstable, or would weaken Qin's static structure

`as any` is not itself a dynamic runtime feature because TypeScript erases it. It becomes relevant only when it hides runtime dynamic behavior such as `obj[key]` on an unknown shape, `fn.call/apply/bind`, optional dynamic method calls, prototype walking, or multi-shape adapters. If the member is a real fixed class method or field, fix the Qin type/interface model so the compiler can see it statically instead of treating the call as dynamic JavaScript.

### 1.1.1 Static Admission Gate

Every new Qin `.js`, `.ts`, `.qin`, generated TypeScript, npm package, or
runtime helper shape must pass this admission gate before it belongs to the
standard Qin path:

- the receiver/base type is statically known, or is an explicit Qin-owned
  builtin/container type
- the field, method, constructor, or operator name is statically known, unless
  the value is an explicit `Map`/`Dict`/indexed collection
- arity, overload, and default-argument behavior are statically known or
  represented by a Qin-owned overload/default lowering rule
- lowering targets fixed `.class` fields, methods, constructors, interfaces,
  records, explicit collection APIs, or Qin-owned builtin APIs
- frontend JS emission and JVM `.class` emission preserve the same Qin
  semantics instead of creating two accepted language paths

If a shape fails this gate, the default action is to reject it with a clear
diagnostic or keep it outside the MVP support surface. On the JVM `.class`
path, do not downgrade a failed admission to a warning-only helper; emit a
hard compile-time error at the owning backend boundary. Do not add dynamic
runtime compatibility merely because a JavaScript engine or third-party npm
package could execute it.

For third-party packages, failing this gate is an operator decision point. Do
not silently adapt the package, broaden Qin runtime compatibility, or introduce
a second execution path. Report the package, exact unsupported shape, why it
cannot be lowered statically, and the available Qin-owned choices such as
rejecting the package, writing a facade, selecting a different package entry, or
changing project source with approval.

### 1.1.2 Generated Static Output Rule

Generated TypeScript produced from Java Slime/Subhuti/Qin sources is expected
to preserve Java's static intent. Java source being static is not enough by
itself: the Java-to-TS backend must also emit TypeScript shapes whose receiver,
method name, and arity are fixed enough for Qin IR and JVM `.class` lowering.
If static Java source is emitted as dynamic JavaScript behavior, that is a
generator/backend/lowerer defect, not an accepted compatibility feature.

Allowed generated wrappers are implementation details only when they encode
static facts. For example, a generated callback wrapper for `Class::method`
may use an arrow function, but it must know whether the method is static or
instance-bound and must trim callback metadata to the admitted Java arity. A
generated `.bind`, `.call`, or `.apply` shape is not automatically accepted as
general JavaScript dynamic support; it is accepted only when the compiler can
prove the receiver/method/arity contract and the wrapper lowers to fixed
`.class` behavior.

If generated parser TS contains dynamic-looking code that cannot be tied to a
static Java/Qin source fact, fix the generator/backend/lowerer to emit a
static shape, or reject generation. Do not repair generated output by hand,
do not add broad runtime `call/apply/bind` compatibility, and do not add a
legacy parser or CST/AST fallback to hide the issue.

Generated dynamic-looking wrappers must have executable admission coverage.
`QinGeneratedTsStaticAdmissionAudit` is the current hard gate for generated
Slime/Subhuti parser TS: it scans generated ESM outputs for `.call`, `.apply`,
and `.bind`, rejects unproven shapes such as `method.call(receiver)`, and only
allows patterns that preserve fixed Java/Qin facts, including generated static
class methods named `call`, generated bound receivers, Java functional
receivers emitted through `__qin_java_functional(...)`, and fixed helper
wrappers whose receiver and arity are known. The shared
`QinJavaProjectJsCompiler.compileSuperclassClosureEsmTsFiles(...)` exit now runs
that audit before writing the generated ESM package, so
`QinJavaProjectSlimeParserTsEsmFilesSmokeTestMain` and the other TS ESM smokes
exercise the same compiler gate.

The long-term invariant is: supported Java source constructs must compile to
generated TypeScript that remains statically admissible under this gate. Existing
generated dynamic-looking wrappers are acceptable only while each occurrence is
either proven static or being removed as migration debt.

Generated Java/Subhuti/Slime TypeScript must preserve Java member names even
when the name is a JavaScript keyword token such as `await`, `yield`, `class`,
or `return`. These names are static class/object member names, not dynamic
member lookup. The owning parser rule is the property-name/member-name position:
`ClassElementName`/`LiteralPropertyName` should admit the standard
`IdentifierName` token set there, while expression, top-level `await`, dynamic
string lookup, and unknown-receiver calls remain rejected by the normal static
admission gate. Do not escape a Java API method to `__qin_*` merely because the
target lexer tokenizes the source spelling as a keyword.

Generated Java/Subhuti/Slime TypeScript class metadata must also preserve the
generated-local type owner. When `__qin_java_class_info__` carries metadata such
as `com.slime.ast.AstNode` and the current generated program declares the
flattened local owner such as `com_slime_ast_AstNode`, the JVM backend must
resolve to that local generated class/interface before falling back to a real
Java SDK class. Emitting the original Java class token in that case breaks
static `instanceof`/filter contracts for generated nodes and is a backend
resolution defect, not permission for runtime dynamic adaptation.

Generated class values are source-visible static class values. When Qin admits
`typeof` on a statically known generated Java/Qin/Slime/Subhuti class value,
the JVM module-class runtime must preserve JavaScript class semantics and
return `"function"`. Returning `"object"` for a `Class<?>` value is a runtime
semantic defect, not permission to add dynamic export probing or package-shape
fallback. This rule is limited to statically known class values; unknown
receivers and string-selected lookups remain governed by the Static Admission
Gate.

### 1.2 Source-Shape Preservation Rule

When Qin accepts a TypeScript/JavaScript source form, the JVM `.class` path should preserve the same public source-level call and member shape wherever the semantics are static and Qin-owned.

For example, if source code validly calls `SlimeAstCreateUtils.createCallExpression(callee, args, loc)`, the correct long-term model is for the Qin-visible Java/class API, generated facade, overload, or lowering rule to support that same source-level call shape. Qin should not force Qin-owned TS/JS authors to rewrite a valid static source call into a different low-level Java constructor shape such as adding internal-only flags or implementation parameters, unless Qin deliberately changes the source API itself and updates all callers as one standard.

Same source-level shape means the supported source-visible API and the Qin-visible `.class` API stay isomorphic: the same import/export surface, member or method name, argument order, admitted arity, and default-argument meaning. The emitted `.class` implementation may use helper overloads, bridge classes, or internal constructors, but those are implementation details hidden behind the Qin-visible facade. Source code that is already inside Qin's supported static subset should not be rewritten just to match an internal Java signature.

This rule keeps `.class` output aligned with source semantics:

- supported syntax and APIs should compile to fixed fields, fixed methods, overloads, default arguments, generated facades, or typed helper APIs that preserve the admitted source meaning
- internal Java implementation details may differ, but they must stay behind the compiler/runtime boundary
- if the target class API cannot represent an admitted static source call, fix the Qin-visible API, generated facade, overload/default-argument lowering, or static type model
- do not repair such mismatches by adding fallback call paths, broad dynamic reflection, null-return-on-miss behavior, or caller-side rewrites that only avoid the failing call
- wrong method names, unsupported arity, unsupported types, or ambiguous overloads must fail clearly at compile time when possible, otherwise at the exact runtime bridge boundary

### 1.3 Dynamic Indexing And Map/Dict Rule

`object[name]` is supported only when the compiler can prove the base value is an indexable collection shape.

Accepted `.class`-lowerable cases:

- `const table: Map<K, V> = ...` or another explicit Qin-owned map/dictionary type.
- `const table = new Map<K, V>()` or `new Dict<K, V>()` where the constructor fixes the runtime shape.
- An object literal in a contextual `Dict`/map position, such as `const table: Dict<string, V> = { ... }`.
- A compiler-owned AST/token/field table type whose API explicitly defines dynamic lookup and lowering to `get`/`set`.

Rejected cases:

- `const x = someFunction()` followed by `x[name]` when the return type is unknown.
- `const x = importedValue` followed by `x[name]` when the imported symbol has no Qin-visible map/dictionary type.
- `const x = { a: 1 }` followed by arbitrary `x[name]` without a contextual dictionary type.
- Treating every untyped variable as a map just because Qin cannot infer its type.

Unknown type must remain unknown and fail with a clear compile-time diagnostic that asks the author to add a Qin-visible type, constructor, or dictionary annotation. It must not silently become `Map`, because that would hide mistakes, erase fixed class/member semantics, and reintroduce dynamic JavaScript object-model compatibility through a different name.

Lowering rule:

- Proven map/dictionary indexed reads lower to the target's explicit lookup operation, such as JVM `Map.get(key)`.
- Proven map/dictionary indexed writes lower to the explicit update operation, such as JVM `Map.put(key, value)`.
- Fixed fields and fixed methods use normal field/method access, not map lookup.
- Parser/compiler parameter bags and similar fixed-shape data should be modeled as classes/records/interfaces, not downgraded to maps.

### 1.4 Decorator Compile-Time Lowering Rule

Decorators are supported only when Qin can lower them through a static,
Qin-owned compile-time path. Qin should learn from TypeScript, Babel, SWC, and
similar lowerers by treating decorator syntax as source metadata plus a
compile-time rewrite, not as a requirement that the target runtime natively
understand decorators.

Accepted Qin-owned decorator forms:

- decorators whose target is statically known, such as a class, method, field,
  parameter, or parser rule
- decorators whose implementation is a Qin-known compiler hook, metadata
  mapping, wrapper generation rule, initializer rule, or JVM annotation emit
  rule
- decorators whose lowered `.class` output preserves the admitted source API
  shape and clear error behavior

For example, a parser source method annotated with `@SubhutiRule` should compile
to a static `.class` wrapper, rule metadata, or rule table that preserves the
same rule-wrapper semantics. Runtime parser enhancement is not a current Qin
standard path and must not become a fallback for a missing static lowerer.

Java annotations can express metadata on emitted `.class` files, but they do
not by themselves replace TypeScript decorator behavior such as wrapping a
method, replacing a descriptor, registering a parser rule, or scheduling an
initializer. If a Qin-owned decorator needs behavior, the Qin compiler must emit
that behavior explicitly as generated wrapper methods, metadata tables,
initializer calls, JVM annotations plus processors, or another fixed target
structure.

For Qin-owned static `.class` emission, the implementation preference is JDK
Class-File API first when it supports the needed bytecode feature. ASM is a
mature external bytecode toolkit and can be used as a design reference or gap
evaluation point, but the standard Qin route should stay on the current
Class-File API path instead of switching bytecode libraries without a concrete
missing capability. Runtime bytecode generation is not part of this static
emission model.

Rejected decorator forms:

- decorators whose result depends on unknown runtime object shapes
- decorators that replace classes or methods through arbitrary JavaScript
  descriptor mutation
- decorators that require prototype mutation, prototype walking, `Reflect`
  full-surface semantics, `Proxy`, `eval`, or `new Function`
- third-party decorator libraries whose semantics require a JavaScript engine
  compatibility layer instead of a Qin-owned static lowering contract

Unsupported decorator forms should fail early with a clear diagnostic. Do not
repair them with runtime reflection, broad dynamic helper calls, or source
rewrites that hide the missing lowerer.

## 2. Supported-by-Design Surface

The following categories are part of Qin's intended mainline compatibility target.

Support-target clarification:

- the items below are the features Qin should actively try to support
- exact Node/V8 identity is not required unless explicitly stated
- see `QIN_JS_ON_JVM_FEASIBILITY.md` for priority and deferred-feature rationale

### 2.1 ESM Module Model

Qin should support:

- `import` / `export`
- named exports
- default exports
- alias imports such as `import { foo as bar } from "..."`
- scoped package specifiers such as `@scope/pkg`
- mixed workspace imports across legal zone surfaces

Qin should remain:

- ESM-first
- CommonJS-non-normative
- target-aware: ESM syntax is filtered by the active zone and backend

## 2.2 Core JS Syntax

Qin should support ordinary modern JS authoring patterns such as:

- `const` / `let`
- functions
- classes
- arrow functions
- object literals
- array literals
- template strings
- destructuring
- spread syntax
- default parameters
- `if` / `for` / `while` / `switch`
- `try` / `catch` / `finally`

## 2.3 Core TS Surface

Qin should support the practical TypeScript-like authoring surface that helps mixed-source migration and package reuse.

That includes:

- type annotations
- interface declarations
- type aliases
- typed class fields and methods
- ordinary generic declarations
- decorator-adjacent authoring patterns that Qin maps to its own lowering/runtime path

This does not mean Qin must immediately support:

- the full TypeScript type-checker feature set
- advanced type-level programming
- every TS-only emit edge case
- `.ts` as an ordinary `shared/` source surface

## 2.4 Qin-Owned Builtin Surface

Qin should support a practical JS-style builtin layer, including:

- `console`
- `Math`
- `JSON`
- `Array`
- `Map`
- `Set`
- `Object`
- `Number`
- `String`
- `Boolean`
- `Date` selected surface
- `Error`
- `RegExp` selected surface

These builtins are:

- Qin-defined at the language/runtime level
- Java-backed on the JVM target
- not required to match Node/V8 edge cases exactly
- statically owned by Qin runtime facade classes when they are JS builtins.
  For example, source-level `Set<T>` and `new Set()` lower to
  `com.qin.lang.runtime.JavaEsmSetObject`, with fixed `size`, `add`, `has`,
  `delete`, `clear`, `forEach`, and `values` members. They must not be
  rewritten to `java.util.Set`; Java SDK collection facades such as
  `__QinJavaUtilSet` are the separate route for real JDK collection APIs.

See `QIN_BUILTINS_STRATEGY.md`.

## 2.5 Priority Support Target

The following groups should be treated as active support targets for Qin-on-JVM:

- ESM module authoring
- modern JS syntax used in ordinary application/tooling code
- practical TS surface
- classes/functions/closures
- decorators mapped into Qin/JVM metadata flow
- Qin-owned builtin subset
- simple pure ESM and compiler/tooling-oriented npm packages that fit the active target

This is the mainline implementation direction.

## 2.6 Current Proven Runtime Subset

The following runtime shapes are already proven by smoke coverage and should be treated as part of Qin's current working JS/npm subset:

- bare ESM package import
- named/default export consumption
- array `for...of`
- template literals
- `+=` compound assignment
- `++` update expressions
- `try` / `catch`
- `new Error(...)`
- member access such as `error.message`

This is still a subset, not a claim of full JS engine parity.

## 3. Explicit Non-Goals

See the [Qin JVM non-goals and Java migration guide](../../docs/spec/jvm-js-non-goals-and-java-migration.md)
for the rationale, Java equivalents and current diagnostic evidence for each feature family.

The following are not normative support goals in the current Qin architecture direction:

- full ECMAScript edge-case parity
- exact prototype/object-model fidelity
- `delete obj.x` fidelity
- sparse-array fidelity
- exact `this` / `arguments` edge-case parity
- full coercion parity for `==`
- ECMAScript `undefined` values, bindings, and types
- full ECMAScript `NaN` and numeric coercion parity
- `Symbol`-heavy runtime semantics
- full prototype-chain fidelity
- full property descriptor semantics
- `Proxy` as a required compatibility baseline
- `Reflect` full-surface parity
- `eval`
- dynamic `Function(...)`
- exact generator/runtime-engine parity
- source-map-grade native-JS debug fidelity as a language baseline
- `with`
- CommonJS semantics
- automatic Node loader parity
- exact Promise/microtask semantics
- exact Node event-loop semantics
- full Node builtin parity
- native addon / N-API compatibility

These are expensive, high-instability areas that would pull Qin toward "rebuild a JS engine" instead of "build a coherent JVM fullstack language".

## 4. Synchronous Execution And Empty Values

Qin source functions use synchronous calls. The compiler rejects `async` functions and `await` expressions in JVM inputs and browser `.qin` source. Frontend RPC lowering generates the browser transport waits after source validation. Java concurrency APIs provide explicit JVM task execution. Ordinary browser `.js` and `.ts` follow the frontend toolchain's rules. [Execution and concurrency](QIN_ASYNC_MODEL.md)

Qin source uses `null` for empty values. `undefined` values, bindings and types receive a compile-time diagnostic. `void` expressions evaluate the operand once and produce `null`. Ordinary property names retain their member-name meaning.

The current acceptance boundary and remaining empty-value checks are recorded in `docs/spec/jvm-js-subset.md`, `QinSynchronousSyntaxSmokeTestMain` and `QinNullOnlySyntaxSmokeTestMain`.

## 5. Compatibility Tiers

When deciding whether a JS/TS capability belongs in Qin, use these tiers.

### Tier A: Core Compatibility

This should be supported proactively because it is central to Qin's language promise:

- ESM imports/exports
- ordinary modern JS syntax
- practical TS authoring syntax
- Qin builtin subset
- ordinary classes/functions/closures/object literals
- syntax that remains cleanly `.class`-feasible on JVM targets

### Tier B: Valuable but Host-Sensitive

This may be supported incrementally where real package pressure exists:

- selected filesystem/path abstractions
- selected URL/buffer-like host utilities
- selected package-resolution conventions
- selected async interop adapters
- simple npm package shapes that are frontend-safe, JVM-safe, or explicitly wrapped per target zone

These should be host-model-driven, not blindly copied from Node.

### Tier C: Deferred or Rejected

This should not be treated as core language scope:

- V8/Node edge-case fidelity
- exact microtask/event-loop behavior
- native addon support
- highly dynamic metaprogramming as a compatibility baseline
- object-model fidelity work whose main payoff is engine parity rather than Qin language value
- npm packages whose correctness requires JS engine features that do not compile cleanly to JVM `.class`

## 6. Definition Of Success

This model is successful when:

1. Qin can honestly claim mixed-source `.js/.ts/.qin` support without implying full Node parity.
2. The supported subset is stable enough for real compiler/tooling packages.
3. Unsupported capabilities fail for principled reasons, not by accident.
4. Qin gains package reuse without surrendering its own language/runtime identity.
