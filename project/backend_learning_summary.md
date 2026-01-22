# 伙伴匹配系统 - 后端开发全流程与架构指南 (大师级)

这份文档是你后端开发学习的里程碑。它不仅仅是一份总结，更是一份**可以写进简历、应对大厂面试**的核心知识库。我们不仅讲"怎么做"，更要讲透"为什么这么做"以及"面试官会怎么问"。

---

## 🏛️ 第一部分：深度解析项目架构 (Architecture Deep Dive)

### 1.1 分层架构的设计哲学
我们采用了标准的 **DDD (领域驱动设计) 贫血模型** 的变体 —— 经典的三层架构。

```text
com.friend_match.project
├── config/              # [配置层] 
│   └─ RedisConfig.java  # 比如：自定义 Redis 序列化器，防止存入乱码
├── controller/          # [表现层/Web层] 
│   └─ UserController.java # 只通过 HTTP 暴露资源，不做业务逻辑
├── entity/              # [领域模型层]
│   └─ User.java         # 1:1 映射数据库表 (PO - Persistent Object)
├── dto/                 # [数据传输层]
│   └─ LoginRequest.java # 专门用于接收前端参数，隔离数据库变化对接口的影响
├── mapper/              # [基础设施层/持久层]
│   └─ UserMapper.java   # 隐藏 SQL 细节，提供 Java 接口操作 DB
├── service/             # [应用层]
│   ├── interface1/      # 接口：定义"能做什么" (What)
│   └── imple/           # 实现：定义"怎么做" (How) - 方便 AOP 代理和 Bean 注入
├── utils/               # [通用域]
│   └─ JwtUtils.java     # 无状态工具类
├── common/              # [公共域]
    ├── Result.java      # 统一响应包装类 Result<T>
    └── GlobalExceptionHandler.java # 全局异常兜底
```

> **💡 架构思考**: 为什么要用 `DTO` 即使它看起来和 `Entity` 字段一样？
> *   **安全性**: `User` 表有 `password`、`deleted` 字段，这些绝不能直接暴露给前端。
> *   **灵活性**: 注册可能只需要 `username`, `password`，但 `User` 实体可能有 20 个字段。用 DTO 精确控制入参。

---

## 📊 第二部分：数据库设计与建模 (Database Schema)

清晰的数据模型是系统的基石。以下是项目中所有数据库表的**完整字段定义**。

### 1. 用户表 (`user`)
> 存储用户的核心信息。

| 字段名 | 类型 | 必填 | 默认值 | 含义/备注 |
| :--- | :--- | :--- | :--- | :--- |
| **id** | BIGINT | 是 | - | **主键ID** (雪花算法生成，全局唯一) |
| **username** | VARCHAR(256) | 是 | - | **账号** (唯一索引，用于登录) |
| **password** | VARCHAR(512) | 是 | - | **密码** (存 `MD5(Salt+明文)`，严禁存明文) |
| **nickname** | VARCHAR(256) | 否 | - | **昵称** (用于展示) |
| **avatar_url** | VARCHAR(1024)| 否 | - | **头像** (存图片 URL) |
| **gender** | TINYINT | 否 | - | **性别** (0-女, 1-男) |
| **phone** | VARCHAR(128) | 否 | - | **手机号** |
| **email** | VARCHAR(512) | 否 | - | **邮箱** |
| **profile** | VARCHAR(512) | 否 | - | **个人简介** (自我介绍) |
| **status** | INT | 是 | 0 | **状态** (0-正常, 1-封号/禁用) |
| **role** | INT | 是 | 0 | **角色** (0-普通用户, 1-管理员) |
| **create_time** | DATETIME | 是 | CURRENT | **创建时间** (MP 自动填充: `FieldFill.INSERT`) |
| **update_time** | DATETIME | 是 | CURRENT | **更新时间** (MP 自动填充: `FieldFill.INSERT_UPDATE`) |
| **deleted** | TINYINT | 是 | 0 | **逻辑删除** (0-未删, 1-已删。`@TableLogic`) |

### 2. 队伍表 (`team`)
> 存储队伍信息，一个队伍对应一个队长（创建者）。

| 字段名 | 类型 | 必填 | 默认值 | 含义/备注 |
| :--- | :--- | :--- | :--- | :--- |
| **id** | BIGINT | 是 | - | **主键ID** |
| **name** | VARCHAR(256) | 是 | - | **队伍名称** |
| **description**| VARCHAR(1024)| 否 | - | **队伍描述** |
| **max_num** | INT | 是 | 5 | **最大人数** (业务逻辑核心：防止超员) |
| **expire_time**| DATETIME | 否 | - | **过期时间** (队伍有效期) |
| **user_id** | BIGINT | 是 | - | **队长ID** (关联 `user.id`，创建人) |
| **status** | INT | 是 | 0 | **状态** (0-公开, 1-私有, 2-加密) |
| **password** | VARCHAR(512) | 否 | - | **队伍密码** (仅当 status=2 时必填) |
| **avatar_url** | VARCHAR(1024)| 否 | - | **队伍头像** |
| **create_time** | DATETIME | 是 | CURRENT | **创建时间** |
| **update_time** | DATETIME | 是 | CURRENT | **更新时间** |
| **deleted** | TINYINT | 是 | 0 | **逻辑删除** |

### 3. 用-队关联表 (`user_team`)
> 此表通过 ID 关联用户和队伍，实现多对多关系。

| 字段名 | 类型 | 必填 | 默认值 | 含义/备注 |
| :--- | :--- | :--- | :--- | :--- |
| **id** | BIGINT | 是 | - | **主键ID** (自增) |
| **user_id** | BIGINT | 是 | - | **成员ID** (关联 `user.id`) |
| **team_id** | BIGINT | 是 | - | **队伍ID** (关联 `team.id`) |
| **join_time** | DATETIME | 否 | - | **加入时间** |
| **create_time** | DATETIME | 是 | CURRENT | **创建时间** |
| **update_time** | DATETIME | 是 | CURRENT | **更新时间** |
| **deleted** | TINYINT | 是 | 0 | **逻辑删除** |

### 4. 标签表 (`tag`)
> 存储系统中的标签元数据。

| 字段名 | 类型 | 必填 | 默认值 | 含义/备注 |
| :--- | :--- | :--- | :--- | :--- |
| **id** | BIGINT | 是 | - | **主键ID** |
| **tag_name** | VARCHAR(256) | 是 | - | **标签名称** (如 "Java", "大一") |
| **category** | VARCHAR(256) | 否 | - | **分类** (如 "编程语言", "年级") |
| **parent_id** | BIGINT | 否 | - | **父标签ID** (实现标签树状结构) |
| **is_parent** | TINYINT | 是 | 0 | **是否父标签** (0-否, 1-是) |
| **create_time** | DATETIME | 是 | CURRENT | **创建时间** |
| **deleted** | TINYINT | 是 | 0 | **逻辑删除** |

### 5. 用-标关联表 (`user_tag`)
> 记录用户拥有哪些标签。核心匹配算法的数据源。

| 字段名 | 类型 | 必填 | 默认值 | 含义/备注 |
| :--- | :--- | :--- | :--- | :--- |
| **id** | BIGINT | 是 | - | **主键ID** |
| **user_id** | BIGINT | 是 | - | **用户ID** |
| **tag_id** | BIGINT | 是 | - | **标签ID** |
| **create_time** | DATETIME | 是 | CURRENT | **创建时间** |
| **deleted** | TINYINT | 是 | 0 | **逻辑删除** |

---

## 📖 第三部分：注解完全手册 (The Annotation Bible)

### 3.1 实体与数据层 (Entity & Mapper)
| 注解 | 作用 | 深度细节 |
| :--- | :--- | :--- |
| **`@Data`** | Lombok | 包含 `@ToString`, `@EqualsAndHashCode`, `@Getter`, `@Setter`, `@RequiredArgsConstructor`。**坑**: 使用 Hibernate 时可能会因 hashcode 导致死循环，MP 中问题不大。 |
| **`@TableName`** | MyBatis-Plus | `autoResultMap = true`: 自动映射 JSON 等复杂类型字段。 |
| **`@TableId`** | MP 主键策略 | `IdType.ASSIGN_ID`: **雪花算法** (Snowflake)，生成 Long 类型全局唯一 ID，高性能且有序。比 UUID 好（UUID 无序会导致 MySQL B+树频繁分裂）。 |
| **`@TableLogic`** | MP 逻辑删除 | 查询时自动拼接 `WHERE deleted=0`。**注意**: 唯一索引如果遇上逻辑删除会很麻烦（通常不建议对逻辑删除表加唯一索引，除非加上 deleted 字段做联合索引）。 |
| **`@Version`** | MP 乐观锁 | 用于解决并发更新问题（本项目未用，但面试常问）。 |

### 3.2 接口与参数层 (Controller)
| 注解 | 场景 | 区别与细节 |
| :--- | :--- | :--- |
| **`@RestController`** | 类 | = `@Controller` + `@ResponseBody`。返回对象会自动序列化为 JSON。 |
| **`@RequestBody`** | Post JSON | 接收 Content-Type 为 `application/json` 的数据。**一个请求只能有一个 @RequestBody**。 |
| **`@RequestParam`** | Get/Post Form | 接收 `key=value` 格式。可设置 `required=false` 或 `defaultValue`。 |
| **`@PathVariable`** | URL Path | RESTful 风格核心。如 `/users/{id}`。 |
| **`@Valid` / `@Validated`** | 参数校验 | 配合 DTO 中的 `@NotNull`, `@Length` 使用。**必会**：在参数前加此注解，验证失败会抛 `MethodArgumentNotValidException`，配合全局异常处理捕获。 |

### 3.3 业务与事务 (Service)
| 注解 | 作用 | 关键点 |
| :--- | :--- | :--- |
| **`@Service`** | Bean 注册 | 默认单例 (Singleton)。所以 **不要在 Service 中定义状态变量**（非静态成员变量），会有线程安全问题。 |
| **`@Transactional`** | 事务控制 | **面试必问**: 什么时候失效？1. 方法不是 public 2. 自己调用自己的方法 (this.method) 3. 异常被 try-catch 吃掉了。 |

---

## 🛠️ 第四部分：避坑指南 —— 从零开发的 7 步法

### 1. 数据库设计 (Database Design)
*   **坑**: 用 `int` 存金额（精度丢失），用 `varchar` 存日期（无法范围查询）。
*   **解**: 金额用 `Decimal`，日期用 `datetime`。一定要加 `is_deleted`, `create_time`, `update_time`。

### 2. 基础代码生成
*   **动作**: 使用 MyBatisX 插件或 MP 代码生成器。

### 3. 定义 DTO (Validation)
```java
public class UserRegisterRequest {
    @NotBlank(message = "账号不能为空") // 必须要引入 validation 依赖
    @Length(min = 4, message = "账号过短")
    private String userAccount;
}
```

### 4. Controller 编写 (统一入口)
*   **动作**: 用 `Result<T>` 包装所有返回。
*   **坑**: 虽然 Service 报错了，但 Controller 竟然返回 HTTP 200 OK？
*   **解**: 这是规范的。业务错误（如密码错误）也是 HTTP 200，通过 `Result.code` (40001) 来区分。只有服务器炸了才返 HTTP 500。

### 5. Service 业务逻辑 (核心)
*   **模式**: Check (参数校验) -> Do (业务操作) -> Save (落库/缓存)。

### 6. 全局异常处理 (Safety Net)
*   **必要性**: 不加这个，系统报错会直接返给前端一大堆 Java 堆栈信息，极不安全且体验差。
*   **实现**: 创建 `GlobalExceptionHandler` 类，加 `@RestControllerAdvice` 注解。

### 7. 接口测试
*   **工具**: Postman / Swagger (Knife4j)。

---

## 🚀 第五部分：核心技术深度解析 (Hard Core)

### 5.1 JWT 认证流程 (时序图)
```text
Client (前端)         Server (MyBatis)      Redis (缓存)
   |                        |                   |
   | 1. POST /login         |                   |
   |----------------------->|                   |
   |                        | 2. 查库校验密码     |
   |                        |<----------------->|
   |                        |                   |
   |                        | 3. 生成 JWT Token |
   | 4. Resp: {token: xxx}  |                   |
   |<-----------------------|                   |
   |                        |                   |
   | 5. Req: /team/add      |                   |
   |    Header: Bearer xxx  |                   |
   |----------------------->|                   |
   |                        | 6. JwtUtils.parse |
   |                        |    (无需查库)      |
   |                        |                   |
   | 7. Resp: Success       |                   |
   |<-----------------------|                   |
```
*   **核心优势**: 减少了一次 DB 查询（对比 Session 方案）。

### 5.2 Redisson 分布式锁原理
在 `TeamServiceImpl.joinTeam` 中：
1.  **加锁**: `redisson.getLock("team:1")`.
2.  **底层 (Lua 脚本)**: Redisson 发送一段 Lua 脚本给 Redis。
    ```lua
    if (redis.call('exists', KEY) == 0) then
        redis.call('hset', KEY, THREAD_ID, 1);
        redis.call('pexpire', KEY, 30000); -- 30s 过期
        return nil;
    end
    ```
    Lua 脚本保证了 **原子性**（判断+写入一气呵成），防止并发插队。
3.  **看门狗 (Watch Dog)**: 如果业务只要锁着没跑完，每隔 10s 会自动把锁过期时间重置回 30s。
4.  **可重入**: 如果同一个线程再次拿锁，计数器 +1 (hincrby)。

---

## 🏆 第六部分：面试炼金石 (Interview Q&A)

针对这个项目的 8 个必问面试题，背下来就是你的。

### Q1: 你的项目中是如何处理高并发的？
**答**: 在"加入队伍"功能中，存在**超卖风险**（队伍 limit 5 人，并发来了 10 人）。我使用了 **Redisson 分布式锁**。
*   以 `team:join:{teamId}` 为 key，将锁粒度细化到单个队伍，不影响其他队伍的操作。
*   利用 Redisson 的 **Watch Dog 机制** 解决了业务执行时间过长导致锁自动失效的问题。
*   利用 **Double Check** 机制，拿到锁后再次查询数据库剩余人数，确保万无一失。

### Q2: 为什么选择 JWT 而不是 Session？
**答**: 考虑到系统未来的**分布式扩展性**。
*   Session 依赖 Server 内存，多机部署需要配置 Session 共享（如 Spring Session + Redis）。
*   JWT 是无状态的，用户信息加密在 Token 里，服务器只负责验签。这解耦了认证服务和业务服务，减轻了服务端存储压力。

### Q3: 你的缓存一致性是如何保证的？
**答**: 我采用了 **Cache Aside Pattern**。
*   **读**: 先 Redis 后 DB。
*   **写**: 先更新 DB，**成功后删除 Redis**。
*   **追问**: 为什么是删缓存不是更新缓存？
    *   **答**: 并发写时，"更新缓存"可能导致脏数据（A写DB -> B写DB -> B更缓存 -> A更缓存）。直接删除简单粗暴，下次读取自然会回填最新数据（Lazy Loading）。

### Q4: 缓存预热是怎么做的？
**答**: 使用 `@Scheduled` 定时任务。
*   在每天业务低峰期（如凌晨 2 点），通过定时任务把**热点数据**（如首页推荐队伍、所有标签列表）捞出来写入 Redis。
*   这避免了服务刚重启或早高峰时，大量请求直接打穿到数据库（缓存雪崩风险）。

### Q5: 密码是怎么存储的？
**答**: 绝对不存明文。使用了 **MD5 + Salt**。
*   即使数据库泄露，黑客拿到的也是加盐后的哈希值，无法通过彩虹表反推原始密码。

### Q6: MyBatis-Plus 的逻辑删除原理是什么？
**答**: 它不是真的 `DELETE`。
*   我在实体类 `deleted` 字段加了 `@TableLogic`。
*   调用 `removeById(1)` 时，实际执行 `UPDATE user SET deleted=1 WHERE id=1`。
*   调用 `selectById(1)` 时，实际执行 `SELECT * FROM user WHERE id=1 AND deleted=0`。

### Q7: 你的匹配算法时间复杂度是多少？如何优化？
**答**: 当前算法是对全量用户进行 Stream 流遍历，复杂度是 **O(N * M)** (N用户数, M标签数)。
*   **优化思路**: 如果用户量达到百万级，我会引入 **Elasticsearch**。
*   ES 本身是倒排索引架构，天然适合做标签检索和相关性打分（Score），性能可以从 O(N) 优化到 O(logN)。

### Q8: 为什么用 Snowflake (雪花算法) 做主键？
**答**:
*   **自增 ID**: 容易被爬虫遍历数据，且分库分表时 ID 会冲突。
*   **UUID**: 太长且无序，导致 MySQL 插入时 B+ 树频繁分裂，也不利于索引性能。
*   **Snowflake**: 既保证了全局唯一，又是趋势递增的（按时间戳），兼顾了安全性和索引性能。
