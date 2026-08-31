# 高考志愿智能推荐与数据分析平台 — 项目规划（Phase 0）

> 英文名：**Gaokao Volunteer Assistant**
>
> 文档版本：v1.0（Phase 0）
>
> 定位：面向中国高考考生的志愿填报辅助决策平台，同时作为完整 Java 后端求职项目（前后端分离）。

---

## 0. 项目目录检查结果

| 检查项 | 结果 |
| --- | --- |
| 当前工作目录 | `D:\gaokao-volunteer` |
| 目录状态 | 空目录（无任何文件） |
| Git 仓库 | 未初始化 |
| 现有代码 | 无 |

> Phase 0 为纯规划阶段，不产生业务代码。本阶段唯一产物为本文档 `docs/PROJECT_PLAN.md`。

---

## 1. 完整需求分析

### 1.1 项目背景

高考志愿填报是考生进入大学的关键环节。考生需要结合自己的**分数、位次、选科**，在数千所院校与专业中做出选择，判断"冲、稳、保"，信息量大、决策成本高、试错成本极高。

本平台通过**可解释的规则推荐算法**，为考生提供：
- 基于位次的院校推荐与冲/稳/保分类；
- 每条推荐附带可读的推荐理由（拒绝黑盒、拒绝虚构概率）；
- 院校 / 专业查询、对比、收藏；
- 多套志愿方案管理；
- 历年录取趋势可视化。

### 1.2 目标用户

| 用户 | 需求 |
| --- | --- |
| 高考考生 | 录入分数/位次/选科，获得推荐，管理志愿方案 |
| 家长 | 辅助了解院校与专业信息 |
| 系统管理员 | 导入录取数据、维护院校/专业基础数据 |

### 1.3 功能需求清单

#### 1.3.1 用户与认证
- 注册（username + password）
- 登录（JWT 无状态认证）
- 获取/更新当前用户信息
- 录入考生画像：省份、年份、分数、位次、选科组合、地区偏好、专业偏好、院校层次偏好

#### 1.3.2 智能推荐（核心）
- 基于考生位次生成院校推荐列表
- 每条推荐输出 `recommendationScore`（0–100）与 `riskLevel`（RUSH / STABLE / SAFE）
- 输出**可解释推荐理由**（自然语言模板）
- 支持地区/专业/院校层次偏好过滤与加权
- 记录推荐历史

#### 1.3.3 院校
- 院校分页查询（关键字 / 省份 / 层次 / 类型 / 性质）
- 院校详情（含历年录取、开设专业、招生计划）
- 院校对比（多校并列对比）

#### 1.3.4 专业
- 专业分页查询
- 专业详情（含开设院校、历年录取）

#### 1.3.5 收藏
- 收藏 / 取消收藏院校
- 收藏 / 取消收藏专业
- 查看收藏列表

#### 1.3.6 志愿方案
- 创建 / 删除 / 重命名多套志愿方案
- 向方案添加 / 删除志愿项（院校 + 专业 + 排序 + 冲稳保标签）
- 志愿项排序调整

#### 1.3.7 数据可视化（趋势）
- 某院校历年最低分趋势
- 某院校历年最低位次趋势
- 某院校历年招生人数趋势
- 热门院校榜、热门专业榜

#### 1.3.8 数据导入
- 批量导入院校、专业、录取记录、招生计划、一分一段表
- 数据源标记 `data_source = MOCK`（模拟数据）或 `REAL`（真实数据）

### 1.4 非功能需求

| 维度 | 要求 |
| --- | --- |
| 性能 | 列表查询 < 300ms（Redis 命中时 < 100ms）；推荐计算单次 < 1s |
| 安全 | BCrypt 存密码；JWT 鉴权；参数校验 Spring Validation；防越权（资源归属校验） |
| 可维护性 | 分层清晰；统一返回体 `Result<T>`；统一异常处理 |
| 数据真实性 | **模拟数据必须显式标注 `MOCK`**，前端必须展示"模拟数据，仅用于系统功能演示" |
| 可扩展性 | 推荐算法策略化，后续可替换为更复杂算法或引入真实数据 |

### 1.5 明确边界（V1 不做）

- 不使用机器学习 / 神经网络推荐算法；
- **禁止虚构"97% 录取概率"之类话术**——只陈述位次对比与趋势事实；
- 不做支付、短信、第三方登录；
- 不做移动端 App（仅 Web）。

---

## 2. 系统总体架构设计

### 2.1 架构风格

- **前后端分离**：React SPA 通过 REST API（JSON）与 Spring Boot 后端交互。
- **分层架构**（后端）：Controller → Service → Mapper（MyBatis-Plus）。
- **统一响应**：`{ code, message, data }`。
- **无状态认证**：JWT。

### 2.2 逻辑架构图

```
┌──────────────────────────────────────────────────────────┐
│                     前端（React + TS + Vite）              │
│  Ant Design UI  ·  Axios  ·  ECharts  ·  React Router     │
└──────────────────────────┬───────────────────────────────┘
                           │  HTTPS / JSON (REST API)
                           ▼
┌──────────────────────────────────────────────────────────┐
│                    Nginx（反向代理 / 静态托管）            │
└──────────────────────────┬───────────────────────────────┘
                           ▼
┌──────────────────────────────────────────────────────────┐
│              Spring Boot 3（Java 17）                     │
│  Controller（REST） → Service → Mapper（MyBatis-Plus）    │
│  组件：Result<T> · GlobalExceptionHandler · Validation    │
│        JWT 安全过滤器 · Knife4j/OpenAPI 文档              │
└───────────────┬──────────────────────────┬───────────────┘
                │                          │
                ▼                          ▼
        ┌───────────────┐          ┌───────────────┐
        │   MySQL 8      │          │   Redis       │
        │  （主数据）     │          │  （缓存/榜）   │
        └───────────────┘          └───────────────┘
```

### 2.3 技术栈

| 层 | 技术 |
| --- | --- |
| 前端 | React 18 · TypeScript · Vite · Ant Design · Axios · ECharts · React Router |
| 后端 | Java 17 · Spring Boot 3 · Spring MVC · MyBatis-Plus · Spring Validation · JWT(jjwt) · Knife4j/OpenAPI |
| 数据库 | MySQL 8 |
| 缓存 | Redis |
| 部署 | Docker · Docker Compose · Nginx |
| 版本管理 | Git |

---

## 3. 前后端模块划分

### 3.1 前端模块

| 模块 | 说明 | 主要页面/组件 |
| --- | --- | --- |
| 认证模块 | 注册 / 登录 / 个人中心 | `Login`, `Register`, `Profile` |
| 首页/仪表盘 | 概览与入口 | `Dashboard` |
| 智能推荐 | 录入条件 → 推荐结果（冲稳保分组） | `Recommendation` |
| 院校模块 | 列表 / 详情 / 对比 | `UniversityList`, `UniversityDetail`, `UniversityCompare` |
| 专业模块 | 列表 / 详情 | `MajorList`, `MajorDetail` |
| 收藏模块 | 收藏院校 / 专业 | `Favorites` |
| 志愿方案 | 多方案管理 + 志愿项编辑 | `VolunteerPlan` |
| 可视化模块 | 趋势图 / 排行榜 | `Trends`, `Rankings` |

### 3.2 后端模块（Java 包结构）

| 包 | 职责 |
| --- | --- |
| `common` | `Result<T>`、错误码枚举、通用常量 |
| `config` | MyBatis-Plus、Redis、Knife4j、Web/CORS、拦截器注册 |
| `security` | JWT 工具、认证过滤器/拦截器、`UserContext` |
| `controller` | REST 接口层 |
| `service` / `service.impl` | 业务层 |
| `mapper` | MyBatis-Plus Mapper |
| `entity` | 数据库实体 |
| `dto` | 入参对象（请求体） |
| `vo` | 出参对象（响应视图） |
| `query` | 分页/筛选查询对象 |
| `enums` | 枚举（`RiskLevel`, `DataSource`, `SubjectType` 等） |
| `recommend` | 推荐算法（`RecommendationEngine` + `RecommendationConfig` + 策略接口，可插拔） |
| `cache` | Redis 缓存封装 |

---

## 4. 数据库核心表设计

> 统一约定：
> - 主键 `id BIGINT` 自增；
> - 时间字段 `created_at` / `updated_at`（`DATETIME`）；
> - 逻辑删除字段 `deleted TINYINT`（MyBatis-Plus 逻辑删除）；
> - `data_source VARCHAR(20)` 取值 `MOCK` / `REAL`；
> - 所有模拟录取/计划数据 `data_source = MOCK`。

### 4.1 `user` — 用户表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| username | VARCHAR(50) UNIQUE | 登录名 |
| password | VARCHAR(100) | BCrypt 哈希 |
| nickname | VARCHAR(50) | 昵称 |
| avatar | VARCHAR(255) | 头像 URL |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| province | VARCHAR(50) | 考生省份 |
| exam_year | INT | 高考年份 |
| score | INT | 高考分数 |
| rank | INT | 位次 |
| subject_combination | VARCHAR(50) | 选科组合（如"物化生"） |
| region_preference | VARCHAR(255) | 地区偏好 |
| major_preference | VARCHAR(255) | 专业偏好 |
| university_level_preference | VARCHAR(255) | 院校层次偏好 |
| role | VARCHAR(20) | USER / ADMIN |
| status | TINYINT | 1 启用 / 0 禁用 |
| deleted | TINYINT | 逻辑删除 |
| created_at / updated_at | DATETIME | 时间 |

### 4.2 `university` — 院校表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| code | VARCHAR(20) UNIQUE | 院校代码 |
| name | VARCHAR(100) | 院校名称 |
| english_name | VARCHAR(200) | 英文名 |
| province | VARCHAR(50) | 所在省份 |
| city | VARCHAR(50) | 所在城市 |
| level | VARCHAR(50) | 985 / 211 / 双一流 / 普通本科 / 专科 |
| type | VARCHAR(50) | 综合 / 理工 / 师范 / 医药 / 财经 / 政法 / 农林 / 艺术 / 体育 |
| nature | VARCHAR(20) | 公办 / 民办 |
| website | VARCHAR(255) | 官网 |
| logo | VARCHAR(255) | 校徽 URL |
| description | TEXT | 简介 |
| tags | VARCHAR(255) | 标签（逗号分隔） |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

### 4.3 `major` — 专业表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| code | VARCHAR(20) UNIQUE | 专业代码 |
| name | VARCHAR(100) | 专业名称 |
| category | VARCHAR(50) | 学科门类（哲学/经济学/法学/教育学/文学/历史学/理学/工学/农学/医学/管理学/艺术学） |
| level | VARCHAR(50) | 专业类 / 专业 |
| description | TEXT | 专业简介 |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

### 4.4 `university_major` — 院校-专业关联表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| university_id | BIGINT | 院校 ID |
| major_id | BIGINT | 专业 ID |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

> 唯一索引：`UNIQUE(university_id, major_id)`。

### 4.5 `admission_record` — 院校历年录取记录

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| university_id | BIGINT | 院校 ID |
| province | VARCHAR(50) | 招生省份 |
| year | INT | 年份 |
| batch | VARCHAR(20) | 批次（本科批 / 提前批等） |
| subject_type | VARCHAR(20) | 科类（物理类 / 历史类 / 理科 / 文科 / 不分文理） |
| min_score | INT | 最低录取分 |
| min_rank | INT | 最低录取位次 |
| avg_score | INT | 平均分 |
| max_score | INT | 最高分 |
| admit_count | INT | 录取人数 |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

> 唯一索引：`UNIQUE(university_id, province, year, batch, subject_type)`。

### 4.6 `major_admission_record` — 专业历年录取记录

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| university_major_id | BIGINT | 院校-专业关联 ID |
| province | VARCHAR(50) | 招生省份 |
| year | INT | 年份 |
| batch | VARCHAR(20) | 批次 |
| subject_type | VARCHAR(20) | 科类 |
| min_score | INT | 最低录取分 |
| min_rank | INT | 最低录取位次 |
| avg_score | INT | 平均分 |
| admit_count | INT | 录取人数 |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

### 4.7 `enrollment_plan` — 招生计划表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| university_id | BIGINT | 院校 ID |
| university_major_id | BIGINT | 院校-专业关联 ID（可空，表示院校级计划） |
| province | VARCHAR(50) | 招生省份 |
| year | INT | 年份 |
| batch | VARCHAR(20) | 批次 |
| subject_type | VARCHAR(20) | 科类 |
| plan_count | INT | 计划招生人数 |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

### 4.8 `score_segment` — 一分一段表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| province | VARCHAR(50) | 省份 |
| year | INT | 年份 |
| subject_type | VARCHAR(20) | 科类 |
| score | INT | 分数 |
| count | INT | 本段人数 |
| cumulative_count | INT | 累计人数 |
| rank | INT | 该分数对应位次（最高位次） |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

> 索引：`INDEX(province, year, subject_type, score)`。V1 不实现复杂等效分换算，但保留此表以支持未来跨年份"分数 ↔ 位次"归一化（见 7.11）。

### 4.9 `favorite_university` — 收藏院校表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| user_id | BIGINT | 用户 ID |
| university_id | BIGINT | 院校 ID |
| created_at | DATETIME | 收藏时间 |

> 唯一索引：`UNIQUE(user_id, university_id)`。

### 4.10 `favorite_major` — 收藏专业表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| user_id | BIGINT | 用户 ID |
| major_id | BIGINT | 专业 ID |
| created_at | DATETIME | 收藏时间 |

> 唯一索引：`UNIQUE(user_id, major_id)`。

### 4.11 `volunteer_plan` — 志愿方案表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| user_id | BIGINT | 用户 ID |
| name | VARCHAR(100) | 方案名称 |
| province | VARCHAR(50) | 省份 |
| exam_year | INT | 高考年份 |
| score | INT | 分数 |
| rank | INT | 位次 |
| subject_combination | VARCHAR(50) | 选科组合 |
| is_default | TINYINT | 是否默认方案 |
| remark | VARCHAR(500) | 备注 |
| deleted / created_at / updated_at | | 通用 |

### 4.12 `volunteer_item` — 志愿项表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| plan_id | BIGINT | 所属方案 ID |
| university_id | BIGINT | 院校 ID |
| university_major_id | BIGINT | 院校-专业关联 ID（可空） |
| sort_order | INT | 志愿序号 |
| risk_level | VARCHAR(20) | RUSH / STABLE / SAFE |
| recommendation_score | DECIMAL(5,2) | 推荐分 0–100 |
| reason | TEXT | 推荐理由 |
| data_source | VARCHAR(20) | MOCK / REAL |
| deleted / created_at / updated_at | | 通用 |

### 4.13 `recommendation_history` — 推荐历史表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键 |
| user_id | BIGINT | 用户 ID |
| province | VARCHAR(50) | 省份 |
| exam_year | INT | 高考年份 |
| score | INT | 分数 |
| rank | INT | 位次 |
| subject_combination | VARCHAR(50) | 选科组合 |
| conditions | TEXT | 偏好条件（JSON） |
| result_snapshot | TEXT | 推荐结果快照（JSON，便于回溯） |
| created_at | DATETIME | 推荐时间 |

---

## 5. 数据表关系设计

### 5.1 ER 关系（实体关系）

```
user 1 ──── N volunteer_plan 1 ──── N volunteer_item N ──── 1 university
user 1 ──── N favorite_university N ──── 1 university
user 1 ──── N favorite_major      N ──── 1 major
user 1 ──── N recommendation_history

university 1 ──── N university_major N ──── 1 major
university 1 ──── N admission_record
university 1 ──── N enrollment_plan

university_major 1 ──── N major_admission_record
university_major 1 ──── N enrollment_plan
```

### 5.2 关系说明

| 关系 | 类型 | 说明 |
| --- | --- | --- |
| user ↔ volunteer_plan | 1:N | 一个用户多套方案 |
| volunteer_plan ↔ volunteer_item | 1:N | 一套方案多条志愿 |
| user ↔ university（收藏） | M:N | 经 `favorite_university` |
| user ↔ major（收藏） | M:N | 经 `favorite_major` |
| university ↔ major | M:N | 经 `university_major` |
| university ↔ admission_record | 1:N | 一校多年多省录取记录 |
| university_major ↔ major_admission_record | 1:N | 一专业多年录取记录 |
| university/university_major ↔ enrollment_plan | 1:N | 招生计划 |

### 5.3 外键与索引策略（混合策略）

针对不同数据特性采用**混合策略**，而非统一方式：

| 类别 | 涉及表 | 策略 | 原因 |
| --- | --- | --- | --- |
| 核心用户业务关系 | `user`, `volunteer_plan`, `volunteer_item`, `favorite_university`, `favorite_major`, `recommendation_history` | **应用层强一致性**：Service 层严格校验关联（如志愿项必须属于当前用户的方案、收藏归属校验），杜绝越权与脏数据 | 数据量相对可控、强关联，必须保证业务完整性与归属正确性 |
| 批量导入型数据 | `admission_record`, `major_admission_record`, `enrollment_plan`, `score_segment` | **逻辑外键 + 索引**：不建数据库物理外键，靠应用层维护引用 + 索引保障查询性能 | 数据量大、批量导入频繁；物理外键会使每次插入都做约束检查，拖慢批量写入，并因导入顺序产生约束冲突 |

**这样设计的原因**：

1. **核心业务要求强一致性**：志愿方案、收藏等用户数据是"写少读多、强关联"场景，应用层校验既能保证"引用有效"，又能同时实现"归属正确"（防越权），一举两得。
2. **导入型数据以吞吐优先**：录取记录、一分一段表等是海量数据，物理外键会导致批量导入每条都做外键校验，写入慢且易因数据导入顺序失败；逻辑外键 + 索引在保证查询性能的同时，把引用一致性交给数据清洗/导入流程保证。
3. **利于扩展**：逻辑外键便于未来对导入型大表做分区、归档与独立扩容。

**核心索引**：
- `admission_record(university_id, province, year)`
- `major_admission_record(university_major_id, province, year)`
- `enrollment_plan(university_id, province, year)`
- `score_segment(province, year, subject_type, score)`
- `university(name)`, `university(province, level, type)`
- `major(name)`, `major(category)`

---

## 6. REST API 初步规划

> 统一前缀：`/api/v1`
>
> 统一响应体：
> ```json
> { "code": 200, "message": "success", "data": {} }
> ```
> 分页响应 `data` 结构：`{ "total": 0, "records": [], "page": 1, "size": 10 }`

### 6.1 认证 `AuthController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/v1/auth/register` | 注册 |
| POST | `/api/v1/auth/login` | 登录（返回 JWT） |
| GET | `/api/v1/auth/me` | 当前用户信息（需鉴权） |
| PUT | `/api/v1/auth/me` | 更新当前用户 |
| PUT | `/api/v1/auth/me/profile` | 录入考生画像（省份/年份/分数/位次/选科/偏好） |

### 6.2 院校 `UniversityController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/v1/universities` | 分页查询（关键字/省份/层次/类型/性质） |
| GET | `/api/v1/universities/{id}` | 院校详情 |
| GET | `/api/v1/universities/{id}/admissions` | 历年录取记录 |
| GET | `/api/v1/universities/{id}/majors` | 开设专业 |
| GET | `/api/v1/universities/{id}/enrollment` | 招生计划 |
| GET | `/api/v1/universities/compare?ids=1,2,3` | 院校对比 |

### 6.3 专业 `MajorController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/v1/majors` | 分页查询 |
| GET | `/api/v1/majors/{id}` | 专业详情 |
| GET | `/api/v1/majors/{id}/universities` | 开设该专业的院校 |

### 6.4 推荐 `RecommendationController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/v1/recommendations` | 生成推荐（入参：位次/选科/偏好） |
| GET | `/api/v1/recommendations/history` | 推荐历史（分页） |

### 6.5 收藏 `FavoriteController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/v1/favorites/universities` | 收藏院校列表 |
| POST | `/api/v1/favorites/universities/{universityId}` | 收藏院校 |
| DELETE | `/api/v1/favorites/universities/{universityId}` | 取消收藏院校 |
| GET | `/api/v1/favorites/majors` | 收藏专业列表 |
| POST | `/api/v1/favorites/majors/{majorId}` | 收藏专业 |
| DELETE | `/api/v1/favorites/majors/{majorId}` | 取消收藏专业 |

### 6.6 志愿方案 `VolunteerPlanController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/v1/plans` | 方案列表 |
| POST | `/api/v1/plans` | 创建方案 |
| GET | `/api/v1/plans/{id}` | 方案详情（含志愿项） |
| PUT | `/api/v1/plans/{id}` | 更新方案 |
| DELETE | `/api/v1/plans/{id}` | 删除方案 |
| POST | `/api/v1/plans/{id}/items` | 添加志愿项 |
| PUT | `/api/v1/plans/{id}/items/{itemId}` | 更新志愿项 |
| DELETE | `/api/v1/plans/{id}/items/{itemId}` | 删除志愿项 |
| PUT | `/api/v1/plans/{id}/items/reorder` | 志愿项排序 |

### 6.7 统计/趋势/排行榜 `StatsController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/v1/stats/universities/{id}/trends` | 院校最低分/位次/招生人数趋势 |
| GET | `/api/v1/rankings/universities/hot` | 热门院校榜 |
| GET | `/api/v1/rankings/majors/hot` | 热门专业榜 |

### 6.8 数据导入 `AdminController`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/v1/admin/import/universities` | 导入院校 |
| POST | `/api/v1/admin/import/majors` | 导入专业 |
| POST | `/api/v1/admin/import/admissions` | 导入录取记录 |
| POST | `/api/v1/admin/import/enrollment` | 导入招生计划 |
| POST | `/api/v1/admin/import/score-segments` | 导入一分一段表 |

### 6.9 通用约定

- 鉴权：除注册/登录外，其余接口均需携带 `Authorization: Bearer <token>`。
- 校验：入参使用 Spring Validation（`@NotBlank` / `@NotNull` / `@Min` / `@Max` / `@Pattern`）。
- 分页：`page`（从 1 开始）、`size`（默认 10，上限 100）。
- 错误码：`code` 统一 200 成功；业务异常返回对应非 200 码（如 401 未认证、403 越权、404 不存在、400 参数错误、500 服务异常）。

---

## 7. 推荐算法 V1 设计

### 7.1 设计原则

- **明确为规则模型**：基于历史录取位次的启发式规则，**不声称是真实录取概率**，不做黑盒预测。
- **可解释**：每条推荐必须附带可读的理由（`reasons` / `RecommendationReasonVO`），明确说明为何属于冲 / 稳 / 保。
- **归一化判据**：以相对位次差 `rankGapRate` 为主判据，避免固定绝对位次差无法适应不同省份、年份、科类与考生规模的问题。
- **可配置**：所有阈值统一放入 `RecommendationConfig`，并预留按 `province + year + subjectType` 维度配置的能力。
- **数据源透明**：基于 `data_source = MOCK` 的数据时，前端必须提示。

### 7.2 输入

| 参数 | 说明 |
| --- | --- |
| `candidateRank` | 考生位次（越小越好） |
| `province` | 招生省份 |
| `subjectCombination` | 选科组合 → 映射到 `subject_type` |
| `examYear` | 高考年份 |
| `regionPreference` | 地区偏好（可空） |
| `majorPreference` | 专业偏好（可空） |
| `universityLevelPreference` | 院校层次偏好（可空） |

### 7.3 候选集筛选

1. 取考生省份 + 科类匹配的院校录取记录（近 3 年 `admission_record`）；
2. 应用偏好过滤（若填写）：
   - 地区偏好 → 过滤院校所在省份/城市；
   - 院校层次偏好 → 过滤 `university.level`；
   - 专业偏好 → 过滤 `university_major` 关联的专业。

### 7.4 近三年数据指标计算（对每所候选院校）

取该省 + 科类近 3 年 `admission_record`，按年份升序记为最低位次 `r1, r2, r3`、招生/录取人数 `e1, e2, e3`。**采用加权方式，最新一年权重更高**，默认权重 `w = [0.25, 0.35, 0.40]`。

| 指标 | 字段 | 计算说明 |
| --- | --- | --- |
| `historicalAverageRank` | 加权平均位次 | `sum(w_i * r_i)`，最新年权重最高 |
| `rankVolatility` | 位次波动程度 | 标准差，或 `(max-min)/avg`，衡量历史稳定性 |
| `rankTrend` | 位次趋势 | 加权线性斜率；正=位次上行（变容易），负=下行（变难） |
| `enrollmentTrend` | 招生计划趋势 | `(e3 - mean(e1,e2)) / mean(e1,e2)`；正=扩招，负=缩招 |

派生指标：
- `rankGap = historicalAverageRank - candidateRank`（**绝对位次差**，正=考生更靠前/更稳，保留用于解释与人工复核）
- `rankGapRate = rankGap / historicalAverageRank`（**相对位次差**，归一化主判据）

### 7.5 数据缺失降级策略

| 数据情况 | 处理方式 |
| --- | --- |
| 3 年完整 | 使用加权平均，趋势 / 波动正常计算 |
| 2 年数据 | 用 2 年加权平均；波动 / 趋势按 2 年估算；`reasons` 注明"数据不完整" |
| 1 年数据 | 仅用该年位次；`rankTrend` / `enrollmentTrend` 无法计算，置为中性；`reasons` 注明"仅有单年数据" |
| 0 年数据 | 从候选集中剔除，不参与推荐 |

### 7.6 riskLevel 判定规则

以归一化 `rankGapRate` 为主判据，结合近三年趋势微调：

| riskLevel | 中文 | 判定（默认阈值，均可在 `RecommendationConfig` 配置） |
| --- | --- | --- |
| SAFE | 保 | `rankGapRate >= safeThreshold`（默认 +0.30） |
| STABLE | 稳 | `stableLow <= rankGapRate < safeThreshold`（默认 0 ~ +0.30） |
| RUSH | 冲 | `rushLow <= rankGapRate < stableLow`（默认 -0.15 ~ 0） |
| 不推荐 | — | `rankGapRate < rushLow`（差距过大，超出冲的范围） |

- **趋势微调**：`enrollmentTrend` 显著缩招 或 `rankTrend` 显著下行时，风险等级可下调一档（如 STABLE → RUSH）。
- `rankGap`（绝对位次差）保留用于理由文案与人工复核，不单独作为判据。
- 阈值未来支持按 `province + year + subjectType` 维度配置，`RecommendationConfig` 已预留扩展点。

### 7.7 recommendationScore 计算（0–100）

加权求和：

| 维度 | 权重 | 说明 |
| --- | --- | --- |
| `rankFit`（位次匹配度） | 45 | 依据 `rankGapRate` 映射到 0–45 |
| `preferenceMatch`（偏好匹配） | 25 | 地区 / 专业 / 层次偏好命中项累加 |
| `trendBonus`（趋势加分） | 15 | 扩招 / 位次走稳正向加分，缩招扣分 |
| `stability`（数据稳定性） | 15 | 数据完整性 + `rankVolatility`（波动大则低分） |

### 7.8 推荐理由与可解释性

每条推荐附带 `reasons`（`List<RecommendationReasonVO>`）与一句汇总 `summary`，明确说明为何属于冲 / 稳 / 保。

`RecommendationReasonVO` 字段：

| 字段 | 说明 |
| --- | --- |
| `type` | 理由类型（`RANK_GAP` / `RANK_TREND` / `ENROLLMENT_TREND` / `VOLATILITY` / `DATA_MISSING` / `PREFERENCE` / `RISK_LEVEL`） |
| `code` | 稳定标识（如 `RANK_GAP_AHEAD` / `RANK_GAP_BEHIND`） |
| `text` | 中文文案 |

理由示例：
> 该校近三年最低录取位次加权平均约 11200 名，当前考生位次 9200 名，领先约 2000 名（相对领先 17.9%），近三年招生计划变化较小，综合评估为「稳」。

> 说明：理由基于事实字段拼接（非 LLM 生成），只陈述位次对比与趋势事实，**不输出任何虚构概率**。

### 7.9 RecommendationResultVO 字段

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `universityId` | Long | 院校 ID |
| `universityName` | String | 院校名称 |
| `recommendationScore` | Integer | 推荐分 0–100 |
| `riskLevel` | String | RUSH / STABLE / SAFE |
| `rankGap` | Integer | 绝对位次差（正=更稳） |
| `rankGapRate` | BigDecimal | 相对位次差（归一化） |
| `historicalAverageRank` | Integer | 近三年加权平均位次 |
| `rankTrend` | BigDecimal | 位次趋势 |
| `enrollmentTrend` | BigDecimal | 招生计划趋势 |
| `reasons` | List\<RecommendationReasonVO\> | 可解释理由列表 |
| `summary` | String | 一句话汇总 |
| `dataSource` | String | MOCK / REAL |

### 7.10 推荐算法单元测试规划

对 `RecommendationEngine` 编写单元测试（JUnit 5 + Mockito），重点覆盖：

| 用例 | 场景 | 断言 |
| --- | --- | --- |
| 边界位次 | `rankGapRate` 恰在 STABLE/RUSH 或 SAFE/STABLE 分界 | 归属等级符合 `RecommendationConfig` 阈值（含开闭区间） |
| 位次明显领先 | `rankGapRate` 远大于 `safeThreshold` | 判定 SAFE |
| 位次明显落后 | `rankGapRate` 远小于 `rushLow` | 判定"不推荐" |
| 历史数据波动大 | `rankVolatility` 极高 | `stability` 分降低，风险等级趋于保守 |
| 招生人数大幅减少 | `enrollmentTrend` 显著为负 | `trendBonus` 扣分，风险等级下调一档 |
| 历史数据缺失 | 仅 1 年 / 2 年 / 0 年数据 | 走降级分支，`reasons` 含 `DATA_MISSING`；0 年剔除 |
| MOCK 数据 | `data_source = MOCK` | `dataSource` 字段透传，理由不虚构概率 |

### 7.11 后续演进方向（V2+）

- 用 `score_segment`（一分一段表）实现"分数 ↔ 位次"跨年份归一化，替代固定年份位次直接比较；
- 阈值支持按 `province + year + subjectType` 维度配置（`RecommendationConfig` 已预留）；
- 引入专业级推荐（`major_admission_record`）；
- 趋势用更鲁棒的时间序列（加权滑动平均 / 指数平滑）；
- 可替换策略接口 `RecommendationStrategy`，未来接入更复杂算法。

---

## 8. Redis 使用场景设计

> 采用 **Cache-Aside（旁路缓存）** 模式：读→先查 Redis，miss 查 DB 并回填；写→更新 DB 后删除对应缓存。

### 8.1 缓存键设计

| 场景 | Key 模式 | 类型 | TTL | 失效策略 |
| --- | --- | --- | --- | --- |
| 热门院校详情 | `cache:university:detail:{id}` | String(JSON) | 1h | 更新院校时删除 |
| 热门专业详情 | `cache:major:detail:{id}` | String(JSON) | 1h | 更新专业时删除 |
| 院校搜索 | `cache:university:search:{queryHash}` | String(JSON) | 10min | TTL 过期 |
| 专业搜索 | `cache:major:search:{queryHash}` | String(JSON) | 10min | TTL 过期 |
| 热门院校排行榜 | `cache:ranking:university:hot` | ZSet | 30min | 定时刷新 / 收藏触发 |
| 热门专业排行榜 | `cache:ranking:major:hot` | ZSet | 30min | 定时刷新 / 收藏触发 |
| 推荐结果短期缓存 | `cache:recommendation:{userId}:{condHash}` | String(JSON) | 10min | 条件变化 / TTL 过期 |

### 8.2 排行榜实现

- 用 `ZSet`，`member` = 院校/专业 ID，`score` = 热度值（如收藏数、访问量）。
- 每次收藏/取消收藏时 `ZINCRBY`，或定时任务聚合刷新。

### 8.3 缓存一致性

- 写操作后删除相关 key（先删后改或延迟双删，视并发场景）。
- 所有缓存 value 序列化为 JSON（Jackson）。

---

## 9. 完整项目目录结构规划

```
gaokao-volunteer/
├── frontend/                          # 前端 React + TS + Vite
│   ├── src/
│   │   ├── api/                       # Axios 封装 + 各模块 API
│   │   ├── assets/                    # 静态资源
│   │   ├── components/                # 通用组件
│   │   ├── layouts/                   # 布局组件
│   │   ├── pages/                     # 页面
│   │   │   ├── auth/                  # 登录/注册
│   │   │   ├── dashboard/             # 首页
│   │   │   ├── recommendation/        # 智能推荐
│   │   │   ├── university/            # 院校
│   │   │   ├── major/                 # 专业
│   │   │   ├── favorites/             # 收藏
│   │   │   ├── plan/                  # 志愿方案
│   │   │   └── stats/                 # 趋势/排行榜
│   │   ├── router/                    # 路由
│   │   ├── store/                     # 全局状态
│   │   ├── hooks/                     # 自定义 Hook
│   │   ├── types/                     # TS 类型定义
│   │   ├── utils/                     # 工具函数
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── index.html
├── backend/                           # 后端 Spring Boot 3
│   ├── src/main/java/com/gaokao/
│   │   ├── GaokaoApplication.java
│   │   ├── common/                    # Result / 错误码 / 常量
│   │   ├── config/                    # 配置类
│   │   ├── security/                  # JWT / 过滤器 / UserContext
│   │   ├── controller/
│   │   ├── service/ + impl/
│   │   ├── mapper/
│   │   ├── entity/
│   │   ├── dto/  vo/  query/  enums/
│   │   ├── recommend/                 # 推荐算法策略
│   │   └── cache/                     # Redis 封装
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── mapper/                    # MyBatis XML
│   └── pom.xml
├── sql/
│   ├── schema.sql                     # 建表脚本
│   ├── data_mock.sql                  # 模拟数据（data_source=MOCK）
│   └── index.sql                      # 索引脚本
├── docs/
│   ├── PROJECT_PLAN.md                # 本文档
│   ├── architecture.md                # 架构说明（后续）
│   ├── database.md                    # 数据库设计（后续）
│   ├── recommendation-algorithm.md    # 推荐算法（后续）
│   ├── api.md                         # 接口文档（后续）
│   ├── deployment.md                  # 部署说明（后续）
│   └── interview.md                   # 面试复习（后续）
├── docker/
│   ├── mysql/  redis/  backend/  frontend/
├── docker-compose.yml
├── nginx.conf
├── .gitignore
└── README.md
```

---

## 10. Phase 1 ~ Phase 9 详细开发路线

### Phase 1 — 前端原型（React + TS + Mock）
- 初始化 Vite + React + TS 项目，接入 Ant Design、Axios、React Router。
- 定义 TS 类型（`University`, `Major`, `RecommendationResult`, `VolunteerPlan` 等）。
- 使用本地 Mock 数据（MSW 或静态 JSON）渲染核心页面：登录、首页、推荐、院校列表/详情、专业、收藏、志愿方案。
- 关键产出：可交互的前端原型，所有页面标注"模拟数据，仅用于系统功能演示"。

### Phase 2 — 基础后端（Spring Boot + MySQL）
- 初始化 Spring Boot 3 项目，接入 MyBatis-Plus、MySQL、Knife4j。
- 搭建 `Result<T>`、`GlobalExceptionHandler`、`PageResult`、`Query` 基础组件。
- 编写全部 13 张表的 `schema.sql` 与基础 CRUD。
- 关键产出：后端可启动，院校/专业查询接口可用，接入模拟数据。

### Phase 3 — 推荐算法 V1
- 实现 `recommend` 包：位次指标计算、riskLevel 判定、recommendationScore、理由模板。
- 暴露 `POST /api/v1/recommendations`。
- 前后端联调推荐页面。
- 关键产出：可解释的冲/稳/保推荐功能上线。

### Phase 4 — 用户系统、收藏、志愿方案
- JWT 认证 + 拦截器 + `UserContext`；BCrypt 密码；注册/登录接口。
- 考生画像录入；收藏（院校/专业）；多套志愿方案 + 志愿项 CRUD + 排序。
- 资源归属校验（防止越权访问他人数据）。
- 关键产出：完整登录态与个人业务闭环。

### Phase 5 — Redis
- 接入 Spring Data Redis + RedisTemplate / 缓存封装。
- 落地 8.1 的缓存键：院校/专业详情、搜索、排行榜、推荐结果。
- 关键产出：热点数据缓存生效，接口响应显著提升。

### Phase 6 — 真实数据导入体系
- 实现 `AdminController` 导入接口（Excel/CSV 解析，如 Apache POI / EasyExcel）。
- 建立数据清洗与 `data_source` 标记规范（`MOCK` → `REAL`）。
- 关键产出：可批量导入真实公开数据，替换模拟数据。

### Phase 7 — ECharts 数据可视化完善
- 趋势图（最低分 / 位次 / 招生人数）、排行榜可视化。
- 关键产出：院校详情与统计页图表完整。

### Phase 8 — Docker + Nginx 部署
- 编写后端 Dockerfile、前端 Dockerfile + Nginx 构建、`docker-compose.yml`（MySQL + Redis + backend + frontend + nginx）。
- Nginx 反向代理 `/api` 到后端。
- 关键产出：一条命令 `docker compose up` 完成全栈部署。

### Phase 9 — 测试、README、面试文档、项目整理
- 补单元测试（推荐算法、Service 核心逻辑）与接口冒烟测试。
- 完善 README、`docs/*` 全套文档（含 `interview.md`）。
- 代码规范、Git 提交整理、GitHub 展示。
- 关键产出：可直接用于求职展示的完整仓库。

---

## 11. 阶段完成标准（DoD）

- 每阶段结束需满足：功能可运行、接口文档同步、Git 有提交、无阻塞性 Bug。
- 进入下一阶段前**必须经用户确认**。

---

*本文档为 Phase 0 产物，后续阶段如设计调整，将同步更新本文件与对应 docs 文档。*
