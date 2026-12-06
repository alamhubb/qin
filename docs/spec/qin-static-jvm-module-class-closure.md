# Qin Static JVM Module Class Closure Ledger

Last updated: **2026-07-31 03:55 +08:00**.

## Goal

Prove Qin's static ESM/Qin/TypeScript-like source path can lower module-level
class declarations, imported class values, export slots, class literals,
constructors, and inheritance into the standard JVM `.class` backend without
adding JavaScript dynamic compatibility or fallback execution.

This is a fresh post-generated-TS-closure denominator. The completed generated
TS audit ledger remains historical evidence only; this ledger tracks the active
module-class hardening stage.

## Acceptance Conditions

The current stage reaches `100%` only when all of these are true in the current
worktree:

1. Named imported classes lower to declaration class literals and execute
   through JVM module classes.
2. Default-exported and re-exported class values preserve export-slot aliases,
   lower to declaration class literals, compile declaration classes, and execute
   through JVM module classes.
3. A real generated-parser-adjacent module graph such as `CssTsParser.ts`
   compiles module classes and declaration classes with the cross-module
   declaration index.
4. Generated Slime/Subhuti parser TypeScript static admission remains active
   and rejects unproven dynamic `.call/.apply/.bind` shapes.
5. Qin CLI/JVM validation for this stage is run sequentially on Windows so
   temporary launcher argfiles and compile locks cannot race.
6. Current-unit code and ledger changes are committed and pushed when practical,
   with unrelated dirty files excluded.

## Progress Scales

Overall active goal: **70.0%**. The whole active Qin static JVM/fullstack goal
continues beyond this stage; `100%` means Qin can proceed to the next broad
phase with this module-class hard gate complete.

Major item: **100.0%** for **编译期硬门禁 + 跨 module class/export/class literal 闭环**.
Its `100%` gate is all acceptance conditions above passing plus current-unit git
hygiene.

Active small item: **100.0%** for **默认导出 class 跨 module 闭环补强**.
Its `100%` gate was a focused smoke that covers default export class,
default import, re-export alias, cross-module inheritance, class literal,
declaration `.class` compilation, and runtime execution.

## Weighted Plan

| ID | Gate | Weight | Accepted | State | Evidence |
|---|---|---:|---:|---|---|
| M1 | Existing cross-module class/import implementation audited | 20% | 20% | Complete | `QinDirectClassImportModuleSmokeTestMain`, `QinDeclarationClassExportSlotAliasSmokeTestMain`, and `QinModuleDeclarationClassCompileProbeMain` identify the owning path as module-class export-slot aliases plus the declaration index. |
| M2 | Default/re-export class `.class` closure covered | 25% | 25% | Complete | Added `QinDirectClassDefaultImportModuleSmokeTestMain`; it passed under strict dynamic semantic mode and sequential module-class validation. |
| M3 | Generated-parser-adjacent declaration graph validated | 25% | 25% | Complete | `QinModuleDeclarationClassCompileProbeMain` passed on `packages/cssts-compiler/src/parser/CssTsParser.ts`, compiling 173 module classes and validating 742 declaration-class index entries. |
| M4 | Generated TS static admission audit remains green | 20% | 20% | Complete | `QinJavaProjectSlimeParserTsEsmFilesSmokeTestMain` passed with `Generated TS static admission wrappers: 782`. |
| M5 | Git hygiene and durable rule capture | 10% | 10% | Complete | Intended current-unit paths were isolated and committed as `Add module class default import closure smoke`; local Qin skills were updated with the sequential-validation reminder. Push gate is recorded in the progress history. |
| **Total** |  | **100%** | **100%** | Complete | Major item is complete; the next active stage must open a fresh major-item denominator instead of reusing this `100%`. |

## Progress History

| Time | Step | Status | Evidence | Progress |
|---|---|---|---|---|
| 2026-07-31 03:47 +08:00 | Real generated-parser-adjacent graph validation | Accepted | `QinModuleDeclarationClassCompileProbeMain` passed on the CSSTS parser entry with 173 module classes and 742 declaration declarations. | Major 0.0% -> 20.0%; overall 65.0% -> 66.0% |
| 2026-07-31 03:50 +08:00 | Default class cross-module smoke | Accepted | `QinDirectClassDefaultImportModuleSmokeTestMain OK` after adding the focused smoke. The first run exposed a smoke-harness issue: barrel/re-export modules with no local classes must not be passed to `compileAllClasses`. The compiler path itself had already lowered and emitted module classes correctly. | Major 20.0% -> 35.0%; overall 66.0% -> 67.0% |
| 2026-07-31 03:52 +08:00 | Sequential regression and generated TS audit | Accepted | Sequential validation passed for `QinDirectClassImportModuleSmokeTestMain`, `QinDeclarationClassExportSlotAliasSmokeTestMain`, and `QinJavaProjectSlimeParserTsEsmFilesSmokeTestMain`; the generated TS static admission audit still reports 782 admitted static wrappers. A previous parallel Qin JVM run produced a temp argfile lock warning, so future Qin CLI validation in this stage is sequential. | Major 35.0% -> 65.0%; overall 67.0% -> 68.0% |
| 2026-07-31 03:55 +08:00 | Current-unit git hygiene | Accepted locally, push pending | Staged only `QinDirectClassDefaultImportModuleSmokeTestMain.java` and this fresh ledger, excluding the pre-existing dirty worktree. Local commit created as `Add module class default import closure smoke`. | Major 65.0% -> 100.0%; overall 68.0% -> 70.0% |

## Project Java dependency loader regression, 2026-11-29

Balance monitoring passed development startup but formal `qin build main/main.qin`
failed resolving `org.postgresql.ds.PGSimpleDataSource`. The declaration emitter
used its host classloader for reflection while project Maven dependencies lived
in the thread context classloader. Constructor, superclass, method, bean property,
annotation, assignability and interface inspection now share that project loader.

`QinProjectJavaDependencySmokeTestMain` creates a dependency visible only to a
project URLClassLoader, verifies host invisibility, compiles a Qin class through
`QinBuildCoordinator`, then executes its constructor, instance method, static
method and bean property access. Expected result is 23. The fixture uses
`getValue()` for the bean property. An initial public-field fixture failed because
this property resolver admits JavaBean getters. That failure is independent of
loader visibility and does not establish direct public-field support.

Development startup and a successful focused test must be accompanied by formal
project build acceptance when compiler reflection or dependency loading changes.

## Spring compilation-unit types, 2026-11-29

The existing `QinSpringMultiSourceServiceHttpSmokeTestMain` started Spring but
returned HTTP 500. Its controller declared `@Autowired service: HelloService`
in a different file from the service. `QinSpringCompileUnit` lowered each source
in isolation and merged the resulting declarations afterward. The field had
already become `java.lang.Object`, so Spring injected a JsonMapper and the
controller failed invoking `message()`.

The compile unit now parses all supplied files and collects their class names
before lowering each source with that shared declaration scope. Imports, ASTs
and source locations stay attached to their individual sources. Single-source
lowering retains its existing scope. The actual field descriptor must reference
the generated service class. The HTTP regression checks that descriptor in both
source orders and verifies the real Spring request returns the service message.
The runnable `examples/apps/qin-spring-hello` separately exercises real Java
Spring annotations, class-level paths, per-request method execution and JSON
responses through the ordinary `qin run` entry point.

## Single-server fullstack Spring MVC, 2026-11-29

The fullstack development and serving entry uses one Spring Boot embedded
Tomcat listener. Qin frontend transforms, static resources, HMR WebSocket,
fluent API routes and real Spring annotation controllers use that server.
The durable API and developer workflow are documented in packages/qin-web/README.md.

`QinHttpApp` supplies native MVC RouterFunctions and explicit Spring component
classes. Each backend generation owns a child Spring context and DispatcherServlet.
The stable servlet dispatches under BuildArtifacts' read lock. Replacement takes
its write lock, waits for in-flight synchronous handlers, closes the old hooks
and context, initializes the new generation, and recovers the old generation if
startup fails. Tomcat owns HTTP parsing and WebSocket framing throughout updates.
Qin's existing module compiler, frontend graph invalidation and browser update
client remain responsible for source changes.

Spring bean lifecycle methods compiled from Qin use the calling class's loader
to find linked ESM export slots. The incoming generation can resolve its exports
before Spring closes the outgoing context. A process-wide lookup would send
the outgoing bean's cleanup to the incoming generation. The balance monitor's
`BalanceMonitorQinSmoke` checks that every replaced generation closes its own
database factories while the new generation keeps collecting.

The frontend catch-all mapping runs after both API mapping styles. A method-only
fallback inside the fluent RouterFunction would intercept an annotated handler
on the same path with a different verb. Keep method mismatch handling in the
late mapping and retain the real shared-path regression. A transient compiler
worker is outside the HTTP server count. Acceptance checks the actual listener,
browser origin, server process and update behavior.

`QinSpringUnifiedServerSmokeTestMain` verifies one real listener, Qin-generated
Spring services/controllers, native fluent routes, shared paths across verbs,
WebSocket frames, replacement waits, startup failure recovery and resource closure.
`QinFullstackSpringHotUpdateSmokeTestMain` edits frontend and backend Qin sources
through the normal watcher, verifies output and WebSocket updates, introduces an
invalid source, and verifies the old API survives until corrected source compiles.
The runnable example is examples/apps/qin-web-unified.

Browser acceptance also exercises the balance-monitoring Vue/OVS page on the
same Tomcat origin, saves an OVS heading, and observes the already-open page
update over its HMR connection. Its PostgreSQL fixture checks collection,
precision, deduplication, three backend updates, lifecycle and failed-build recovery.

The wider frontend regression exposed a runtime context-loader defect while
executing the Vue SFC parser wrapper. Object-method function models created from
runtime maps used the host thread context loader and failed to resolve the
generated module's serialized field references. QinInMemoryJvmRunner now binds
the generated classloader to its execution thread. Its current-thread mode uses
try/finally to restore the caller loader. QinRuntimeContextClassLoaderSmokeTestMain
checks both modes with successive module generations and caller restoration.
QinFullstackVueCsstsFrontendSmokeTestMain retains the actual Vue/CSSTS regression.

The watcher acceptance also registers a Java annotation controller from a Qin
import and edits its Java source. This exposed a CFA emission gap for an imported
Java type used as a value argument, such as `.component(JavaHelloController)`.
The imported type reached emission as an IdentifierReference and raised QJS2008.
The backend now resolves those identifiers against the current program's Java
imports and emits a JVM class constant, after local/declaration shadowing checks.
The constant resolves in the generated module's classloader, preserving the Java
controller's identity across backend generations. The extended file-watcher test
checks its initial response and the changed Java response on the stable listener.
## Vite frontend compiler integration, 2026-11-29

The current fullstack frontend entry uses real Vite middleware hosted by a
Node.js tool worker. The single HTTP and WebSocket listener belongs to Tomcat.
Worker middleware requests and native WebSocket frames travel through stdio and
paired in-memory duplex streams. Backend application execution stays on the
JVM. Frontend application modules are transformed from source/AST to ESM by the
Qin Java compiler and executed in the browser. Node executes Vite, plugins and
project configuration during development/build. Preserve this target boundary.

The runnable contract, configuration and verification entry are maintained in
`packages/qin-web/README.md`. Source resources include the worker and exact npm
lockfile. Runtime extraction uses a content-addressed toolchain directory.

Two rejected integration details have focused regression coverage. Installing
npm tools beside mutable compiler source allowed a later `npm ci` to unlink a
loaded Rolldown native binding and fail with Windows EPERM. Tool source and
lockfile changes must select a different content-addressed directory, with
cross-process installation locking. Production Rolldown logs can write directly
to stdout despite JavaScript console redirection. Worker protocol records carry
an explicit frame prefix, and ordinary output is forwarded as logs. The real
Vite smoke runs production bundling so native progress output cannot silently
corrupt the protocol.

The published `ovsjs@0.2.2` lacks `defineReactiveExpression`, which the current
Qin OVS compiler emits. A transformed HTTP response alone initially hid this
failure. The toolchain now carries the browser OVS runtime paired with that
compiler, and browser acceptance checks actual OVS rendering, reactive Vue
template updates and emitted CSSTS styles. Frontend runtime libraries execute
in the browser. Compiler integration must preserve that distinction.

The built-in Java compiler owns OVS/CSSTS transforms, including Vue script blocks
with `lang="cssts"`. Legacy same-purpose Vite plugins are removed from the
configured plugin array to avoid duplicate transforms and competing virtual
modules. Other configured plugins, including the official Vue plugin, remain
under Vite. Compiler-produced virtual imports are rewritten to per-source ids,
including synthetic Vue script ids. The real Vite smoke imports these modules
into a production bundle and checks RPC controller imports produce browser
clients rather than exposing server source.

Vite's WebSocket token changes when its server restarts. Validation belongs to
the active Vite handshake. The Java transport passes the browser token through
to that handshake. Caching a token only when the worker starts would reject
connections following an environment/configuration restart. Configuration
replacement prepares a candidate server first and retains the previous server
on failure. The smoke checks a changed plugin middleware response and invalid
configuration recovery, beyond verifying a server can still return HTML.

Browser hot-update acceptance exposed two further boundaries. Vue compares
script ASTs in its hot-update hook, so CSSTS script preprocessing must also
wrap the hook's source reader. Its final affected-module set must include the
compiler's virtual CSS and atom modules. Invalidating only the server cache
left browser atom bindings stale. Browser acceptance changes blue to green in
a Vue CSSTS script and checks the computed style. Environment changes also need
the candidate-server replacement boundary because a native middleware restart
can close the browser connection before publishing its reload. The worker
routes Vite restart requests through the same serialized replacement operation,
and acceptance checks the open browser receives the changed environment and
continues receiving Vue updates afterward.

The unified `src/app.qin` example initially reached `QJS2013` on built-in
`GetMapping` before Vite started. ESM linking had already converted `qin`
imports to qualified `__qin_global__` aliases. Static declaration lowering
now recognizes those qualified bindings and direct named imports. It emits
the Qin web-root annotation and Spring mapping annotations. The application
assembler reads them to register HTTP and RPC routes for the declared
controller objects. The fullstack regression checks a renamed import and
GET/POST/DELETE and RPC against the same listener as the Vite page. The
unsupported-decorator smoke still rejects arbitrary JavaScript implementations,
including a local decorator with the name `GetMapping`.

The Java and TypeScript fullstack build regressions also detected a CLI protocol
conflict: direct runtime callers pass `--static-dir` as the frontend input
directory, while the CLI had been passing its intended output through the same
flag. The CLI now passes input and output separately, with `--web-out` for the
output. Vite's source-directory guard therefore keeps rejecting a build output
that could overwrite its sources, while both direct callers and custom CLI
output directories remain supported.

Browser acceptance caught a separate bootstrap mismatch. The old generated
HTML loaded `/app.js` as a classic script. HTTP checks succeeded, but the
browser rejected the Vite ESM import and the build omitted the JS bundle.
The generated page now declares a module script. A Vite pre-HTML hook also
upgrades existing classic Qin bootstrap tags in both dev and build. The Vite
smoke uses a legacy tag and checks the rewritten HTML and hashed JS output.

### Typed module factories at declaration call sites

The Qin L1 type registry exposed a constructor-resolution failure when an
imported function declared a Qin class return type. Declaration lowering had
represented the call as Object, so a constructor requiring TypeSignature could
not match. Keep the declared synchronous, nongeneric function return type in
the function model and carry that metadata through module export slots. Apply
a checked return conversion at declaration call sites. Imported literal
constants also preserve their primitive type through the same export lookup.

QinTypedFactoryConstructorSmokeTestMain exercises imported and local factories,
ignored return values, number and boolean arguments, parameter and local
shadowing, and rejection of an unrelated declared class. Cast-wrapped calls
must remain valid expression statements. Async, generator and generic function
return specialization remain outside this metadata rule. The Qin L1
`test/type-registry.qin` entry verifies the triggering application boundary.

### Runtime reads of top-level bindings

The Qin L1 object-session snapshot regression caught a stale boolean after a
top-level catch assigned it. Runtime identifier lowering had inlined the
binding's initializer. That also replayed arithmetic initializers and caused
const snapshots to follow later assignments. Keep initializer metadata for
declaration typing, while runtime reads resolve the stored binding. Java class
literals remain inline class identities.

QinMutableTopLevelBindingSmokeTestMain reproduces the failure through the
module-class entry with a catch, direct assignment, conditional update,
arithmetic initializer, const snapshot, null initializer and declaration-class
reader. The existing top-level try, live-binding, if-export, typed-factory,
direct-class-import, constructor-field-type and generic-list regressions pass
with the correction. Qin L1 test/objects.qin verifies the original session
schema snapshot boundary.

### Explicit arguments bindings

The runtime-feature gate resolves `arguments` using the parsed AST. Parameters,
local declarations, destructuring, catch bindings and imports introduce explicit
bindings. Ordinary nested functions introduce their own implicit arguments
boundary, while arrows inherit enclosing bindings. Property names and type
annotations do not read the implicit object. JVM identifier emission and type
inference resolve explicit locals, parameters and fields before constructing an
implicit arguments array.

QinEsmRuntimeFeatureParserScanSmokeTestMain covers the admission boundary and
QinExplicitArgumentsBindingSmokeTestMain compiles and runs typed ArrayList and
local string bindings through module classes. Mutable top-level bindings,
direct class imports and Qin L1 test/objects.qin pass with this correction.

### Reflected collection copy constructors

Constructor overload resolution collects the highest-scoring applicable
constructors before checking reference-parameter specificity. A SortedMap
parameter dominates Map for a TreeMap argument, and SortedSet dominates
Collection for TreeSet. Unrelated maximal signatures remain ambiguous.
QinJavaCopyConstructorSmokeTestMain compiles and executes both collection
copies and checks their isolation after source mutation. Explicit arguments,
generic list element access and typed factory constructors also pass.

### Null literals in local constructor calls

Local constructor admission receives the argument expressions in addition to
their inferred types. It reuses local method argument matching so a real null
literal can target a reference parameter without admitting an arbitrary Object
value. Super calls carry the same expression evidence. Synthesized constructor
parameter checks also preserve argument expressions.

QinLocalNullConstructorSmokeTestMain executes null and non-null local calls and
an explicit super(null). Collection-copy, typed-factory, static-null-reference
and direct-class-import regressions pass. Qin L1 test/function-arguments.qin
now passes its first complete function and resource verification run.

### Sorted collection generic declarations

Imported TreeMap, SortedMap and NavigableMap declarations retain both generic
arguments and their declared receiver class. TreeSet, SortedSet and NavigableSet
retain element types. Map classification includes these sorted map types so
collection value inference selects the value argument. Existing Map, HashMap
and concurrent map imports retain their concrete receiver identity as well.

QinGenericMapFieldSmokeTestMain asserts the field IR and runs chained map value
field access, a SortedMap parameter and TreeSet iterator access. Null and copy
constructors, generic list access and constructor-field typing pass. Qin L1
function arguments and private entry resource checks pass with the correction.
