# Qin Spring 注解示例

在此目录运行。

```powershell
..\..\..\qin.bat run
```

`src/server/HelloController.qin` 使用 Spring 的真实 Java 注解。

```ts
import { RestController, RequestMapping, GetMapping } from "java:org.springframework.web.bind.annotation";

@RestController
@RequestMapping("/api")
class HelloController {
    @GetMapping("/hello")
    hello() {
        return "hello from Qin";
    }
}
```

`Main.java` 启动 Spring Boot 4.0.6，并通过现有 `QinSpringHostSupport` 编译、
加载和注册 Qin 控制器。Qin 生成的 `.class` 保留 Spring 注解，Spring MVC
按请求调用控制器方法并负责响应序列化。启动时显式传入控制器源文件。

访问 `http://127.0.0.1:19328/api/hello` 得到纯文本 `hello from Qin`。
访问 `/api/users` 得到两条内存测试用户。`/api/calls` 显示用户列表方法的调用
次数，连续访问两次 `/api/users` 会增加 2 次。接口同时验证类级路径、GET 路由、
JSON 数组和对象响应。此示例使用 `qin run`，编辑控制器后重新启动生效。
