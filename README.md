# 🛸 无人机信息管理系统

> 一个完整的无人机信息管理平台，提供无人机信息的录入、查询、编辑、删除以及 AI 自动生成无人机参数等功能。仓库提供**两种架构版本**，可根据需求自由选择。

---

## 📂 项目概览

| 版本 | 目录 | 架构 | 前端 | 后端 | 适合场景 |
|------|------|------|------|------|----------|
| **不分离版本** | `cupro（不分离）/` | 单体应用 | Thymeleaf 模板引擎 | Spring Boot 2.x + Shiro | 快速部署、小型项目 |
| **前后端分离版本** | `cupro（分离）/` | 前后端分离 | Vue 3 + Element Plus | Spring Boot 2.x + JWT | 现代化开发、团队协作 |

---

## ✨ 功能特性

- 🔍 **无人机信息管理** — 型号、名称、厂商、重量、速度、航程、飞行时间等完整字段
- 🤖 **AI 自动生成** — 一键随机生成无人机信息，快速填充测试数据
- 🔐 **用户认证** — 不分离版使用 Shiro 会话认证，分离版使用 JWT 无状态认证
- 📊 **双数据库支持** — SQLite（开箱即用）和 MySQL（生产环境）自由切换
- 🎨 **现代化 UI** — 不分离版用 Bootstrap 风格，分离版用 Element Plus 组件库
- 📱 **响应式布局** — 支持桌面端和移动端访问

---

## 🛠️ 技术栈

### 不分离版本

```
Java 8  •  Spring Boot 2.2.13  •  MyBatis 3.5  •  Thymeleaf
Apache Shiro  •  Druid 连接池  •  SQLite / MySQL
```

### 前后端分离版本

| 层 | 技术 |
|----|------|
| **前端** | Vue 3.4  •  Vue Router 4  •  Element Plus 2.5  •  Axios  •  Vite 5 |
| **后端** | Java 8  •  Spring Boot 2.x  •  MyBatis 3.5  •  JWT  •  Druid  •  SQLite / MySQL |

---

## 🚀 快速启动

### 不分离版本

```bash
# 1. 进入项目目录
cd cupro（不分离）

# 2. 启动应用（默认使用 SQLite，端口 8088）
./mvnw spring-boot:run          # Linux / macOS
mvnw.cmd spring-boot:run        # Windows

# 3. 打开浏览器访问
# http://localhost:8088/login
```

> 默认账号：**admin** / **admin123**

### 前后端分离版本

```bash
# —— 启动后端 ——
cd cupro（分离）/backend
./mvnw spring-boot:run          # 后端启动在 :8088

# —— 启动前端 ——
cd cupro（分离）/frontend
npm install                     # 首次运行需安装依赖
npm run dev                     # 前端启动在 :5173

# 打开浏览器访问
# http://localhost:5173
```

> 前端开发服务器已配置代理，API 请求自动转发到后端 `:8088`

---

## ⚙️ 数据库切换

两种版本均支持 SQLite 和 MySQL，修改 `application.yml` 中的 `spring.profiles.active` 即可：

```yaml
# SQLite（默认，零配置）
spring:
  profiles:
    active: sqlite

# MySQL（需先创建数据库）
spring:
  profiles:
    active: mysql
```

MySQL 连接信息在 `application-mysql.yml` 中配置。

---

## 📁 完整目录结构

```
drone-management-system/
│
├── cupro（不分离）/                          ← 单体应用版本
│   ├── src/main/java/com/cupro/drone/
│   │   ├── controller/                       # 控制器层（Thymeleaf 页面）
│   │   │   ├── DroneController.java          #   无人机 CRUD
│   │   │   ├── LoginController.java          #   登录处理
│   │   │   └── IndexController.java          #   首页
│   │   ├── service/                          # 业务逻辑层
│   │   │   ├── DroneService.java
│   │   │   └── impl/DroneServiceImpl.java    #   含 AI 生成逻辑
│   │   ├── repository/DroneMapper.java       # 数据访问层（MyBatis）
│   │   ├── domain/Drone.java                 # 实体类
│   │   ├── config/                           # 配置类
│   │   │   ├── ShiroConfig.java              #   Shiro 安全配置
│   │   │   ├── CustomRealm.java              #   自定义认证域
│   │   │   ├── DatabaseInitConfig.java       #   数据库初始化
│   │   │   └── WebMvcConfig.java             #   MVC 配置
│   │   ├── handler/                          # 类型处理器
│   │   └── interceptor/                      # 拦截器
│   ├── src/main/resources/
│   │   ├── templates/                        # Thymeleaf 页面模板
│   │   │   ├── drone/list.html               #   无人机列表页
│   │   │   ├── drone/form.html               #   添加/编辑表单
│   │   │   ├── drone/detail.html             #   详情页
│   │   │   ├── login.html                    #   登录页
│   │   │   └── layout.html                   #   公共布局
│   │   ├── mapper/DroneMapper.xml            # MyBatis SQL 映射
│   │   ├── schema.sql                        # 数据库建表语句
│   │   ├── application.yml                   # 主配置
│   │   ├── application-sqlite.yml            # SQLite 配置
│   │   └── application-mysql.yml             # MySQL 配置
│   └── pom.xml                               # Maven 依赖
│
├── cupro（分离）/                            ← 前后端分离版本
│   ├── backend/                              # Spring Boot 后端
│   │   ├── src/main/java/com/cupro/drone/
│   │   │   ├── controller/                   # @RestController（RESTful API）
│   │   │   │   ├── DroneController.java      #   /api/drone/*
│   │   │   │   └── AuthController.java       #   /api/auth/*
│   │   │   ├── service/                      # 业务逻辑层
│   │   │   ├── repository/                   # 数据访问层
│   │   │   ├── domain/Drone.java             # 实体类
│   │   │   ├── dto/                          # 数据传输对象
│   │   │   │   ├── Result.java               #   统一响应格式
│   │   │   │   ├── LoginRequest.java         #   登录请求
│   │   │   │   └── LoginResponse.java        #   登录响应
│   │   │   ├── config/                       # 配置类
│   │   │   │   ├── JwtFilter.java            #   JWT 过滤器
│   │   │   │   ├── JwtUtil.java              #   JWT 工具类
│   │   │   │   ├── CorsConfig.java           #   跨域配置
│   │   │   │   └── WebMvcConfig.java         #   MVC 配置
│   │   │   └── interceptor/                  # 拦截器
│   │   ├── src/main/resources/
│   │   │   ├── mapper/                       # MyBatis SQL 映射
│   │   │   ├── schema.sql                    # 数据库建表
│   │   │   └── application.yml               # 主配置
│   │   └── pom.xml
│   └── frontend/                             # Vue 3 前端
│       ├── src/
│       │   ├── views/                        # 页面组件
│       │   │   ├── DroneList.vue             #   无人机列表
│       │   │   ├── DroneForm.vue             #   添加/编辑表单
│       │   │   ├── DroneDetail.vue           #   详情页
│       │   │   ├── Login.vue                 #   登录页
│       │   │   └── Layout.vue                #   布局组件
│       │   ├── api/index.js                  # API 接口封装
│       │   ├── router/index.js               # 路由配置
│       │   ├── utils/request.js              # Axios 拦截器封装
│       │   ├── App.vue                       # 根组件
│       │   └── main.js                       # 入口文件
│       ├── index.html                        # HTML 入口
│       ├── vite.config.js                    # Vite 配置（含代理）
│       └── package.json
│
└── .gitignore                                # Git 忽略规则
```

---

## 📡 API 接口（分离版本）

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| `POST` | `/api/auth/login` | 用户登录 | 否 |
| `GET` | `/api/drone/list` | 无人机列表（支持 `?keyword=` 搜索） | 是 |
| `GET` | `/api/drone/detail/{id}` | 无人机详情 | 是 |
| `POST` | `/api/drone/save` | 添加/更新无人机 | 是 |
| `POST` | `/api/drone/generate` | AI 随机生成一条无人机信息 | 是 |
| `DELETE` | `/api/drone/delete/{id}` | 删除无人机 | 是 |

### 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

---

## 🔐 安全机制

| 特性 | 不分离版本 | 分离版本 |
|------|-----------|----------|
| 认证方式 | Apache Shiro 会话 | JWT Token |
| 密码加密 | SHA-256 | SHA-256 |
| 跨域处理 | 同源，无需配置 | CORS 配置 + 白名单 |
| 默认账号 | admin / admin123 | admin / admin123 |

---

## 🧪 测试

```bash
# 不分离版本
cd cupro（不分离）
mvn test

# 分离版本后端
cd cupro（分离）/backend
mvn test
```

---

## 📄 数据库表结构

```sql
CREATE TABLE drone (
    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
    model                 VARCHAR(100)    NOT NULL,   -- 型号
    name                  VARCHAR(100)    NOT NULL,   -- 名称
    manufacturer          VARCHAR(100),               -- 厂商
    weight                DECIMAL(10,2),              -- 重量 (kg)
    max_speed             DECIMAL(10,2),              -- 最大速度 (km/h)
    max_altitude          DECIMAL(10,2),              -- 最大高度 (m)
    flight_range          DECIMAL(10,2),              -- 航程 (km)
    max_flight_time       DECIMAL(10,2),              -- 最大飞行时间 (h)
    propulsion_system     VARCHAR(50),                -- 动力系统
    control_system        VARCHAR(50),                -- 控制系统
    communication_protocol VARCHAR(50),               -- 通信协议
    status                VARCHAR(20),                -- 状态
    description           TEXT,                       -- 描述
    create_time           TIMESTAMP,                  -- 创建时间
    update_time           TIMESTAMP                   -- 更新时间
);
```

---

## 🏗️ Maven Profile 构建

```bash
# 质量门禁检查（Checkstyle + SpotBugs + JaCoCo）
mvn clean verify -Pharness-new

# 宽松模式（仅警告，不阻断）
mvn clean verify -Pharness-legacy

# 安全扫描
mvn verify -Psecurity-scan
```

---

## 📝 开发规范

本项目遵循 Cursor / AI 辅助开发的 Harness 工程管理规范：

1. **需求分析** → 在 `harness-collab/01-product-specs/` 创建 PRD 文档
2. **技术设计** → 在 `harness-collab/02-design-docs/` 创建设计文档
3. **编码实现** → 严格遵循 Controller → Service → Repository → Domain 四层架构
4. **测试验证** → 单元测试覆盖率 ≥ 80%
5. **文档同步** → 更新 API 文档和功能资产表
6. **CI 发布** → 全量质量门禁通过后合并

---

## 📚 相关文档

| 文档 | 位置 |
|------|------|
| 需求规格 | `cupro（不分离）/harness-collab/01-product-specs/drone-management-spec.md` |
| 技术设计 | `cupro（不分离）/harness-collab/02-design-docs/drone-management-design.md` |
| API 文档 | `cupro（不分离）/harness-collab/04-api-docs/drone-api.md` |
| AI 协作协议 | `cupro（不分离）/harness-collab/AGENTS.md` |
| 开发工作流 | `cupro（不分离）/harness-collab/05-methodology/dev-workflow.md` |

---

## 📜 License

MIT License

---

> 🚀 由 Cursor AI 辅助开发，遵循 Harness 工程管理规范。两个版本功能等价，API 设计一致，可根据项目规模和团队偏好自由选择。
