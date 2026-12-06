# QinWeb

QinWeb provides Qin's fluent HTTP and RPC API on Spring Web MVC. The standard
fullstack runtime starts one Spring Boot embedded Tomcat server. Frontend HTML,
transformed modules, assets, API routes and the HMR WebSocket use that listener.
Qin owns compilation, file watching and backend-generation replacement.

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

Named built-in web decorators imported from `qin` have a static JVM mapping
for the unified `src/app.qin` entry. `WebRoot` emits the Qin application prefix,
and `Controller`, `RequestMapping`, `GetMapping`, `PostMapping` and
`DeleteMapping` emit Spring annotations. QinWeb's application assembler uses
these annotations to register the declared controller's HTTP and RPC routes.
`QinUnifiedAppEntryFullstackSmokeTestMain` checks aliased imports, all three
HTTP verbs, RPC and Vite frontend serving on the same listener.

## Spring annotation integration

To start directly with Spring Boot, make `QinWeb.run()` the final expression of
the backend entry:

```ts
import { QinWeb } from "java:com.qin.web"

QinWeb.run()
```

`qin dev` compiles the backend source set and starts the generated
`@SpringBootApplication` with Spring Boot's `SpringApplication.run`. Qin
infers the package from the common package of the project's backend Java
sources, or assigns an application package to a Qin-only project. Spring
scans this package and its subpackages for annotated Java and Qin components.
Use ordinary Spring configuration to enable modules from dependencies. Append
Spring command-line options after `--`, such as
`qin dev -- --spring.profiles.active=local`.

This entry uses Spring Boot's MVC context and Tomcat for controllers and Qin
frontend assets. Frontend edits use Vite HMR. Backend edits restart the Spring
Boot context on the configured port. Compilation failures leave the running
context available.

For Qinall applications that compose business modules, use PluginX for
selection and Spring annotations for bean registration and lifecycle. A module
owns the cleanup of its resources.

For local development, install `pluginx-core` from the PluginX checkout with
`mvnw.cmd install` and declare `m2Local` in `qin.config.js` under
`repositories`. The application dependency resolution and the compilation of
the adapter each use their own repository declarations.

Set `QIN_MAVEN_LOCAL` to point `m2Local` at a dedicated Maven repository.
Run `qin sync --force` when switching repositories. The resolved artifacts
from that repository remain on the classpath at their original paths.

Run `qin dev` in `examples/apps/qin-web-unified` to use fluent routes and real
Spring annotations together on port 19329. Register controllers and other
Spring components explicitly in the application declaration.

```ts
import { QinWeb } from "java:com.qin.web"
import { HelloController } from "./HelloController.qin"

export const app = QinWeb.create()
    .component(HelloController)
    .get("/api/chain").success(() => ({ message: "hello" }))
    .toHttpApp()
```

Fluent routes become Spring MVC `RouterFunction` routes. Annotated controllers
use MVC's annotation mappings in the same generation's `DispatcherServlet` and
Spring application context. Register each required service or configuration
class with `component` too, or use Spring configuration to import it. Frontend
resource handling runs after application route mappings, preserving API 404/405
responses and allowing the two declaration styles to share a path across verbs.

`@RestController` methods can return a Qin object literal directly. Spring MVC
serializes it with Jackson. Leave the type inferred or declare the actual
return type. A `ResponseEntity<string>` method returns a Spring response
envelope containing a string. For an existing JSON document held in a string,
use `QinWeb.jsonResponse(json)` in annotated routes. It returns the original
UTF-8 JSON body with `application/json`, preserving number text and precision.

```ts
@GetMapping("/health")
health() {
    return { ok: true }
}
```

Saving backend `.qin` or Java sources compiles a new generation. A write lock
waits for current synchronous requests, closes the previous generation's hooks
and Spring context, and starts the replacement. A failed build leaves the active
generation available. A failed replacement startup cleans up the candidate and
restarts the previous generation. The Tomcat listener and WebSocket stay open.
Spring beans and in-memory controller state are recreated during replacement.
This development update mechanism is implemented by Qin.

The standard `qin dev` frontend uses the actual Vite toolchain in middleware
mode. Tomcat forwards HTTP requests and WebSocket messages over the worker's
stdio protocol. Node HTTP/WebSocket parsers use in-memory duplex streams and
have no listening socket. Vite owns dependency optimization, browser modules,
HTML, resources, CSS, framework plugins and HMR. Its plugins execute in Node.
Qin's Java source compiler transforms `.qin`, `.ovs` and `.cssts` into browser
ESM and source maps. Frontend application code executes in the browser. The
compiler handles source and ASTs without evaluating application modules.

`qin.config.js` remains the project manifest. Vite options can be supplied in
its `vite` object, and its `plugins` array accepts Vite plugins. The Qin source
compiler plugin is installed by the toolchain. Vue's official plugin is added
when absent. `qin build` runs Vite's production build into the CLI's configured
fullstack output directory (`dist/fullstack/web` by default). Direct runtime
builds read frontend sources from `--static-dir` and write Vite assets to
`--web-out`, which defaults to `build/fullstack/web`.

The built-in compiler owns OVS/CSSTS transformations and Vue
`<script lang="cssts">` blocks. Existing `vite-plugin-ovs` and
`vite-plugin-cssts` entries are replaced by this compiler integration. The paired
OVS browser runtime is bundled with the toolchain. Explicit project package
overrides still select their configured browser runtime.

Development and build require Node.js 24.14 or a newer compatible version and
npm. `QIN_NODE` selects the Node executable. Locked tool dependencies are
installed automatically in `~/.qin/toolchains/vite/<content-hash>` and shared
across projects. Changes to tool sources or their lockfile select a fresh
directory. Production serving of the built assets uses the JVM.

Vite plugins that require a listening Node HTTP server need explicit transport
integration. The worker exposes native middleware and WebSocket behavior over
in-memory connections. Plugin compatibility still requires concrete tests.

`QinViteFrontendSmokeTestMain` verifies type erasure, environment substitution,
OVS/CSSTS compilation, CSS modules, JSON, raw resources, glob/dynamic imports,
same-port APIs and hashed production output through the real Vite worker.
It also checks Vue CSSTS scripts, browser RPC client generation, plugin
middleware and configuration replacement with failure recovery.

`QinSpringUnifiedServerSmokeTestMain` checks real Tomcat HTTP and WebSocket
traffic, generated Qin annotations, dependency injection, fluent/annotation
path sharing, in-flight requests, replacement failure recovery and shutdown.
`QinFullstackSpringHotUpdateSmokeTestMain` edits actual frontend and backend Qin
files and a Java annotation controller through the ordinary file-watching entry.
It checks imported Java class registration, HMR frames, API output, failed
compilation recovery and the stable server process and port.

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

## Browser clients for Spring MVC controllers

Enable the runtime in the Qin HTTP application and register the Spring controller.

```ts
export const app = QinWeb.controllerClients(QinHttpApp.create())
    .component(BalanceController)
```

Import a named `@RestController` class from `main/` in a frontend module.

```ts
import { BalanceController } from "../main/BalanceController.qin"

const health = await BalanceController.health()
```

The browser loads the route map from the running Spring MVC application on
the first call. The client sends the mapped HTTP method and path on the same
origin. Method arguments follow the Spring method's declaration order.
Supported bindings include named `@RequestParam`, named `@PathVariable`,
JSON `@RequestBody`, and a raw `InputStream` receiving UTF-8 JSON. Each method
needs one unambiguous route and HTTP verb. Controller class names must be unique
within the application. Controller methods may return synchronous values, and
browser calls return promises.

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

## Runtime and packaging

The standard development and fullstack serving path uses Spring Boot, MVC and
embedded Tomcat. `QinHttpApp.handle` remains available for direct in-process
callers. Production resource serving uses the same Spring host with development
module endpoints and the HMR connection disabled. GraalVM Native Image packaging
requires separate Spring AOT and generated-controller metadata validation.

