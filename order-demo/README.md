# 简易订单管理系统

一个用于学习 Spring Boot 后端常见技术点的小项目。代码故意保持简单，重点是把 MVC、依赖注入、事务、AOP、拦截器、SQL、索引、Redis、分布式锁、RocketMQ 串起来。

## 环境

- JDK 17
- Maven 3.9+
- MySQL 8+
- Redis
- RocketMQ 可选，默认关闭

## 启动

1. 创建表并初始化数据：

```sql
source src/main/resources/schema.sql;
source src/main/resources/data.sql;
```

2. 修改 `src/main/resources/application.yml` 里的 MySQL、Redis 配置。

3. RocketMQ

   RocketMQ 默认不连接真实服务。如需启用，先启动 RocketMQ（NameServer和Broker），然后设置：

   ```yaml
   demo:
     rocketmq:
       enabled: true
   ```

   NameServer启动：

   ```
   mqnamesrv.cmd
   ```

   Broker启动：

   ```
   mqbroker.cmd -n localhost:9876
   ```

3. 启动项目：

```bash
mvn spring-boot:run
```

RocketMQ 默认不连接真实服务。如需启用，先启动 RocketMQ，然后设置：

```yaml
demo:
  rocketmq:
    enabled: true
```

## 接口

用户：

- `POST /api/user/register`
- `POST /api/user/login`
- `GET /api/user/info`

商品：

- `GET /api/product/list`
- `GET /api/product/{id}`
- `GET /api/product/{id}/stock`

订单：

- `POST /api/order/create`
- `GET /api/order/{id}`
- `GET /api/order/user/{userId}`
- `POST /api/order/{id}/cancel`

Redis 数据结构演示：

- `POST /api/redis/demo`

登录后访问订单和用户信息接口，需要请求头：

```text
Authorization: Bearer 登录返回的token
```

## 请求示例

```bash
curl -X POST http://localhost:8080/api/user/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"tom\",\"password\":\"123456\"}"

curl -X POST http://localhost:8080/api/user/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"tom\",\"password\":\"123456\"}"

curl -X POST http://localhost:8080/api/order/create ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer 这里替换成token" ^
  -d "{\"productId\":1,\"quantity\":1}"
```

## 知识点位置

| 知识点 | 项目实现 |
| --- | --- |
| MVC | `controller` -> `service` -> `mapper` |
| 依赖注入 | 各 Controller/Service 使用构造器注入 |
| 事务 | `OrderService#create`、`OrderService#cancel` 的 `@Transactional` |
| AOP | `aspect/LogAspect.java` 记录接口参数和耗时 |
| 拦截器 | `interceptor/LoginInterceptor.java` 校验 Redis Token |
| SQL | `schema.sql`、Mapper CRUD、扣库存 SQL |
| 索引 | `schema.sql` 中用户唯一索引、订单查询索引 |
| Redis String | Token、商品详情缓存、分布式锁 |
| Redis Hash/List/Set/ZSet | `RedisDemoController#demo` |
| 分布式锁 | `OrderService#create` 的 `setIfAbsent` |
| RocketMQ 生产者 | `mq/OrderProducer.java` |
| RocketMQ 消费者 | `mq/OrderConsumer.java` |

## 使用示例

查询商品

```
Invoke-RestMethod -Uri "http://localhost:8080/api/product/list" -Method Get
```

注册用户

```
Invoke-RestMethod -Uri "http://localhost:8080/api/user/register" `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"username":"tom","password":"123456"}'
```

登录并获取 Token

```
$login = Invoke-RestMethod -Uri "http://localhost:8080/api/user/login" `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"username":"tom","password":"123456"}'

$token = $login.data
$token
```

创建订单

```
Invoke-RestMethod -Uri "http://localhost:8080/api/order/create" `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Headers @{ Authorization = "Bearer $token" } `
  -Body '{"productId":1,"quantity":1}'
```

查询订单

```
Invoke-RestMethod -Uri "http://localhost:8080/api/order/1" `
  -Method Get `
  -Headers @{ Authorization = "Bearer $toke
```
