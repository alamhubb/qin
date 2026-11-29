# QinWeb Hello

最小 QinWeb 全栈示例，使用 `src/app.qin` 作为唯一入口。前端启动代码和后端 `@WebRoot + controllers` 清单都在这个文件里，不需要 `frontend.entry` 或 `main/main.ts`。

## 启动

1. 用 IDEA 打开 `examples/apps/qin-hello-web`。
2. 右侧 Qin 面板会读取 `qin.config.js`，显示 `dev`、`start`、`check` 脚本。
3. 点击 `dev`，或在这个示例目录运行以下命令。

```powershell
..\..\..\qin.bat dev
```

启动后可以在同一个端口访问页面和 API。

```text
http://127.0.0.1:19131/
http://127.0.0.1:19131/api/hello
```

首页会渲染 `hello` 标题和 `Qin app.qin frontend is running.`。`GET /api/hello` 返回纯文本 `hello`。

`src/app.qin` 的 `@WebRoot("/api")` 为控制器及其 RPC 路由设置前缀。示例从 `qin` 导入的 `@RequestMapping` 和 `@GetMapping` 在 JVM 编译时生成路由注解，由 QinWeb 读取并注册。
