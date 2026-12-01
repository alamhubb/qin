# Qin JVM 的 JavaScript 非目标与 Java 迁移指南

本文面向由 Qin 编译为 JVM `.class` 的 `.qin`、`.js`、`.ts` 源码。浏览器工具链执行的普通前端 JS/TS 使用浏览器自己的语言和宿主规则。浏览器 `.qin` 源码也遵守同步和 null-only 源码规则。Node 专属 API 的逐项迁移属于宿主兼容文档。 [JVM 子集](jvm-js-subset.md) · [宿主模型](../../packages/qin-runtime-core/QIN_HOST_CAPABILITY_MODEL.md)

Qin 保留可静态确定的 JS 风格写法。普通对象成员编译为固定字段、方法或接口调用。集合的动态键由容器 API 管理。编译器可以为某个特性生成状态机或运行时辅助代码，是否采用取决于它引入的语言语义、运行时成本和 Java 互操作契约。本文覆盖项目已明确排除的能力及留待独立评估的兼容语义。每节的 Java 做法解决同一业务需求，具体行为由对应 API 定义。 [静态准入规则](../../packages/qin-runtime-core/QIN_JS_COMPATIBILITY_MODEL.md#111-static-admission-gate)

编译状态以实际验收为准。**编译期拒绝**表示正常 JVM 构建已报告诊断。**部分支持**表示指定形态有出类和执行证据。**待验收**表示暂时没有足够证据承诺行为。接收语法、生成类文件、加载运行并返回预期结果是三个独立检查点。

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
| `void expression`，如 `void f()`、`void 0` | Qin 支持这个写法，并对操作数求值一次后返回 `null`。排除的是 ECMAScript 产生 `undefined` 的语义。Qin 的 `void` 返回类型用于声明无返回值。 | 用 `f();` 执行并丢弃结果。一个表达式位置确实需要空值时，在明确的控制流中返回 `null`。 |
| 缺参、值为 `undefined` 时的默认参数行为 | JS 默认参数区分实参省略、`undefined` 和 `null`。Qin 只使用 null 表示空值。已验收的普通参数中，省略实参得到 `null`，显式 `null` 与省略实参都可触发默认值。JVM 已验证数组和对象解构形参、数值和布尔构造器参数属性以及声明方法默认值。浏览器已验证构造器参数属性，包括派生类和原生 JS 调用。普通数组、对象解构和嵌套默认值也在浏览器生成代码中执行通过，当前生成的 Java Chevrotain 解析器能接受仅含剩余项的形参，命名字段后带对象剩余项的形参在解析时失败。这是计划支持项的缺口。 | 用重载明确区分省略与显式 `null`，例如 `open()` 调用 `open(defaultOptions)`。三态输入可定义参数对象携带状态。 |
| `==`、`!=` 的完整隐式转换 | 精确兼容位于范围之外。JS 会跨类型转换，可能调用 `valueOf` 或 `toString`，结果依赖对象模型。实测 `1 == "1"` 为 true，`1 === "1"` 和 `true == 1` 为 false。普通 Qin 代码用 `===` 和显式转换，现有 `==` 的完整范围仍待核对。 | 先显式解析输入，例如 `Integer.parseInt(text)`。原始数值用 Java `==`，字符串和业务值用 `equals` 或 `Objects.equals`，引用身份用 Java 引用 `==`。 |
| `NaN`、负零、无穷、混合数字的全部 JS 边界 | 数字运算与 Java 重载的规则需要明确测试。已验收的 JVM 相等运算区分相邻的大 `long`，正零和负零相等，`NaN` 不等于自身。数组 `includes` 和 Map/Set 的键采用包含 `NaN` 的规则。Java `long` 的排序用 `Long.compare`，精确小数的比较用 `BigDecimal.compareTo`。 | 按需求用 `Double.isNaN`、`Double.isFinite`、`Double.compare`，整数用 `Math.addExact` 或 `Math.toIntExact`。精确金额用由十进制文本构造的 `BigDecimal`，并明确舍入与比较规则。 |
| 字符串、布尔、对象自动参与算术和比较 | 完整 JS 转换会把普通运算变成按值类型分派的协议，并影响 Java 重载选择。 | 用 `Integer.parseInt`、`Double.parseDouble` 或 `BigDecimal` 显式转换。布尔与数值切换用条件表达式。需要文本时使用 `String.valueOf` 或格式化 API。 |

更新用户资料时，Java 可以用支持 null 的 `Map` 表达三种输入。字段缺失表示保留，显式 null 表示清空，其他值表示更新。对外 DTO 可以把这三种状态直接写成类型。

```java
static String applyDisplayName(Map<String, String> patch, String previous) {
    return patch.containsKey("displayName") ? patch.get("displayName") : previous;
}
```

空值规则还影响配置和更新接口。读取普通属性或查询容器时，Qin 的缺失结果可以归一为 `null`。如果业务需要区分“找不到”和“找到了，值为空”，应让 API 提供存在性检查或显式状态。Java 的 `Optional.ofNullable(map.get(key))` 也会合并这两种状态，应在转换前调用 `containsKey`。`Map.of` 和 `Map.copyOf` 拒绝 null 值，PATCH 示例用支持 null 的映射。

## 3. 动态执行、词法作用域与函数调用

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| `eval(source)` | JVM 入口有禁止规则。直接 `eval` 可访问调用点的词法环境，间接 `eval` 在全局环境求值。代码内容到运行期才确定，局部变量的读写、作用域和可调用代码因此超出构建时的分析范围。 | 运行时选择业务动作时，用 `Map<String, Function<Input, Result>>` 注册已编译操作。用户规则是数据时，定义小型 DSL，解析为有界的规则结构。 |
| `new Function(...)` 或普通 `Function(...)` 动态构造 | 位于核心范围之外。它在运行期接收文本并创建可执行函数，源码验证和编译发生在调用之后。现有诊断覆盖 `new Function(...)` 和直接调用 `Function(...)`。 | 组合 `Function`、`Predicate`、`Supplier` 与方法引用。需要加载外部扩展时，定义 Java SPI 接口并通过 `ServiceLoader` 加载预编译实现。 |
| `with (obj)` | JVM 入口有禁止规则。裸名称可能来自对象、原型或外部局部变量，成员归属由运行时决定。 | 使用显式接收者，如 `config.host()`，或先绑定 `var host = config.host()`。运行时配置键用 `Map.get(key)`。 |
| `arguments` 对象 | JVM 入口有禁止规则。JS 隐式提供调用参数集合，历史模式甚至允许其索引与形参互相别名。JVM 参数由明确描述符约束。 | 声明 `T... args` 或传入 `List<T>`。多个职责不同的输入可用命名参数 record。 |
| `this` 的运行时重绑定和通用 `call/apply/bind` | 动态调用会改变接收者和值参数的对应关系。Qin 可以保留普通实例方法、箭头的词法 `this`，以及编译器能证明的固定包装。完整历史语义不进入核心。 | 用 `service::handle` 固定接收者，或用 `(value) -> service.handle(value)`。需要把接收者作为数据传递时，设计 `BiFunction<Service, Input, Output>` 等明确接口。 |
| 运行时拼接成员名并调用，如 `obj[name](...args)` | 已知类的字段、方法和重载必须能定位。允许从任意字符串选择未知成员会把普通调用改为运行时解析。明确的容器键访问仍有固定类型契约。 | 使用命令表、`enum` 加 `switch` 或服务接口。框架确实需要 JVM 元数据时，直接使用 Java reflection 或 `MethodHandles.Lookup`，并写清成员与签名。 |
| 把 `globalThis` 当作普通对象传递、解构、导出，或用动态键查全局对象 | 内置全局名要在编译时定位。传递整个全局对象会把成员解析延迟到调用点，并暴露 JVM 目标已排除的宿主名称。已验收静态成员读取与 `typeof globalThis`。 | 将共享能力放在构造器注入的服务接口中。运行时按名称选择操作时，用 `Map<String, Handler>` 或明确的应用注册表。 |
| 全局脚本的隐式变量和 sloppy-mode 全局 `this` | 赋值给未声明名称会更改全局对象，普通函数的接收者也可能被替换成全局对象。Qin 模块依赖需要明确的绑定与初始化顺序。 | 共享状态放到明确的服务对象或静态字段。用构造器注入依赖，用实例方法声明接收者。 |
| 浏览器为历史脚本保留的语言行为 | Annex B 的部分规则服务于旧脚本，例如块级函数声明在非严格脚本里的额外绑定。Qin 模块使用明确的词法作用域，兼容这种行为会使同一声明出现额外的变量可见性。 | 在明确作用域声明方法、局部变量或函数对象。需要跨分支共享操作时，先定义公共方法或声明外层变量。 |

需要从配置选择动作时，Java 先定义允许调用的操作，再按键找出它的实现。命令名和值是输入，方法体随应用一同编译。

```java
static int runOperation(String name, int quantity) {
    Map<String, IntUnaryOperator> operations = Map.of(
            "double", value -> Math.multiplyExact(value, 2),
            "square", value -> Math.multiplyExact(value, value));
    IntUnaryOperator operation = operations.get(name);
    if (operation == null) {
        throw new IllegalArgumentException("Unknown operation: " + name);
    }
    return operation.applyAsInt(quantity);
}
```

## 4. 对象模型、反射与原型

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| `new Proxy(target, handler)`、`Proxy.revocable` | 两种形态在 JVM 编译期拒绝。JS Proxy 能拦截读写字段、删除、键枚举、构造、函数调用和原型查询。完全实现会要求每条对象操作遵循动态协议。 | 用实现接口的装饰类做日志、权限和缓存。接收者确实是接口时可使用 `java.lang.reflect.Proxy` 包装接口方法。动态字典通过显式容器接口拦截读写。 |
| JS `Reflect.*` 和 `Reflect[...]` | 直接访问内置 `Reflect` 成员时，点号和括号写法都会得到诊断。JS Reflect 调用的是 JS 对象内部操作，也会与 Proxy trap 协作。对应 Java 元数据操作需要明确可见性、类加载器和成员类型。 | 固定业务调用直接使用方法。框架读取注解、字段、方法时使用 `Class`、`Field`、`Method`，精确动态调用用 `MethodHandle`。 |
| `Object.defineProperty`、`defineProperties`、属性描述符和访问器的全面兼容 | JVM 字段的形状、访问修饰符和最终性由类定义。JS 的可枚举、可配置、可写和运行时 getter/setter 会改变枚举、赋值或删除行为。现有运行时辅助方法可为部分对象存储 `value` 或 getter。`value` 路径没有执行 `writable`、`enumerable`、`configurable` 的约束。仅修改已有属性描述标志的字面量，例如 `Object.defineProperty(obj, "x", { writable: false })`，在 JVM 编译期拒绝。 | 用固定 getter/setter 表达计算或校验，用 `private final` 或 record 表达固定值，用注解表达序列化字段。动态属性规则可由单独的容器类型持有。 |
| `Object.setPrototypeOf`、`__proto__`、`Object.create(proto)` 的动态继承，以及 `Array.prototype.x = ...` | JVM 类的基类和接口在定义类时确定。修改现有对象的原型或内建原型会改变其他模块已经编译的成员查询。JVM 编译期诊断覆盖内置原型的直接赋值、复合赋值、增减、删除及 `Object.setPrototypeOf` 的直接调用。受限工具链已有 `Object.create` 等兼容路径。 | 使用固定 `extends`、接口、组合和委托。给集合增加业务操作时，创建工具类静态方法或定义包装类。 |
| JS 对象上的 `delete obj.x`、原型链上的 `key in obj` | 删除会改变属性存在性和键枚举。静态 JVM 字段在整个类型生命周期都存在，赋 `null` 只改变字段值。JS `in` 亦可命中原型属性。 | 动态数据使用 `map.remove(key)` 和 `map.containsKey(key)`。固定字段用类型表达是否存在，用可空值或明确状态表达内容是否可用。 |
| `for...in` 的完整原型键枚举 | 循环可能遍历继承的可枚举字符串键，并受遍历期间的属性变化影响。普通对象与字典各有自己的成员集合。 | 字典用 `for (var entry : map.entrySet())`。如需快照，先复制键或条目。固定对象对外公开明确的字段。 |
| 对任意对象执行 JS `Object.keys/values/entries`、描述符枚举和 `Reflect.ownKeys` 的精确语义 | JS 枚举涉及自有属性、可枚举标志、字符串和 Symbol 键及顺序。Java 字段反射返回类声明信息。Qin 自有对象和容器可定义固定枚举规则。 | 字典遍历用 `keySet()`、`values()`、`entrySet()`，需要保留插入顺序用 `LinkedHashMap`。固定对象的对外字段用 DTO、record 或 JSON 库明确映射。 |
| `Object.freeze/seal/preventExtensions` 的全面语义 | JS 操作改变单一对象后续属性写入、扩展和描述符的规则。Qin 的固定字段或容器应该直接暴露各自的可变性契约。 | 用 record 或不可变类表达固定数据。集合用 `List.copyOf`、`Map.copyOf` 制作不可变副本，使用 `Collections.unmodifiableMap` 可创建只读视图。前两者有自己的 null 约束。 |
| `Symbol()`、`Symbol.for`、用 Symbol 作任意属性键、依赖 well-known Symbol 重写对象协议 | 普通成员使用固定名和类型。Symbol 注册表和协议钩子需要运行时对象键模型。`Symbol.iterator` 在已测 JVM 场景产生值。`Symbol.hasInstance` 通过准入，独立取值的 JVM 探针返回 null。`Symbol.for`、`Symbol()` 和读取内置 `Symbol` 作为值在已测写法中报错。 | 私有对象键可用受控的唯一对象令牌。有限标签用 `enum`。迭代用 `Iterable<T>`，类型判断用 Java `instanceof` 或 `Class.isInstance`。 |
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
| 稀疏数组和数组空洞 | JS 可以扩张 `length`、跳号写入或删除槽位。不同方法对空洞的跳过、迭代和 JSON 表示有独立规则。Qin 数组扩展时用 null 填充槽位，实测 `length` 扩展后的 `map` 会访问这些槽位。 | 稠密序列用 `ArrayList<T>`。允许空值时填入显式 `null`。真正稀疏的序列用 `Map<Integer, T>` 加逻辑长度，按需选有序映射。 |
| 数组的特殊构造和派生规则，如通过原型或 `Symbol.species` 决定结果对象 | JS 数组的方法可以通过运行时构造器改变派生对象。JVM 编译需要明确定义产物类型、元素类型和构造规则。 | 使用 `List<T>` 和显式工厂，例如 `stream.collect(Collectors.toCollection(ArrayList::new))`。需要专用返回类型时由方法签名公开。 |
| `WeakMap`、`WeakSet` 的 JS 语义 | 内置构造在 JVM 编译期拒绝。弱键可达性、对象身份和回收后的可观察范围依赖 GC。Java `WeakHashMap` 使用 Java 键比较规则，值还可能强引用该键。 | 用 `WeakHashMap<K,V>` 实现适合 Java 弱键语义的缓存。需要身份比较或不同生命周期策略时，用专门缓存或显式生命周期管理。 |
| `WeakRef`、`FinalizationRegistry` | 内置构造在 JVM 编译期拒绝。回收时间不可预测，也不适合成为业务资源管理或事务语义。Java 的可达性队列与 JS 的调度契约有差异。 | 使用 `WeakReference<T>`、`ReferenceQueue<T>` 做可达性通知。资源释放用 `AutoCloseable` 与 try-with-resources。 |
| `function*`、`yield`、`yield*` 和完整生成器协议 | 生成器可挂起局部状态，并接受 `next(value)`、`return()`、`throw()` 调用。支持全套协议需要状态机、异常注入和清理规则。 | 简单惰性读取用 `Iterator<T>` 或 `Stream.iterate`。带恢复输入的流程建模为显式状态机，资源型迭代器按接口实现关闭。Qin 仍可支持普通 `for...of`。 |
| 自定义 JS iterator protocol 的完整行为 | `[Symbol.iterator]`、`next()` 返回形状、异常退出时 `return()` 都涉及 JS 的对象协议。Qin 的常用容器迭代可独立稳定支持。 | `Iterable<T>` 配合 `Iterator<T>` 和增强 for。需要拆分或流式处理时用 `Spliterator<T>` 或 `Stream<T>`。 |
| 完整的 TypedArray、可调整 ArrayBuffer、`SharedArrayBuffer`、`Atomics` 协议 | JVM 已有局部 typed-array 路径。完整协议还需处理重叠视图、分离缓冲、共享内存可见性及原子等待。 | 独占二进制数据用原始数组或 `ByteBuffer`，明确边界与字节序。共享整数用 `AtomicIntegerArray`，细粒度内存访问用 `VarHandle`，任务协调使用锁、条件变量或队列。 |
| `Intl.*` | 内置 `Intl` 引用在 JVM 编译期拒绝。完整 ECMA-402 需要定义 locale 回退、选项、数据版本与各方法的精确输出。 | 时间格式用 `DateTimeFormatter` 与 `Locale`，数值与货币用 `NumberFormat`，排序用 `Collator`，语言资源用 `ResourceBundle`。需要特定 ICU 能力时引入匹配版本的 ICU4J。 |
| 完整 `Date` 解析、隐式时区及历史行为 | JS Date 的输入解析、环境时区和可变状态有隐含规则。Qin 可以独立支持 `Date.now` 等固定 API。 | 时间点用 `Instant`，本地日期用 `LocalDate`，含时区日程用 `ZonedDateTime` 配合显式 `ZoneId`，注入 `Clock` 便于测试。 |
| 全部 ECMAScript RegExp 语义，包括 Unicode 集合、匹配索引和同名捕获组 | JVM `Pattern` 有自身模式语言。常用匹配、捕获和 `RegExp.escape` 已分项验收。JVM 字面量拒绝 `v`、`d` 与重复命名捕获组。`v` 改变 Unicode 字符集合及字符串成员的解释，`d` 增加每组的匹配区间数据，重复命名则允许特定互斥分支共用结果键。 | 使用 `Pattern.compile`、`Matcher.start/end` 为需要的组获取位置，未参与匹配时区间端点为 `-1`。互斥分支使用不同组名并选取已匹配的结果。Unicode 集合需按 Java 的集合语法重新表达。把文本作为 Java 正则字面量时用 `Pattern.quote(text)`。替换文本转义用 `Matcher.quoteReplacement(text)`。 |

需要取得命名捕获的位置时，Java 直接查询匹配器。以下示例的 `tail` 未参与匹配，`group("tail")` 返回 null，`start("tail")` 返回 `-1`。

```java
Matcher match = Pattern.compile("(?<word>a)(?<tail>b)?").matcher("a");
if (match.find()) {
    String word = match.group("word");
    int wordStart = match.start("word");
    int wordEnd = match.end("word");
    int tailStart = match.start("tail");
}
```

## 6. 模块、浏览器宿主和工具链

| JS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| 动态 `import(...)` | JVM 源码当前报告 `ESM3001`。动态导入涉及运行时解析、独立模块初始化和 Promise 模块命名空间。静态模块图在构建时已经确定依赖与导出。 | 固定模块使用静态秦 ESM 导入或 Java 依赖。插件选择使用 Java SPI、`ServiceLoader`，资源延迟读取用 `ClassLoader.getResourceAsStream`。 |
| `import.meta` 及 `new URL("./x", import.meta.url)` | JVM 源码存在禁止诊断。模块元数据由宿主定义，浏览器 URL、源码位置与 JAR 资源位置各有独立契约。 | JAR 内资源用 `MyClass.class.getResource("asset.json")` 或 ClassLoader 资源接口，文件系统路径用 `Path` 与显式配置根目录。 |
| CommonJS `require`、`module.exports`、加载器缓存和 hook | `require` 有禁止诊断。CommonJS 运行时加载及可变 exports 对象与 Qin 的静态 ESM 链接规则不同。 | 用静态 import/export 定义 Qin 模块。Java 依赖由构建系统解析，运行时插件用 `ServiceLoader` 或显式 class loader。 |
| `window`、`document`、DOM 节点与浏览器事件 | 依赖当前页面、DOM 树、捕获和冒泡、默认动作及用户输入。生成 JVM 类无法为服务端请求提供用户的页面上下文。 | 浏览器处理页面事件并发送 DTO，Java 服务通过 HTTP 或 RPC 返回结果。解析独立 XML 文档可用 JAXP 与 `org.w3c.dom`。 |
| `localStorage`、`sessionStorage`、IndexedDB | 数据按浏览器来源、会话或页面上下文存储。Java 进程的磁盘和数据库具有独立的生命周期及访问控制。 | 用户设置需要跨设备时，用数据库保存并按用户标识查询。短期服务端状态用会话存储。需要离线使用的客户端数据留在浏览器。 |
| 浏览器 `fetch`、`Request`、`Response`、`AbortController` | 浏览器根据页面来源、CORS、凭据、重定向和缓存策略执行请求。取消信号也能关联请求体、响应流和其他浏览器操作。 | 服务器发请求用 `HttpClient`、`HttpRequest` 和 `BodyHandlers`。按需设置请求超时及中断策略。请求的凭据和重定向由服务端显式配置。 |
| Canvas、`requestAnimationFrame` | 像素渲染、屏幕刷新时序和页面可见性属于浏览器。服务器定时器没有客户端帧同步信息。 | 服务器生成图片用 `BufferedImage`、`Graphics2D` 和 `ImageIO`。浏览器动画由页面安排刷新。 |
| `Worker`、`postMessage`、结构化克隆和 Transferable | Worker 拥有独立的 JS 执行环境，消息传递可克隆数据或转移资源所有权。JVM 线程通常共享堆对象。 | JVM 后台计算用 executor。跨任务消息用不可变 DTO 和 `BlockingQueue`，跨独立进程用明确的 RPC 或消息格式。 |
| WebSocket、地理位置、摄像头和剪贴板 | WebSocket 客户端受页面环境约束。设备 API 还需要用户所在机器与浏览器权限。 | 客户端连接可用 `HttpClient.newWebSocketBuilder()`，服务端连接使用 Java WebSocket 容器。需用户授权的设备操作由浏览器执行，再把业务结果交给 Java 服务。 |
| 内建 Node 全量语义、事件循环和原生扩展（宿主边界） | 这些是另一套宿主和 ABI。兼容层里的少量适配器只覆盖各自公布的范围。 | JVM 文件与路径用 `Files`、`Path`，进程用 `ProcessBuilder`，原生交互按所用 JDK 版本选择 FFM API 或 JNI。 |
| `Blob`、`File`、浏览器文件选择与对象 URL | 数据可能来自用户选择的文件，访问权限和对象 URL 的释放关联页面生命周期。服务端可以接收文件字节和业务元数据。以下 Java 做法适用于服务端自身管理的文件，具体浏览器名称的编译诊断以已验收清单为准。 | 浏览器提取已授权的数据并上传。Java 接收后按体积和用途使用 `InputStream`、`Path` 或 `Files`，用 try-with-resources 管理文件句柄。预览由前端管理对象 URL，或由服务端返回受控访问地址。 |
| 浏览器 `ReadableStream`、`WritableStream` 和流式传输 | Web Streams 的排队策略、锁、取消与背压属于完整浏览器 API 契约。JVM 端可以使用自己的同步流或明确的异步订阅。具体名称的编译诊断以已验收清单为准。 | 阻塞文件和网络读取用 `InputStream` 或 `ReadableByteChannel`。需要背压的异步接口用 `Flow.Publisher`，HTTP 响应流可以用 `HttpResponse.BodyHandlers.ofInputStream()` 并按调用协议关闭。 |
| 浏览器 JS 引擎级堆栈和 Source Map 精度 | JVM 异常栈、调试器、类文件行号与浏览器脚本运行位置模型不同。Qin 可以保留源文件和语句位置，为 Java 调试器提供可信映射。 | JVM 输出使用 `SourceFile`、`LineNumberTable`、Java 调试器和 `Throwable.getStackTrace()`。浏览器输出单独生成 Source Map。 |

## 7. TypeScript 写法的边界

| TS 特性 | Qin JVM 的取舍与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| 条件类型、分布式条件类型、`infer` | 需要在检查阶段对任意类型结构进行推导、匹配和递归求值。普通 JVM 泛型可以表达业务接口和参数化容器，完整 TS 类型计算需要额外的类型系统。 | 使用泛型接口、类型上界、重载和明确返回类型。根据输入类型返回不同结果时，可提供各自带类型约束的方法。 |
| 映射类型、复杂类型模板与类型层面的动态键名 | 依赖对属性集和字符串模式做类型计算。稳定 JVM 类要求在生成时掌握字段及方法的形状。 | 固定形状用 DTO、record、接口或编译期注解处理器。运行时键名用参数化集合。 |
| TS 声明合并、模块扩充和开放式命名空间 | 多处声明可以扩充同一类型名称或模块。JVM 字段和方法在类定义时确定，扩充已编译依赖会改变其公开结构和链接契约。 | 通过接口、子类型或包装类增加能力。共享常量和工具方法放进包及类型，扩展点由库公开接口。 |
| 完整的复杂联合、交叉与结构类型兼容 | 类型代入和结构判断会影响成员分派、Java 签名及冲突处理。Qin 优先验证 `T\|null`、普通类型别名、泛型和接口。 | 用 sealed interface 与 record 表达可枚举的联合分支。组合多个能力时，实现多个接口并用显式类型上界。 |

普通类型别名、泛型、接口、可空类型与 JVM 签名继续逐项验收。 [支持矩阵](../../packages/qin-runtime-core/QIN_CURRENT_SUPPORT_MATRIX.md)

## 8. ES2025 检查项与 Java 做法

ECMAScript 2025 同时包含语法和内置 API。以下以 Qin JVM 构建及实际执行为检查口径。完整浏览器 JavaScript 的语法与 API 由浏览器执行。 [ECMA-262 第 16 版](https://262.ecma-international.org/16.0/index.html)

| ES2025 特性 | Qin JVM 当前结论与原因 | Java 中完成同类需求 |
| --- | --- | --- |
| `Promise.try(fn, ...args)` | 随 Promise 执行模型排除。它同步调用回调，以 Promise 吸收返回结果、thenable 和同步异常。早期样例生成了 `.class`，调用时报告未知方法。当前源码使用会得到 `QIN_JS_UNSUPPORTED_PROMISE`。 | 同步调用 `Callable.call()`，通过 `try/catch` 传播或处理异常。调用方确实需要异步句柄时，用 `ExecutorService.submit` 或 `CompletableFuture.supplyAsync`，明确调度和异常契约。 |
| `Iterator.from` 和 Iterator helpers | `Iterator.from(...).map(...)` 样例出类后运行失败。现阶段维持普通集合迭代，完整 helper 协议还涉及惰性回调、提前退出时关闭迭代器，以及一次性消费。 | 对 Java 集合用 `stream().map(...).filter(...).limit(...)`。自定义惰性游标用 `Iterator` 或 `Spliterator`。使用资源型流时在 try-with-resources 内消费。 |
| `Float16Array`、`DataView.getFloat16/setFloat16`、`Math.f16round` | 已测的构造和调用样例生成 `.class` 后失败。二进制半精度是一项可独立实现的能力，仍需定义舍入、负零、NaN、字节序、视图偏移和共享缓冲区语义。 | Java 20 起可用 `Float.floatToFloat16` 和 `Float.float16ToFloat` 转换位表示。连续存储用 `short[]` 或指定 `ByteOrder` 的 `ByteBuffer`。若要从任意 double 严格一次舍入到 binary16，应使用直接转换实现，避免先转 float 产生双重舍入。 |
| 静态 JSON 导入及 import attributes | `with { type: "json" }` 的已登记形式能生成并执行 `.class`。任意宿主自定义属性的全部解释规则位于该验收之外。 | 使用类型化配置对象，或从 classpath 读取资源并用项目选定的 JSON 库解析，在应用初始化时处理错误。 |
| `Set.prototype` 七个集合操作 | 已验收两个 Qin Set 之间的七个操作。任意 JS set-like 对象的键迭代和方法分派属于完整兼容语义。 | 用 `LinkedHashSet` 保存插入顺序。在副本上调用 `addAll`、`retainAll`、`removeAll`，比较使用 `containsAll`、`Collections.disjoint`。 |
| `RegExp.escape` 和局部 `i/m/s` 修饰符 | 已有出类执行证据，局部修饰符按已测范围使用。ECMAScript 正则的其余边界见第 5 节。 | Java 正则使用 `Pattern.quote` 和 `(?i:...)` 等局部旗标。 |

以上状态见 [当前验收账本](jvm-js-subset.md#当前目标验收账本) 与 [支持矩阵](../../packages/qin-runtime-core/QIN_CURRENT_SUPPORT_MATRIX.md)。

## 9. 编译器当前的拒绝覆盖

2026-12-01，JVM 拒绝专项的 51 个样例全部通过正常构建入口获得预期诊断。描述符样例覆盖仅修改已有属性标志的写法。同步和 null-only 专项另行通过。

| 形态 | 已登记诊断或状态 |
| --- | --- |
| `async`、`await`、`undefined` | `QIN_UNSUPPORTED_ASYNC`、`QIN_UNSUPPORTED_AWAIT`、`QIN_UNSUPPORTED_UNDEFINED`。同步和 null-only 两个专项已执行通过。`void expression` 的 JVM 和浏览器执行结果为 null。 |
| 动态 `import()`、`import.meta`、顶层 `await` | 样例得到 `ESM3001`、`QIN_JS_UNSUPPORTED_IMPORT_META`、`QIN_JS_UNSUPPORTED_TOP_LEVEL_AWAIT`。 |
| `eval`、`Function`、`with`、`Proxy`、`Reflect`、`require`、隐式 `arguments` | 样例得到各自的 `QIN_JS_UNSUPPORTED_*`。新增验收包括 `(eval)(...)`、直接 `Function(...)`、`Proxy.revocable` 和 `Reflect[...]`。对内置 `eval`、`Function`、`Proxy` 和 `Reflect` 的值引用也报错，包括将它们赋给别名、以 `globalThis.Proxy` 访问，以及 `globalThis['Fun' + 'ction']` 这类键名可静态确定的写法。局部同名绑定已验证可出类执行。导出整个内置全局对象时，在定义模块报告诊断。 |
| 内建 prototype 修改、弱引用相关构造、生成器、进阶 Symbol、`Intl.*` | 已验收的样例覆盖内建 prototype 赋值、复合赋值、增减、删除、`Object.setPrototypeOf`、弱引用家族的四种内置构造、`function*`、类与对象的生成器方法、进阶 Symbol 和内置 `Intl` 的引用。其他形态以校验器与逐项测试为准。 |
| `Object.defineProperty` / `defineProperties` | 内置方法的纯属性标志字面量报告 `QIN_JS_UNSUPPORTED_OBJECT_DEFINE_PROPERTY`。简单 `value` 和已有 getter 路径通过执行测试，包括从 getter 访问接收者的方法。动态描述符和完整的变更、继承与枚举契约仍在已验收范围之外。 |
| 兼容行为的运行时名称选择 | JVM 对可证明的内置引用给出诊断，包括静态全局键。直接 `globalThis[key]` 中无法在编译期取得的键报告 `QIN_JS_UNSUPPORTED_DYNAMIC_GLOBAL_KEY`。将内置全局对象赋给变量、作为实参、解构或导出，报告 `QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE`。测试同时验证合法静态访问和用户自行声明的同名对象。Java 中允许用户选择的动作通常由枚举、带类型的注册表或 SPI 提供。 |
| JVM 正则字面量和直接构造 | `QIN_JS_UNSUPPORTED_REGEXP_LITERAL` 已覆盖 `d/v`、重复旗标、重复命名捕获组和已测试的非法模式。内置 `new RegExp` 的无转义字符串字面量在编译期报告 `QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR`，动态或含转义的参数由运行时验证。 |
| Promise 与浏览器宿主 | 未被局部绑定遮蔽的 `Promise` 报告 `QIN_JS_UNSUPPORTED_PROMISE`。`window`、`document`、浏览器存储、`fetch`、Worker、Canvas 构造和 JavaScript 定时器等已登记名称报告 `QIN_JS_UNSUPPORTED_BROWSER_GLOBAL`。诊断覆盖 `globalThis.name`、`globalThis['name']` 及已测的常量字符串拼接键。此前 12 个样例在 JVM 构建时拒绝，浏览器 Qin 目标仍生成前端代码。括号接收者和带 Unicode 转义的标识符键也有编译期测试。 |
| 其余隐式转换和历史对象行为 | 以规范边界与逐项验收记录为准。完整语义属于非目标，当前仍可能接受其中部分写法。 |

已登记的源码和测试见 [通用语法校验器](../../packages/qin-lang-sema-esm/src/java/com/qin/lang/sema/esm/QinSourceSyntaxValidator.java)、[JVM 特性校验器](../../packages/qin-lang-sema-esm/src/java/com/qin/lang/sema/esm/QinEsmRuntimeFeatureValidator.java)、[JVM 拒绝专项](../../packages/qin-runtime-core/src/java/com/qin/runtime/core/QinEsmRuntimeFeatureCompileErrorTestMain.java)、[当前验收账本](jvm-js-subset.md#当前目标验收账本)。
