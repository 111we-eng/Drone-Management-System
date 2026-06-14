# 无人机管理 API 文档

**关联设计文档**：[无人机信息管理设计](../02-design-docs/drone-management-design.md)  
**文档版本**：v1.0  
**创建时间**：2026-05-14  
**最后更新**：2026-05-14  
**负责人**：@dev

---

## 概述

- **基础路径**：`/`
- **内容类型**：`text/html`（Thymeleaf 服务端渲染）
- **字符编码**：UTF-8
- **认证方式**：Shiro Form-Based 认证（Session Cookie）

---

## 接口列表

### 认证接口

| 方法 | 路径 | 描述 | 认证 | 引入版本 |
|------|------|------|------|---------|
| GET | `/login` | 登录页面 | 匿名 | v1.0 |
| POST | `/login` | 登录提交 | 匿名 | v1.0 |
| GET | `/logout` | 退出登录 | 需要 | v1.0 |
| GET | `/unauthorized` | 未授权提示页 | 匿名 | v1.0 |

### 无人机管理接口

| 方法 | 路径 | 描述 | 认证 | 引入版本 |
|------|------|------|------|---------|
| GET | `/` | 首页（重定向到列表） | 不需要 | v1.0 |
| GET | `/drone/list` | 无人机列表 | 需要 | v1.0 |
| GET | `/drone/detail/{id}` | 无人机详情 | 需要 | v1.0 |
| GET | `/drone/add` | 新增无人机表单 | 需要 | v1.0 |
| GET | `/drone/generate` | AI 生成无人机 | 需要 | v1.0 |
| GET | `/drone/edit/{id}` | 编辑无人机表单 | 需要 | v1.0 |
| POST | `/drone/save` | 保存（新增/编辑） | 需要 | v1.0 |
| POST | `/drone/delete/{id}` | 删除无人机 | 需要 | v1.0 |

---

## 接口详情

### GET /login

**描述**：显示登录页面。

**响应（200 OK）**：HTML 登录表单页。

---

### POST /login

**描述**：提交登录请求，验证用户名密码。

**请求参数**：

| 参数名 | 位置 | 类型 | 必填 | 描述 |
|--------|------|------|------|------|
| username | form | String | 是 | 用户名 |
| password | form | String | 是 | 密码 |

**响应**：

| 状态 | 说明 |
|------|------|
| 302 → `/drone/list` | 登录成功 |
| 200 + 错误提示 | 用户名或密码错误 |

**内置测试账号**：`admin` / `admin123`

---

### GET /drone/list

**描述**：显示无人机列表页，支持关键字搜索。

**请求参数**：

| 参数名 | 位置 | 类型 | 必填 | 描述 |
|--------|------|------|------|------|
| keyword | query | String | 否 | 按名称/型号模糊搜索 |

**响应（200 OK）**：HTML 列表页，展示无人机表格。

**列表展示字段**：ID、型号、名称、厂商、重量(kg)、最大速度(km/h)、状态、操作按钮

---

### GET /drone/detail/{id}

**描述**：查看单个无人机的完整信息。

**路径参数**：

| 参数名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 无人机 ID |

**响应（200 OK）**：HTML 详情页，展示全部 16 个字段。

**错误码**：

| 状态 | 说明 |
|------|------|
| 302 → `/drone/list` | ID 不存在 |

---

### GET /drone/add

**描述**：显示新增无人机表单。

**响应（200 OK）**：HTML 表单页，包含所有可填字段。

---

### GET /drone/generate

**描述**：AI 自动生成无人机信息并展示在表单中。

**响应（200 OK）**：HTML 表单页，字段已预填充 AI 生成的随机数据。

**生成规则**：
- 厂商：随机从 {大疆创新, Parrot, Autel Robotics, Skydio, Holy Stone} 选取
- 型号：随机从 {Phantom, Mavic, Inspire, Matrice, FPV} + 随机数字
- 重量：0.5 ~ 10.5 kg
- 最大速度：20 ~ 100 km/h
- 最大高度：100 ~ 1000 m
- 飞行范围：1 ~ 20 km
- 最大飞行时间：15 ~ 60 min

---

### GET /drone/edit/{id}

**描述**：显示编辑无人机表单，预填充当前数据。

**路径参数**：

| 参数名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 无人机 ID |

**错误码**：

| 状态 | 说明 |
|------|------|
| 302 → `/drone/list` | ID 不存在 |

---

### POST /drone/save

**描述**：保存无人机信息（新增或编辑）。若 `id` 为空则为新增，否则为编辑。

**请求参数（form）**：

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| id | Long | 否 | 编辑时传入 |
| model | String | 是 | 无人机型号 |
| name | String | 是 | 无人机名称 |
| manufacturer | String | 否 | 厂商 |
| weight | BigDecimal | 否 | 重量 (kg) |
| maxSpeed | BigDecimal | 否 | 最大速度 (km/h) |
| maxAltitude | BigDecimal | 否 | 最大高度 (m) |
| flightRange | BigDecimal | 否 | 飞行范围 (km) |
| maxFlightTime | BigDecimal | 否 | 最大飞行时间 (min) |
| propulsionSystem | String | 否 | 推进系统 |
| controlSystem | String | 否 | 控制系统 |
| communicationProtocol | String | 否 | 通信协议 |
| status | String | 否 | 状态 |
| description | String | 否 | 描述 |

**响应**：

| 状态 | 说明 |
|------|------|
| 302 → `/drone/list` | 保存成功 |
| 200 + 校验错误 | model/name 为空时 |

---

### POST /drone/delete/{id}

**描述**：删除指定无人机。

**路径参数**：

| 参数名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 无人机 ID |

**响应**：

| 状态 | 说明 |
|------|------|
| 302 → `/drone/list` | 删除成功 |
