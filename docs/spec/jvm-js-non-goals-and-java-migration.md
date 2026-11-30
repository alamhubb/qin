# Qin JVM 的 JavaScript 非目标与 Java 迁移指南

本文面向由 Qin 编译为 JVM `.class` 的 `.qin`、`.js`、`.ts` 源码。浏览器工具链执行的普通前端 JS/TS 使用浏览器自己的语言和宿主规则。浏览器 `.qin` 源码也遵守同步和 null-only 源码规则。Node 专属 API 的逐项迁移属于宿主兼容文档。 [JVM 子集](jvm-js-subset.md) · [宿主模型](../../packages/qin-runtime-core/QIN_HOST_CAPABILITY_MODEL.md)

Qin 保留可静态确定的 JS 风格写法。普通对象成员编译为固定字段、方法或接口调用。集合的动态键由容器 API 管理。编译器可以为某个特性生成状态机或运行时辅助代码，是否采用取决于它引入的语言语义、运行时成本和 Java 互操作契约。本文覆盖项目已明确排除的能力及留待独立评估的兼容语义。每节的 Java 做法解决同一业务需求，具体行为由对应 API 定义。 [静态准入规则](../../packages/qin-runtime-core/QIN_JS_COMPATIBILITY_MODEL.md#111-static-admission-gate)

## 1. 同步、并发与模块初始化

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| `async function`、异步箭头、异步方法 | 编译期拒绝。JS 异步函数总是返回 Promise，函数体中的抛错也转为拒绝。采用它会改变普通方法的返回签名、异常传播和调用契约。 | 普通业务方法同步返回 `T` 并按 Java 规则抛异常。确有后台任务时，使用 `ExecutorService.submit(Callable<T>)` 获得 `Future<T>`，在需要结果处明确调用 `get()`。JDK 21 起可用 `Executors.newVirtualThreadPerTaskExecutor()` 执行大量阻塞 I/O 任务。 |
| `await`、`for await...of`、异步生成器 | `await` 的源码语义被拒绝。其异步迭代还要求逐次等待迭代结果，并在退出时处理异步清理。普通 Qin 循环遵循同步控制流。 | 同步拉取用 `Iterable<T>` 或阻塞队列。有背压的异步数据流用 `Flow.Publisher<T>` 与 `Flow.Subscriber<T>`。关闭订阅或流的责任由对应 API 表达。 |
| `Promise`、`.then/.catch/.finally`、`Promise.all/race/any/allSettled` | JS Promise 模型位于核心范围之外。它涵盖 thenable 吸收、微任务顺序、拒绝处理和组合器语义。直接拿线程池任务替换会改变回调调度和错误传播。 | 同步调用配合 `try/catch/finally`。确实要组合异步任务时，使用 `CompletionStage` 或 `CompletableFuture` 的 `thenCompose`、`handle`、`allOf`、`anyOf`。例如 `anyOf` 可按首次完成返回异常，而 `Promise.any` 等待首次成功，调用方应明确选取规则。 |
| 微任务、宿主事件循环和定时器的精确顺序 | Qin 的同步执行契约不包含 JS 的微任务队列及渲染时机。移植依赖这些先后顺序的程序，需要先把顺序写成显式依赖。 | 延迟、周期执行使用 `ScheduledExecutorService`。串行处理用单线程 executor，严格先后顺序用普通调用、队列或显式任务完成依赖。 |
| 顶层 `await` | JVM 模块按同步依赖顺序初始化。顶层挂起会改变依赖可见时机，并把异步失败传给整个模块图。 | 由 `main` 或应用生命周期钩子显式运行 `initialize()`，在构造依赖之前完成初始化并处理异常。 |

```java
import java.util.concurrent.Executors;

try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    var result = executor.submit(() -> repository.find(id));
    return result.get();
}
```

这里的 `get()` 是显式等待点。Java 调用方按需要处理或声明 `InterruptedException` 和 `ExecutionException`。纯同步查询可直接调用 `repository.find(id)`。

## 2. 空值、比较与数字

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| `undefined` 值、绑定和类型 | 编译期拒绝。引入第二种空值会要求每个字段、参数、容器、序列化和 Java API 转换点处理额外的值状态。普通成员名中的 `undefined` 保持名称语义。 | 普通空值用 `null`。公开查询接口可用 `Optional<T>` 表示查无结果。需要区分键缺失与显式 `null` 时，使用支持 null 值的 `Map.containsKey` 和 `get`。PATCH 数据可定义包含 `OMITTED`、`CLEAR`、`SET` 的状态。 |
| `void expression`，如 `void f()`、`void 0` | 当前实现拒绝该表达式，因为 JS 求值后会产生 `undefined`。Qin 的 `void` 返回类型继续表达无返回值。 | 用 `f();` 执行并丢弃结果。一个表达式位置确实需要空值时，在明确的控制流中返回 `null`。 |
| 缺参、值为 `undefined` 时的默认参数行为 | JS 默认参数区分实参省略、`undefined` 和 `null`。Qin 只承诺 null-only 值模型，当前 JVM 默认参数把 `null` 作为触发条件，最终跨目标行为仍在验收。 | 用重载明确区分省略与显式 `null`，例如 `open()` 调用 `open(defaultOptions)`。三态输入可定义参数对象携带状态。 |
| `==`、`!=` 的完整隐式转换 | 精确兼容位于范围之外。JS 会跨类型转换，可能调用 `valueOf` 或 `toString`，结果依赖对象模型。现有表达式路径和建议最终政策需要单独核对。 | 先显式解析输入，例如 `Integer.parseInt(text)`。原始数值用 Java `==`，字符串和业务值用 `equals` 或 `Objects.equals`，引用身份用 Java 引用 `==`。 |
| `NaN`、负零、无穷、混合数字的全部 JS 边界 | 数字运算与 Java 重载的规则需要明确测试。普通浮点运算、键比较、装箱值比较和 JSON 数字各自涉及独立语义。 | 按需求用 `Double.isNaN`、`Double.isFinite`、`Double.compare`，整数用 `Math.addExact` 或 `Math.toIntExact`。精确金额用由十进制文本构造的 `BigDecimal`，并明确舍入与比较规则。 |
| 字符串、布尔、对象自动参与算术和比较 | 完整 JS 转换会把普通运算变成按值类型分派的协议，并影响 Java 重载选择。 | 用 `Integer.parseInt`、`Double.parseDouble` 或 `BigDecimal` 显式转换。布尔与数值切换用条件表达式。需要文本时使用 `String.valueOf` 或格式化 API。 |

## 3. 动态执行、词法作用域与函数调用

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| `eval(source)` | JVM 入口有禁止规则。直接 eval 可访问调用处的词法环境，代码内容在运行时决定，编译器无法预先建立固定绑定和方法体。 | 运行时选择业务动作时，用 `Map<String, Function<Input, Result>>` 注册已编译操作。用户规则是数据时，定义小型 DSL，解析为有界的规则结构。 |
| `new Function(...)` 或普通 `Function(...)` 动态构造 | 位于核心范围之外。它在运行期接收文本并创建可执行函数，源码验证和编译发生在调用之后。现有明确诊断覆盖 `new Function` 形式。 | 组合 `Function`、`Predicate`、`Supplier` 与方法引用。需要加载外部扩展时，定义 Java SPI 接口并通过 `ServiceLoader` 加载预编译实现。 |
| `with (obj)` | JVM 入口有禁止规则。裸名称可能来自对象、原型或外部局部变量，成员归属由运行时决定。 | 使用显式接收者，如 `config.host()`，或先绑定 `var host = config.host()`。运行时配置键用 `Map.get(key)`。 |
| `arguments` 对象 | JVM 入口有禁止规则。JS 隐式提供调用参数集合，历史模式甚至允许其索引与形参互相别名。JVM 参数由明确描述符约束。 | 声明 `T... args` 或传入 `List<T>`。多个职责不同的输入可用命名参数 record。 |
| `this` 的运行时重绑定和通用 `call/apply/bind` | 动态调用会改变接收者和值参数的对应关系。Qin 可以保留普通实例方法、箭头的词法 `this)，以及编译器能证明的固定包装。完整历史语义不进入核心。 | 用 `service::handle` 固定接收者，或用 `(value) -> service.handle(value)`。需要把接收者作为数据传递时，设计 `BiFunction<Service, Input, Output>` 等明确接口。 |
| 运行时拼接成员名并调用，如 `obj[name](...args)` | 已知类的字段、方法和重载必须能定位。允许从任意字符串选择未知成员会把普通调用改为运行时解析。明确的容器键访问仍有固定类型契约。 | 使用命令表、`enum` 加 `switch` 或服务接口。框架确实需要 JVM 元数据时，直接使用 Java reflection 或 `MethodHandles.Lookup`，并写清成员与签名。 |
| 浏览器为历史脚本保留的语言行为 | Annex B 的部分规则服务于旧脚本，例如块级函数声明在非严格脚本里的额外绑定。Qin 模块使用明确的词法作用域，兼容这种行为会使同一声明出现额外的变量可见性。 | 在明确作用域声明方法、局部变量或函数对象。需要跨分支共享操作时，先定义公共方法或声明外层变量。 |

## 4. 对象模型、反射与原型

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| `new Proxy(target, handler)` | JVM 入口有禁止规则。JS Proxy 能拦截读写字段、删除、键枚举、构造、函数调用和原型查询。完全实现会要求每条对象操作遵循动态协议。 | 用实现接口的装饰类做日志、权限和缓存。接收者确实是接口时可使用 `java.lang.reflect.Proxy` 包装接口方法。动态字典通过显式容器接口拦截读写。 |
| JS `Reflect.*` | JVM 入口有禁止规则。JS Reflect 调用的是 JS 对象内部操作，也会与 Proxy trap 协作。对应 Java 元数据操作需要明确可见性、类加载器和成员类型。 | 固定业务调用直接使用方法。框架读取注解、字段、方法时使用 `Class`、`Field`、`Method`，精确动态调用用 `MethodHandle`。 |
| `Object.defineProperty`、`defineProperties`、属性描述符和访问器的全面兼容 | JVM 字段的形状、访问修饰符和最终性由类定义。JS 的可枚举、可配置、可写和运行时 getter/setter 会改变枚举、赋值或删除行为。部分 runtime helper 已存在，完整描述符语义位于范围之外。 | 用固定 getter/setter 表达计算或校验，用 `private final` 或 record 表达固定值，用注解表达序列化字段。动态属性规则可由单独的容器类型持有。 |
| `Object.setPrototypeOf`、`__proto__`、`Object.create(proto)` 的动态继承，以及 `Array.prototype.x = ...` | JVM 类的基类和接口在定义类时确定。修改现有对象的原型或内建原型会改变其他模块已经编译的成员查询。内建原型修改有诊断规则。 | 使用固定 `extends`、接口、组合和委托。给集合增加业务操作时，创建工具类静态方法或定义包装类。 |
| JS 对象上的 `delete obj.x`、原型链上的 `key in obj` | 删除会改变属性存在性和键枚举。静态 JVM 字段在整个类型生命周期都存在，赋 `null` 只改变字段值。JS `in` 亦可命中原型属性。 | 动态数据使用 `map.remove(key)` 和 `map.containsKey(key)`。固定字段用类型表达是否存在，用可空值或明确状态表达内容是否可用。 |
| 对任意对象执行 JS `Object.keys/values/entries`、描述符枚举和 `Reflect.ownKeys` 的精确语义 | JS 枚举涉及自有属性、可枚举标志、字符串和 Symbol 键及顺序。Java 字段反射返回类声明信息。Qin 自有对象和容器可定义固定枚举规则。 | 字典遍历用 `keySet()`、`values()`、`entrySet()`，需要保留插入顺序用 `LinkedHashMap`。固定对象的对外字段用 DTO、record 或 JSON 库明确映射。 |
| `Object.freeze/seal/preventExtensions` 的全面语义 | JS 操作改变单一对象后续属性写入、扩展和描述符的规则。Qin 的固定字段或容器应该直接暴露各自的可变性契约。 | 用 record 或不可变类表达固定数据。集合用 `List.copyOf`、`Map.copyOf` 制作不可变副本，使用 `Collections.unmodifiableMap` 可创建只读视图。前两者有自己的 null 约束。 |
| `Symbol()`、`Symbol.for`、用 Symbol 作任意属性键、依赖 well-known Symbol 重写对象协议 | 普通成员使用固定名和类型。Symbol 注册表和协议钩子需要运行时对象键模型。现有 `Symbol.iterator`、`Symbol.hasInstance` 有有限路径。 | 私有对象键可用受控的唯一对象令牌。有限标签用 `enum`。迭代用 `Iterable<T>`，类型判断用 Java `instanceof` 或 `Class.isInstance`。 |
| 在运行期替换类或方法的 JS/TS 装饰器 | 通用装饰器能够替换类和方法、变更描述符并注册初始化器。Qin 准入的静态装饰器在编译期生成已知结构。 | 只需元数据时用 Java 注解。需要行为时用注解处理器生成代码、手写包装类，或使用 Java 框架明确提供的 AOP。注解本身只描述元数据。 |

```java
interface UserService {
    User find(String id);
}

final class LoggingUserService implements UserService {
    private final UserService delegate;
    private final System.Logger logger = System.getLogger(getClass().getName());

    LoggingUserService(UserService delegate) {
        this.delegate = delegate;
    }

    @Override
    public User find(String id) {
        logger.log(System.Logger.Level.DEBUG, "Finding user {0}", id);
        return delegate.find(id);
    }
}
```

这个装饰类只包装 `UserService.find`。对象的类型、方法描述符和转发目标在编译期已经确定。

## 5. 集合、迭代、时间、国际化与正则

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| 稀疏数组和数组空洞 | JS 可以扩张 `length`、跳号写入或删除槽位。不同方法对空洞的跳过、迭代和 JSON 表示有独立规则。Qin 常用数组和集合采用明确的容器语义。 | 稠密序列用 `ArrayList<T>`。允许空值时填入显式 `null`。真正稀疏的序列用 `Map<Integer, T>` 加逻辑长度，按需选有序映射。 |
| 数组的特殊构造和派生规则，如通过原型或 `Symbol.species` 决定结果对象 | JS 数组的方法可以通过运行时构造器改变派生对象。JVM 编译需要明确定义产物类型、元素类型和构造规则。 | 使用 `List<T>` 和显式工厂，例如 `stream.collect(Collectors.toCollection(ArrayList::new))`。需要专用返回类型时由方法签名公开。 |
| `WeakMap`、`WeakSet` 的 JS 语义 | 弱键可达性、对象身份和回收后的可观察范围依赖 GC。Java `WeakHashMap` 使用 Java 键比较规则，值还可能强引用该键。 | 用 `WeakHashMap<K,V>` 实现适合 Java 弱键语义的缓存。需要身份比较或不同生命周期策略时，用专门缓存或显式生命周期管理。 |
| `WeakRef`、`FinalizationRegistry` | 回收时间不可预测，也不适合成为业务资源管理或事务语义。Java 的可达性队列与 JS 的调度契约有差异。 | 使用 `WeakReference<T>`、`ReferenceQueue<T>` 做可达性通知。资源释放用 `AutoCloseable` 与 try-with-resources。 |
| `function*`、`yield`、`yield*` 和完整生成器协议 | 生成器可挂起局部状态，并接受 `next(value)`、`return()`、`throw()` 调用。支持全套协议需要状态机、异常注入和清理规则。 | 简单惰性读取用 `Iterator<T>` 或 `Stream.iterate`。带恢复输入的流程建模为显式状态机，资源型迭代器按接口实现关闭。Qin 仍可支持普通 `for...of`。 |
| 自定义 JS iterator protocol 的完整行为 | `[Symbol.iterator]`、`next()` 返回形状、异常退出时 `return()` 都涉及 JS 的对象协议。Qin 的常用容器迭代可独立稳定支持。 | `Iterable<T>` 配合 `Iterator<T>` 和增强 for。需要拆分或流式处理时用 `Spliterator<T>` 或 `Stream<T>`。 |
| `Intl.*` | JVM 有相应本地化 API。完整 ECMA-402 需要定义 locale 回退、选项、数据版本与各方法的精确输出。 | 时间格式用 `DateTimeFormatter` 与 `Locale`，数值与货币用 `NumberFormat`，排序用 `Collator`，语言资源用 `ResourceBundle`。需要特定 ICU 能力时引入匹配版本的 ICU4J。 |
| 完整 `Date` 解析、隐式时区及历史行为 | JS Date 的输入解析、环境时区和可变状态有隐含规则。Qin 可以独立支持 `Date.now` 等固定 API。 | 时间点用 `Instant`，本地日期用 `LocalDate`，含时区日程用 `ZonedDateTime` 配合显式 `ZoneId`，注入 `Clock` 便于测试。 |
| 全部 ECMAScript RegExp 语义，包括 Unicode 集合、匹配索引和同名捕获组 | JVM `Pattern` 有自身模式语言。常用匹配、捕获和 `RegExp.escape` 已分项验收。JVM 字面量拒绝 `v`、`d` 与同名捕获组。 | 使用 `Pattern.compile`、`Matcher`，重复组取不同名称并选择匹配到的组。把文本作为 Java 正则字面量时用 `Pattern.quote(text)`。替换文本转义用 `Matcher.quoteReplacement(text)`。 |

## 6. 模块、浏览器宿主和工具链

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| 动态 `import(...)` | JVM 源码当前报告 `ESM3001`。动态导入涉及运行时解析、独立模块初始化和 Promise 模块命名空间。静态模块图在构建时已经确定依赖与导出。 | 固定模块使用静态秦 ESM 导入或 Java 依赖。插件选择使用 Java SPI、`ServiceLoader`，资源延迟读取用 `ClassLoader.getResourceAsStream`。 |
| `import.meta` 及 `new URL("./x", import.meta.url)` | JVM 源码存在禁止诊断。模块元数据由宿主定义，浏览器 URL、源码位置与 JAR 资源位置各有独立契约。 | JAR 内资源用 `MyClass.class.getResource("asset.json")` 或 ClassLoader 资源接口，文件系统路径用 `Path` 与显式配置根目录。 |
| CommonJS `require`、`module.exports`、加载器缓存和 hook | `require` 有禁止诊断。CommonJS 运行时加载及可变 exports 对象与 Qin 的静态 ESM 链接规则不同。 | 用静态 import/export 定义 Qin 模块。Java 依赖由构建系统解析，运行时插件用 `ServiceLoader` 或显式 class loader。 |
| `window`、`document`、DOM、事件、`localStorage` | 需要浏览器页面、事件循环及用户会话。JVM 能计算响应内容，浏览器拥有页面和用户交互。 | UI、DOM 和客户端存储留在浏览器端。服务端通过 HTTP 或 RPC 返回 DTO，使用会话存储、数据库或服务端缓存。独立 XML 文档处理可用 Java DOM API。 |
| Canvas、浏览器 `fetch`、WebSocket、Worker 和权限型 Web API | 依赖浏览器渲染、CORS、凭据、页面生命周期、用户权限或隔离模型。Java API 可以覆盖相同业务用途的一部分。 | 服务器绘图用 `BufferedImage` 与 `Graphics2D`。服务器发 HTTP 请求用 `HttpClient`。WebSocket 用 JDK 客户端或服务端容器，后台计算用 executor。设备权限操作由有权限的宿主执行。 |
| 内建 Node 全量语义、事件循环和原生扩展 | 这些是另一套宿主和 ABI。兼容层里的少量适配器只覆盖各自公布的范围。 | JVM 文件与路径用 `Files`、`Path`，进程用 `ProcessBuilder`，原生交互按所用 JDK 版本选择 FFM API 或 JNI。 |
| 浏览器 JS 引擎级堆栈和 Source Map 精度 | JVM 异常栈、调试器、类文件行号与浏览器脚本运行位置模型不同。Qin 可以保留源文件和语句位置，为 Java 调试器提供可信映射。 | JVM 输出使用 `SourceFile`、`LineNumberTable`、Java 调试器和 `Throwable.getStackTrace()`。浏览器输出单独生成 Source Map。 |

## 7. TypeScript 写法的边界

| TS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| 条件类型、分布式条件类型、`infer` | 需要在检查阶段对任意类型结构进行推导、匹配和递归求值。普通 JVM 泛型可以表达业务接口和参数化容器，完整 TS 类型计算需要额外的类型系统。 | 使用泛型接口、类型上界、重载和明确返回类型。根据输入类型返回不同结果时，可提供各自带类型约束的方法。 |
| 映射类型、复杂类型模板与类型层面的动态键名 | 依赖对属性集和字符串模式做类型计算。稳定 JVM 类要求在生成时掌握字段及方法的形状。 | 固定形状用 DTO、record、接口或编译期注解处理器。运行时键名用参数化集合。 |
| 完整的复杂联合、交叉与结构类型兼容 | 类型代入和结构判断会影响成员分派、Java 签名及冲突处理。Qin 优先验证 `T\|null`、普通类型别名、泛型和接口。 | 用 sealed interface 与 record 表达可枚举的联合分支。组合多个能力时，实现多个接口并用显式类型上界。 |

普通类型别名、泛型、接口、可空类型与 JVM 签名继续逐项验收。 [支持矩阵](../../packages/qin-runtime-core/QIN_CURRENT_SUPPORT_MATRIX.md)

## 8. 编译器当前的拒绝覆盖

2026-12-01 将 JVM 拒绝专项的 16 个样例分别提交给正常构建入口。15 个样例得到预期诊断，`Object.defineProperty` 样例编译成功。同步和 null-only 专项另行通过。

| 形态 | 已登记诊断或状态 |
| --- | --- |
| `async`、`await`、`undefined`、`void` 值表达式 | `QIN_UNSUPPORTED_ASYNC`、`QIN_UNSUPPORTED_AWAIT`、`QIN_UNSUPPORTED_UNDEFINED`、`QIN_UNSUPPORTED_VOID_EXPRESSION`。同步和 null-only 两个专项已执行通过。 |
| 动态 `import()`、`import.meta`、顶层 `await` | 样例得到 `ESM3001`、`QIN_JS_UNSUPPORTED_IMPORT_META`、`QIN_JS_UNSUPPORTED_TOP_LEVEL_AWAIT`。 |
| `eval`、`new Function`、`with`、`new Proxy`、`Reflect.*`、`require`、隐式 `arguments` | 样例得到各自的 `QIN_JS_UNSUPPORTED_*`。匹配的具体形态见校验器。 |
| 内建 prototype 修改、弱引用相关构造、生成器、进阶 Symbol、`Intl.*` | 已验收的样例覆盖内建 prototype 赋值、`new WeakMap`、`function*`、进阶 Symbol 和 `Intl.*`。其他形态以校验器与逐项测试为准。 |
| `Object.defineProperty` | 范围外政策与当前实现有差异。2026-12-01 重新运行 JVM 拒绝专项时，`invalid-object-define-property.js` 编译成功，测试期待的 `QIN_JS_UNSUPPORTED_OBJECT_DEFINE_PROPERTY` 缺失。 |
| JVM 正则字面量 | `QIN_JS_UNSUPPORTED_REGEXP_LITERAL` 已覆盖 `d/v`、重复旗标、同名捕获组和已测试的非法模式。 |
| 其余宿主、隐式转换和历史对象行为 | 按规范边界与逐项验收记录判断。Promise、浏览器宿主和动态对象行为仍有开放的统一诊断验收项。 |

已登记的源码和测试见 [通用语法校验器](../../packages/qin-lang-sema-esm/src/java/com/qin/lang/sema/esm/QinSourceSyntaxValidator.java)、[JVM 特性校验器](../../packages/qin-lang-sema-esm/src/java/com/qin/lang/sema/esm/QinEsmRuntimeFeatureValidator.java)、[JVM 拒绝专项](../../packages/qin-runtime-core/src/java/com/qin/runtime/core/QinEsmRuntimeFeatureCompileErrorTestMain.java)、[当前验收账本](jvm-js-subset.md#当前目标验收账本)。
