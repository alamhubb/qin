# Qin JVM JS Subset

Qin 的 JVM 目标面向强类型、静态分析和稳定 `.class` 输出。这里的 JS/TS 支持不是完整浏览器 JavaScript，也不是 Node.js 运行时兼容层，而是可被 Qin 分析、降低到 Qin IR，并可靠映射到 JVM 的语言子集。

## Scope

本规范适用于 Qin 在 JVM 内编译或执行的 JS/TS 代码：

- Qin 编译器和运行时加载的本地 TS/JS 包
- `java:` interop 相关的 TS/JS 代码
- Slime、OVS、CSSTS、Subhuti 等在 Qin JVM 中运行的 parser/compiler 工具链
- 未来要输出为 JVM `.class` 的 TS/JS 代码

本规范不限制浏览器里的前端运行时代码。比如 Vue 运行时在浏览器 JS 引擎中执行，浏览器支持 `Proxy`，这和 Qin JVM 子集是两个边界。

## Synchronous Qin source

Qin/JVM 普通函数按同步调用规则执行。JVM 输入中的 `async` 函数、异步箭头函数、异步方法和 `await` 表达式在编译期报告错误，并定位到原始源码。浏览器 `.qin` 是浏览器目标源码，可使用 JavaScript `async`/`await` 并由浏览器运行时执行；前端跨模块 RPC 降级器可按调用图插入等待。浏览器 `.js`、`.ts` 由前端工具链按其目标执行。

JVM 检查使用原始 AST。浏览器 `.qin` 检查仍拒绝 `undefined`，并在 RPC 调用转换之前进行。字符串、注释、正则，以及普通属性名或方法名中的 `async`、`await` 保持名称语义。

验收入口为 `QinSynchronousSyntaxSmokeTestMain`，覆盖 JVM 构建、浏览器 Qin 编译和同步执行结果。

## 当前目标验收账本

目标为附件建议中的同步、JS/TS 风格 Qin JVM 语言能力。每个支持项需要通过正常构建入口生成 `.class`，加载执行并断言结果。拒绝项需要验证编译期诊断。浏览器宿主 API、Node 宿主和完整 ECMAScript 动态运行语义位于本目标范围之外。

总进度按已完整验收的里程碑权重求和。单个样例通过记录为证据，里程碑所有门槛通过后计入权重。当前总进度为 **65%**，更新时间为 2026-12-01。

| 里程碑 | 权重 | 完成门槛 | 当前证据及状态 |
| --- | --- | --- | --- |
| 同步及 null-only 源码边界 | 10% | JVM 入口拒绝 async/await，JVM 与浏览器入口拒绝 undefined，保留普通同名属性和 void 返回类型 | 已验收，`QinSynchronousSyntaxSmokeTestMain`、`QinNullOnlySyntaxSmokeTestMain` |
| 基础语法与控制流 | 15% | 附件常用语法逐项覆盖，函数模型和声明方法的可选访问、控制流均实际执行 | 已验收。113 项核心及边界用例，模块与函数体的可选链，声明方法的可选链、调用与控制流专项均生成并运行 .class |
| 类型及 JVM 类结构 | 15% | 类型标注、别名、泛型、继承、真实接口及实现、可空服务样例通过 | 跨模块接口 21 组、类型别名 53 项、泛型类和接口签名及特化桥接通过。泛型函数、方法及构造已验证同模块和跨模块调用点。同模块的别名上界接受继承与接口实现，已覆盖字面量、直接构造、显式类型实参和静态可推断的模块常量。局部变量推断及跨模块 Qin 名义上界仍待验收 |
| 静态模块 | 10% | 命名、默认、别名、跨模块类型、再导出及 JSON 导入覆盖同行和分行声明 | 已验收。同行/分行及 JSON 18 项、跨模块接口 21 组和跨模块别名 14 项通过，覆盖类型星号、类型命名空间及同名类和接口隔离 |
| 常用内置对象 | 15% | 附件列举的方法逐方法记录，正常、空集合、边界、错误输入通过 | 113 项核心及边界样例、Set 七方法、Map 空值与遍历、正则专项通过，见 Common JVM built-ins |
| Java 互操作 | 10% | 类型、数值重载、数组、集合、泛型、异常、真实注解和构造器验证 | 已验收。正常 JVM 构建覆盖嵌套重载、原始数组、集合、Java 泛型、异常、Spring 注解和构造器 |
| 空值、数字及对象规则 | 10% | 两个目标统一缺参、默认参数、缺属性、越界、返回值，明确相等、精度和字典规则 | JVM 与浏览器生成代码通过缺参、简单默认参数、属性与集合未命中、普通无值返回。JVM 类型化构造器和方法默认值及数组、对象解构形参通过，浏览器构造器参数属性、普通数组及对象解构默认值已验收，Java long 精确相等、NaN、正负零及数组查找已执行验证。对象剩余形参在 JVM 和浏览器均有执行证据。固定字段与字典的约束继续验收 |
| 正则范围 | 5% | 支持的 flags、捕获、替换和错误行为记录，已知不支持模式编译期诊断 | 已验收。54 项 .class 执行、9 项转义、6 项字面量和 2 项直接构造编译拒绝通过，边界见下方正则说明 |
| 非目标能力诊断 | 5% | 动态执行、Proxy/Reflect、原型修改、Promise 执行模型及浏览器宿主在 JVM 上明确诊断 | JVM 拒绝专项 51 例全部通过，覆盖动态内置全局的直接引用和别名、可静态确定的 globalThis 键、可撤销代理、括号 Reflect 与仅改变属性标志的 Object.defineProperty。全局对象赋值、解构、导出和传参都报告诊断。直接 Promise 和浏览器宿主另有 12 项 JVM 拒绝及浏览器生成验证，其余动态对象行为待验收 |
| 文档及最终回归 | 5% | 规范、支持矩阵和旧说明一致，全部登记验收串行通过，修改提交推送 | 进行中 |

后续顺序为声明方法的空值访问、真实接口、静态模块、内置方法边界、Java 互操作、跨目标空值与数字规则、正则与拒绝诊断、最终回归。此表是该目标的进度依据。

对象剩余形参最初在隔离生成的 Java Chevrotain 解析器上通过 JVM 和浏览器执行测试。后续标准解析器打包已通过，生成的 JAR 也通过了同步语法、空值规则、前端 RPC、静态模块及核心语法回归。

JVM 相等回归通过实际类文件验证相邻 Java `long` 的区分、可精确表示的浮点和整数比较、正负零和 `NaN`。字符串数字仍可参与有限的 `==`，布尔与数字之间无此转换。`Array.includes` 对数值沿用 Map/Set 的键规则。`long` 的排序和精确小数比较分别使用 Java `Long.compare` 和 `BigDecimal.compareTo`。

## Object rest and numeric keys

对象剩余形参支持普通、默认和计算键。已绑定的键从剩余对象中排除，未绑定的自有可枚举键按原顺序保留。null 输入先按空对象处理。JVM 对象字段、字典和浏览器对象都遵守这个规则。生成的浏览器代码对自定义 getter 只读取一次。数字键按 JavaScript 对象的字符串键规则访问，因此 1 和 1 的字符串形式指向同一成员。动态字典仍优先使用 Map。

## Static module execution

`QinStaticModuleFormsSmokeTestMain` 通过 18 项验收，覆盖同行静态导入、默认导出、命名及别名导出、连续函数声明、默认函数、副作用模块执行，以及 JSON 默认/命名/命名空间导入、命名/default 再导出、export-all 和命名空间再导出。JSON source-bearing 声明支持 `with { type: "json" }`。成功样例通过正常构建入口生成真实 `.class`，加载并断言结果。

缺失的普通导入、JSON 导入、普通再导出和 JSON 再导出在语义阶段报告 `ESM2003`。命名再导出在未被下游导入时也检查其目标绑定。类型专用再导出继续使用类型规则。

模块扫描与源码改写共享同样的语句边界。分号和声明闭合花括号可以开始下一条同行声明，扫描跳过字符串、模板、正则和注释。链接器改写仅作用于顶层代码。新增模板与正则反例曾暴露字符串中伪 export 被改写、入口结果为 null 的问题，修复后断言原始文本完整保留。政策扫描、轻量语义收集和链接器均覆盖同行及 JSON 属性形式，避免模块图可解析而链接检查漏掉绑定。跨模块类型仍需专项验收。

## Cross-module interface types

`QinCrossModuleInterfaceSmokeTestMain` 验收 13 组跨模块接口用法。普通、inline type、import type、别名、命名再导出、类型专用再导出、export-all、接口继承和导入类的类型别名均通过真实 `.class` 服务调用。反射检查接口身份、implements、具体返回类型和服务字段。错误实现与未知 implements 类型报告 `QJS2031`。

模块 section 保留编译期类型绑定，前端声明降低使用该绑定恢复接口和类身份。JVM 模块图收集类型依赖，并记录从入口经值依赖可达的模块。仅类型依赖的源码参与编译，模块顶层语句不执行。构建启动器、内存运行、会话缓存及磁盘缓存均验证此行为。类型依赖内容加入编译指纹，接口变更使旧缓存失效。其他目标的模块图入口保留其现有依赖选择。

最初跨模块 implements 因 import type 在链接时删除而失败。恢复类型绑定后，正常构建又暴露 `.class` 写出阶段丢掉跨模块声明索引，导入 User 构造器被当成外部 Java 类加载。修复使完整声明索引随 CFA 编译结果传递到声明类写出。仅含接口的模块也可独立降低。回归同时覆盖这三个边界。

2026-12-01 类型星号再导出通过跨模块接口专项。下游通过 `export type *` 导入的接口保留 JVM 身份，经同一入口导入值时报告 `ESM2003`。普通 `export *` 不传递默认导出。跨模块接口 16 项、静态模块 18 项、类型别名 44 项及泛型声明回归通过，总验收进度 45% → 45%。

2026-12-01 类型命名空间专项通过。import type * as Model 与 export type * as Model 保留限定类型的 JVM 接口、类和别名身份。同一类型命名空间作为值导入报告 ESM2003。仅通过类型命名空间再导出访问的模块编译进入类型图，生成的启动类执行时不会触发该模块的顶层副作用。跨模块接口 20 项、静态模块 18 项、类型别名 44 项及泛型声明回归通过，总验收进度 45% → 45%。

2026-12-01 同名类和接口隔离通过正常构建。发生二进制名称冲突时，链接器为各模块的声明分配不同名称，并用同一身份解析值导出槽、接口、构造和定义型别名。专项通过反射验证两个 User 与两个 Store 均有独立 JVM 身份，反射签名、声明方法内的自构造、静态字段访问、别名及命名空间再导出同时通过。跨模块接口 21 项及七个相关回归入口通过，静态模块验收完成，总验收进度 45% → 55%。额外探针发现实例 number 字段直接引用类的静态字段作为初始化器时，单模块基线也会报错，归入类结构验收。

## Local JVM type aliases

本模块中的 `type` 声明在编译期展开。已验收标量、可空值、数组、回调、Java 类型、泛型别名和默认类型实参。别名声明可在引用之后出现，也可导出供其他编译阶段读取，本轮验收覆盖本模块用法。类型参数遮蔽同名别名，模块内同名别名各自按所属模块解析。

基线中 `type Name = string` 的值样例执行成功，但字段、构造器和访问器均退化为 `Object`。链接器现在在模块类源码中保留别名，由声明降低解析实际类型。`QinTypeAliasSmokeTestMain` 验收 29 项，检查正常构建输出的字段、构造器和方法签名，启动 `.class` 断言执行结果，并检查容器类型实参。可空数字的非空字面量依据目标签名装箱为 `Double`。引用循环别名、重复声明、缺少或多余类型实参、已验证的上界不匹配报告 `QJS2032`。

模块顶层对类型化函数字段直接调用的探针仍被错误降低为同名 Java 方法调用，当前回调别名验收覆盖声明方法内的字段调用。

2026-12-01 本地类型别名和可空实参装箱通过专项及八个相关回归入口，总验收进度 10% → 10%。跨模块定义型别名、泛型声明和类型命名空间仍是该里程碑的验收门槛。

2026-12-01 泛型别名验证同类型、Java 可赋值类型、依赖前序参数的约束和默认值，以及在定义模块解析 Java 上界。错误显式实参、默认值和跨模块实参报告 QJS2032。类型别名专项 51 项及五个关联入口通过，总验收进度 65% → 65%。Qin 源码名义类型的继承约束和一般调用点仍需补证。

## Cross-module JVM type aliases

定义型别名在其声明模块解析。导入端提供的类型实参在导入端求值，默认类型实参、私有别名、接口和 Java 类型引用在声明端求值。别名可以用于接口继承与实现。编译期按模块路径和原始声明名检测别名循环，并报告 `QJS2032`。

`QinTypeAliasSmokeTestMain` 新增 14 项，专项共 43 项。新增项检查普通、inline type 和 type-only 导入、重命名、命名及星号再导出、从导入绑定再次导出、跨模块泛型实参及默认值、私有接口的真实 JVM 类型、类型依赖的顶层副作用，以及循环拒绝。

2026-12-01 跨模块定义型别名通过专项及八个相关回归入口，总验收进度 10% → 10%。泛型声明、约束检查、类型命名空间和类型专用 export-all 仍待验收。

## Java generic member signatures

可解析的 Java 泛型在字段、方法、构造器与生成的属性访问器上生成 JVM `Signature` 属性。嵌套实参随声明保留，泛型位置的 `number` 映射为 `Double`。JVM 方法描述符使用擦除后的类型。ESM 导入先于接口和函数声明降低，接口与实现解析同一个 Java 类型。

`QinTypeAliasSmokeTestMain` 的第 44 项在正常构建结果上用反射核对 `HashMap<String, ArrayList<Double>>`，覆盖字段、构造器、类和接口方法、属性访问器。测试启动 JVM 类并断言结果。2026-12-01 该项及 16 个相关回归入口通过，总验收进度 10% → 10%。

2026-12-01 Java 互操作专项通过。正常构建生成并加载真实 JVM 类，执行 Java 嵌套方法、原始数组、长整数与 BigDecimal 运算，保留 Java 异常身份。反射读取 Spring RestController、GetMapping 及其参数、Deprecated、原始字段与构造器。Qin 注解的普通数组声明使用 Object[] 作为 Java 方法描述符，原始 Java byte[] 可直接在 Java API 间传递。QinJavaJvmInteropSmokeTestMain、Java 并发、泛型、空值、Spring 及 CFA 共八个入口通过，总验收进度 55% → 65%。

## Qin generic class and interface signatures

`QinGenericDeclarationSmokeTestMain` 通过正常 JVM 构建读取 `Box<T>` 的声明参数、字段、构造器、方法和属性访问器，并检查 `Box<string>`、泛型接口继承及实现的运行时反射签名。无上界类型变量擦除为 `Object`，测试中的 `T extends CharSequence` 擦除为 `CharSequence`。作用域检查覆盖类类型参数遮蔽同名别名和传入泛型别名。构建输出加载运行并断言字符串、数字和有界成员调用。

2026-12-01 类和接口泛型签名通过专项及相关回归，总验收进度 10% → 10%。泛型函数和方法自己的类型参数、调用点约束检查、通过不同擦除签名实现接口的桥接仍待验收。

`QinGenericDeclarationSmokeTestMain` 进一步通过泛型接口特化桥接验收。实现 `Slot<string>`、`Slot<number>` 和继承自泛型接口的子接口时，编译器代入类型参数验证具体方法和属性，再生成 JVM 擦除签名的 synthetic bridge。测试通过 Qin 源码和 Java 反射调用方法及属性访问器，确认字符串和数字桥接执行，并验证错误实现、实参数量、接口上界和泛型循环的四项编译拒绝。

2026-12-01 特化桥接通过专项及相关回归，总验收进度 10% → 10%。泛型函数、泛型方法和其他调用点的类型约束仍需单独覆盖。

2026-12-01 方法自己的泛型参数进入 JVM Signature 属性，调用描述符使用擦除类型。正常构建验证了无界方法、CharSequence 上界、方法类型参数遮蔽同名类参数、泛型接口实现使用不同形参名，以及反射调用和普通 Qin 执行。相关八个回归入口通过，总验收进度 55% → 55%。普通泛型函数调用已有执行证据，调用点的约束诊断仍待补齐。

2026-12-01 同模块泛型调用启用编译期上界检查。常用显式与推断调用及递归执行通过。六个拒绝样例覆盖函数、类构造、方法、显式实参和数量，报告 QIN_GENERIC_BOUND。八个相关入口通过，总验收进度 65% → 65%。跨模块调用及从运行时值推断的约束仍需验证。

2026-12-01 跨模块泛型检查使用既有 ESM 导出解析。成功样例出类运行，覆盖定义模块的 Java 上界、命名再导出、构造器与方法。五个样例验证命名、默认与命名空间调用、构造器和方法在违反上界时报告 QIN_GENERIC_BOUND。八个相关入口通过，总验收进度 65% → 65%。

2026-12-01 类型别名专项共 53 项。同模块名义上界可解析通过父类实现的接口。成功样例反射检查字段描述符并执行生成的 .class，无关类型报告 QJS2032。八个相关入口通过，总验收进度 65% → 65%。

## JVM interface declarations

Qin 的 `interface` 声明保留到 IR 并生成 JVM interface `.class`。`class implements` 保留接口列表。接口参数、字段、方法参数和可空返回值使用具体 JVM 类型。接口可以多继承，方法调用生成接口调用指令。接口属性使用 Qin 类已有的 getter/setter 字节码约定，接口自身通过抽象访问器声明属性。

`QinJvmSourceInterfaceSmokeTestMain` 检查实际 `.class` 中的接口身份、继承和实现关系、具体方法签名、服务字段类型及可空服务执行结果。接口属性读写、布尔 false、继承自父类的方法和字段、构造器参数属性及其默认值在该测试中执行。空类可以直接生成 JVM 类。

本单元通过接口元数据、重载桥接、接口静态字段、Java 接口方法、51 项核心样例、同步/null-only 边界、可选属性和构造器回归。Java 数组参数使用数组描述符生成受检转换。类输出保留声明顺序，`QinDirectClassConstructorModuleSmokeTestMain` 检查 Base/Child 输出顺序并连续五个独立进程执行通过，修复前基线四次执行中两次出现父类加载失败。

缺失实现、错误参数或返回类型、缺失属性、对普通类使用 implements、接口继承普通类和循环继承报告 `QJS2031`。可选接口方法当前也报告 `QJS2031`。泛型接口的完整签名/桥接、readonly 检查、结构对象到接口的赋值和跨模块类型仍需验收。

2026-12-01 JVM 类字段初始化现已执行有类型的数字和布尔表达式。专项通过实际 .class 验证静态字段按顺序读取同类静态字段，初始化器可用算术和比较，实例字段可从静态字段读取。正常入口及七个类与字段回归通过，总验收进度 55% → 55%。

## Null-only source values

Qin 以 `null` 表示空值。源码中的 `undefined` 值、变量或参数绑定和 `undefined` 类型在编译期报告 `QIN_UNSUPPORTED_UNDEFINED`。`void expression` 对操作数求值一次，丢弃结果并产生 `null`。无返回值方法的 `void` 类型标注用于声明方法签名。

普通属性名和方法名可以写为 `undefined`，例如 `{ undefined: 42 }`、`object.undefined`。字符串、注释和正则中的同名文本按字面量处理。检查使用 `QinSourceSyntaxValidator` 访问原始 AST。

`QinNullOnlySyntaxSmokeTestMain` 验证 JVM 构建输出的 `.class` 中，缺参、缺失对象属性、数组越界、`Array.find` 未命中和 `Map.get` 未命中返回 `null`，可选链与 `??` 使用 `null`，JSON 保留显式 `null` 字段。该测试同时执行浏览器 `.qin` 生成的 JavaScript，确认缺失属性、越界、`Array.find`、`Map.get` 与连续可选链的结果归一到 `null`，并验证索引表达式的惰性及成员调用的接收者。

`QinDeclaredOptionalPropertySmokeTestMain` 验证声明类的方法中 `receiver?.property` 在空值时返回 `null`，对接收者仅求值一次，并保留数字零和布尔 false。数值和布尔字段的可选访问使用 JVM 包装类型承载空值。嵌套可选属性访问及字符串 length 已有执行证据。

`QinDeclaredOptionalInvocationSmokeTestMain` 验证声明方法中的 `receiver?.[index]` 和 `receiver?.method(args)`。接收者仅求值一次，空值分支跳过索引和参数表达式。返回值保留 null、0、false，可与 `??` 组合，无返回值方法的可选调用产生 null。测试通过正常构建入口加载 `.class` 并断言 16 项结果，同时检查 JavaScript 后端保留可选操作及空值归一。`QinDeclaredOptionalCallableSmokeTestMain` 进一步验证 `fn?.()`、`receiver.method?.()`、可空函数属性及与可选接收者组合。15 项 `.class` 执行断言覆盖空值、数字零、返回 null、调用语句、对象属性值、接收者绑定和参数惰性。

`QinDeclaredOptionalChainSmokeTestMain` 通过 33 项 `.class` 断言验收 `receiver?.name.length`、可选方法后的普通属性、可选索引后的普通属性及多个可选步骤。空接收者跳过整段连续链和其中的参数、索引副作用，接收者只求值一次，0、false 和 void-to-null 结果得到保留。括号结束连续链，`(receiver?.name).length` 在空值时抛异常，非空接收者的普通后续 null 属性也抛异常。测试覆盖生成临时名与源码模块变量、参数的冲突。JavaScript 条件输出使用惰性三元表达式，生成源码经过 Qin 正常模块编译入口执行，未选择分支中的 null 属性访问被跳过。

`QinTypedCallableReturnSmokeTestMain` 通过 32 项 `.class` 断言验收类型化回调返回值。`callback().name`、`callback?.().name`、返回函数后再次调用、回调属性、局部别名、局部结果和方法返回的函数均保留返回类型。绑定方法的可选调用保留接收者，连续链中的无参方法以函数引用处理。数值零、布尔 false、空值及 void 回调结果得到保留。IR 类型增加可选的回调返回类型元数据，测试验证序列化往返及旧元数据读取。函数参数完整签名和重载选择仍需专门验收。

`QinDeclaredBooleanStringSmokeTestMain` 通过 12 项 `.class` 断言验收 boolean 的 `toString()`，覆盖 primitive false/true、可空 Boolean、连续可选链、空值异常和接收者单次求值。primitive boolean 直接调用 JVM Boolean.toString，引用接收者使用普通 Java 方法调用。

`QinNullOnlySyntaxSmokeTestMain` 对 JVM `.class` 和浏览器 `.qin` 输出验证了省略的普通实参为 null，`null` 触发简单默认参数，默认值按参数次序求值，0 保持原值。函数的裸 `return` 和自然结束产生 null，即使最后一条表达式语句计算出值。箭头函数的表达式体继续返回该表达式的值。浏览器原生 JS 对导出的 Qin 函数直接调用也通过。数组、对象解构形参与构造器参数属性已有双目标执行证据。对象剩余项排除已经绑定的键，保留未绑定键和 0、false。计算键只求值一次，数字键按对象成员键解释。JVM 模块顶层固定键的对象剩余绑定也生成 .class 并执行。浏览器普通 JS 调用已验证自定义 getter 只读取一次。

Java-to-JS 辅助代码中的 substring、整数进制、数组排序和 Objects.toString 使用 null-only 可接受的值表达式。Objects.toString 使用剩余参数保留单参重载与显式 null 默认值的差别。`QinJsBackendJavaObjectsSmokeTestMain` 检查 String/Integer/Long/Arrays/Objects 生成源码通过 null-only AST 校验，并实际执行默认值、显式 null、isNull/nonNull 的结果。

扩展 Java-to-JS 回归仍有独立缺口。`QinJavaAstJsBackendMethodCallSmokeTestMain` 在补充 Subhuti 运行时依赖后暴露生成 record 字段声明丢失，`QinJsBackendJavaArraysSmokeTestMain` 暴露 Arrays.stream 重载歧义，StringBuilder 测试的构造输出断言也待核对。这些入口尚未计入完整验收。

Qin 模块层的可选接收者也按连续链求值。`receiver?.[key()].value` 和 `receiver?.method(arg()).value` 在接收者为空时返回 null，并跳过键、参数及余下链。测试验证模块初始化时的惰性和非空方法接收者，并验证 `fn?.()` 和 `receiver.method?.()` 的空值短路和接收者绑定。函数体执行专项也验证了可选调用、可选索引及连续链。普通动态方法调用依次求值接收者、计算键和实参。

Qin 声明方法的 `throw` 和 `catch` 使用 JVM 异常表。未标注类型的 Qin catch 绑定拿到原始值，支持 Qin Error 的 `name` 和 `message`、对象身份和 null。Java 异常保留 Java Throwable 对象。正常构建执行同时覆盖 `for/for...of/while/do...while`、`break/continue`、switch 穿透和异常分支。跨出 try 的 break、continue、return 与 catch 中的重新抛出都会运行 finally。嵌套 finally 依次运行，finally 自己抛出的异常只传播一次。

2026-12-01 JVM 默认参数形参在调用描述符中以可空包装类型保留 null，构造器参数属性按声明保存为原始字段。测试覆盖省略、显式 null、0、false、静态方法、实例方法和构造器，并执行数组与对象解构默认值。空值专项及五个关联回归通过，总验收进度 55% → 55%。浏览器解构和参数属性继续验收。

2026-12-01 浏览器参数属性应用默认值后再给字段赋值。派生构造器在实际执行的 super 调用后初始化字段。Qin 和普通 JavaScript 调用者的省略值、显式 null、0、false 均通过。撤销先前引入的 void 表达式拒绝，JVM 与浏览器执行后产生 null，官方 Vue SFC 请求回归恢复通过。空值、同步、前端转换与映射、服务请求、Java 互操作六个入口通过，总验收进度 65% → 65%。

2026-12-01 浏览器生成代码验证了数组和普通对象解构在省略参数或传入 null 时的默认值。嵌套数组、数组剩余参数、后续参数引用解构绑定及普通 JS 调用通过。空值、同步、前端转换、源码映射、Vue SFC 服务请求与 Java 互操作六个入口通过，总验收进度 65% → 65%。对象剩余属性与混合形参的兼容边界仍待拓展。

## Common JVM built-ins

These cases load and run the class files emitted by the normal JVM build. The bounds below are the tested Qin contract.

| API | Verified behavior |
| --- | --- |
| `String.length`, `slice` | Length counts UTF-16 units. Slice handles negative, out-of-bounds, reversed and omitted endpoints. |
| `String.includes`, `startsWith`, `endsWith` | Tests cover hits, misses, an empty search string and explicit start or end positions. |
| `String.split`, `replace`, `toUpperCase`, `toLowerCase` | Split covers strings, empty separators, trailing fields, omitted separator and limits. Replace covers the first literal occurrence, absence and an empty search. The section below covers regex operations. Case conversion has basic coverage. |
| `Array.length`, `push`, `pop`, `slice` | Tests cover empty arrays, multiple push inputs, null elements, negative indices and independent slices. Empty pop returns null. |
| `Array.map`, `filter`, `find`, `some`, `every`, `reduce` | Tests cover callbacks, indexes and receiver arguments, empty input, null on a failed find, short-circuiting and reduction with or without an initial value. Empty reduction without an initial value and noncallable mapper inputs fail at runtime. |
| Array, Map and Set `for...of` | Tests execute arrays and insertion-ordered Qin collections, including Map entry destructuring. |
| Map `get`, `set`, `has`, `delete`, `size`, `keys`, `values`, `entries`, `forEach` | Absent keys return null. `has` distinguishes absence from a stored null. Updating a key preserves its insertion position. Object keys compare by identity. Floating NaN keys compare equal, and signed zeros share one key. Integral JVM wrappers and exactly equal floating-point values share a key. Adjacent Java long keys retain their full precision. Iteration during mutation and native JS iterator protocol remain outside this coverage. |
| Set `add`, `has`, `delete`, `size` and seven set operations | Tests cover empty and duplicate entries, null, object identities and insertion order. Set operations accept Qin Set operands. The subset rejects non-Set operands. |
| `JSON.parse`, `JSON.stringify` | Tests cover null, scalars, arrays, plain objects, malformed trailing input, circular structures and nonfinite numbers. Nonfinite numbers stringify as null. Parsed and serialized data follow Qin's conversion rules. |
| `Math.random`, `abs`, `floor`, `ceil`, `min`, `max`, `round`, `trunc`, `pow`, `sqrt`, `sin`, `cos`, `tan`, `log`, `exp` | Tests cover basic operations, variadic min/max, negative zero, nonfinite inputs to round, large values and invalid numeric text. Full ECMAScript coercion remains outside the contract. |
| `Error`, `RangeError`, `console.log/debug/info/warn/error` | Tests verify names, messages, propagation through catch, and console output. Log, debug and info use JVM stdout. Warn and error use stderr. Application logging levels and sinks can be configured through the application's Java logging stack. |

Evidence comes from `QinCoreFeatureAcceptanceSmokeTestMain` (113 cases), `QinMapEntriesAndNullSmokeTestMain`, `QinSetOperationsSmokeTestMain` and `QinRegExpJvmSmokeTestMain`. Formal Java exception interop remains in its own acceptance milestone.

## Core Rules

### Regular expressions on the JVM

`QinRegExpJvmSmokeTestMain` 通过正常构建产物验证 `RegExp.escape(string)`、空字符串、动态构造、拒绝 null 输入、常用捕获、替换、`g/y` 匹配游标、局部修饰符与部分 `i/m/s` 用法。未匹配的 `exec` 和未参与匹配的数字捕获返回 null。全局 `String.match` 返回全部匹配文本。转义通过单独的 UTF-16 边界检查，包括标点、空白、孤立代理项和补充字符。测试覆盖匹配中 JS 垂直制表符的精确语义。

| 旗标 | JVM 子集 |
| --- | --- |
| `g` | `test/exec` 用并更新匹配游标，失败归零。全局 `String.match` 和 `replace` 从头开始，零宽匹配后推进。 |
| `y` | 匹配必须从指定游标开始。粘滞 `String.search` 从 0 尝试并保留游标。非全局粘滞替换跟随游标，`gy` 替换从头扫描连续匹配。 |
| `i/m/s` | 启用忽略大小写、多行或点号匹配换行。已验收基本旗标和选定的局部修饰符，大小写折叠和行终止符以 JVM 匹配器的覆盖为边界。 |
| `u` | 已验收 `\p{ASCII}` 与全局零宽匹配按 Unicode 码点推进的情况。Java Pattern 的 Unicode 属性、字符类、折叠和补充字符处理仍有差异。 |
| `d/v`、未知旗标、重复旗标 | 编译期拒绝已经能静态确定的形态。 |

JVM 正则字面量在原始 AST 上使用与运行时相同的校验，报告 `QIN_JS_UNSUPPORTED_REGEXP_LITERAL` 并定位到开头的斜杠。重复命名捕获组和 Java Pattern 无法编译的模式也会报错。浏览器正则仍使用浏览器的旗标支持。

`exec` 和非全局 `String.match` 返回按序号访问的匹配数组，并提供 `index`、`input`、`groups`。无命名捕获时 `groups` 为 null，未参与匹配的命名捕获值也为 null。全局 `String.match` 返回匹配文本列表。字符串替换支持整段、数字捕获、命名捕获及匹配前后的文本。正则切分保留捕获，未参与匹配的捕获为 null，并处理空字符串、零宽分隔符与最大返回项数。替换回调依次收到匹配文本、数字捕获、UTF-16 偏移、输入字符串，存在命名捕获时再收到 `groups`。直接调用未被局部值绑定遮蔽的 `new RegExp` 时，无转义的模式和旗标字符串字面量也在编译期验证，错误报告 `QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR` 并定位到 `new`。动态或含转义的构造器参数由运行时验证。

### ESM-first, `.class`-feasible subset

Qin should prefer ESM-style source syntax, but JVM-targeted support is bounded
by clean `.class` feasibility. A JS/TS/ESM feature belongs in the Qin JVM
subset only when it can be represented in Qin AST/IR and emitted to predictable
JVM classes without a broad dynamic-emulation layer.

This means:

- unsupported features are rejected because they do not have an elegant `.class`
  lowering path, not because Qin is arbitrarily less JavaScript-like
- `app/` and `main/` share the same Qin/ESM core rule: admitted syntax must have
  an elegant `.class` lowering path
- frontend/browser code may use frontend input surfaces and browser host
  capabilities, but those do not broaden Qin core semantics
- MVP shared Qin code should be `.qin` only and must stay inside the
  JS/JVM portable subset
- simple pure ESM npm packages are candidate supported inputs only when
  their syntax and runtime shape fit the relevant target zone

### Node/browser package boundary

Node/browser dual packages should inform Qin's package resolver, not Qin's
project `shared/` source rules. Node-style `"exports"` and conditional entries
choose different files for different consumers such as `import`, `require`,
`node`, or browser-oriented bundlers. They do not prove that one ordinary
JavaScript or TypeScript source file is portable across Node, browser, and JVM.

For Qin, copy the entry-selection idea:

- package manifests may expose target-specific entries
- `app/` may select browser/frontend JS, TS, OVS, Vue, or Qin entries
- `main/` may select JVM-compatible Qin, JS, TS, or Java entries
- `shared/` project code remains `.qin` only in the MVP

If a reusable package needs target-specific implementations, keep those
implementations behind manifest-selected package entries. Do not place ordinary
`.js` or `.ts` directly under project `shared/` just because Node packages can
publish multiple conditional entry points.

For Qin projects, the clean MVP rule is stricter than a typical Node package:

- project-local `shared/` is portable source, so it should contain `.qin` only
- target-specific JS/TS implementations belong in `app/`, `main/`, or a package
  entry selected by the resolver
- package-level conditions may choose entries such as `browser`, `jvm`, `qin`,
  `default`, or future Qin-defined target names
- a package entry is shared-safe only when the selected entry itself follows
  Qin portable source rules; having both Node and browser entries is not enough
- `app/` may host frontend JS/TS because it is a frontend surface, but that does
  not make ordinary JS/TS valid in `shared/`

Qin JVM JS 子集遵循以下规则：

- 普通代码应保持强类型、静态可分析。
- 运行时行为必须能由 Qin AST/IR 明确表达。
- JVM 输出应优先使用明确字段、明确方法、明确接口和明确类结构。
- Java interop 必须调用真实 Java API，不做隐藏 JavaBean 映射。
- 不为了兼容动态 JS 语义而弱化普通强类型代码。
- 如果某个 JS 语义无法稳定映射到 JVM，应显式拒绝，而不是半支持。

## Unsupported Dynamic Features

逐项原因、Java API 和迁移示例见 [Qin JVM 的 JavaScript 非目标与 Java 迁移指南](jvm-js-non-goals-and-java-migration.md)。

以下能力不属于 Qin JVM 默认子集：

- `eval`
- `new Function(...)` 和 `Function(...)`
- `with`
- JS `Proxy`，含 `Proxy.revocable`
- JS `Reflect` 的点号和括号成员访问
- CommonJS `require`
- `arguments`
- `Object.defineProperty`、`Object.defineProperties` 的完整描述符语义。仅改变 `writable`、`enumerable` 或 `configurable` 的内置方法字面量报告 `QIN_JS_UNSUPPORTED_OBJECT_DEFINE_PROPERTY`。局部工具链仍可使用已验收的简单 `value` 和 getter 形态。
- 修改内建 prototype，例如 `Array.prototype.x = ...`、`delete Array.prototype.x`、`++Array.prototype.x`，以及直接调用 `Object.setPrototypeOf`
- `WeakMap`
- `WeakSet`
- `WeakRef`
- generator function
- top-level `await`
- `import.meta`
- `Symbol`
- `Intl`

这些能力不是永久不能实现，而是不进入默认强类型 JVM 子集。只有当 Qin 有明确 IR、类型边界和 runtime SDK 语义时，才能作为独立能力重新评估。

2026-12-01 直接内置全局引用、赋值给别名及从 globalThis 用字面量或常量字符串拼接读取的形态进入 JVM 诊断。局部同名绑定通过正常构建并执行。32 项拒绝及五个回归入口通过，总验收进度 55% → 55%。运行时才确定的全局键及其他对象动态语义继续验收。

2026-12-01 弱集合、弱引用、回收注册和 Intl 的内置构造、别名及已测静态全局键通过编译期拒绝专项。局部 WeakMap 和 Intl 同名绑定可出类执行。38 项拒绝及相关回归通过，总验收进度 55% → 55%。

2026-12-01 生成器检查改为读取原始 AST，覆盖独立函数、类和对象方法。进阶 Symbol 的词法及静态键检查覆盖构造、别名、Symbol.for 和 globalThis，局部同名绑定可出类执行。Symbol.iterator 点号和括号读取取得同一值。Symbol.hasInstance 在点号和括号上通过准入，独立取值探针运行得到 null。43 项拒绝及相关回归通过，总验收进度 55% → 55%。

2026-12-01 JVM 校验使用静态键检查直接 globalThis 访问，含括号与标识符转义。以运行时键读取内置全局对象时报告 QIN_JS_UNSUPPORTED_DYNAMIC_GLOBAL_KEY。局部同名普通对象继续支持任意键，现有工具链构造器入口也通过回归。47 项拒绝及七个相关入口通过，总验收进度 65% → 65%。

2026-12-01 内置全局对象作为独立值时报告 `QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE`，覆盖别名链、导出、解构及参数。静态成员读取、typeof 和普通同名局部对象都生成并执行 .class。拒绝专项共 51 项，六个相关入口通过。

## Proxy Policy

Qin JVM 子集不支持 JS `Proxy`。

原因不是 Java 完全不能做代理，而是 Java 代理和 JS `Proxy` 语义不同：

- Java `java.lang.reflect.Proxy` 只能代理接口方法调用。
- 字节码代理或子类代理不能拦截普通字段读取、字段写入、`final` 方法、`static` 成员和构造器语义。
- JS `Proxy` 拦截的是动态对象协议，包括 `get`、`set`、`has`、`deleteProperty`、`ownKeys`、`getPrototypeOf`、`apply`、`construct` 等。

如果 Qin 要完整支持 JS `Proxy`，普通属性访问就必须统一 lowering 成动态对象协议，例如 `QinObject.get(obj, "x")`。这会削弱静态类型、降低 `.class` 结构的可预测性，并影响 Java interop 边界。

因此：

- `new Proxy(...)` 在 Qin JVM 目标中应编译失败。
- 不应通过 `java.lang.reflect.Proxy` 模拟 JS `Proxy`。
- 不应把字段缺失、getter 猜测或 JavaBean 映射包装成 Proxy 兼容行为。

## Preferred Alternatives

需要代理、AOP 或扩展点时，应使用强类型方案：

- 明确 interface 代理
- 编译期生成 wrapper
- 装饰器或 annotation lowering
- 明确 typed FFI 边界
- Qin-owned runtime SDK 对象，但只在显式 dynamic 边界使用

装饰器的 canonical 规则在 `packages/qin-runtime-core/QIN_JS_COMPATIBILITY_MODEL.md`
的 "Decorator Compile-Time Lowering Rule"。简短地说，Qin-owned decorator 是
编译期 lowering 输入：可以生成 wrapper、metadata、initializer、JVM annotation
或固定 rule table；不能依赖运行时增强、反射、prototype mutation 或完整 JS
descriptor 语义作为标准运行路径。

示例：

```ts
interface UserService {
  findUser(id: string): User
}

const service = Qin.proxy<UserService>({
  findUser(id) {
    return repository.find(id)
  },
})
```

这种代理有明确类型边界，可以映射到 Java interface proxy 或生成 class。它不是 JS `Proxy` 兼容层。

## Object Semantics

普通对象访问应尽量保持静态：

```ts
user.name
user.name = "Qin"
service.findUser(id)
```

当类型明确时，Qin 可以将这些操作 lowering 到字段访问、方法调用或 Qin runtime SDK 调用。

以下 JS 动态语义不能用近似语义替代：

- `delete obj.x` 不能简单等价为 `obj.x = null`，因为 JS 中删除属性会改变 `"x" in obj` 和 `Object.keys(obj)` 的结果。
- `"x" in obj` 不等价于 Java class 字段反射，它还涉及动态属性、原型链和 Proxy trap。
- `Object.keys(obj)` 不等价于 Java 字段列表，它表示 JS 自有、可枚举、字符串 key 的运行时属性集合。

如果代码需要这些语义，Qin 应提供明确 runtime SDK 能力；没有 SDK 语义时应失败。

## Browser Boundary

Qin dev server 可以服务前端项目，但浏览器代码不等于 Qin JVM 子集。

JVM 输入使用未被局部绑定遮蔽的 `Promise` 时报告 `QIN_JS_UNSUPPORTED_PROMISE`。`document`、`window`、`fetch` 和已登记的其他宿主全局引用报告 `QIN_JS_UNSUPPORTED_BROWSER_GLOBAL`。直接 `globalThis.name`、`globalThis['name']` 与静态字符串拼接键使用同一规则。浏览器 `.qin` 源码可调用宿主 API，并遵守 Qin 同步语法。

例如 Vue 3 依赖浏览器 `Proxy` 实现响应式系统。只要 Vue runtime 在浏览器里运行，就不受 Qin JVM `Proxy` 禁用规则影响。

如果未来要把 Vue runtime 本身编译到 JVM `.class`，那它必须遵守本规范；当前默认规则下不支持这种目标。

## Java Interop Boundary

从 TS/JS 调用 Java 对象时，必须调用真实 Java API：

```ts
const children = cst.getChildren()
const name = cst.getName()
const value = token.getTokenValue()
```

禁止隐藏映射：

```ts
cst.children      // not mapped to getChildren()
cst.name          // not mapped to getName()
token.tokenValue  // not mapped to getTokenValue()
```

缺失成员必须清晰失败，不能用 property alias、JavaBean 猜测或 Proxy fallback 补齐。
## ESM Acceptance Standard

Qin frontend and OVS/CSSTS compiler output must be valid standard ECMAScript module syntax. The acceptance target is code a browser module parser and a normal JavaScript parser can read directly:

- Top-level imports and exports are module items.
- Exported declarations use forms such as `export const SummaryGrid = () => { ... }`, `export function load() { ... }`, or `export default value`.
- Named export lists use forms such as `export { SummaryGrid }` or `export { SummaryGrid as default }`.
- Object literals and call arguments preserve standard JavaScript syntax, for example `StatCard({ label: "Root URLs", value: String(count), description: "Healthy probes" })`.

Generated output such as `export {type=Const, value=const}` is leaked AST/token state, not ESM. Dropped object properties or malformed export declarations are compiler/runtime defects and must be fixed in the owning parser, CST-to-AST, normalization, or emitter layer.

When generated Slime/Qin/OVS behavior differs from expectations, compare against the legacy handwritten TypeScript `slime-parser` as a reference for ESM grammar and CST-to-AST behavior. The handwritten parser is a diagnostic oracle only; production fixes belong in the active generated parser/runtime path.

Do not implement a second parser or AST extraction path that activates when the generated result is empty. The standard path is the active generated Java/TypeScript parser, CST-to-AST bridge, OVS compiler, normalizer, and emitter. If that path loses object properties or emits malformed ESM, repair that path and prove it with a focused smoke.

## OVS Syntax Pointer

OVS grammar details belong in the owning OVS parser document:
`D:\project\qkyproject\qinall\ovsjs\ovs\ovs-compiler\docs\OvsParser需求文档.md`.
This JVM subset document should not duplicate the full OVS grammar. The only
cross-boundary reminder is that Qin/OVS parser, CST-to-AST, lowerer, emitter,
and runtime fixes must validate against that canonical grammar instead of
introducing alternate accepted forms.
