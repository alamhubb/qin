# Qin Execution and Concurrency

Ordinary Qin calls execute in source order and return their declared result.
Qin source rejects `async` functions and `await` expressions in JVM inputs
and browser `.qin` modules. JVM source also rejects use of the built-in
`Promise`. Ordinary browser `.js` and `.ts` follow the browser toolchain's
JavaScript rules. [JVM subset](../../docs/spec/jvm-js-subset.md#synchronous-qin-source)

On the JVM, a service can call blocking Java APIs directly. For concurrent work
it can use Java APIs such as `ExecutorService`, virtual threads, and `Future`.
Waiting for a result, for example with `Future.get()`, is explicit in source.

The earlier `async expr`, `async { ... }`, and built-in `Task<T>` design is a
historical proposal. Adopting a language-level task API would require a separate
design decision.

## Browser calls to Qin controllers

A browser call to an imported Qin Spring controller has the same direct-style
source API as a local Qin call. Given a controller method returning `T`, its
frontend call expression has type `T`. For example:

```qin
import { BalanceController } from "../main/BalanceController.qin"

export function refresh() {
  loading.value = true
  error.value = ""
  try {
    config.value = BalanceController.config()
    report.value = BalanceController.balances()
    if (report.value.error) {
      error.value = report.value.error
    }
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}
```

Each call suspends the current Qin execution until the HTTP response is ready.
Subsequent statements in that execution run in source order. A request failure
throws at the call site, and `catch` and `finally` retain their ordinary semantics.
The browser can render and process events while a request is pending.

The frontend compiler recognizes an imported Spring `@RestController` and
checks the called method for a Spring request-mapping annotation. The compiler
resolves aliases for controller imports, method references, and statically
bound functions across local `.qin` modules. Calling a controller member
without a known mapping produces a compile-time diagnostic. Spring MVC supplies
the concrete HTTP method, URL and parameter bindings to QinWeb at runtime.

After Qin source validation, the JS and TS emitter adds `await` at resolved
calls and `async` to their enclosing functions in the output. A top-level call
uses top-level `await` in the output. TS emission wraps an affected function's
declared return type in `Promise<T>`. Both Vite development and production
builds use this lowering for `.qin` modules. A callback that would suspend
when passed to Vue's `computed` getter or to `sort` on a statically known
array produces a compile-time error.

Current inference covers statically bound function declarations and function
values, including constant aliases, named and namespace imports, and re-exports.
Higher-order dispatch through arbitrary function parameters and object or class
methods needs effect information beyond these bindings. IDEA presentation of
inferred call types is a separate integration point.
