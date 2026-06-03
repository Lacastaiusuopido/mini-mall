# 迷你商城

这是一个迷你的电商demo，业务上只做了商品查询、创建订单、查询订单这些基础功能，用来连通 Spring Boot、数据库、Redis、RocketMQ 相关内容

## 项目里做了什么

1. Spring Boot 相关内容

- MVC：有商品和订单的 Controller，对外提供 REST 接口。
- 依赖注入：Controller、Service、Repository、Redis、MQ 相关组件都通过构造方法注入。
- 事务：创建订单时会扣库存、写订单、写订单明细，放在一个事务里处理。
- AOP：用了操作日志注解，也做了一个简单的防重复提交切面。
- 拦截器：请求进来时会处理 TraceId，也用 `X-User-Id` 模拟当前用户。

2. 数据库相关内容

- 提供了基础建库、建表和初始化商品数据的 SQL。
- 表里加了主键、唯一索引、普通索引和组合索引。
- 下单扣库存用了条件更新，避免库存被扣成负数。
- 订单创建失败时会抛异常，让事务回滚。

3. Redis 相关内容

- 商品详情用了缓存，不是每次都直接查数据库。
- 用 Hash 存商品摘要。
- 用 ZSet 记录商品访问热度。
- 用 List 记录最近访问过的商品。
- 下单时用了 Redis 分布式锁，解锁时用 token 和 Lua 脚本避免误删别人的锁。

4. RocketMQ 相关内容

- 创建订单后会发送订单创建消息。
- 项目里封装了生产者，不把 MQ 调用散在业务代码里。
- 消费者会消费订单创建消息，并写入 `mq_consume_log`。
- 消费日志里用了 `message_key + consumer_group` 做幂等控制，避免重复消息重复处理。

## 目录说明

```text
src/main/java        主要代码
src/main/resources   配置和内置初始化 SQL
src/test/java        单元测试
sql                  单独整理出来的建库、建表、初始化脚本
tests                简单接口测试和压测脚本
```

## 本地运行

先启动 MySQL、Redis、RocketMQ。默认使用：

```text
MySQL:    127.0.0.1:13306，数据库 mini_mall
Redis:    127.0.0.1:6379
RocketMQ: 127.0.0.1:9876
应用端口: 8088
```

初始化数据库：

```bash
mysql -h127.0.0.1 -P13306 -uroot -p < sql/00-create-database.sql
mysql -h127.0.0.1 -P13306 -uroot -p < sql/01-schema.sql
mysql -h127.0.0.1 -P13306 -uroot -p < sql/02-seed-data.sql
```

如果是在 Docker 容器里运行 MySQL，也可以进入容器后执行这些 SQL。

启动项目前设置本地密码：

```bash
export LOCAL_MYSQL_USERNAME=root
export LOCAL_MYSQL_PASSWORD=MySQL密码
export LOCAL_REDIS_PASSWORD=Redis密码
export LOCAL_ROCKETMQ_ENABLED=true
```

运行测试：

```bash
./mvnw test
```

启动项目：

```bash
./mvnw spring-boot:run
```

## 简单接口测试

查询商品：

```bash
curl http://127.0.0.1:8088/api/products
```

查询商品详情：

```bash
curl http://127.0.0.1:8088/api/products/1
```

创建订单：

```bash
curl -X POST http://127.0.0.1:8088/api/orders \
  -H 'Content-Type: application/json' \
  -H 'X-User-Id: 10001' \
  -d '{"productId":1,"quantity":1}'
```

查询我的订单：

```bash
curl -H 'X-User-Id: 10001' http://127.0.0.1:8088/api/orders/my
```

也可以直接运行脚本：

```bash
tests/api-smoke-test.sh
tests/order-load-test.sh
tests/inspect-data.sh
```

## 说明

这个项目是学习用 demo，没有做完整登录、支付、物流、后台管理等内容。代码里有些地方只是保留了一个空结构，重点是能把MVC、事务、缓存、锁、消息等内容用起来
