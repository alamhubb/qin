# QinWeb

QinWeb is Qin's lightweight HTTP and RPC layer.

It is designed as a small Qin-native framework rather than a wrapper around a
large Java web stack. The public API should feel close to Hono: direct routes,
middleware-friendly composition, and generated RPC clients. The implementation
should stay friendly to GraalVM Native Image: static route metadata, no required
runtime classpath scanning, minimal reflection, and explicit JSON boundaries.

## Package

```js
dependencies: {
    "com.qin:qin-web": "0.1.0"
}
```

Server `.qin` code imports QinWeb from Java.

```ts
import { QinWeb } from "java:com.qin.web"
```

## Basic App

```ts
import { QinWeb } from "java:com.qin.web"

export const app = QinWeb.create()
    .health()
    .get("/hello").success(123)
    .get("/api/users").success(() => [{ id: 1, name: "Ada" }])
    .get("/api/users/{id}").success(request => ({ id: request.param("id") }))
    .post("/api/users").status(201).success(request => JSON.parse(request.bodyText()))
    .get("/welcome").text("hello")
    .toHttpApp()
```

Route handlers execute synchronously for each request. Qin's server runtime
owns request scheduling. A handler can call Qin ORM and return its query result
directly. `success(123)` registers a constant response. Use
`success(() => service.query())` for a fresh query on each request.
An expression such as `success(service.query())` runs while registering routes.

`success` serializes values as JSON, including strings, null, objects, arrays,
and query result lists. `text` sends plain text. `status` sets the default HTTP
status, which is 200, and accepts values from 100 through 599. Each terminal
method registers its route and returns the app for further route declarations.

`get`, `post`, `delete`, and `route("GET", path)` support this builder API.
The existing `get(path, handler)` and equivalent route overloads are supported.
Request callbacks receive `QinHttpRequest`, with `param`, `queryParam`, and
`bodyText` accessors. `QinWeb.jsonRaw(json)` marks an existing JSON document.
An explicit `QinWebResult` or `QinHttpResponse` supplies its own status and body.
Handler and serialization failures use QinWeb's error-response mapping.

## Response regression checks

`QinWebSynchronousRouteSmokeTestMain` compiles actual `.qin` route declarations
and checks constant and per-request results, path/query/body input, statuses,
plain text, error handling, and JSON values. This regression exposed two compiler
defects. Generic Java parameters narrowed fractional or large numbers to int,
and array literals were admitted only for Java array parameters. The CFA backend
now preserves numeric range and emits the existing list representation for
compatible reference parameters.

`JavaEsmJsonResponseSmokeTestMain` checks the shared JSON encoder. Integral
floating-point values outside the long range must retain their finite value.
BigDecimal retains its decimal precision, nonfinite floats become JSON null,
and circular structures raise a serialization error. Shared acyclic references
remain valid. These rules apply to both synchronous routes and existing routes.

The additional `QinWebControllerDecoratorFullstackSmokeTestMain` check currently
fails in frontend declaration lowering with `QJS2013 Unsupported decorator
GetMapping`. Its fixture defines JavaScript decorator functions. This failure
occurs before the CFA argument emitter or HTTP route handlers execute. The
synchronous route and existing direct-route smoke checks pass independently.

## Spring annotation integration

The runnable `examples/apps/qin-spring-hello` project demonstrates a `.qin`
`HelloController` with Spring's Java `@RestController`, `@RequestMapping` and
`@GetMapping` annotations. Its Java host starts Spring Boot through the existing
`QinSpringHostSupport`. The generated JVM class retains runtime annotations and
Spring MVC invokes its methods per request. This example uses `qin run` and
requires a restart after source edits. Its README records the tested URLs.

The QinWeb decorator example failure above concerns its JavaScript decorator
functions. The Spring annotation example imports real Java annotation classes.
Compilation-unit type resolution also preserves service field types across
source files, as checked by `QinSpringMultiSourceServiceHttpSmokeTestMain`.

## RPC

```ts
export const app = QinWeb.create()
    .query("UserController.getAll", request => QinWeb.jsonRaw("{\"users\":[]}"))
    .mutation("UserController.create", request => QinWeb.jsonRaw(201, request.bodyText()))
    .toHttpApp()
```

Qin fullstack can generate browser RPC clients from server controller imports,
so frontend code can call server controllers like normal objects:

```js
import { UserController } from "../main/controllers/UserController.qin"

await UserController.getAll()
await UserController.create({ name })
```

## Native Image Direction

QinWeb should keep the runtime small and predictable:

- Generate controller route tables at Qin compile time.
- Generate browser RPC clients inside Qin instead of checking in proxy files.
- Avoid runtime classpath scanning as a required route-discovery mechanism.
- Avoid required dynamic proxies and reflection-heavy JSON serialization.
- Keep `QinHttpApp` as the transport/runtime boundary and let QinWeb provide the
  ergonomic API above it.

