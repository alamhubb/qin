# 同步用户列表示例

在此目录启动服务。

```powershell
..\..\..\qin.bat dev
```

访问 `http://127.0.0.1:19327/users` 得到两条内存测试用户。

```json
[{"id":1,"name":"Ada"},{"id":2,"name":"Lin"}]
```

`main/main.qin` 使用 `.get("/users").success(userService.findAll())`。
按同步求值规则，`findAll()` 在启动注册路由时执行一次，结果作为响应保存。
访问 `/calls` 可查看调用计数。连续访问 `/users` 后，计数仍为 1。
每次后端热更新重新注册路由时，会重新创建服务并执行查询。

需要每次请求重新查询时，可使用 `.success(() => userService.findAll())`。
