# Qin 单服务器全栈热更新

在本目录运行以下命令。

```powershell
../../../qin.bat dev
```

打开 `http://localhost:19329/`。Spring Boot 的内嵌 Tomcat 在这个端口同时
提供页面、前端模块、接口和 `/@qin/hmr` WebSocket。

| 文件 | 验证方式 |
|---|---|
| `app/main.qin` | 修改 `frontend-one`，观察已打开页面更新 |
| `main/main.qin` | 修改 `chain-one`，访问 `/api/chain` 获取新内容 |
| `main/HelloController.qin` | 修改 `annotation-one`，访问 `/api/annotation` 获取新内容 |

链式接口通过 Spring MVC 函数式路由注册，控制器使用真实 Spring 注解。
两种接口由同一代应用的 Spring 容器和 DispatcherServlet 处理。新增服务或
配置类时可以继续调用 `.component(ServiceClass)` 注册。

后端保存后会重新编译并替换应用，控制器内存状态随应用重建。编译失败时
继续提供之前的接口，修复源码后自动重试。前端通过 Qin HMR 更新，必要时
刷新页面。服务端监听端口在更新过程中持续使用。
