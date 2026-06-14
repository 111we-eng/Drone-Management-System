# 无人机信息管理 技术设计文档

**关联需求**：[无人机信息管理需求](../01-product-specs/drone-management-spec.md)  
**文档状态**：已确认  
**创建时间**：2026-05-14  
**最后更新**：2026-05-14  
**负责人**：@dev

---

## 概述

基于 Spring Boot 2.2 + MyBatis + Shiro + Thymeleaf 构建无人机信息管理系统。采用标准四层架构，支持 SQLite/MySQL 双数据库，通过 Apache Shiro 实现认证授权，Druid 管理数据库连接池。

---

## 架构设计

### 组件关系图

```mermaid
graph TD
    Browser["浏览器 (Thymeleaf 模板)"] --> Login["LoginController"]
    Browser --> Index["IndexController"]
    Browser --> DroneC["DroneController"]
    
    Login --> Shiro["Shiro (认证授权)"]
    Index --> Shiro
    DroneC --> Shiro
    
    DroneC --> DroneS["DroneService (接口)"]
    DroneC --> Domain["Drone (domain 层)"]
    
    DroneS --> DroneSI["DroneServiceImpl (实现)"]
    DroneSI --> Domain
    DroneSI --> DroneM["DroneMapper (MyBatis)"]
    
    DroneM --> DB[("SQLite / MySQL")]
    
    Interceptor["RequestLoggingInterceptor"] -.-> DroneC
    Interceptor -.-> Login

    style Browser fill:#E8F5E9,color:#333
    style Shiro fill:#FF9800,color:#fff
    style DroneC fill:#4A90D9,color:#fff
    style DroneS fill:#7B68EE,color:#fff
    style DroneSI fill:#7B68EE,color:#fff
    style Domain fill:#50C878,color:#fff
    style DroneM fill:#FF8C00,color:#fff
    style DB fill:#607D8B,color:#fff
```

### 数据流向

**请求处理流程**：

1. 客户端发送 HTTP 请求 → `RequestLoggingInterceptor` 记录请求日志
2. Shiro Filter 校验认证状态，未登录跳转 `/login`
3. Controller 接收请求参数，调用 `@Valid` 校验
4. Controller 调用 Service 接口方法
5. Service 实现类执行业务逻辑，调用 MyBatis Mapper
6. Mapper 执行 SQL 与数据库交互
7. 结果逐层返回，Controller 渲染 Thymeleaf 模板返回 HTML

**数据源切换流程**：

- `application.yml` 中 `spring.profiles.active` 控制激活的 profile
- `sqlite` profile → `application-sqlite.yml`（SQLite JDBC）
- `mysql` profile → `application-mysql.yml`（MySQL JDBC）
- `DataSourceConfig` 创建 `DruidDataSource` 并应用连接池参数

---

## 接口定义

### 页面路由

**基础路径**：`/`

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/` | 首页（重定向到列表） | 不需要 |
| GET/POST | `/login` | 登录页面/提交 | 匿名 |
| GET | `/logout` | 退出登录 | 需要 |
| GET | `/unauthorized` | 未授权页 | 匿名 |

### 无人机业务路由

**基础路径**：`/drone`

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/list` | 无人机列表（支持 keyword 搜索） | 需要 |
| GET | `/detail/{id}` | 查看无人机详情 | 需要 |
| GET | `/add` | 添加无人机表单 | 需要 |
| GET | `/generate` | AI 生成无人机信息 | 需要 |
| POST | `/save` | 保存（新增/编辑）无人机 | 需要 |
| GET | `/edit/{id}` | 编辑无人机表单 | 需要 |
| POST | `/delete/{id}` | 删除无人机 | 需要 |

---

## 数据模型

### drone 表结构

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INTEGER | PK, AUTOINCREMENT | 主键 |
| model | VARCHAR(100) | NOT NULL | 无人机型号 |
| name | VARCHAR(100) | NOT NULL | 无人机名称 |
| manufacturer | VARCHAR(100) | — | 厂商 |
| weight | DECIMAL(10,2) | — | 重量 (kg) |
| max_speed | DECIMAL(10,2) | — | 最大速度 (km/h) |
| max_altitude | DECIMAL(10,2) | — | 最大高度 (m) |
| flight_range | DECIMAL(10,2) | — | 飞行范围 (km) |
| max_flight_time | DECIMAL(10,2) | — | 最大飞行时间 (min) |
| propulsion_system | VARCHAR(50) | — | 推进系统 |
| control_system | VARCHAR(50) | — | 控制系统 |
| communication_protocol | VARCHAR(50) | — | 通信协议 |
| status | VARCHAR(20) | — | 状态 |
| description | TEXT | — | 描述 |
| create_time | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 更新时间 |

---

## 技术选型

| 组件 | 版本 | 选型理由 |
|------|------|----------|
| Spring Boot | 2.2.13 | Java EE 8 兼容，稳定版本 |
| MyBatis | 3.5.9 | SQL 可控，适配 SQLite |
| Apache Shiro | 1.7.1 | 轻量级认证授权 |
| Druid | 1.2.8 | 高性能连接池 + SQL 监控 |
| Thymeleaf | 3.0.x | 服务端渲染，Spring Boot 原生支持 |
| Bootstrap | 3.3.7 | CDN 加载，快速搭建 UI |
| SQLite | 3.36 | 零配置嵌入式数据库，适合初期部署 |
| Lombok | — | 简化 POJO 代码 |

---

## 风险说明

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| SQLite 并发写锁 | 多用户同时写入时性能下降 | 初期单用户场景可接受；生产环境切换 MySQL |
| CONCAT 语法方言差异 | SQLite 与 MySQL 搜索语法不同 | 默认使用 `\|\|` 语法（SQLite 标准） |
| 无 CSRF 防护 | POST 请求可能被跨站伪造 | 后续版本考虑引入 Token 机制 |
