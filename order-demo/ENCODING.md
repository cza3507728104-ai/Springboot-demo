# 编码说明

项目已在以下位置约束 UTF-8：

- `.editorconfig`：约束源码、配置、SQL、Markdown 文件使用 UTF-8。
- `pom.xml`：设置 `project.build.sourceEncoding=UTF-8`。
- `application.yml`：设置 Spring MVC 响应编码为 UTF-8。
- MySQL JDBC URL：指定 `characterEncoding=utf8` 和 `connectionCollation=utf8mb4_0900_ai_ci`。

如果 PowerShell 终端看到中文乱码，先执行：

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8
```

导入 SQL 时建议指定 MySQL 客户端字符集：

```powershell
mysql --default-character-set=utf8mb4 -uroot -p168227 -e "source E:/CWorkspace/order-demo/src/main/resources/schema.sql; source E:/CWorkspace/order-demo/src/main/resources/data.sql;"
```

接口测试时建议带上 UTF-8：

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/user/register" `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"username":"tom","password":"123456"}'
```
