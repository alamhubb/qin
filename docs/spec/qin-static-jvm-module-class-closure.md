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
