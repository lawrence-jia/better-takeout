# Better Take Out 项目技术文档

## 1. 项目概述

Better Take Out 是一个基于 Spring Boot 2.7.3 的外卖订餐后端系统，采用 Maven 多模块结构组织代码，面向管理端和用户端两类业务入口。

管理端主要用于餐厅后台管理，包括员工管理、分类管理、菜品管理、套餐管理、订单处理、营业数据统计、店铺营业状态控制等。

用户端主要用于消费者使用，包括微信登录、地址簿管理、菜品浏览、套餐浏览、购物车管理、订单提交、订单支付、订单查询、再来一单等。

项目整体采用经典三层架构：Controller 接收请求，Service 编排业务规则，Mapper 访问数据库；同时结合 Redis 缓存、JWT 鉴权、AOP 自动填充、WebSocket 推送、Knife4j 接口文档、阿里云 OSS 文件上传、微信支付等能力，形成完整的餐饮外卖后端系统。

## 2. 模块结构

```text
better-take-out/
├── pom.xml
├── sky-common/
├── sky-pojo/
├── sky-server/
└── docs/
```

### 2.1 sky-common

`sky-common` 是公共基础模块，封装跨模块复用能力。

| 包 | 作用 |
| --- | --- |
| `constant` | 保存业务常量，例如状态、消息、JWT claim、自动填充字段名 |
| `context` | 保存当前登录用户上下文，核心类是 `BaseContext` |
| `enumeration` | 保存枚举，例如自动填充操作类型 `OperationType` |
| `exception` | 保存业务异常体系，所有业务异常继承 `BaseException` |
| `json` | 自定义 Jackson 时间格式转换器 |
| `properties` | 绑定 YAML 配置，例如 JWT、微信、OSS |
| `result` | 统一响应模型 `Result` 和分页模型 `PageResult` |
| `utils` | JWT、HTTP、JSON、OSS、微信支付等工具类 |

### 2.2 sky-pojo

`sky-pojo` 是数据模型模块，主要包含三类对象。

| 类型 | 含义 | 示例 |
| --- | --- | --- |
| Entity | 数据库实体对象 | `Employee`、`Dish`、`Orders`、`User` |
| DTO | 请求参数对象 | `DishDTO`、`OrdersSubmitDTO`、`EmployeeLoginDTO` |
| VO | 响应视图对象 | `DishVO`、`OrderVO`、`BusinessDataVO` |

Entity 主要对应数据库表结构；DTO 面向接口输入，避免直接暴露实体；VO 面向接口输出，适合组合展示字段。

### 2.3 sky-server

`sky-server` 是启动模块和业务实现模块。

| 包 | 作用 |
| --- | --- |
| `com.sky.SkyApplication` | Spring Boot 启动类 |
| `controller.admin` | 管理端接口 |
| `controller.user` | 用户端接口 |
| `service` / `service.impl` | 业务接口与实现 |
| `mapper` | MyBatis Mapper 接口 |
| `config` | MVC、Redis、Swagger、OSS、WebSocket 配置 |
| `interceptor` | JWT 鉴权和上下文清理拦截器 |
| `aspect` | AOP 自动填充切面 |
| `handler` | 全局异常处理 |
| `websocket` | WebSocket 服务端 |
| `resources/mapper` | MyBatis XML SQL |

## 3. 技术栈总览

| 分类 | 技术 | 作用 |
| --- | --- | --- |
| 核心框架 | Spring Boot 2.7.3 | 应用启动、自动配置、依赖注入、统一运行时 |
| Web 框架 | Spring MVC | REST API、参数绑定、拦截器、消息转换、跨域 |
| 构建工具 | Maven | 多模块构建、依赖版本管理、编译测试打包 |
| ORM 框架 | MyBatis | Mapper 接口、XML SQL、实体映射、动态 SQL |
| 分页插件 | PageHelper | 拦截 MyBatis 查询并自动追加分页 SQL |
| 数据库 | MySQL | 持久化业务数据 |
| 连接池 | Druid | 管理数据库连接、保活、校验、连接复用 |
| 缓存 | Redis | 缓存菜品、店铺状态等热点数据 |
| 认证 | JWT / jjwt | 管理端和用户端无状态登录认证 |
| JSON | Jackson | HTTP JSON 序列化和反序列化 |
| JSON 辅助 | Fastjson | 部分微信登录相关历史代码解析 JSON |
| API 文档 | Swagger2 + Knife4j | 管理端、用户端接口文档分组展示 |
| AOP | Spring AOP + AspectJ | 自动填充创建时间、更新时间、创建人、修改人 |
| 参数校验 | Spring Validation | DTO 参数校验和统一错误返回 |
| 文件存储 | 阿里云 OSS SDK | 图片上传和对象存储访问 |
| 微信能力 | 微信小程序登录、微信支付 API v3 | openid 获取、JSAPI 支付、退款 |
| 实时通信 | WebSocket | 新订单、催单等消息实时推送 |
| Excel | Apache POI | 报表导出基础能力 |
| 日志 | SLF4J + Logback | 运行日志和异常日志 |
| 简化代码 | Lombok | 自动生成 getter、setter、builder、构造器 |

## 4. 分层架构原理

系统采用分层架构：

```text
HTTP Request
    ↓
Controller
    ↓
Service
    ↓
Mapper
    ↓
MySQL / Redis / 第三方 API
```

### 4.1 Controller 层

Controller 层负责暴露 HTTP 接口，完成参数接收、日志记录、调用 Service 和统一响应包装。

管理端接口集中在 `controller.admin`，用户端接口集中在 `controller.user`。这种拆分可以让权限控制、接口文档分组、业务边界更清晰。

Controller 不直接编写复杂业务逻辑，而是调用 Service。这样可以降低接口层复杂度，便于业务逻辑复用和测试。

### 4.2 Service 层

Service 层是业务核心，负责规则判断、事务控制、跨 Mapper 编排、调用第三方服务等。

典型例子：

- 新增菜品：写入菜品表，再批量写入口味表。
- 删除菜品：先判断是否起售，再判断是否被套餐关联，最后删除菜品和口味。
- 提交订单：校验地址和购物车，写入订单，写入订单明细，清空购物车，推送 WebSocket 消息。
- 取消订单：校验订单状态，如果已支付则调用微信退款，再更新订单状态。

这些方法通常使用 `@Transactional` 保证数据库操作原子性。

### 4.3 Mapper 层

Mapper 层通过 MyBatis 访问数据库。简单 SQL 可以写在 Mapper 注解中，复杂 SQL 放在 `resources/mapper/*.xml` 中。

项目开启了下划线转驼峰：数据库字段 `create_time` 可自动映射为 Java 字段 `createTime`。

### 4.4 统一返回模型

项目使用 `Result<T>` 统一接口返回结构：

```json
{
  "code": 1,
  "msg": null,
  "data": {}
}
```

分页接口使用 `PageResult`，包含总数和记录列表：

```json
{
  "total": 100,
  "records": []
}
```

统一返回模型的好处是前端可以用固定逻辑判断接口成功失败，错误信息也可以被全局处理。

## 5. Spring Boot 技术原理

### 5.1 自动配置

Spring Boot 会根据依赖自动创建大量基础 Bean。例如引入 `spring-boot-starter-web` 后会自动配置内嵌 Tomcat、Spring MVC、Jackson；引入 `spring-boot-starter-data-redis` 后会自动配置 Redis 连接工厂；引入 MyBatis starter 后会自动集成 Mapper 扫描和 SqlSession。

### 5.2 依赖注入

项目中大量使用构造器注入或字段注入，让 Spring 容器管理对象依赖。例如 Controller 依赖 Service，Service 依赖 Mapper 和工具类。这样业务类不需要手动 new 对象，提高可测试性和解耦性。

### 5.3 配置绑定

`@ConfigurationProperties` 将 YAML 配置绑定到 Java 对象。

当前项目配置类包括：

- `JwtProperties`：管理端和用户端 JWT 密钥、过期时间、请求头名称。
- `WeChatProperties`：微信 appid、secret、商户号、证书路径、回调地址等。
- `AliOssProperties`：OSS endpoint、access key、bucket。

这种方式避免在代码中硬编码敏感信息，也方便 dev、prod、本地私有配置切换。

## 6. 配置体系与敏感信息管理

主配置文件：

```text
sky-server/src/main/resources/application.yaml
```

环境配置文件：

```text
sky-server/src/main/resources/application-dev.yaml
sky-server/src/main/resources/application-prod.yaml
```

主配置通过 `spring.config.import` 引入可选本地配置：

```yaml
spring:
  config:
    import: optional:classpath:application-local.yaml,optional:file:./config/application-local.yaml
```

`optional:` 表示文件不存在时不报错。本地或部署环境可以提供 `application-local.yaml` 覆盖数据库账号、JWT 密钥、微信密钥、OSS 密钥等敏感字段。

敏感字段建议只通过环境变量或本地私有配置传入，不提交到 Git：

- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_ADMIN_SECRET_KEY`
- `JWT_USER_SECRET_KEY`
- `WECHAT_APPID`
- `WECHAT_SECRET`
- `WECHAT_API_V3_KEY`
- `ALIOSS_ACCESS_KEY_ID`
- `ALIOSS_ACCESS_KEY_SECRET`
- `BAIDU_AK`

## 7. MyBatis 与数据库访问

MyBatis 的核心是把 Java 接口方法和 SQL 语句绑定。

执行流程：

```text
Service 调用 Mapper 方法
        ↓
MyBatis 定位注解 SQL 或 XML SQL
        ↓
绑定 Java 参数
        ↓
执行 JDBC 查询或更新
        ↓
将 ResultSet 映射为 Entity / VO
        ↓
返回 Service
```

配置项：

```yaml
mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.sky.entity
  configuration:
    map-underscore-to-camel-case: true
```

复杂 SQL 使用 XML 的好处：

1. 支持动态 SQL。
2. 多条件查询更清晰。
3. 多表关联查询更容易维护。
4. Java 接口保持简洁。

## 8. PageHelper 分页原理

项目分页一般使用：

```java
PageHelper.startPage(page, pageSize);
Page<DishVO> result = dishMapper.pageQuery(dto);
```

PageHelper 通过 MyBatis 插件机制拦截紧随其后的查询 SQL，根据当前线程保存的分页参数自动追加 `limit`，并执行 count 查询得到总数。

最终返回的 `Page` 对象既是列表，也携带总条数。项目再将其封装成 `PageResult` 返回前端。

## 9. Redis 缓存设计

用户端菜品浏览使用 Redis 缓存，典型 key 为：

```text
dish_{categoryId}
```

读取流程：

```text
查询 Redis
    ↓ 命中
直接返回
    ↓ 未命中
查询 MySQL
    ↓
写入 Redis
    ↓
返回结果
```

管理端修改菜品时删除缓存：

- 新增菜品：删除对应分类缓存。
- 删除菜品：删除 `dish_*`。
- 修改菜品：删除 `dish_*`。
- 起售停售：删除 `dish_*`。

这属于 Cache Aside Pattern，即“读时旁路缓存，写时更新数据库并删除缓存”。适合读多写少的场景。

生产优化建议：当前清理通配缓存使用 `keys`，数据量大时可能阻塞 Redis，可以改为 `scan` 分批扫描删除。

## 10. JWT 认证与拦截器原理

项目使用 JWT 实现无状态认证。管理端和用户端使用不同的 token 名称、密钥和 claim。

登录成功后，服务端生成 JWT，前端后续请求将 token 放入请求头。服务端拦截器解析 token，取出用户 ID，并保存到 `BaseContext`。

认证流程：

```text
用户登录
    ↓
服务端校验身份
    ↓
生成 JWT
    ↓
前端保存 token
    ↓
请求业务接口时携带 token
    ↓
JwtTokenInterceptor 解析 token
    ↓
BaseContext 保存当前用户 ID
    ↓
Controller / Service 执行业务
```

JWT 由 Header、Payload、Signature 三部分组成。项目使用 HS256 签名算法，签名密钥必须只保存在服务端，不能提交到代码仓库，也不能返回给前端。

`BaseContext` 使用 `ThreadLocal<Long>` 保存当前请求用户 ID。由于每个请求通常由一个线程处理，Service 和 AOP 可以从当前线程中读取用户 ID，用于数据隔离和公共字段填充。

## 11. Spring MVC 配置

项目通过 `WebMvcConfiguration` 扩展 Spring MVC。

### 11.1 拦截器配置

注册了两个拦截器：

1. `JwtTokenInterceptor`：校验 `/admin/**` 和 `/user/**` 请求中的 JWT。
2. `UserContextInterceptor`：清理用户上下文，避免线程复用导致 ThreadLocal 数据污染。

登录接口、店铺状态接口、Swagger/Knife4j 静态资源被排除在 JWT 鉴权之外。

### 11.2 CORS 跨域

项目允许前端跨域访问接口，支持 GET、POST、PUT、DELETE、OPTIONS 等方法，并允许携带凭证。

### 11.3 JSON 消息转换

项目自定义 `JacksonObjectMapper`，主要解决 Java 8 时间类型的格式化问题。

- `LocalDate` 使用 `yyyy-MM-dd`。
- `LocalTime` 使用 `HH:mm:ss`。
- `LocalDateTime` 使用 `yyyy-MM-dd HH:mm`。

这样接口输出时间格式更加统一，避免默认时间戳或 ISO 格式不符合前端预期。

## 12. AOP 自动填充原理

项目通过自定义注解 `@AutoFill` 和切面 `AutoFillAspect` 自动填充公共字段。

典型公共字段：

- `createTime`
- `createUser`
- `updateTime`
- `updateUser`

工作流程：

```text
Mapper 方法标注 @AutoFill
    ↓
方法执行前被 AOP 切面拦截
    ↓
读取注解中的 OperationType
    ↓
获取当前用户 ID 和当前时间
    ↓
通过反射调用实体 setter 方法
    ↓
继续执行 Mapper 方法
```

新增操作填充创建时间、创建人、更新时间、修改人；更新操作只填充更新时间和修改人。

优点：

1. 避免每个 Service 重复写公共字段填充代码。
2. 保证审计字段风格一致。
3. 业务代码更专注于核心规则。

## 13. 全局异常处理

项目使用 `@RestControllerAdvice` 和 `@ExceptionHandler` 统一处理异常。

处理类型包括：

- `BaseException`：业务异常。
- `SQLIntegrityConstraintViolationException`：数据库唯一约束冲突等异常。
- `MethodArgumentNotValidException`：请求体参数校验异常。
- `BindException`：表单或查询参数绑定异常。
- `Exception`：兜底未知异常。

统一异常处理的意义：

1. Controller 不需要到处写 try/catch。
2. 所有错误响应格式一致。
3. 业务异常可以直接抛出，交给全局处理器转换为 `Result.error`。
4. 日志集中记录，便于排查问题。

## 14. Knife4j / Swagger 接口文档

项目使用 Swagger2 和 Knife4j 生成接口文档，并按照接口所属端拆分为两个分组：

- 管理端接口：扫描 `com.sky.controller.admin`。
- 用户端接口：扫描 `com.sky.controller.user`。

Swagger 配置中为不同接口组设置不同 token 请求头，便于调试需要鉴权的接口。

配置通过 `knife4j.enable` 控制是否启用：

- 开发环境启用，方便调试。
- 生产环境关闭，减少接口暴露面。

## 15. WebSocket 实时推送

项目使用 `@ServerEndpoint("/ws/{sid}")` 建立 WebSocket 服务端。

连接建立后，服务端将客户端 `sid` 和 `Session` 保存到 `ConcurrentHashMap` 中。订单相关业务可以调用 `sendToAllClient` 向所有在线客户端推送消息。

典型使用场景：

- 用户下单后，向管理端推送来单提醒。
- 支付成功后，向管理端推送订单信息。
- 管理端可以实时感知订单变化，不需要频繁轮询接口。

`ConcurrentHashMap` 保证多客户端并发连接时的线程安全。

## 16. 微信登录与微信支付

### 16.1 微信登录

用户端微信登录的目标是根据小程序临时 code 换取 openid。生产流程通常是：

```text
小程序 wx.login 获取 code
    ↓
前端提交 code 到后端
    ↓
后端请求微信 jscode2session
    ↓
获取 openid
    ↓
根据 openid 查询用户
    ↓
不存在则自动注册
    ↓
生成用户端 JWT
```

当前代码中为了便于测试，`getOpenid` 直接将 code 作为 openid 返回，真实生产环境应恢复调用微信接口的逻辑。

### 16.2 微信支付

项目封装 `WeChatPayUtil` 对接微信支付 API v3，核心能力包括：

- JSAPI 下单。
- 构造小程序调起支付所需参数。
- RSA 二次签名。
- 退款申请。

支付流程：

```text
用户提交订单
    ↓
订单状态为待付款
    ↓
调用微信 JSAPI 下单
    ↓
微信返回 prepay_id
    ↓
后端生成 timeStamp、nonceStr、package、paySign
    ↓
前端调起微信支付
    ↓
支付成功后回调或主动更新订单状态
```

微信支付依赖商户私钥、平台证书、商户号、证书序列号、API v3 key 等敏感配置，这些内容必须通过环境变量或本地配置文件注入。

## 17. 阿里云 OSS 文件上传

项目通过 `AliOssProperties` 读取 OSS 配置，通过 `OssConfiguration` 创建 `AliOssUtil` Bean，管理端通用上传接口可以将文件上传到 OSS。

OSS 适合保存菜品图片、套餐图片等静态资源。相比直接存储到本地磁盘，对象存储更适合云部署和多实例扩展。

典型流程：

```text
前端选择文件
    ↓
调用后端上传接口
    ↓
后端生成唯一文件名
    ↓
上传到 OSS bucket
    ↓
返回文件访问地址
    ↓
业务表保存图片 URL
```

## 18. 订单核心业务流程

### 18.1 提交订单

订单提交涉及多个业务对象：地址簿、购物车、订单、订单明细。

流程：

```text
校验地址是否存在
    ↓
查询当前用户购物车
    ↓
购物车为空则抛出业务异常
    ↓
创建订单主表记录
    ↓
将购物车项转换为订单明细
    ↓
批量插入订单明细
    ↓
清空购物车
    ↓
WebSocket 推送来单提醒
```

该流程使用事务保证一致性：如果订单主表或明细写入失败，购物车不会被错误清空。

### 18.2 订单状态流转

订单通常包括以下状态：

```text
待付款 → 待接单 → 已接单 → 派送中 → 已完成
           ↓
         已取消
```

用户可取消待付款或待接单订单；商家可接单、拒单、派送、完成订单。拒单或取消已支付订单时，需要触发退款逻辑。

### 18.3 再来一单

再来一单会读取历史订单明细，将订单明细转换为购物车记录，再批量插入购物车。这样用户可以快速复购。

## 19. 菜品和套餐业务规则

### 19.1 菜品

菜品新增时会同时维护菜品基本信息和口味列表。菜品删除前需要校验：

1. 菜品不能处于起售状态。
2. 菜品不能被套餐关联。

菜品停售时，会将包含该菜品的套餐同步停售，避免用户购买到包含停售菜品的套餐。

### 19.2 套餐

套餐新增时会写入套餐表，并维护套餐和菜品的多对多关系。

套餐起售前需要校验套餐内菜品状态。如果套餐中存在停售菜品，则不允许起售套餐。

## 20. 报表统计

项目包含营业额统计、用户统计、订单统计、销量 Top10 等报表相关 VO 和 Service。

常见统计维度包括：

- 日期范围。
- 营业额。
- 有效订单数。
- 订单完成率。
- 新增用户数。
- 总用户数。
- 商品销量排行。

这些统计通常通过 SQL 聚合函数、日期分组和条件查询实现，结果封装为报表 VO 返回前端。

## 21. 事务设计

项目在涉及多表写入或状态一致性的业务方法上使用 `@Transactional`。

典型事务场景：

- 新增菜品和新增口味必须同时成功。
- 修改菜品时，更新菜品表、删除旧口味、插入新口味必须保持一致。
- 新增套餐时，套餐表和套餐菜品关系表必须同时成功。
- 提交订单时，订单主表、订单明细、购物车清理必须保持一致。
- 取消订单涉及订单状态和退款状态更新，需要避免部分成功。

事务的核心意义是保证原子性：要么全部成功，要么全部回滚。

## 22. 数据模型概览

项目中的核心数据表可以按业务划分为以下几类：

### 22.1 后台管理类

- `employee`：员工信息。
- `category`：菜品分类和套餐分类。

### 22.2 商品类

- `dish`：菜品基本信息。
- `dish_flavor`：菜品口味。
- `setmeal`：套餐基本信息。
- `setmeal_dish`：套餐和菜品的关联关系。

### 22.3 用户类

- `user`：微信用户信息。
- `address_book`：用户地址簿。

### 22.4 交易类

- `shopping_cart`：购物车。
- `orders`：订单主表。
- `order_detail`：订单明细。

## 23. 安全设计

当前项目已经包含以下安全措施：

1. 管理端和用户端接口通过 JWT 拦截器保护。
2. 登录、注册、店铺状态、接口文档等特定路径放行。
3. 敏感配置从明文 YAML 中移除，改用环境变量或可选本地配置。
4. 统一异常处理避免堆栈信息直接暴露给前端。
5. OSS、微信支付、JWT 等密钥不应进入 Git。

进一步优化建议：

- JWT secret 配置为空时启动失败，避免误启动不安全实例。
- 对管理端接口增加更细粒度权限控制。
- 对上传文件做类型、大小、后缀校验。
- 对 Redis 缓存 value 序列化做统一配置。
- 对支付回调增加签名验签和幂等处理。
- 对关键操作增加审计日志。

## 24. 运行方式

### 24.1 编译

```bash
mvn compile
```

### 24.2 测试

```bash
mvn test
```

当前仓库测试类包名与启动类包名不一致，`mvn test` 会因为找不到 `@SpringBootConfiguration` 失败。启动类位于 `com.sky.SkyApplication`，测试类位于 `com.lawrence.skyserver`，需要将测试类包名改到 `com.sky` 下，或显式指定：

```java
@SpringBootTest(classes = SkyApplication.class)
```

### 24.3 打包

```bash
mvn package
```

### 24.4 启动

开发环境默认 profile 是 `dev`。启动前需要准备：

1. MySQL 数据库。
2. Redis 服务。
3. 必要的环境变量或 `application-local.yaml`。
4. 如需文件上传，配置 OSS。
5. 如需真实微信登录和支付，配置微信相关参数和证书。

## 25. 仓库清理说明

本次清理将以下内容从 Git 跟踪中移除，并加入 `.gitignore`：

- `.idea/`：IDE 本地配置。
- `out/`：IDE 编译输出。
- `target/`：Maven 编译输出。
- `*.iml`：IDE 模块文件。
- `.DS_Store`：macOS 系统元数据文件。
- `.env`、本地私有配置文件。

这些内容不属于项目源码，提交后会造成仓库污染、冲突增多，甚至可能携带本地环境信息。

## 26. 后续优化建议

### 26.1 代码层面

- 将部分字段注入统一改为构造器注入。
- 移除不再使用的 Fastjson 或明确其使用边界。
- RedisTemplate 增加 value 序列化配置。
- 避免在工具类中使用 `System.out.println` 输出支付结果。
- 对微信支付工具中的证书加载失败增加明确异常处理。
- 修复测试类包名或显式指定启动类。

### 26.2 性能层面

- Redis 通配删除从 `keys` 改为 `scan`。
- 对菜品、套餐等热点数据增加过期时间或主动预热策略。
- 报表统计可根据访问频率做缓存或离线统计。
- 订单查询注意索引设计，例如用户 ID、订单号、订单状态、下单时间。

### 26.3 安全层面

- 增加接口限流和登录失败次数限制。
- 上传文件增加安全校验。
- 管理端增加角色权限控制。
- 生产环境关闭 Knife4j。
- 支付回调增加验签和幂等表设计。

### 26.4 工程层面

- 增加 `.env.example` 或 `application-local.example.yaml` 示例配置。
- 增加单元测试和集成测试。
- 增加 Docker Compose 管理 MySQL、Redis 等依赖。
- 增加 CI 流水线执行编译和测试。
- 增加数据库迁移工具，例如 Flyway 或 Liquibase。

