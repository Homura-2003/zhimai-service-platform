# 知脉数字化服务平台（ZhiMai Digital Service Platform）

面向企业与个人用户的综合型知识服务与数字化成长平台，基于 **Spring Boot 3.3 + Spring Cloud Alibaba** 微服务架构构建，涵盖统一网关鉴权、内容与媒资管理、在线学习追踪、交易与聚合支付、高并发营销优惠券、社区互动点赞、全文检索及数据看板等完整业务闭环。

---

## 一、系统架构

```mermaid
flowchart TB
    Client["Web / 移动端 / 管理后台"] --> Gateway["tj-gateway 统一网关 & 全局鉴权"]

    subgraph CoreServices["核心业务微服务集群"]
        Auth["tj-auth 认证中心"]
        User["tj-user 用户中心"]
        Course["tj-course 内容中心"]
        Media["tj-media 媒资中心"]
        Learning["tj-learning 学习与互动中心"]
        Exam["tj-exam 测评中心"]
        Trade["tj-trade 交易订单中心"]
        Pay["tj-pay 聚合支付中心"]
        Promotion["tj-promotion 营销优惠券中心"]
        Search["tj-search 全文检索中心"]
        Remark["tj-remark 评价点赞中心"]
        Message["tj-message 消息通知中心"]
        Data["tj-data 数据分析中心"]
    end

    subgraph SharedModules["公共基础模块"]
        API["tj-api 内部 Feign 接口"]
        Common["tj-common 公共组件与工具"]
    end

    subgraph Infra["基础设施与中间件"]
        Nacos[("Nacos 注册/配置中心")]
        MySQL[("MySQL 8.0 分库存储")]
        Redis[("Redis / Redisson 缓存与锁")]
        MQ[("RabbitMQ 异步消息队列")]
        ES[("Elasticsearch 7.12 搜索引擎")]
        Job[("XXL-JOB 分布式调度")]
        Cloud["阿里云 OSS / 短信 / 支付宝 · 腾讯云 VOD / COS"]
    end

    Gateway --> CoreServices
    CoreServices --> SharedModules
    CoreServices --> Infra
```

---

## 二、技术栈选型

| 类别 | 技术组件 | 版本 | 用途说明 |
| :--- | :--- | :--- | :--- |
| **基础框架** | Java / Spring Boot | JDK 17 / 3.3.5 | 核心开发语言与微服务基础框架 |
| **微服务治理** | Spring Cloud / Spring Cloud Alibaba | 2023.0.3 / 2023.0.3.2 | 服务注册发现（Nacos）、网关（Gateway）、OpenFeign 远程调用 |
| **持久层** | MyBatis-Plus / MySQL | 3.5.9 / 8.0 | ORM 映射、分页插件、多库分服务存储 |
| **缓存与分布式锁** | Redis / Redisson | 3.13.6 | 热点缓存、Lua 原子脚本、分布式锁、Bitmap / ZSet 统计 |
| **消息中间件** | RabbitMQ | - | 异步削峰、延时任务、跨服务最终一致性解耦 |
| **搜索引擎** | Elasticsearch | 7.12.1 | 内容全文检索、多条件聚合筛选与推荐 |
| **任务调度** | XXL-JOB | 2.3.1 | 分布式定时任务（榜单归档、持久化落库、状态同步） |
| **云服务集成** | 阿里云 / 腾讯云 SDK | - | OSS/COS 对象存储、VOD 视频点播、短信通知、支付宝/微信支付 |
| **接口文档与工具** | Knife4j / Hutool | 4.5.0 / 5.8.36 | OpenAPI3 在线接口文档与通用工具库 |

---

## 三、核心模块说明

项目采用多模块 Maven 工程组织（保留早期内部立项代号 `tj-*` 作为模块前缀）：

| 模块 | 职责说明 |
| :--- | :--- |
| `tj-gateway` | 统一 API 网关，负责动态路由转发、JWT/JWK 校验、用户信息上下文透传及跨域/Swagger 聚合 |
| `tj-auth` | 认证与权限中心，提供账号登录、验证码校验、菜单/角色/权限管理及密钥分发 |
| `tj-user` | 用户中心，管理学员、讲师、运营人员信息及账号状态 |
| `tj-course` | 内容与课程中心，支持分类体系、目录大纲、内容草稿/发布流转及讲师关联 |
| `tj-media` | 媒资中心，集成阿里云 OSS 与腾讯云 VOD/COS，支持分片上传、播放签名与音视频资源管理 |
| `tj-learning` | 学习与互动中心，包含学习计划/记录追踪、笔记管理、问答互动、签到及实时积分排行榜 |
| `tj-exam` | 在线测评中心，提供题库管理、试卷组装与业务关联测评能力 |
| `tj-trade` | 交易中心，负责购物车、下单结算、订单明细流转及退款申请处理 |
| `tj-pay` | 聚合支付中心，对接支付宝与微信支付，支持下单、异步回调验签及退款订单管理 |
| `tj-promotion` | 营销中心，实现优惠券模板管理、兑换码生成/兑换、高并发领券与优惠试算 |
| `tj-remark` | 互动点赞中心，支撑多业务维度的通用点赞记录与计数聚合 |
| `tj-search` | 搜索与推荐中心，基于 Elasticsearch 实现内容检索、兴趣偏好与个性化推荐 |
| `tj-message` | 消息中心，统一管理站内信、公告任务、消息模板及第三方短信平台路由 |
| `tj-data` | 数据看板中心，提供今日实时核心指标、Top10 榜单与经营数据统计 |
| `tj-api` | 内部服务间 Feign 客户端接口与 DTO 契约定义 |
| `tj-common` | 公共基础库，封装统一响应体、全局异常处理、ThreadLocal 上下文、拦截器与自动装配 |

---

## 四、核心技术亮点

1. **高并发优惠券领取与防超卖设计**
   - 采用 **Redis + Lua 脚本** 在缓存层完成优惠券库存扣减、活动有效期校验与用户限领校验，保证高并发场景下的原子性。
   - 领券成功后通过 **RabbitMQ 异步发送消息**落库，实现流量削峰与数据库解耦。
2. **高频学习行为写入优化**
   - 针对播放进度高频上报场景，利用 **Redis 缓存合并写 + 延迟任务检测**，仅在节点完成或播放中断时同步持久化至 MySQL，显著降低数据库写压力。
3. **签到、点赞与实时积分排行榜**
   - 基于 **Redis Bitmap** 实现按月连续签到统计，兼顾极低内存占用与位运算高效查询。
   - 点赞计数采用 **Redis Set/ZSet 缓存 + XXL-JOB 定时批量刷盘**，并结合 MQ 广播通知业务方更新。
   - 实时排行榜基于 **Redis ZSet** 维护周期内积分排行，历史赛季数据通过定时任务自动建表归档。
4. **统一鉴权与微服务上下文透传**
   - Gateway 网关统一完成 Token 解析与权限校验，通过请求头透传用户身份；下游服务借助 `tj-common` 拦截器自动注入 `ThreadLocal` 上下文。
5. **多云媒资与聚合支付抽象**
   - `tj-media` 与 `tj-pay` 通过策略模式封装阿里云、腾讯云及支付宝、微信支付通道，支持配置化切换与统一回调处理。

---

## 五、本地运行说明

> 出于安全规范，仓库已通过 `.gitignore` 排除本地环境配置（`*.yml`、`*.yaml`、`*.properties`）、证书文件（`*.jks`、`*.pem`、`*.key`）及本地 SQL/环境变量文件。

### 1. 环境准备

- **JDK**：17+
- **Maven**：3.6+
- **中间件**：MySQL 8.0、Redis 6+、RabbitMQ、Elasticsearch 7.12、Nacos、XXL-JOB

### 2. 配置与启动

1. 在 Nacos 控制台导入共享配置（`shared-spring.yaml`、`shared-redis.yaml`、`shared-mybatis.yaml`、`shared-logs.yaml`）并配置对应的数据库、Redis 与 MQ 连接信息。
2. 为各业务模块补充 `application.yml` 及对应环境配置（如 `application-local.yml`），并在 `tj-media`、`tj-message`、`tj-pay`、`tj-auth` 中填入本地测试所需的对象存储、短信、支付及签名密钥配置。
3. 执行全量编译打包：
   ```bash
   mvn clean package -DskipTests
   ```
4. 按需启动各微服务启动类（建议优先启动 `tj-gateway` 与 `tj-auth`）。
